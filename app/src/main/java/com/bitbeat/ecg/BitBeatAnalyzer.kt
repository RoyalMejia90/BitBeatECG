package com.bitbeat.ecg

import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

/**
 * BitBeat ECG - rhythm analyzer (Kotlin version of bitbeat_analyzer.py).
 *
 * It works on 10-second windows of the v1 contract (250 Hz, raw 12-bit ADC).
 * Pipeline:
 *   1. Signal quality (lead-off, saturation, baseline drift)
 *   2. Filtering (60 Hz notch, 0.5-40 Hz band)
 *   3. QRS detection in both polarities (Pan-Tompkins style)
 *   4. Beat typing: normal (N) or ventricular (V) by QRS width index
 *   5. Rhythm classification from RR intervals and the N/V sequence
 *
 * Thresholds were calibrated with a Fluke ProSim 8 simulator and the AD8232.
 * It must give the same result as the Python reference (checked with the 24 recordings).
 * Educational use only. This is NOT a medical diagnosis.
 */

/** Result of one 10 s window. */
data class AnalyzerResult(
    val code: String,
    val label: String,
    val bpm: Int?,                       // null when there is no reliable rate (invalid or chaotic)
    val beatBpm: List<Int> = emptyList(),
    val beatTypes: String = "",          // N = normal, V = ventricular, ? = cut by the window edge
    val quality: String = "ok",          // ok, lead_off, saturated or baseline_drift
    val widthIndexMs: Int? = null,
    val shapeCorr: Double? = null,
    val atrialWaveHz: Double? = null,
    val disclaimer: String = BitBeatAnalyzer.DISCLAIMER
)

object BitBeatAnalyzer {
    const val FS = 250
    const val WINDOW_S = 10
    private const val MAINS_HZ = 60.0          // power line frequency in Ecuador

    // Quality thresholds (ADC counts)
    private const val RAIL_LOW = 5.0
    private const val RAIL_HIGH = 4090.0
    private const val MAX_RAIL_RUN_S = 0.20      // longer saturation run -> invalid
    private const val MAX_BASELINE_RANGE = 1000.0 // range of the 1-second medians -> invalid
    const val RECOVERY_S = 5.0                   // wait after the leads are reconnected

    // Detection thresholds
    private const val MIN_R_AMPLITUDE = 200.0    // absolute minimum (counts); below = no beat
    private const val REFRACTORY_S = 0.20        // VT at ~250 ms must not be halved

    // Beat and rhythm thresholds
    private const val WIDE_INDEX_MS = 110.0      // width index above this -> ventricular beat
    private const val BBB_INDEX_MS = 50.0        // 50-110 in a regular rhythm -> wide QRS (BBB)
    private const val AF_DELTA_RR = 0.12         // median |dRR| / mean RR above this -> AF
    private const val SA_CV = 0.06               // RR variation above this -> not regular

    const val DISCLAIMER = "Educational result. This is not a medical diagnosis."

    val LABELS = mapOf(
        "SIGNAL_INVALID" to "Signal not valid - check electrodes",
        "ASYSTOLE" to "No electrical activity (asystole)",
        "CHAOTIC" to "Chaotic rhythm (possible VF / polymorphic VT)",
        "VENTRICULAR_TACHYCARDIA" to "Ventricular tachycardia",
        "VT_RUN" to "Run of ventricular beats",
        "BIGEMINY" to "Ventricular bigeminy",
        "TRIGEMINY" to "Ventricular trigeminy",
        "PVC_COUPLETS" to "Paired PVCs (couplets)",
        "PVC_MULTIFOCAL" to "Multifocal PVCs",
        "PVC_ISOLATED" to "Isolated PVCs",
        "PAROXYSMAL_TACHYCARDIA" to "Paroxysmal tachycardia episode",
        "MISSED_BEAT" to "Missed beat (pause)",
        "ATRIAL_FIBRILLATION" to "Atrial fibrillation",
        "ATRIAL_FLUTTER" to "Atrial flutter (variable block)",
        "SINUS_ARRHYTHMIA" to "Sinus arrhythmia",
        "BUNDLE_BRANCH_BLOCK" to "Regular rhythm with wide QRS (possible bundle branch block)",
        "SINUS_BRADYCARDIA" to "Sinus bradycardia",
        "NORMAL_SINUS" to "Normal sinus rhythm",
        "SINUS_TACHYCARDIA" to "Sinus tachycardia",
        "SVT" to "Supraventricular tachycardia"
    )

