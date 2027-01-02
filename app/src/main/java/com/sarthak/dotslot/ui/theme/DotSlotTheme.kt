package com.sarthak.dotslot.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.sarthak.dotslot.R

object DotSlotColors {
    val Background = Color(0xFF000000)
    val Card = Color(0xFF1B1C20)
    val CardSubtle = Color(0xFF111216)
    val Divider = Color(0xFF2B2D34)
    val TextPrimary = Color(0xFFF2F2F2)
    val TextSecondary = Color(0xFFA0A0A8)
    val TextMuted = Color(0xFF6A6A72)
    val AccentRed = Color(0xFFE10600)
}

val DotoFont = FontFamily(
    Font(R.font.doto_static, FontWeight.Bold)
)

val InstrumentSerifFont = FontFamily(
    Font(R.font.instrument_serif, FontWeight.Normal)
)

val SpaceGroteskFont = FontFamily(
    Font(R.font.space_grotesk_regular, FontWeight.Normal),
    Font(R.font.space_grotesk_medium, FontWeight.Medium),
    Font(R.font.space_grotesk_bold, FontWeight.Bold)
)

private val DotSlotDarkScheme = darkColorScheme(
    background = DotSlotColors.Background,
    surface = DotSlotColors.Card,
    onBackground = DotSlotColors.TextPrimary,
    onSurface = DotSlotColors.TextPrimary,
    primary = DotSlotColors.TextPrimary,
    onPrimary = DotSlotColors.Background,
    secondary = DotSlotColors.AccentRed,
    onSecondary = DotSlotColors.TextPrimary
)

@Composable
fun DotSlotTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DotSlotDarkScheme,
        content = content
    )
}
