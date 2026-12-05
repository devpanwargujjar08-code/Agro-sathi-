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

private val AgroLightColorScheme = lightColorScheme(
    primary = AgroForestGreen,
    onPrimary = Color.White,
    primaryContainer = AgroMintContainer,
    onPrimaryContainer = AgroForestGreen,
    secondary = AgroLeafGreen,
    onSecondary = Color.White,
    secondaryContainer = AgroSoftMint,
    onSecondaryContainer = AgroTextPrimary,
    tertiary = AgroHarvestAmber,
    onTertiary = Color.White,
    tertiaryContainer = AgroAmberSoft,
    onTertiaryContainer = AgroAmberDark,
    background = AgroBackgroundWhite,
    onBackground = AgroTextPrimary,
    surface = AgroSurfaceWhite,
    onSurface = AgroTextPrimary,
    surfaceVariant = AgroMintContainer,
    onSurfaceVariant = AgroTextSecondary,
    outline = AgroOutlineLight,
    outlineVariant = AgroOutlineLight,
    error = AgroErrorRed,
    onError = Color.White,
    errorContainer = AgroErrorSoft,
    onErrorContainer = AgroErrorRed
)

private val AgroDarkColorScheme = darkColorScheme(
    primary = AgroDarkPrimary,
    onPrimary = AgroDarkBg,
    primaryContainer = AgroDarkPrimaryContainer,
    onPrimaryContainer = AgroDarkText,
    secondary = AgroVibrantGreen,
    onSecondary = AgroDarkBg,
    secondaryContainer = AgroDarkSurfaceElevated,
    onSecondaryContainer = AgroDarkText,
    tertiary = AgroHarvestAmber,
    onTertiary = AgroDarkBg,
    tertiaryContainer = AgroAmberDark,
    onTertiaryContainer = AgroAmberSoft,
    background = AgroDarkBg,
    onBackground = AgroDarkText,
    surface = AgroDarkSurface,
    onSurface = AgroDarkText,
    surfaceVariant = AgroDarkSurfaceElevated,
    onSurfaceVariant = AgroDarkTextMuted,
    outline = Color(0xFF2D4B32),
    outlineVariant = Color(0xFF2D4B32),
    error = Color(0xFFF87171),
    onError = AgroDarkBg,
    errorContainer = Color(0xFF7F1D1D),
    onErrorContainer = Color(0xFFFEE2E2)
)

val AgroShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun AgroStudentTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) AgroDarkColorScheme else AgroLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AgroTypography,
        shapes = AgroShapes,
        content = content
    )
}