    private val ST = SignalTools

    // ==================================================================
    // 1. SIGNAL QUALITY
    // ==================================================================
    /** Returns null if the window is usable, otherwise the reason. */
    fun checkQuality(adc: DoubleArray, loPlus: IntArray, loMinus: IntArray): String? {
        if (loPlus.any { it != 0 } || loMinus.any { it != 0 }) return "lead_off"
        var run = 0
        var longest = 0
        for (v in adc) {
            run = if (v <= RAIL_LOW || v >= RAIL_HIGH) run + 1 else 0
            longest = max(longest, run)
        }
        if (longest > MAX_RAIL_RUN_S * FS) return "saturated"
        // baseline = median of each 1-second block (ignores the QRS spikes)
        val medians = mutableListOf<Double>()
        var i = 0
        while (i <= adc.size - FS) {
            medians.add(ST.median(adc.copyOfRange(i, i + FS)))
            i += FS
        }
        if (medians.isNotEmpty() && medians.max() - medians.min() > MAX_BASELINE_RANGE) return "baseline_drift"
        return null
    }

    // ==================================================================
    // 2. FILTERING
    // ==================================================================
    private fun filterEcg(adc: DoubleArray): DoubleArray {
        val med = ST.median(adc)
        var x = DoubleArray(adc.size) { adc[it] - med }
        x = ST.filtfilt(ST.iirNotch(MAINS_HZ, 30.0, FS.toDouble()), x)
        return ST.filtfilt(ST.butterBand(2, 0.5, 40.0, FS.toDouble()), x)
    }

    // ==================================================================
    // 3. QRS DETECTION (both polarities)
    // ==================================================================
    private fun detectQrs(ecg: DoubleArray): IntArray {
        val band = ST.filtfilt(ST.butterBand(2, 5.0, 20.0, FS.toDouble()), ecg)
        val energy = DoubleArray(band.size) { i -> if (i == 0) 0.0 else (band[i] - band[i - 1]).let { it * it } }
        val win = (0.12 * FS).toInt()
        val integrated = ST.movingAverageSame(energy, win)

        val threshold = 0.25 * ST.percentile(integrated, 99.0)
        val refractory = (REFRACTORY_S * FS).toInt()
        val peaks = mutableListOf<Int>()
        var last = -refractory
        for (i in 1 until integrated.size - 1) {
            if (integrated[i] > threshold && integrated[i] >= integrated[i - 1] &&
                integrated[i] > integrated[i + 1] && i - last > refractory
            ) {
                peaks.add(i)
                last = i
            }
        }

        // move each peak to the largest absolute deflection (R or deep S)
        val beats = mutableListOf<Int>()
        val radius = (0.10 * FS).toInt()
        for (p in peaks) {
            val lo = max(0, p - radius)
            val hi = min(ecg.size, p + radius)
            var k = lo
            for (j in lo until hi) if (abs(ecg[j]) > abs(ecg[k])) k = j
            if (abs(ecg[k]) < MIN_R_AMPLITUDE) continue          // noise, not a beat
            if (beats.isNotEmpty() && k - beats.last() < refractory) {   // do not count twice
                if (abs(ecg[k]) > abs(ecg[beats.last()])) beats[beats.size - 1] = k
                continue
            }
            beats.add(k)
        }

        // second pass by amplitude: wide beats (PVC) have little slope, so the
        // energy detector can miss them; any large deflection far from known beats is also a beat
        if (beats.size >= 2) {
            val level = 0.5 * ST.median(DoubleArray(beats.size) { abs(ecg[beats[it]]) })
            val mag = DoubleArray(ecg.size) { abs(ecg[it]) }
            val diffs = DoubleArray(beats.size - 1) { (beats[it + 1] - beats[it]).toDouble() }
            val spacing = max(refractory, (0.35 * ST.median(diffs)).toInt())
            for (i in 1 until ecg.size - 1) {
                if (mag[i] >= level && mag[i] >= mag[i - 1] && mag[i] > mag[i + 1] &&
                    beats.minOf { abs(i - it) } > spacing
                ) {
                    val lo = max(0, i - radius)
                    val hi = min(ecg.size, i + radius)
                    var k = lo
                    for (j in lo until hi) if (mag[j] > mag[k]) k = j
                    if (i == k) beats.add(i)
                }
            }
            beats.sort()
        }
        return beats.toIntArray()
    }

