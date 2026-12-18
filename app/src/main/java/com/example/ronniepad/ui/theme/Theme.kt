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
import com.example.ronniepad.model.CompanionProgressDoc

val LocalRonniepadPalette = staticCompositionLocalOf { RonniepadProfileThemes.first() }
val LocalRonniepadAppearance = staticCompositionLocalOf { ThemeAppearancePrefs() }
val LocalRonniepadBoyColors = staticCompositionLocalOf<Map<String, Color>> {
    CharacterMasterColors.boyBaseColorsHex.mapValues { (_, hex) -> Color(hex) }
}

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
    themeShadeMode: String = "medium",
    themeAccentId: String = "pink",
    largeTextEnabled: Boolean = false,
    highContrastEnabled: Boolean = false,
    appearance: ThemeAppearancePrefs = ThemeAppearancePrefs(),
    companionsProgress: Map<String, CompanionProgressDoc> = emptyMap(),
    content: @Composable () -> Unit
) {
    val boyColorsMap = CharacterMasterColors.resolvedBoyColorsMap(appearance, companionsProgress)
    val palette = resolvePalette(
        themeShadeMode = themeShadeMode,
        themeAccentId = themeAccentId,
        highContrast = highContrastEnabled,
        useCustomAccent = appearance.useCustomAccent,
        customAccentArgb = appearance.customAccentArgb,
        useCustomBackground = appearance.useCustomBackground,
        customBackgroundArgb = appearance.customBackgroundArgb,
        textColorMode = appearance.textColorMode,
        customTextArgb = appearance.customTextArgb,
        boyCustomColorsArgb = appearance.boyCustomColorsArgb,
        companionsProgress = companionsProgress
    )
    val buttonPrimary = if (appearance.useCustomButtonColors) Color(appearance.customButtonPrimaryArgb) else palette.primary
    val buttonSecondary = if (appearance.useCustomButtonColors) Color(appearance.customButtonSecondaryArgb) else palette.secondary
    val onButtonPrimary = if ((0.299f * buttonPrimary.red + 0.587f * buttonPrimary.green + 0.114f * buttonPrimary.blue) > 0.68f) {
        Color(0xFF2B1E2E)
    } else {
        Color.White
    }
    val onButtonSecondary = if ((0.299f * buttonSecondary.red + 0.587f * buttonSecondary.green + 0.114f * buttonSecondary.blue) > 0.68f) {
        Color(0xFF2B1E2E)
    } else {
        Color.White
    }
    val colorScheme = if (palette.isDark) {
        darkColorScheme(
            primary = buttonPrimary,
            onPrimary = onButtonPrimary,
            primaryContainer = palette.surfaceVariant,
            onPrimaryContainer = palette.textPrimary,
            secondary = buttonSecondary,
            onSecondary = onButtonSecondary,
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
            primary = buttonPrimary,
            onPrimary = onButtonPrimary,
            primaryContainer = palette.surfaceVariant,
            onPrimaryContainer = palette.textPrimary,
            secondary = buttonSecondary,
            onSecondary = onButtonSecondary,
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
        LocalRonniepadAppearance provides appearance,
        LocalRonniepadBoyColors provides boyColorsMap
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            shapes = RonniepadShapes,
            content = content
        )
    }
}
