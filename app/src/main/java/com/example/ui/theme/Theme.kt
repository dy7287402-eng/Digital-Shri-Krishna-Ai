package com.example.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val NightKrishnaColorScheme = darkColorScheme(
    primary = SacredGoldBright,
    onPrimary = RoyalBlueDeep,
    primaryContainer = RoyalBlueElevated,
    onPrimaryContainer = SacredGoldSoft,
    secondary = SaffronPrimary,
    onSecondary = RoyalBlueDeep,
    secondaryContainer = Color(0xFF422807),
    onSecondaryContainer = SaffronSoft,
    tertiary = PeacockTeal,
    onTertiary = RoyalBlueDeep,
    background = RoyalBlueDeep,
    onBackground = NightTextPrimary,
    surface = RoyalBluePrimary,
    onSurface = NightTextPrimary,
    surfaceVariant = RoyalBlueSurface,
    onSurfaceVariant = NightTextSecondary,
    outline = SacredGold.copy(alpha = 0.45f),
    error = ErrorRoseDark,
    onError = Color(0xFF690005)
)

private val DayKrishnaColorScheme = lightColorScheme(
    primary = RoyalBluePrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE1E8FF),
    onPrimaryContainer = RoyalBlueDeep,
    secondary = SaffronPrimary,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFE6C7),
    onSecondaryContainer = Color(0xFF4E2600),
    tertiary = PeacockTeal,
    onTertiary = Color.White,
    background = IvoryLightBg,
    onBackground = DeepInkText,
    surface = IvoryCardSurface,
    onSurface = DeepInkText,
    surfaceVariant = IvoryLightSurface,
    onSurfaceVariant = MutedInkText,
    outline = SacredGold.copy(alpha = 0.65f),
    error = ErrorCrimson,
    onError = Color.White
)

val KrishnaShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp)
)

@Composable
fun KrishnaAiTheme(
    themeMode: String = "night",
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        "day" -> false
        "night" -> true
        else -> isSystemInDarkTheme()
    }
    val colorScheme = if (isDark) NightKrishnaColorScheme else DayKrishnaColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = KrishnaTypography,
        shapes = KrishnaShapes,
        content = content
    )
}

@Composable
fun GlassDevotionalCard(
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
    borderColor: Color = MaterialTheme.colorScheme.outline.copy(alpha = 0.55f),
    content: @Composable () -> Unit
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(1.dp, borderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        content()
    }
}
