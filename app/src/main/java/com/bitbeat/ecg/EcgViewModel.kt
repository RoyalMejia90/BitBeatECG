package com.bitbeat.ecg

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/** ESP32 address (protocol v1). */
const val ESP32_URL = "ws://192.168.4.1:81/"

/** Sampling rate of protocol v1. */
const val FS_HZ = 250.0

/** Rhythm analysis: a 10 s window, analysed again every 5 s. */
const val ANALYSIS_SECONDS = 10
const val ANALYSIS_STEP_SECONDS = 5

/** The filtered signal must be bigger than this to count as "not flat" (ADC counts). */
private const val MIN_AMPLITUDE = 60.0

/** A detected beat only counts if its QRS is bigger than this (ADC counts). It stops noise from being counted as beats. */
private const val MIN_QRS_AMPLITUDE = 120.0

/** ADC limits: a sample here means the signal is saturated. */
private const val RAIL_LOW = 5
private const val RAIL_HIGH = 4090

data class StreamStats(
    val total: Long = 0,        // samples received in this session
    val rateHz: Int = 0,        // samples in the last second (~250)
    val gaps: Long = 0,         // t_ms jumps longer than 8 ms
    val resets: Long = 0,       // t_ms repeated or going back (ESP32 restarted)
    val invalid: Long = 0,      // messages with a wrong format
    val last: EcgSample? = null
)

/** Electrode status from LO+ and LO−. */
data class LeadStatus(val plusOff: Boolean = false, val minusOff: Boolean = false) {
    val anyOff: Boolean get() = plusOff || minusOff
}

enum class AnalysisStatus { NO_SIGNAL, PAUSED_LEAD_OFF, SETTLING, COLLECTING }

data class AnalysisState(
    val status: AnalysisStatus = AnalysisStatus.NO_SIGNAL,
    val secondsCollected: Int = 0,
    val result: AnalyzerResult? = null      // last result (last 10 s of clean signal)
)

class EcgViewModel(app: Application) : AndroidViewModel(app) {

    private val lock = Any()
    private var total = 0L
    private var gaps = 0L
    private var resets = 0L
    private var lastT = -1L
    private var last: EcgSample? = null
    private var countThisSecond = 0
    private var leadOffNow = false
    private var settling = false

    /** Filtered signal for the chart (5 s). */
    val display = EcgDisplayBuffer(size = (FS_HZ * 5).toInt())
    private val displayFilter = DisplayFilter(FS_HZ)

    /** Live beat detection and heart rate. */
    private val detector = RPeakDetector(FS_HZ)
    private val heart = HeartRateTracker()
    private val recent = RecentSignal(size = (FS_HZ * 2).toInt())   // last 2 s, for amplitude checks

    /** After the leads are reconnected, the signal is ignored for 5 s. */
    private val gate = StreamGate()

    /** Rhythm analysis: the last 10 s of clean signal, in a circular buffer. */
    private val windowSize = (FS_HZ * ANALYSIS_SECONDS).toInt()
    private val stepSize = (FS_HZ * ANALYSIS_STEP_SECONDS).toInt()
    private val window = DoubleArray(windowSize)
    private var windowPos = 0
    private var windowFilled = 0
    private var sinceLastAnalysis = 0
    private var sessionId = 0            // changes when old results must be thrown away

    private val client = EcgWebSocketClient(
        context = app,
        url = ESP32_URL,
        onSample = { handleSample(it) },
        onSessionStart = { resetSession() }
    )

    val connection: StateFlow<ConnectionState> = client.state

    private val _stats = MutableStateFlow(StreamStats())
    val stats: StateFlow<StreamStats> = _stats

    private val _lead = MutableStateFlow(LeadStatus())
    val lead: StateFlow<LeadStatus> = _lead

    private val _heartRate = MutableStateFlow(HeartRateInfo())
    val heartRate: StateFlow<HeartRateInfo> = _heartRate

    private val _analysis = MutableStateFlow(AnalysisState())
    val analysis: StateFlow<AnalysisState> = _analysis

    init {
        client.start()
        // Update the stats and the heart rate once per second (not for every sample)
        viewModelScope.launch {
            while (isActive) {
                delay(1000)
                synchronized(lock) {
                    _stats.value = StreamStats(total, countThisSecond, gaps, resets, client.invalidMessages, last)
                    countThisSecond = 0
                    publishHeartRate()
                    val a = _analysis.value
                    if (a.status == AnalysisStatus.COLLECTING) {
                        _analysis.value = a.copy(secondsCollected = windowFilled / FS_HZ.toInt())
                    }
                }
            }
        }
    }