    // ==================================================================
    // 4. BEAT TYPING
    // ==================================================================
    /**
     * QRS width index: time that holds the central 80 % of the energy around the beat.
     * It is not a clinical QRS duration, but it separates narrow, wide (BBB) and
     * ventricular beats very well. NaN = beat too close to the window edge.
     */
    private fun widthIndexMs(ecg: DoubleArray, r: IntArray): DoubleArray {
        val half = (0.15 * FS).toInt()
        val margin = (0.5 * FS).toInt()      // filter edge effects distort the outer beats
        return DoubleArray(r.size) { k ->
            val p = r[k]
            val lo = p - half
            val hi = p + half
            if (p - margin < 0 || p + margin > ecg.size) {
                Double.NaN
            } else {
                val base = ST.median(ecg.copyOfRange(max(0, lo - 50), min(ecg.size, hi + 50)))
                val energy = DoubleArray(hi - lo)
                var acc = 0.0
                for (j in lo until hi) {
                    val v = ecg[j] - base
                    acc += v * v
                    energy[j - lo] = acc
                }
                val total = energy.last()
                for (j in energy.indices) energy[j] /= total
                val start = searchSorted(energy, 0.10)
                val end = searchSorted(energy, 0.90)
                (end - start) * 1000.0 / FS
            }
        }
    }

    /** First index where v[i] >= x (numpy.searchsorted, side="left"). */
    private fun searchSorted(v: DoubleArray, x: Double): Int {
        var lo = 0
        var hi = v.size
        while (lo < hi) {
            val mid = (lo + hi) ushr 1
            if (v[mid] < x) lo = mid + 1 else hi = mid
        }
        return lo
    }

    private fun beatShapes(ecg: DoubleArray, r: IntArray): List<DoubleArray> {
        val half = (0.15 * FS).toInt()
        return r.map { p ->
            val lo = p - half
            val hi = p + half
            val seg = DoubleArray(2 * half)
            val a = max(0, lo)
            val b = min(ecg.size, hi)
            for (j in a until b) seg[j - lo] = ecg[j]
            seg
        }
    }

    private fun correlation(a: DoubleArray, b: DoubleArray): Double {
        if (ST.std(a) == 0.0 || ST.std(b) == 0.0) return 0.0
        val ma = ST.mean(a)
        val mb = ST.mean(b)
        var sab = 0.0; var saa = 0.0; var sbb = 0.0
        for (i in a.indices) {
            val da = a[i] - ma
            val db = b[i] - mb
            sab += da * db; saa += da * da; sbb += db * db
        }
        return sab / sqrt(saa * sbb)
    }

    private class Typing(val types: List<Char>, val widths: DoubleArray, val dominant: Double)

