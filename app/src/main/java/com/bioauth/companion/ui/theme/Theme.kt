package com.bioauth.companion.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val BioDark = Color(0xFF050B12)
val BioPanel = Color(0xFF0B1722)
val BioPanelSoft = Color(0xFF102536)
val BioPanelElevated = Color(0xFF132A3A)
val BioBorder = Color(0xFF21485A)
val BioCyan = Color(0xFF18D7F5)
val BioBlue = Color(0xFF5E8CFF)
val BioGreen = Color(0xFF65D83A)
val BioYellow = Color(0xFFFFC857)
val BioRed = Color(0xFFFF4D57)
val BioText = Color(0xFFE7F7FF)
val BioMuted = Color(0xFF9AB2C1)

private val BioColorScheme = darkColorScheme(
    primary = BioCyan,
    secondary = BioGreen,
    tertiary = BioYellow,
    background = BioDark,
    surface = BioPanel,
    surfaceVariant = BioPanelSoft,
    onPrimary = Color(0xFF001A20),
    onSecondary = Color(0xFF061B08),
    onTertiary = Color(0xFF261B00),
    onBackground = BioText,
    onSurface = BioText,
    onSurfaceVariant = BioMuted,
    error = BioRed,
    onError = Color.White,
    outline = BioBorder
)

private val BioTypography = Typography(
    headlineSmall = TextStyle(
        fontWeight = FontWeight.ExtraBold,
        fontSize = 25.sp,
        lineHeight = 31.sp,
        letterSpacing = (-0.3).sp
    ),
    titleLarge = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = (-0.2).sp
    ),
    titleMedium = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 17.sp,
        lineHeight = 23.sp
    ),
    titleSmall = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 20.sp
    ),
    bodyMedium = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    bodySmall = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 17.sp
    ),
    labelMedium = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.2.sp
    ),
    labelSmall = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.25.sp
    )
)

@Composable
fun BioAuthTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = BioColorScheme,
        typography = BioTypography,
        content = content
    )
}
