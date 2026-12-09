package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val BilbaoLightColorScheme = lightColorScheme(
    primary = BilbaoCrimson,
    onPrimary = Color.White,
    primaryContainer = BilbaoCrimsonContainer,
    onPrimaryContainer = OnBilbaoCrimsonContainer,
    secondary = EstuaryTeal,
    onSecondary = Color.White,
    secondaryContainer = EstuaryTealContainer,
    onSecondaryContainer = OnEstuaryTealContainer,
    tertiary = BasqueSlateNavy,
    onTertiary = Color.White,
    tertiaryContainer = BasqueSlateContainer,
    onTertiaryContainer = OnBasqueSlateContainer,
    background = WarmLimestoneBg,
    onBackground = BilbaoInk,
    surface = WarmLimestoneBg,
    onSurface = BilbaoInk,
    surfaceVariant = WarmLimestoneSurface,
    onSurfaceVariant = BilbaoMutedInk,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = WarmLimestoneLow,
    surfaceContainer = WarmLimestoneSurface,
    surfaceContainerHigh = WarmLimestoneHigh,
    outline = BilbaoOutline,
    outlineVariant = BilbaoOutlineVariant
)

private val BilbaoDarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = DarkOnPrimaryContainer,
    secondary = DarkSecondary,
    onSecondary = DarkOnSecondary,
    secondaryContainer = DarkSecondaryContainer,
    onSecondaryContainer = DarkOnSecondaryContainer,
    tertiary = DarkTertiary,
    onTertiary = DarkOnTertiary,
    tertiaryContainer = DarkTertiaryContainer,
    onTertiaryContainer = DarkOnTertiaryContainer,
    background = DarkBackground,
    onBackground = DarkText,
    surface = DarkBackground,
    onSurface = DarkText,
    surfaceVariant = DarkSurface,
    onSurfaceVariant = DarkMutedText,
    surfaceContainerLowest = Color(0xFF0A0D10),
    surfaceContainerLow = DarkSurfaceLow,
    surfaceContainer = DarkSurface,
    surfaceContainerHigh = DarkSurfaceHigh,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant
)

val BilbaoShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun AcogidaBilbaoTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    easyReadMode: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) BilbaoDarkColorScheme else BilbaoLightColorScheme
    val typography = buildAppTypography(easyRead = easyReadMode)

    MaterialTheme(
        colorScheme = colorScheme,
        typography = typography,
        shapes = BilbaoShapes,
        content = content
    )
}
