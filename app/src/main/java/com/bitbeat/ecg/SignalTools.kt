package com.bitbeat.ecg

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

/**
 * Signal tools for the rhythm analyzer.
 * They copy the behaviour of the SciPy/NumPy functions used in analizador_ecg.py
 * (butter, iirnotch, filtfilt, find_peaks, kurtosis, percentile...),
 * so the app gives the same result as the Python reference.
 */
object SignalTools {

    // ------------------------------------------------------------------
    // Small complex number type (only what the filter design needs)
    // ------------------------------------------------------------------
    private data class C(val re: Double, val im: Double = 0.0) {
        operator fun plus(o: C) = C(re + o.re, im + o.im)
        operator fun minus(o: C) = C(re - o.re, im - o.im)
        operator fun times(o: C) = C(re * o.re - im * o.im, re * o.im + im * o.re)
        operator fun times(s: Double) = C(re * s, im * s)
        operator fun div(o: C): C {
            val d = o.re * o.re + o.im * o.im
            return C((re * o.re + im * o.im) / d, (im * o.re - re * o.im) / d)
        }
        operator fun unaryMinus() = C(-re, -im)
        fun sqrtC(): C {
            val r = sqrt(sqrt(re * re + im * im))
            val t = kotlin.math.atan2(im, re) / 2
            return C(r * cos(t), r * sin(t))
        }
    }

    /** Filter coefficients in transfer-function form (b, a), like SciPy. */
    class Coefs(val b: DoubleArray, val a: DoubleArray)

    enum class BandType { LOW, HIGH, BAND }

    /** Same as scipy.signal.butter(order, wn, btype) with wn normalised to Nyquist. */
    fun butter(order: Int, wn: DoubleArray, type: BandType): Coefs {
        // Analog prototype
        var z = mutableListOf<C>()
        var p = MutableList(order) { i ->
            val m = -order + 1 + 2 * i
            val ang = PI * m / (2.0 * order)
            -C(cos(ang), sin(ang))
        }
        var k = 1.0
        val fs = 2.0
        val warped = wn.map { 2 * fs * tan(PI * it / fs) }

        when (type) {
            BandType.LOW -> {
                val wo = warped[0]
                val degree = p.size - z.size
                z = z.map { it * wo }.toMutableList()
                p = p.map { it * wo }.toMutableList()
                k *= Math.pow(wo, degree.toDouble())
            }
            BandType.HIGH -> {
                val wo = warped[0]
                val degree = p.size - z.size
                var num = C(1.0); for (zz in z) num *= -zz
                var den = C(1.0); for (pp in p) den *= -pp
                k *= (num / den).re
                z = z.map { C(wo) / it }.toMutableList()
                p = p.map { C(wo) / it }.toMutableList()
                repeat(degree) { z.add(C(0.0)) }
            }
            BandType.BAND -> {
                val wo = sqrt(warped[0] * warped[1])
                val bw = warped[1] - warped[0]
                val degree = p.size - z.size
                val zl = z.map { it * (bw / 2) }
                val pl = p.map { it * (bw / 2) }
                val w2 = C(wo * wo)
                val zb = mutableListOf<C>()
                zl.forEach { zb.add(it + (it * it - w2).sqrtC()) }
                zl.forEach { zb.add(it - (it * it - w2).sqrtC()) }
                val pb = mutableListOf<C>()
                pl.forEach { pb.add(it + (it * it - w2).sqrtC()) }
                pl.forEach { pb.add(it - (it * it - w2).sqrtC()) }
                repeat(degree) { zb.add(C(0.0)) }
                z = zb; p = pb
                k *= Math.pow(bw, degree.toDouble())
            }
        }
        // Bilinear transform
        val fs2 = C(2 * fs)
        val degree = p.size - z.size
        var num = C(1.0); for (zz in z) num *= (fs2 - zz)
        var den = C(1.0); for (pp in p) den *= (fs2 - pp)
        val zz = z.map { (fs2 + it) / (fs2 - it) }.toMutableList()
        val pz = p.map { (fs2 + it) / (fs2 - it) }
        repeat(degree) { zz.add(C(-1.0)) }
        k *= (num / den).re
        val b = poly(zz).map { it * k }.toDoubleArray()
        val a = poly(pz).toDoubleArray()
        return Coefs(b, a)
    }