    private fun handleSample(s: EcgSample) {
        synchronized(lock) {
            if (lastT >= 0) {
                val dt = s.tMs - lastT
                when {
                    dt <= 0 -> {                 // the ESP32 restarted: start again
                        resets++
                        restartProcessing()
                    }
                    dt > 2000 -> {               // very long gap: also start again
                        gaps++
                        restartProcessing()
                    }
                    dt > 8 -> {                  // short gap: leave it blank, never invent samples
                        gaps++
                        display.addGap((dt / 4 - 1).toInt())
                        heart.reset()            // never calculate RR across a gap
                        clearWindow()            // an analysis window must be continuous
                    }
                }
            }
            lastT = s.tMs
            last = s
            total++
            countThisSecond++

            val y = displayFilter.process(s.adc.toDouble())
            display.add(y.toFloat(), s.leadOff)
            recent.add(y)

            val accepted = gate.accept(s.tMs, s.loPlus, s.loMinus)
            when {
                s.leadOff -> {
                    // Bad contact: no BPM, no RR and no rhythm conclusions
                    heart.reset()
                    clearWindow()
                    if (!leadOffNow) {
                        leadOffNow = true
                        sessionId++
                        _analysis.value = AnalysisState(AnalysisStatus.PAUSED_LEAD_OFF)
                        publishHeartRate()
                    }
                }
                !accepted -> {
                    // Leads are back, but the signal needs 5 s to become stable
                    leadOffNow = false
                    if (!settling) {
                        settling = true
                        _analysis.value = AnalysisState(AnalysisStatus.SETTLING)
                        publishHeartRate()
                    }
                }
                else -> {
                    if (leadOffNow || settling || _analysis.value.status == AnalysisStatus.NO_SIGNAL) {
                        leadOffNow = false
                        settling = false
                        detector.reset()         // learn the signal level again
                        heart.reset()
                        _analysis.value = AnalysisState(AnalysisStatus.COLLECTING)
                        publishHeartRate()
                    }
                    processCleanSample(s, y)
                }
            }

            val ls = LeadStatus(s.loPlus == 1, s.loMinus == 1)
            if (ls != _lead.value) _lead.value = ls
        }
    }

    /** Call only inside synchronized(lock). Clean sample: live beats + analysis window. */
    private fun processCleanSample(s: EcgSample, y: Double) {
        if (s.adc <= RAIL_LOW || s.adc >= RAIL_HIGH) heart.reset()   // saturated: no BPM

        val beatTime = detector.process(s.adc, s.tMs)
        if (beatTime != null) {
            // The beat is a few samples behind
            val lookBack = ((s.tMs - beatTime) / 4).toInt() + 45
            // Only a real QRS counts: noise on a flat signal (for example asystole) is ignored
            if (recent.peakToPeak(lookBack) >= MIN_QRS_AMPLITUDE) {
                display.markBeat(lookBack)
                heart.onBeat(beatTime)
                publishHeartRate()
            }
        }

        window[windowPos] = s.adc.toDouble()
        windowPos = (windowPos + 1) % windowSize
        if (windowFilled < windowSize) windowFilled++
        sinceLastAnalysis++
        if (windowFilled == windowSize && sinceLastAnalysis >= stepSize) {
            sinceLastAnalysis = 0
            // copy in time order (oldest sample first)
            val ordered = DoubleArray(windowSize) { window[(windowPos + it) % windowSize] }
            startAnalysis(ordered)
        }
    }

    /** Call only inside synchronized(lock). Runs the rhythm analyzer in the background. */
    private fun startAnalysis(adc: DoubleArray) {
        val id = sessionId
        viewModelScope.launch(Dispatchers.Default) {
            val result: AnalyzerResult? = try {
                BitBeatAnalyzer.analyzeWindow(adc)
            } catch (e: Exception) {
                null
            }
            if (result == null) return@launch
            synchronized(lock) {
                if (id != sessionId) return@synchronized      // old window: ignore it
                _analysis.value = _analysis.value.copy(result = result)
                publishHeartRate()
            }
        }
    }

    /** Call only inside synchronized(lock). */
    private fun publishHeartRate() {
        _heartRate.value = when {
            lastT < 0 -> HeartRateInfo(HeartRateStatus.NO_SIGNAL)
            leadOffNow -> HeartRateInfo(HeartRateStatus.LEAD_OFF)
            settling -> HeartRateInfo(HeartRateStatus.SETTLING)
            // VF / polymorphic VT: the beats are not real QRS complexes, so there is no reliable rate
            _analysis.value.result?.code == "CHAOTIC" -> HeartRateInfo(HeartRateStatus.CHAOTIC)
            else -> {
                val info = heart.current(lastT)
                val flat = recent.count >= (FS_HZ * 2).toInt() && recent.peakToPeak() < MIN_AMPLITUDE
                if (info.status == HeartRateStatus.DETECTING && flat) HeartRateInfo(HeartRateStatus.NO_BEATS) else info
            }
        }
    }

    /** Call only inside synchronized(lock). */
    private fun clearWindow() {
        windowPos = 0
        windowFilled = 0
        sinceLastAnalysis = 0
    }

    /** Call only inside synchronized(lock). */
    private fun restartProcessing() {
        clearWindow()
        recent.clear()
        displayFilter.reset()
        display.clear()
        detector.reset()
        heart.reset()
    }

    private fun resetSession() {
        synchronized(lock) {
            lastT = -1L
            total = 0
            gaps = 0
            resets = 0
            countThisSecond = 0
            last = null
            leadOffNow = false
            settling = false
            gate.reset()
            restartProcessing()
            sessionId++
            _lead.value = LeadStatus()
            _heartRate.value = HeartRateInfo()
            _analysis.value = AnalysisState()
        }
    }

    override fun onCleared() {
        client.stop()
    }
}