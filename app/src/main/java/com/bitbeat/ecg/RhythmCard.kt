package com.bitbeat.ecg

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bitbeat.ecg.ui.theme.BitBeat

/** Results that need attention are shown in the alert colour. */
private val ALERT_CODES = setOf(
    "SIGNAL_INVALID", "ASYSTOLE", "CHAOTIC", "VENTRICULAR_TACHYCARDIA", "VT_RUN"
)

/**
 * "Rhythm analysis" card: result of BitBeatAnalyzer for the last
 * 10 s of clean signal. It is updated every 5 s.
 */
@Composable
fun RhythmCard(state: AnalysisState) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(BitBeat.Surface, RoundedCornerShape(16.dp))
            .border(1.dp, BitBeat.Border, RoundedCornerShape(16.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Rhythm analysis", color = BitBeat.Ink, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Spacer(Modifier.weight(1f))
            Text(
                "last $ANALYSIS_SECONDS s · every $ANALYSIS_STEP_SECONDS s",
                color = BitBeat.SecondaryText,
                fontSize = 12.sp
            )
        }

        val result = state.result
        if (result != null && state.status == AnalysisStatus.COLLECTING) {
            ResultBlock(result)
        } else {
            val message = when (state.status) {
                AnalysisStatus.NO_SIGNAL -> "No data from the ESP32"
                AnalysisStatus.PAUSED_LEAD_OFF -> "Paused: an electrode is disconnected"
                AnalysisStatus.SETTLING -> "Electrodes reconnected. Waiting 5 s for a stable signal…"
                AnalysisStatus.COLLECTING ->
                    "Collecting clean signal: ${state.secondsCollected} / $ANALYSIS_SECONDS s"
            }
            val alert = state.status == AnalysisStatus.PAUSED_LEAD_OFF
            Text(message, color = if (alert) BitBeat.Alert else BitBeat.SecondaryText, fontSize = 14.sp)
        }
    }
}

@Composable
private fun ResultBlock(r: AnalyzerResult) {
    val alert = r.code in ALERT_CODES
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            r.label,
            color = if (alert) BitBeat.Alert else BitBeat.Cobalt,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp
        )
        Text(r.code, color = BitBeat.SecondaryText, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
    }

    val nCount = r.beatTypes.count { it == 'N' }
    val vCount = r.beatTypes.count { it == 'V' }
    val rows = mutableListOf<Pair<String, String>>()
    rows.add("Heart rate" to when {
        r.code == "SIGNAL_INVALID" -> "—"
        r.bpm == null -> "Not reliable (chaotic signal)"
        else -> "${r.bpm} bpm (median, 10 s)"
    })
    if (r.beatBpm.isNotEmpty()) rows.add("Beat-to-beat" to "${r.beatBpm.min()}–${r.beatBpm.max()} bpm")
    if (r.beatTypes.isNotEmpty()) rows.add("Beats" to "$nCount normal · $vCount ventricular")
    r.widthIndexMs?.let { rows.add("QRS width index" to "$it ms") }
    r.atrialWaveHz?.let { if (it > 0) rows.add("Atrial waves" to "$it Hz") }
    rows.add("Signal quality" to qualityText(r.quality))

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(BitBeat.Background, RoundedCornerShape(12.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        for ((label, value) in rows) {
            Row {
                Text(label, color = BitBeat.SecondaryText, fontSize = 13.sp, modifier = Modifier.width(120.dp))
                Text(value, color = BitBeat.Ink, fontSize = 13.sp)
            }
        }
        if (r.beatTypes.isNotEmpty()) {
            Text("Beat sequence (N normal, V ventricular)", color = BitBeat.SecondaryText, fontSize = 12.sp)
            Text(
                buildAnnotatedString {
                    for (c in r.beatTypes) {
                        val color = when (c) {
                            'V' -> BitBeat.Alert
                            'N' -> BitBeat.Cobalt
                            else -> BitBeat.Border
                        }
                        withStyle(SpanStyle(color = color, fontWeight = if (c == 'V') FontWeight.Bold else FontWeight.Normal)) {
                            append(c)
                        }
                        append(' ')
                    }
                },
                fontFamily = FontFamily.Monospace,
                fontSize = 14.sp
            )
        }
    }
}

private fun qualityText(q: String) = when (q) {
    "ok" -> "Good"
    "lead_off" -> "Electrode disconnected"
    "saturated" -> "Saturated (the ADC is at its limit)"
    "baseline_drift" -> "Strong baseline drift"
    else -> q
}