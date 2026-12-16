package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = BrandEmeraldTeal,
    onPrimary = BrandPureWhite,
    primaryContainer = BrandTealSoft,
    onPrimaryContainer = BrandDarkTeal,
    secondary = BrandMetallicGold,
    onSecondary = BrandDarkTeal,
    secondaryContainer = BrandGoldSoft,
    onSecondaryContainer = BrandDarkTeal,
    tertiary = BrandGoldDeep,
    onTertiary = BrandPureWhite,
    background = BrandWarmOffWhite,
    onBackground = BrandTextPrimary,
    surface = BrandPureWhite,
    onSurface = BrandTextPrimary,
    surfaceVariant = BrandWarmOffWhite,
    onSurfaceVariant = BrandTextSecondary,
    outline = BrandBorder,
    outlineVariant = BrandBorderSubtle,
    error = BrandRed,
    onError = BrandPureWhite,
    errorContainer = BrandRedSoft,
    onErrorContainer = BrandRed
)

private val DarkColorScheme = darkColorScheme(
    primary = BrandMetallicGold,
    onPrimary = BrandDarkTeal,
    primaryContainer = BrandEmeraldTeal,
    onPrimaryContainer = BrandBrightGold,
    secondary = BrandBrightGold,
    onSecondary = BrandDarkTeal,
    secondaryContainer = BrandDarkSurfaceVariant,
    onSecondaryContainer = BrandBrightGold,
    tertiary = BrandMetallicGold,
    onTertiary = BrandDarkTeal,
    background = BrandDarkBg,
    onBackground = BrandDarkInk,
    surface = BrandDarkSurface,
    onSurface = BrandDarkInk,
    surfaceVariant = BrandDarkSurfaceVariant,
    onSurfaceVariant = BrandDarkMuted,
    outline = BrandDarkOutline,
    outlineVariant = BrandEmeraldTeal,
    error = BrandRedSoft,
    onError = BrandRed,
    errorContainer = BrandRed,
    onErrorContainer = BrandPureWhite
)

val CmaShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp)
)

@Composable
fun CmaZoneTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = CmaTypography,
        shapes = CmaShapes,
        content = content
    )
}