    private fun typeBeats(ecg: DoubleArray, r: IntArray): Typing {
        val widths = widthIndexMs(ecg, r)
        val valid = widths.filter { !it.isNaN() }.toDoubleArray()
        val narrow = valid.filter { it <= WIDE_INDEX_MS }.toDoubleArray()
        // dominant width = the normal beats, unless almost all beats are wide
        val dominant = if (narrow.size >= 0.3 * valid.size && narrow.isNotEmpty()) {
            ST.median(narrow)
        } else {
            if (valid.isNotEmpty()) ST.median(valid) else 0.0
        }
        var types = widths.map { w ->
            when {
                w.isNaN() -> '?'                                                     // cut by the window edge
                (w > WIDE_INDEX_MS && dominant <= WIDE_INDEX_MS) || w > dominant + 50 -> 'V'
                else -> 'N'
            }
        }
        // if almost every beat is wide, the whole rhythm is ventricular
        if (dominant > WIDE_INDEX_MS) types = types.map { if (it != '?') 'V' else '?' }
        return Typing(types, widths, dominant)
    }

    // ==================================================================
    // 5. RHYTHM CLASSIFICATION
    // ==================================================================
    private fun longestRun(seq: String, value: Char): Int {
        var best = 0
        var run = 0
        for (c in seq) {
            run = if (c == value) run + 1 else 0
            best = max(best, run)
        }
        return best
    }

    private fun classifyVentricular(types: List<Char>, shapes: List<DoubleArray>): String {
        val seq = types.filter { it != '?' }.joinToString("")
        val vCount = seq.count { it == 'V' }
        if (longestRun(seq, 'V') >= 3) return "VT_RUN"
        if (vCount >= 3 && ("NVNVNV" in seq || "VNVNVN" in seq)) return "BIGEMINY"
        if (vCount >= 2 && ("NNVNNV" in seq || "NVNNVN" in seq || "VNNVNN" in seq)) return "TRIGEMINY"
        if ("VV" in seq) return "PVC_COUPLETS"
        val vShapes = shapes.filterIndexed { i, _ -> types[i] == 'V' }
        if (vShapes.size >= 2) {
            var minCorr = Double.MAX_VALUE
            for (i in vShapes.indices) for (j in i + 1 until vShapes.size) {
                minCorr = min(minCorr, correlation(vShapes[i], vShapes[j]))
            }
            if (minCorr < 0.80) return "PVC_MULTIFOCAL"
        }
        return "PVC_ISOLATED"
    }

    /** Runs of nearly identical RR intervals: returns their mean values. */
    private fun plateaus(rr: DoubleArray, tol: Double = 0.03, minLen: Int = 3): List<Double> {
        val levels = mutableListOf<Double>()
        var start = 0
        for (i in 1..rr.size) {
            if (i == rr.size || abs(rr[i] - rr[i - 1]) > tol * rr[i - 1]) {
                if (i - start >= minLen) levels.add(ST.mean(rr.copyOfRange(start, i)))
                start = i
            }
        }
        return levels
    }

    private class FlutterInfo(val fPeak: Double, val size: Double, val regularity: Double)

    /**
     * Looks for regular atrial waves between beats (atrial flutter, ~300/min).
     * The QRS-T of each beat is hidden; returns frequency, size and regularity.
     */
    private fun flutterWaves(ecg: DoubleArray, r: IntArray): FlutterInfo {
        val n = ecg.size
        val mask = BooleanArray(n) { true }
        for (p in r) for (j in max(0, p - (0.08 * FS).toInt()) until min(n, p + (0.30 * FS).toInt())) mask[j] = false
        val kept = mask.count { it }
        if (kept.toDouble() / n < 0.2) return FlutterInfo(0.0, 0.0, 0.0)
        val rest = DoubleArray(n) { if (mask[it]) ecg[it] else 0.0 }

        // Periodogram (box window, constant detrend). The scale factor is the same
        // for every bin, so it is not needed for argmax or for the ratio.
        val mean = ST.mean(rest)
        val step = 1.0 / (n * (1.0 / FS))
        val freqs = mutableListOf<Double>()
        val power = mutableListOf<Double>()
        for (k in 0..n / 2) {
            val f = k * step
            if (f <= 2.0 || f >= 12.0) continue
            var re = 0.0
            var im = 0.0
            val w = -2.0 * Math.PI * k / n
            for (t in 0 until n) {
                val v = rest[t] - mean
                re += v * Math.cos(w * t)
                im += v * Math.sin(w * t)
            }
            freqs.add(f)
            power.add(re * re + im * im)
        }
        var fPeak = 0.0
        var best = -1.0
        for (i in freqs.indices) {
            if (freqs[i] > 3.0 && freqs[i] < 10.0 && power[i] > best) {
                best = power[i]; fPeak = freqs[i]
            }
        }
        var near = 0.0
        var all = 0.0
        for (i in freqs.indices) {
            if (freqs[i] > fPeak - 0.4 && freqs[i] < fPeak + 0.4) near += power[i]
            all += power[i]
        }
        val regularity = near / all
        val restValues = ecg.filterIndexed { i, _ -> mask[i] }.toDoubleArray()
        val size = ST.std(restValues) / ST.median(DoubleArray(r.size) { abs(ecg[r[it]]) })
        return FlutterInfo(fPeak, size, regularity)
    }