    fun butterLow(order: Int, fc: Double, fs: Double) = butter(order, doubleArrayOf(fc / (fs / 2)), BandType.LOW)
    fun butterHigh(order: Int, fc: Double, fs: Double) = butter(order, doubleArrayOf(fc / (fs / 2)), BandType.HIGH)
    fun butterBand(order: Int, f1: Double, f2: Double, fs: Double) =
        butter(order, doubleArrayOf(f1 / (fs / 2), f2 / (fs / 2)), BandType.BAND)

    /** Polynomial coefficients from roots (real part), like numpy.poly. */
    private fun poly(roots: List<C>): List<Double> {
        var c = mutableListOf(C(1.0))
        for (r in roots) {
            val next = MutableList(c.size + 1) { C(0.0) }
            for (i in c.indices) {
                next[i] = next[i] + c[i]
                next[i + 1] = next[i + 1] - c[i] * r
            }
            c = next
        }
        return c.map { it.re }
    }

    /** Same as scipy.signal.iirnotch(f0, q, fs). */
    fun iirNotch(f0: Double, q: Double, fs: Double): Coefs {
        val w0 = f0 / (fs / 2) * PI
        val bw = f0 / (fs / 2) / q * PI
        val beta = tan(bw / 2.0)
        val gain = 1.0 / (1.0 + beta)
        val b = doubleArrayOf(gain, -2.0 * cos(w0) * gain, gain)
        val a = doubleArrayOf(1.0, -2.0 * gain * cos(w0), 2.0 * gain - 1.0)
        return Coefs(b, a)
    }

    // ------------------------------------------------------------------
    // Zero-phase filtering (scipy.signal.filtfilt, padtype="odd")
    // ------------------------------------------------------------------
    private fun lfilter(b: DoubleArray, a: DoubleArray, x: DoubleArray, ziIn: DoubleArray): DoubleArray {
        val n = maxOf(a.size, b.size)
        val bb = DoubleArray(n) { if (it < b.size) b[it] / a[0] else 0.0 }
        val aa = DoubleArray(n) { if (it < a.size) a[it] / a[0] else 0.0 }
        val z = ziIn.copyOf()
        val y = DoubleArray(x.size)
        for (i in x.indices) {
            val xi = x[i]
            val yi = bb[0] * xi + (if (n > 1) z[0] else 0.0)
            for (j in 0 until n - 2) z[j] = bb[j + 1] * xi + z[j + 1] - aa[j + 1] * yi
            if (n > 1) z[n - 2] = bb[n - 1] * xi - aa[n - 1] * yi
            y[i] = yi
        }
        return y
    }

    /** Steady-state initial conditions, like scipy.signal.lfilter_zi. */
    private fun lfilterZi(b: DoubleArray, a: DoubleArray): DoubleArray {
        val n = maxOf(a.size, b.size)
        val bb = DoubleArray(n) { if (it < b.size) b[it] / a[0] else 0.0 }
        val aa = DoubleArray(n) { if (it < a.size) a[it] / a[0] else 0.0 }
        val m = n - 1
        if (m == 0) return DoubleArray(0)
        // (I - companion(a).T) * zi = b[1:] - a[1:] * b[0]
        val mat = Array(m) { DoubleArray(m) }
        for (i in 0 until m) {
            for (j in 0 until m) {
                // companion(a): first row = -a[1:], subdiagonal = 1 ; we need its transpose
                val compT = if (j == 0) -aa[i + 1] else if (i == j - 1) 1.0 else 0.0
                mat[i][j] = (if (i == j) 1.0 else 0.0) - compT
            }
        }
        val rhs = DoubleArray(m) { bb[it + 1] - aa[it + 1] * bb[0] }
        return solve(mat, rhs)
    }

