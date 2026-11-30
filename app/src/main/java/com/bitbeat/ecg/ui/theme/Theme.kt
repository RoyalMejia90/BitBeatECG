package com.bitbeat.ecg.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.bitbeat.ecg.R

/** BitBeat ECG palette "B2 · Clinical blue". */
object BitBeat {
    val Background = Color(0xFFF4F6FB)
    val Surface = Color(0xFFFFFFFF)
    val Cobalt = Color(0xFF2445C8)
    val SoftBlue = Color(0xFFDCE5FB)
    val LightBlue = Color(0xFF6F8CE6)
    val Alert = Color(0xFFB8460B)
    val SoftAlert = Color(0xFFFBE9DF)
    val Ink = Color(0xFF0E1B3D)
    val SecondaryText = Color(0xFF55607A)
    val Border = Color(0xFFC9D3E6)
}

private val BitBeatColors = lightColorScheme(
    primary = BitBeat.Cobalt,
    onPrimary = Color.White,
    primaryContainer = BitBeat.SoftBlue,
    onPrimaryContainer = BitBeat.Ink,
    secondary = BitBeat.LightBlue,
    onSecondary = Color.White,
    background = BitBeat.Background,
    onBackground = BitBeat.Ink,
    surface = BitBeat.Surface,
    onSurface = BitBeat.Ink,
    surfaceVariant = BitBeat.SoftBlue,
    onSurfaceVariant = BitBeat.SecondaryText,
    outline = BitBeat.Border,
    error = BitBeat.Alert,
    onError = Color.White
)

/** Space Grotesk (SIL Open Font License), the font of the BitBeat logotype. */
val SpaceGrotesk = FontFamily(
    Font(R.font.space_grotesk_regular, FontWeight.Normal),
    Font(R.font.space_grotesk_medium, FontWeight.Medium),
    Font(R.font.space_grotesk_bold, FontWeight.Bold)
)

/** Material 3 text styles with Space Grotesk in every style. */
private val BitBeatTypography = Typography().let { t ->
    Typography(
        displayLarge = t.displayLarge.copy(fontFamily = SpaceGrotesk),
        displayMedium = t.displayMedium.copy(fontFamily = SpaceGrotesk),
        displaySmall = t.displaySmall.copy(fontFamily = SpaceGrotesk),
        headlineLarge = t.headlineLarge.copy(fontFamily = SpaceGrotesk),
        headlineMedium = t.headlineMedium.copy(fontFamily = SpaceGrotesk),
        headlineSmall = t.headlineSmall.copy(fontFamily = SpaceGrotesk),
        titleLarge = t.titleLarge.copy(fontFamily = SpaceGrotesk),
        titleMedium = t.titleMedium.copy(fontFamily = SpaceGrotesk),
        titleSmall = t.titleSmall.copy(fontFamily = SpaceGrotesk),
        bodyLarge = t.bodyLarge.copy(fontFamily = SpaceGrotesk),
        bodyMedium = t.bodyMedium.copy(fontFamily = SpaceGrotesk),
        bodySmall = t.bodySmall.copy(fontFamily = SpaceGrotesk),
        labelLarge = t.labelLarge.copy(fontFamily = SpaceGrotesk),
        labelMedium = t.labelMedium.copy(fontFamily = SpaceGrotesk),
        labelSmall = t.labelSmall.copy(fontFamily = SpaceGrotesk)
    )
}

/**
 * Always light mode and no Android 12+ "dynamic colors",
 * so the app looks the same on every phone.
 */
@Composable
fun BitBeatECGTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = BitBeatColors,
        typography = BitBeatTypography,
        content = content
    )
}