    /** Rhythm from the RR intervals between normal beats (seconds). */
    private fun classifySupraventricular(rr: DoubleArray, flutter: Boolean): String {
        val med = ST.median(rr)
        if (flutter) return "ATRIAL_FLUTTER"

        // paroxysmal tachycardia: abrupt switch between a fast and a normal rate
        val levels = plateaus(rr)
        if (levels.size >= 2 && levels.min() < 60.0 / 140 && levels.max() / levels.min() > 1.4) {
            return "PAROXYSMAL_TACHYCARDIA"
        }

        // pause: one isolated interval about twice the normal one
        for (i in rr.indices) {
            val isolated = listOf(i - 1, i + 1).filter { it in rr.indices }.all { rr[it] < 1.3 * med }
            if (rr[i] > 1.75 * med && rr[i] < 2.25 * med && isolated) return "MISSED_BEAT"
        }

        // variability, ignoring the single most extreme interval
        // (a transition beat at the window edge must not change the result)
        val core = if (rr.size > 4) {
            var worst = 0
            for (i in rr.indices) if (abs(rr[i] - med) > abs(rr[worst] - med)) worst = i
            rr.filterIndexed { i, _ -> i != worst }.toDoubleArray()
        } else rr
        val coreMean = ST.mean(core)
        val cv = ST.std(core) / coreMean
        val diffs = DoubleArray(max(0, core.size - 1)) { core[it + 1] - core[it] }
        val delta = if (diffs.isNotEmpty()) ST.median(DoubleArray(diffs.size) { abs(diffs[it]) }) / coreMean else 0.0
        val signs = diffs.filter { abs(it) > 0.01 * coreMean }.map { Math.signum(it) }
        val turning = if (signs.size > 2) {
            (1 until signs.size).count { signs[it] != signs[it - 1] }.toDouble() / (signs.size - 1)
        } else 0.0

        // AF: large beat-to-beat changes, or random up/down changes
        // (sinus arrhythmia changes slowly: long runs up, then long runs down)
        if (delta > AF_DELTA_RR || (cv > SA_CV && turning >= 0.45)) return "ATRIAL_FIBRILLATION"
        if (cv > SA_CV) return "SINUS_ARRHYTHMIA"

        val bpm = 60.0 / med
        return when {
            bpm < 60 -> "SINUS_BRADYCARDIA"
            bpm <= 100 -> "NORMAL_SINUS"
            bpm <= 150 -> "SINUS_TACHYCARDIA"
            else -> "SVT"
        }
    }

    /** Round half to even, like Python round() and numpy.round(). */
    private fun roundHalfEven(x: Double): Int = Math.rint(x).toInt()