    private fun solve(m: Array<DoubleArray>, v: DoubleArray): DoubleArray {
        val n = v.size
        val a = Array(n) { m[it].copyOf() }
        val b = v.copyOf()
        for (col in 0 until n) {
            var piv = col
            for (r in col + 1 until n) if (abs(a[r][col]) > abs(a[piv][col])) piv = r
            val t = a[col]; a[col] = a[piv]; a[piv] = t
            val tb = b[col]; b[col] = b[piv]; b[piv] = tb
            for (r in col + 1 until n) {
                val f = a[r][col] / a[col][col]
                for (c in col until n) a[r][c] -= f * a[col][c]
                b[r] -= f * b[col]
            }
        }
        val x = DoubleArray(n)
        for (r in n - 1 downTo 0) {
            var s = b[r]
            for (c in r + 1 until n) s -= a[r][c] * x[c]
            x[r] = s / a[r][r]
        }
        return x
    }

    fun filtfilt(c: Coefs, x: DoubleArray): DoubleArray {
        val padLen = 3 * maxOf(c.a.size, c.b.size)
        require(x.size > padLen) { "Signal too short for filtfilt" }
        val n = x.size
        val ext = DoubleArray(n + 2 * padLen)
        for (i in 0 until padLen) ext[i] = 2 * x[0] - x[padLen - i]
        for (i in 0 until n) ext[padLen + i] = x[i]
        for (i in 0 until padLen) ext[padLen + n + i] = 2 * x[n - 1] - x[n - 2 - i]
        val zi = lfilterZi(c.b, c.a)
        val y1 = lfilter(c.b, c.a, ext, DoubleArray(zi.size) { zi[it] * ext[0] })
        val rev = y1.reversedArray()
        val y2 = lfilter(c.b, c.a, rev, DoubleArray(zi.size) { zi[it] * rev[0] })
        val out = y2.reversedArray()
        return out.copyOfRange(padLen, padLen + n)
    }

    // ------------------------------------------------------------------
    // Peak finding (scipy.signal.find_peaks)
    // ------------------------------------------------------------------
    class Peaks(val index: IntArray, val prominence: DoubleArray)

    fun findPeaks(
        x: DoubleArray,
        height: Double? = null,
        distance: Double? = null,
        prominence: Double? = null,
        widthMin: Double? = null,
        widthMax: Double? = null
    ): Peaks {
        // 1. Local maxima (plateaus give their middle point)
        val found = mutableListOf<Int>()
        val n = x.size
        var i = 1
        while (i < n - 1) {
            if (x[i - 1] < x[i]) {
                var ahead = i + 1
                while (ahead < n - 1 && x[ahead] == x[i]) ahead++
                if (x[ahead] < x[i]) {
                    found.add((i + ahead - 1) / 2)
                    i = ahead
                }
            }
            i++
        }
        var peaks = found.toIntArray()

        // 2. Height
        if (height != null) peaks = peaks.filter { x[it] >= height }.toIntArray()

        // 3. Distance (keep the highest peaks first)
        if (distance != null && peaks.size > 1) {
            val d = ceil(distance).toInt()
            val keep = BooleanArray(peaks.size) { true }
            val order = peaks.indices.sortedBy { x[peaks[it]] }   // stable sort, like argsort ties
            for (oi in order.indices.reversed()) {
                val j = order[oi]
                if (!keep[j]) continue
                var k = j - 1
                while (k >= 0 && peaks[j] - peaks[k] < d) { keep[k] = false; k-- }
                k = j + 1
                while (k < peaks.size && peaks[k] - peaks[j] < d) { keep[k] = false; k++ }
            }
            peaks = peaks.filterIndexed { idx, _ -> keep[idx] }.toIntArray()
        }

        // 4. Prominence and 5. width
        val needProm = prominence != null || widthMin != null || widthMax != null
        var proms = DoubleArray(peaks.size)
        if (needProm) {
            val leftBase = IntArray(peaks.size)
            val rightBase = IntArray(peaks.size)
            for ((pi, p) in peaks.withIndex()) {
                var leftMin = x[p]; var lb = p
                var j = p
                while (j >= 0 && x[j] <= x[p]) { if (x[j] < leftMin) { leftMin = x[j]; lb = j }; j-- }
                var rightMin = x[p]; var rb = p
                j = p
                while (j <= n - 1 && x[j] <= x[p]) { if (x[j] < rightMin) { rightMin = x[j]; rb = j }; j++ }
                proms[pi] = x[p] - maxOf(leftMin, rightMin)
                leftBase[pi] = lb; rightBase[pi] = rb
            }
            var keepIdx = peaks.indices.toList()
            if (prominence != null) keepIdx = keepIdx.filter { proms[it] >= prominence }
            if (widthMin != null || widthMax != null) {
                keepIdx = keepIdx.filter { pi ->
                    val p = peaks[pi]
                    val h = x[p] - proms[pi] * 0.5
                    var j = p
                    while (leftBase[pi] < j && x[j] > h) j--
                    var leftIp = j.toDouble()
                    if (x[j] < h) leftIp += (h - x[j]) / (x[j + 1] - x[j])
                    j = p
                    while (j < rightBase[pi] && h < x[j]) j++
                    var rightIp = j.toDouble()
                    if (x[j] < h) rightIp -= (h - x[j]) / (x[j - 1] - x[j])
                    val w = rightIp - leftIp
                    (widthMin == null || w >= widthMin) && (widthMax == null || w <= widthMax)
                }
            }
            proms = keepIdx.map { proms[it] }.toDoubleArray()
            peaks = keepIdx.map { peaks[it] }.toIntArray()
        }
        return Peaks(peaks, proms)
    }

