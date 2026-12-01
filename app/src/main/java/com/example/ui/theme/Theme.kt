package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class SeniorPalette(
    val ivoryBackground: Color = IvoryBackground,
    val ivoryCard: Color = IvorySurface,
    val ivoryCardWarm: Color = IvorySurfaceWarm,
    val ivoryBorder: Color = IvoryBorder,
    val inkPrimary: Color = InkPrimary,
    val inkSecondary: Color = InkSecondary,
    val medDoneGreen: Color = MedDoneGreen,
    val medDoneGreenBorder: Color = MedDoneGreenDark,
    val medDoneOnGreen: Color = MedDoneOnGreen,
    val medDoneSoftBg: Color = MedDoneSoftBg,
    val medDoneSoftText: Color = MedDoneSoftText,
    val morningIconBg: Color = MorningIconBg,
    val morningIconTint: Color = MorningIconTint,
    val lunchIconBg: Color = LunchIconBg,
    val lunchIconTint: Color = LunchIconTint,
    val dinnerIconBg: Color = DinnerIconBg,
    val dinnerIconTint: Color = DinnerIconTint,
    val waterBlue: Color = WaterBlue,
    val waterBlueDark: Color = WaterBlueDark,
    val waterBlueLight: Color = WaterBlueLight,
    val waterCardBg: Color = WaterCardBg,
    val waterCardBorder: Color = WaterCardBorder,
    val waterGlassOutline: Color = WaterCupGlassOutline,
    val waterGlassEmptyBg: Color = WaterCupEmptyBg,
)

val LocalSeniorPalette = staticCompositionLocalOf { SeniorPalette() }

private val SeniorLightColorScheme = lightColorScheme(
    primary = MedDoneGreen,
    onPrimary = MedDoneOnGreen,
    primaryContainer = MedDoneSoftBg,
    onPrimaryContainer = MedDoneSoftText,
    secondary = WaterBlue,
    onSecondary = Color.White,
    secondaryContainer = WaterCardBg,
    onSecondaryContainer = WaterBlueDark,
    background = IvoryBackground,
    onBackground = InkPrimary,
    surface = IvorySurface,
    onSurface = InkPrimary,
    surfaceVariant = IvorySurfaceWarm,
    onSurfaceVariant = InkSecondary,
    outline = IvoryBorder,
)

private val SeniorShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(24.dp),
)

@Composable
fun SeniorCareTheme(
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(LocalSeniorPalette provides SeniorPalette()) {
        MaterialTheme(
            colorScheme = SeniorLightColorScheme,
            typography = SeniorTypography,
            shapes = SeniorShapes,
            content = content,
        )
    }
}