    // ==================================================================
    // Entry point: one 10 s window
    // ==================================================================
    fun analyzeWindow(adc: DoubleArray, loPlus: IntArray = IntArray(adc.size), loMinus: IntArray = IntArray(adc.size)): AnalyzerResult {
        fun result(code: String, bpm: Int? = null, quality: String = "ok") =
            AnalyzerResult(code, LABELS.getValue(code), bpm, quality = quality)

        val problem = checkQuality(adc, loPlus, loMinus)
        if (problem != null) return result("SIGNAL_INVALID", quality = problem)

        val ecg = filterEcg(adc)
        val r = detectQrs(ecg)
        if (r.size < 2) return result("ASYSTOLE", bpm = 0)

        val rr = DoubleArray(r.size - 1) { (r[it + 1] - r[it]).toDouble() / FS }
        val beatBpm = rr.map { roundHalfEven(60.0 / it) }
        val typing = typeBeats(ecg, r)
        val types = typing.types
        val shapes = beatShapes(ecg, r)
        val seq = types.joinToString("")
        val dominant = typing.dominant

        // chaotic activity: beats of the same type do not repeat their shape
        val corrs = mutableListOf<Double>()
        for (kind in charArrayOf('N', 'V')) {
            val group = shapes.filterIndexed { i, _ -> types[i] == kind }
            if (group.size >= 2) {
                val len = group[0].size
                val template = DoubleArray(len) { t -> ST.median(DoubleArray(group.size) { group[it][t] }) }
                group.forEach { corrs.add(correlation(it, template)) }
            }
        }
        val corr = if (corrs.isNotEmpty()) ST.median(corrs.toDoubleArray()) else 0.0
        val cv = ST.std(rr) / ST.mean(rr)
        val validWidths = typing.widths.filter { !it.isNaN() }.toDoubleArray()
        val mostlyWide = validWidths.isNotEmpty() && ST.median(validWidths) > BBB_INDEX_MS
        val polymorphic = mostlyWide && cv > 0.15 && longestRun(seq, 'V') >= 3

        fun done(code: String, bpm: Int?, atrialHz: Double? = null) = AnalyzerResult(
            code = code, label = LABELS.getValue(code), bpm = bpm,
            beatBpm = beatBpm, beatTypes = seq,
            widthIndexMs = roundHalfEven(dominant),
            shapeCorr = Math.rint(corr * 100) / 100,
            atrialWaveHz = atrialHz
        )

        if (corr < 0.80 || (dominant > WIDE_INDEX_MS && cv > 0.15) || polymorphic) {
            return done("CHAOTIC", null)                     // no reliable BPM here
        }

        val bpm = roundHalfEven(60.0 / ST.median(rr))

        // ventricular rhythm
        if (dominant > WIDE_INDEX_MS) return done(if (bpm > 100) "VENTRICULAR_TACHYCARDIA" else "VT_RUN", bpm)

        // ventricular ectopic beats
        if ('V' in types) return done(classifyVentricular(types, shapes), bpm)

        // only normal beats: use the RR between consecutive normal beats
        val fw = flutterWaves(ecg, r)
        val flutter = fw.fPeak in 4.0..6.5 && fw.size > 0.10 && fw.regularity > 0.30
        var code = classifySupraventricular(rr, flutter)
        if ((code == "NORMAL_SINUS" || code == "SINUS_BRADYCARDIA") && dominant > BBB_INDEX_MS) {
            code = "BUNDLE_BRANCH_BLOCK"
        }
        return done(code, bpm, Math.rint(fw.fPeak * 10) / 10)
    }
}

/**
 * Live helper (StreamGate in Python): after the leads are reconnected
 * (both flags back to 0), the signal is ignored for RECOVERY_S seconds.
 */
class StreamGate {
    private var lastLeadOffMs: Long? = null

    fun accept(tMs: Long, loPlus: Int, loMinus: Int): Boolean {
        if (loPlus != 0 || loMinus != 0) {
            lastLeadOffMs = tMs
            return false
        }
        val last = lastLeadOffMs ?: return true
        return tMs - last >= BitBeatAnalyzer.RECOVERY_S * 1000
    }

    fun reset() {
        lastLeadOffMs = null
    }
}