    // ------------------------------------------------------------------
    // Statistics (NumPy behaviour)
    // ------------------------------------------------------------------
    fun median(v: DoubleArray): Double {
        if (v.isEmpty()) return Double.NaN
        val s = v.sortedArray()
        val m = s.size / 2
        return if (s.size % 2 == 1) s[m] else (s[m - 1] + s[m]) / 2
    }

    fun mean(v: DoubleArray): Double = if (v.isEmpty()) Double.NaN else v.sum() / v.size

    /** Population standard deviation (numpy.std). */
    fun std(v: DoubleArray): Double {
        val m = mean(v)
        return sqrt(v.sumOf { (it - m) * (it - m) } / v.size)
    }

    /** Linear interpolation, like numpy.percentile. */
    fun percentile(v: DoubleArray, q: Double): Double {
        val s = v.sortedArray()
        val pos = q / 100.0 * (s.size - 1)
        val lo = floor(pos).toInt()
        val hi = minOf(lo + 1, s.size - 1)
        return s[lo] + (s[hi] - s[lo]) * (pos - lo)
    }

    /** Pearson kurtosis (scipy.stats.kurtosis with fisher=False). */
    fun kurtosis(v: DoubleArray): Double {
        val m = mean(v)
        var m2 = 0.0; var m4 = 0.0
        for (x in v) { val d = (x - m) * (x - m); m2 += d; m4 += d * d }
        m2 /= v.size; m4 /= v.size
        return m4 / (m2 * m2)
    }

    /** numpy.gradient with unit spacing. */
    fun gradient(v: DoubleArray): DoubleArray {
        val n = v.size
        return DoubleArray(n) { i ->
            when (i) {
                0 -> v[1] - v[0]
                n - 1 -> v[n - 1] - v[n - 2]
                else -> (v[i + 1] - v[i - 1]) / 2.0
            }
        }
    }

    /** numpy.convolve(x, ones(w)/w, mode="same"). */
    fun movingAverageSame(x: DoubleArray, w: Int): DoubleArray {
        val n = x.size
        val shift = (w - 1) / 2
        return DoubleArray(n) { i ->
            val k = i + shift
            var s = 0.0
            for (j in 0 until w) {
                val idx = k - j
                if (idx in 0 until n) s += x[idx]
            }
            s / w
        }
    }
}