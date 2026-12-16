package com.example.ronniepad.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.ronniepad.data.local.ThemeAppearancePrefs

val LocalRonniepadPalette = staticCompositionLocalOf { RonniepadProfileThemes.first() }
val LocalRonniepadAppearance = staticCompositionLocalOf { ThemeAppearancePrefs() }

val RonniepadShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun RonniepadTheme(
    themeId: String = "coquette_pink",
    themeShadeMode: String = "light",
    themeAccentId: String = "pink",
    largeTextEnabled: Boolean = false,
    highContrastEnabled: Boolean = false,
    appearance: ThemeAppearancePrefs = ThemeAppearancePrefs(),
    content: @Composable () -> Unit
) {
    val palette = resolvePalette(
        themeShadeMode = themeShadeMode,
        themeAccentId = themeAccentId,
        highContrast = highContrastEnabled,
        useCustomAccent = appearance.useCustomAccent,
        customAccentArgb = appearance.customAccentArgb,
        useCustomBackground = appearance.useCustomBackground,
        customBackgroundArgb = appearance.customBackgroundArgb,
        textColorMode = appearance.textColorMode,
        customTextArgb = appearance.customTextArgb
    )
    val colorScheme = if (palette.isDark) {
        darkColorScheme(
            primary = palette.primary,
            onPrimary = Color(0xFF1A1220),
            primaryContainer = palette.surfaceVariant,
            onPrimaryContainer = palette.textPrimary,
            secondary = palette.secondary,
            onSecondary = Color(0xFF1A1220),
            secondaryContainer = palette.surfaceVariant,
            onSecondaryContainer = palette.textPrimary,
            background = palette.background,
            onBackground = palette.textPrimary,
            surface = palette.surface,
            onSurface = palette.textPrimary,
            surfaceVariant = palette.surfaceVariant,
            onSurfaceVariant = palette.textSecondary,
            outline = palette.border
        )
    } else {
        lightColorScheme(
            primary = palette.primary,
            onPrimary = Color.White,
            primaryContainer = palette.surfaceVariant,
            onPrimaryContainer = palette.textPrimary,
            secondary = palette.secondary,
            onSecondary = Color.White,
            secondaryContainer = palette.surfaceVariant,
            onSecondaryContainer = palette.textPrimary,
            background = palette.background,
            onBackground = palette.textPrimary,
            surface = palette.surface,
            onSurface = palette.textPrimary,
            surfaceVariant = palette.surfaceVariant,
            onSurfaceVariant = palette.textSecondary,
            outline = palette.border
        )
    }

    val typography = typographyForAppearance(
        fontFamilyId = appearance.fontFamilyId,
        largeText = largeTextEnabled,
        boldText = appearance.boldTextEnabled,
        relaxedReading = appearance.relaxedReadingEnabled
    )

    CompositionLocalProvider(
        LocalRonniepadPalette provides palette,
        LocalRonniepadAppearance provides appearance
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            shapes = RonniepadShapes,
            content = content
        )
    }
}
