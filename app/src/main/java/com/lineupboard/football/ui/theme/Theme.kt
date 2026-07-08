package com.lineupboard.football.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// A single, stable light color scheme. We intentionally do NOT follow the system
// dark theme or dynamic color so the lime/graphite identity is always consistent.
private val LineupColorScheme = lightColorScheme(
    primary = LimeDeep,
    onPrimary = TextOnDark,
    primaryContainer = LimeSoftPanel,
    onPrimaryContainer = GraphiteText,
    secondary = GraphiteDark,
    onSecondary = TextOnDark,
    secondaryContainer = LimeSoftPanel,
    onSecondaryContainer = GraphiteText,
    background = AppBackground,
    onBackground = TextDark,
    surface = WhiteCard,
    onSurface = TextDark,
    surfaceVariant = LimePale,
    onSurfaceVariant = TextSecondaryGray,
    error = ErrorRed,
    onError = TextOnDark,
    outline = TextMutedGray
)

private val LineupTypography = Typography(
    headlineMedium = Typography().headlineMedium.copy(fontWeight = FontWeight.Bold),
    titleLarge = Typography().titleLarge.copy(fontWeight = FontWeight.Bold, fontSize = 20.sp),
    titleMedium = Typography().titleMedium.copy(fontWeight = FontWeight.SemiBold)
)

@Composable
fun LineupBoardTheme(
    // Present for API symmetry; the app keeps its light identity regardless.
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LineupColorScheme,
        typography = LineupTypography,
        content = content
    )
}
