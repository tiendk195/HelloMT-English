package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

private val HelloMtLightColorScheme = lightColorScheme(
    primary = FeatherGreen,
    onPrimary = Color.White,
    primaryContainer = FeatherGreenContainer,
    onPrimaryContainer = OnFeatherGreenContainer,
    secondary = SkyBlue,
    onSecondary = Color.White,
    secondaryContainer = SkyBlueContainer,
    onSecondaryContainer = OnSkyBlueContainer,
    tertiary = LegendaryAmethyst,
    onTertiary = Color.White,
    tertiaryContainer = LegendaryContainer,
    onTertiaryContainer = OnLegendaryContainer,
    background = BackgroundLight,
    onBackground = OnBackgroundLight,
    surface = SurfaceLight,
    onSurface = OnSurfaceLight,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = OnSurfaceVariantLight,
    outline = OutlineLight,
    error = HeartRose,
    errorContainer = HeartRoseContainer,
    onErrorContainer = OnHeartRoseContainer
)

private val HelloMtDarkColorScheme = darkColorScheme(
    primary = FeatherGreen,
    onPrimary = Color(0xFF0A2400),
    primaryContainer = Color(0xFF285900),
    onPrimaryContainer = FeatherGreenContainer,
    secondary = SkyBlue,
    onSecondary = Color(0xFF00253A),
    secondaryContainer = Color(0xFF004B73),
    onSecondaryContainer = SkyBlueContainer,
    tertiary = LegendaryAmethyst,
    onTertiary = Color(0xFF2B0054),
    tertiaryContainer = Color(0xFF4C1D7A),
    onTertiaryContainer = LegendaryContainer,
    background = BackgroundDark,
    onBackground = OnBackgroundDark,
    surface = SurfaceDark,
    onSurface = OnSurfaceDark,
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = OnSurfaceVariantDark,
    outline = OutlineDark,
    error = HeartRose,
    errorContainer = Color(0xFF6B1414),
    onErrorContainer = HeartRoseContainer
)

val FluentPathShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun FluentPathTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> HelloMtDarkColorScheme
        else -> HelloMtLightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = FluentPathTypography,
        shapes = FluentPathShapes,
        content = content
    )
}
