package com.example.ronniepad.ui.theme

import androidx.compose.ui.graphics.Color

// Core Ronniepad Pastel Palette (from css/style.css + design sheets)
val BlushBackground = Color(0xFFFFF7FB)
val CardSurface = Color(0xFFFFFFFF)
val LavenderBlush = Color(0xFFF8EAF3)
val SoftLavender = Color(0xFFF3E8FF)
val RoseBorder = Color(0xFFF1DCE9)
val RoseEyebrow = Color(0xFFB27C9E)
val PlumHeading = Color(0xFF936582)
val PlumBody = Color(0xFF684D60)
val PlumAccent = Color(0xFF8B5CF6)
val DeepRoseAccent = Color(0xFFD96B98)
val GoldCoinColor = Color(0xFFF59E0B)
val GemPurpleColor = Color(0xFFA855F7)
val EnergyAmberColor = Color(0xFFFBBF24)
val MintSuccess = Color(0xFF34D399)

// Companion signature pastel colors (sincronizados con Sección Máster CharacterMasterColors.kt)
val JasperPurple = CharacterMasterColors.boyBaseColor("jasper")
val JohannesBeige = CharacterMasterColors.boyBaseColor("johannes")
val JuneGreen = CharacterMasterColors.boyBaseColor("june")
val JiwanSilver = CharacterMasterColors.boyBaseColor("jiwan")
val DanteBlue = CharacterMasterColors.boyBaseColor("dante")
val JtRed = CharacterMasterColors.boyBaseColor("jt")

data class RonniepadPalette(
    val id: String,
    val label: String,
    val background: Color,
    val surface: Color,
    val surfaceVariant: Color,
    val primary: Color,
    val secondary: Color,
    val border: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val isDark: Boolean = false
)

val RonniepadProfileThemes: List<RonniepadPalette> = listOf(
    RonniepadPalette(
        id = "coquette_pink",
        label = "Coquette Pink",
        background = Color(0xFFFFF7FB),
        surface = Color(0xFFFFFFFF),
        surfaceVariant = Color(0xFFF8EAF3),
        primary = Color(0xFFC06C9B),
        secondary = Color(0xFF936582),
        border = Color(0xFFF1DCE9),
        textPrimary = Color(0xFF684D60),
        textSecondary = Color(0xFFB27C9E)
    ),
    RonniepadPalette(
        id = "lavender_dreams",
        label = "Lavender Dreams",
        background = Color(0xFFF9F5FF),
        surface = Color(0xFFFFFFFF),
        surfaceVariant = Color(0xFFF1E8FF),
        primary = Color(0xFF8B5CF6),
        secondary = Color(0xFF7C3AED),
        border = Color(0xFFE4D4FA),
        textPrimary = Color(0xFF4C3B69),
        textSecondary = Color(0xFF8F79B2)
    ),
    RonniepadPalette(
        id = "strawberry_milk",
        label = "Strawberry Milk",
        background = Color(0xFFFFF3F6),
        surface = Color(0xFFFFFFFF),
        surfaceVariant = Color(0xFFFFE0E8),
        primary = Color(0xFFE56B8D),
        secondary = Color(0xFFD14D72),
        border = Color(0xFFF9CED9),
        textPrimary = Color(0xFF6B3E4B),
        textSecondary = Color(0xFFB87083)
    ),
    RonniepadPalette(
        id = "midnight_blue",
        label = "Midnight Blue",
        background = Color(0xFF171A2B),
        surface = Color(0xFF23273E),
        surfaceVariant = Color(0xFF2F3554),
        primary = Color(0xFF93A8F4),
        secondary = Color(0xFFC4B5FD),
        border = Color(0xFF3E456B),
        textPrimary = Color(0xFFF3F4FA),
        textSecondary = Color(0xFFB4BCD9),
        isDark = true
    ),
    RonniepadPalette(
        id = "soft_academia",
        label = "Soft Academia",
        background = Color(0xFFFAF6F0),
        surface = Color(0xFFFFFFFF),
        surfaceVariant = Color(0xFFF1E7DA),
        primary = Color(0xFF9A7B5C),
        secondary = Color(0xFF7C5E44),
        border = Color(0xFFE4D5C3),
        textPrimary = Color(0xFF524134),
        textSecondary = Color(0xFF9C8470)
    ),
    RonniepadPalette(
        id = "angelcore",
        label = "Angelcore",
        background = Color(0xFFF7FAFF),
        surface = Color(0xFFFFFFFF),
        surfaceVariant = Color(0xFFE8F1FE),
        primary = Color(0xFF7DA8E8),
        secondary = Color(0xFFA78BFA),
        border = Color(0xFFD6E4FA),
        textPrimary = Color(0xFF3F4E66),
        textSecondary = Color(0xFF7E92B0)
    ),
    RonniepadPalette(
        id = "gothic_romance",
        label = "Gothic Romance",
        background = Color(0xFF1D1521),
        surface = Color(0xFF2A1F30),
        surfaceVariant = Color(0xFF392942),
        primary = Color(0xFFD4749C),
        secondary = Color(0xFFB07CE3),
        border = Color(0xFF4D3759),
        textPrimary = Color(0xFFF7EDF4),
        textSecondary = Color(0xFFC7A8BC),
        isDark = true
    ),
    RonniepadPalette(
        id = "cloudy_day",
        label = "Cloudy Day",
        background = Color(0xFFF4F7F9),
        surface = Color(0xFFFFFFFF),
        surfaceVariant = Color(0xFFE4ECF1),
        primary = Color(0xFF6B92A8),
        secondary = Color(0xFF8AAEC2),
        border = Color(0xFFD2DFE6),
        textPrimary = Color(0xFF3E4F59),
        textSecondary = Color(0xFF778E9B)
    )
)

fun paletteForId(id: String): RonniepadPalette =
    RonniepadProfileThemes.firstOrNull { it.id == id } ?: RonniepadProfileThemes.first()

data class ThemeAccentOption(
    val id: String,
    val label: String,
    val primary: Color,
    val secondary: Color,
    val darkPrimary: Color,
    val darkSecondary: Color,
    val lightTintBg: Color,
    val mediumBg: Color
)

val RonniepadThemeAccents: List<ThemeAccentOption> = listOf(
    ThemeAccentOption("pink", "Rosa", Color(0xFFC06C9B), Color(0xFF936582), Color(0xFFF497C6), Color(0xFFD8B4FE), Color(0xFFFFF7FB), Color(0xFFF3E2EC)),
    ThemeAccentOption("lavender", "Lavanda", Color(0xFF8B5CF6), Color(0xFF6D28D9), Color(0xFFC4B5FD), Color(0xFFA78BFA), Color(0xFFF9F5FF), Color(0xFFE9DFFA)),
    ThemeAccentOption("strawberry", "Fresa", Color(0xFFE56B8D), Color(0xFFD14D72), Color(0xFFFBA1BA), Color(0xFFF472B6), Color(0xFFFFF3F6), Color(0xFFF7DBE3)),
    ThemeAccentOption("mint", "Menta", Color(0xFF3E9E72), Color(0xFF287A55), Color(0xFF6EE7B7), Color(0xFF34D399), Color(0xFFF4FBF7), Color(0xFFDCEDE4)),
    ThemeAccentOption("blue", "Azul", Color(0xFF4F7CAC), Color(0xFF365985), Color(0xFF93C5FD), Color(0xFFA5B4FC), Color(0xFFF5F9FF), Color(0xFFDCE7F5)),
    ThemeAccentOption("beige", "Caramelo", Color(0xFFB38456), Color(0xFF8C6239), Color(0xFFE6C29F), Color(0xFFFCD34D), Color(0xFFFAF6F0), Color(0xFFEDE2D4)),
    ThemeAccentOption("red", "Rubí", Color(0xFFD95B6B), Color(0xFFB3394A), Color(0xFFFCA5A5), Color(0xFFF87171), Color(0xFFFFF5F6), Color(0xFFF4DCE0)),
    ThemeAccentOption("silver", "Plata", Color(0xFF64748B), Color(0xFF475569), Color(0xFFCBD5E1), Color(0xFF94A3B8), Color(0xFFF4F7FA), Color(0xFFE0E7EE))
)

val RonniepadBoyThemeAccents: List<ThemeAccentOption> = listOf(
    ThemeAccentOption("boy_jasper", "Jasper • Morado", Color(0xFF8B5CF6), Color(0xFF6D28D9), Color(0xFFC4B5FD), Color(0xFFA78BFA), Color(0xFFF6F0FF), Color(0xFFE8DBFF)),
    ThemeAccentOption("boy_johannes", "Johannes • Vainilla", Color(0xFFB88B5E), Color(0xFF8E653E), Color(0xFFE6C29F), Color(0xFFFCD34D), Color(0xFFFDF8F2), Color(0xFFF0E3D4)),
    ThemeAccentOption("boy_june", "June • Matcha", Color(0xFF3F9A6D), Color(0xFF28744E), Color(0xFF6EE7B7), Color(0xFF34D399), Color(0xFFF2FBF6), Color(0xFFD9EFE3)),
    ThemeAccentOption("boy_jiwan", "Jiwan • Lunar", Color(0xFF6B7B93), Color(0xFF475569), Color(0xFFCBD5E1), Color(0xFF94A3B8), Color(0xFFF5F7FA), Color(0xFFE1E6EE)),
    ThemeAccentOption("boy_dante", "Dante • Zafiro", Color(0xFF3E6BA3), Color(0xFF2B4F7D), Color(0xFF93C5FD), Color(0xFFA5B4FC), Color(0xFFF2F7FF), Color(0xFFD9E6F7)),
    ThemeAccentOption("boy_jt", "J.T. • Rubí", Color(0xFFD65A5A), Color(0xFFB03737), Color(0xFFFCA5A5), Color(0xFFF87171), Color(0xFFFFF4F4), Color(0xFFF5DADA))
)

val AllRonniepadThemeAccents: List<ThemeAccentOption> = RonniepadThemeAccents + RonniepadBoyThemeAccents

fun shadeAndAccentForProfileTheme(themeId: String): Pair<String, String> = when (themeId) {
    "lavender_dreams" -> "light" to "lavender"
    "strawberry_milk" -> "light" to "strawberry"
    "midnight_blue" -> "dark" to "blue"
    "soft_academia" -> "medium" to "beige"
    "angelcore" -> "light" to "blue"
    "gothic_romance" -> "dark" to "pink"
    "cloudy_day" -> "medium" to "silver"
    else -> "medium" to "pink"
}

fun resolvePalette(
    themeShadeMode: String,
    themeAccentId: String,
    highContrast: Boolean,
    useCustomAccent: Boolean = false,
    customAccentArgb: Long = 0xFFC06C9BL,
    useCustomBackground: Boolean = false,
    customBackgroundArgb: Long = 0xFFFFF4F9L,
    textColorMode: String = "auto",
    customTextArgb: Long = 0xFF4A3147L,
    boyCustomColorsArgb: Map<String, Long> = emptyMap(),
    companionsProgress: Map<String, com.example.ronniepad.model.CompanionProgressDoc> = emptyMap()
): RonniepadPalette {
    val presetAccent = AllRonniepadThemeAccents.firstOrNull { it.id == themeAccentId } ?: RonniepadThemeAccents.first()
    val customBoyId = if (themeAccentId.startsWith("boy_")) themeAccentId.removePrefix("boy_") else null
    val customBoyArgb = if (customBoyId != null && CharacterMasterColors.isBoyCustomColorUnlocked(companionsProgress[customBoyId])) {
        boyCustomColorsArgb[customBoyId]
    } else null
    val resolvedPresetAccent = if (customBoyArgb != null) {
        val boyColor = Color(customBoyArgb)
        presetAccent.copy(
            primary = boyColor,
            secondary = androidx.compose.ui.graphics.lerp(boyColor, Color.Black, 0.22f),
            darkPrimary = androidx.compose.ui.graphics.lerp(boyColor, Color.White, 0.32f),
            darkSecondary = androidx.compose.ui.graphics.lerp(boyColor, Color.White, 0.50f),
            lightTintBg = androidx.compose.ui.graphics.lerp(boyColor, Color.White, 0.94f),
            mediumBg = androidx.compose.ui.graphics.lerp(boyColor, Color.White, 0.80f)
        )
    } else {
        presetAccent
    }
    val customAccentColor = Color(customAccentArgb)
    val accent = if (useCustomAccent) {
        ThemeAccentOption(
            id = "custom",
            label = "Personalizado",
            primary = customAccentColor,
            secondary = androidx.compose.ui.graphics.lerp(customAccentColor, Color.Black, 0.22f),
            darkPrimary = androidx.compose.ui.graphics.lerp(customAccentColor, Color.White, 0.32f),
            darkSecondary = androidx.compose.ui.graphics.lerp(customAccentColor, Color.White, 0.50f),
            lightTintBg = androidx.compose.ui.graphics.lerp(customAccentColor, Color.White, 0.94f),
            mediumBg = androidx.compose.ui.graphics.lerp(customAccentColor, Color.White, 0.80f)
        )
    } else {
        resolvedPresetAccent
    }

    val basePalette = when (themeShadeMode) {
        "dark" -> RonniepadPalette(
            id = "dark_${accent.id}",
            label = "Oscuro • ${accent.label}",
            background = if (highContrast) Color(0xFF0E0B14) else Color(0xFF171422),
            surface = if (highContrast) Color(0xFF1A1526) else Color(0xFF231F33),
            surfaceVariant = if (highContrast) Color(0xFF2B243D) else Color(0xFF302B44),
            primary = accent.darkPrimary,
            secondary = accent.darkSecondary,
            border = if (highContrast) accent.darkPrimary.copy(alpha = 0.85f) else Color(0xFF453E61),
            textPrimary = if (highContrast) Color(0xFFFFFFFF) else Color(0xFFF5F1FA),
            textSecondary = if (highContrast) Color(0xFFE2D9F3) else Color(0xFFC2B7D6),
            isDark = true
        )
        "medium" -> RonniepadPalette(
            id = "medium_${accent.id}",
            label = "Normal • ${accent.label}",
            background = accent.mediumBg,
            surface = if (highContrast) Color(0xFFFBF8FD) else Color(0xFFF7F2FA),
            surfaceVariant = accent.mediumBg.copy(alpha = 0.72f),
            primary = if (highContrast) accent.secondary else accent.primary,
            secondary = accent.secondary,
            border = if (highContrast) accent.secondary else accent.primary.copy(alpha = 0.36f),
            textPrimary = if (highContrast) Color(0xFF1E1324) else Color(0xFF3F2B47),
            textSecondary = if (highContrast) Color(0xFF462F50) else Color(0xFF6B5075),
            isDark = false
        )
        else -> RonniepadPalette(
            id = "light_${accent.id}",
            label = "Claro • ${accent.label}",
            background = accent.lightTintBg,
            surface = Color(0xFFFFFFFF),
            surfaceVariant = accent.mediumBg.copy(alpha = 0.52f),
            primary = if (highContrast) accent.secondary else accent.primary,
            secondary = accent.secondary,
            border = if (highContrast) accent.secondary else accent.primary.copy(alpha = 0.28f),
            textPrimary = if (highContrast) Color(0xFF1E1324) else Color(0xFF563C52),
            textSecondary = if (highContrast) Color(0xFF493245) else Color(0xFF8C6784),
            isDark = false
        )
    }

    val bgAdjusted = if (useCustomBackground) {
        val bg = Color(customBackgroundArgb)
        val luma = (0.299f * bg.red + 0.587f * bg.green + 0.114f * bg.blue)
        val bgIsDark = luma < 0.45f
        val surfaceColor = if (bgIsDark) {
            androidx.compose.ui.graphics.lerp(bg, Color.White, 0.08f)
        } else {
            androidx.compose.ui.graphics.lerp(bg, Color.White, 0.65f)
        }
        val surfaceVar = if (bgIsDark) {
            androidx.compose.ui.graphics.lerp(bg, Color.White, 0.15f)
        } else {
            androidx.compose.ui.graphics.lerp(bg, accent.primary, 0.10f)
        }
        basePalette.copy(
            background = bg,
            surface = surfaceColor,
            surfaceVariant = surfaceVar,
            primary = if (bgIsDark) accent.darkPrimary else accent.primary,
            secondary = if (bgIsDark) accent.darkSecondary else accent.secondary,
            border = if (highContrast) accent.primary else accent.primary.copy(alpha = if (bgIsDark) 0.45f else 0.30f),
            textPrimary = if (bgIsDark) Color(0xFFF6F2FA) else Color(0xFF4A3147),
            textSecondary = if (bgIsDark) Color(0xFFC9BEDB) else Color(0xFF82627C),
            isDark = bgIsDark
        )
    } else {
        basePalette
    }

    val resolvedTextPrimary: Color? = when (textColorMode) {
        "plum" -> Color(0xFF563C52)
        "charcoal" -> Color(0xFF232129)
        "cocoa" -> Color(0xFF523E31)
        "navy" -> Color(0xFF263E5C)
        "wine" -> Color(0xFF6B2D48)
        "cream" -> Color(0xFFF7EFF6)
        "custom" -> Color(customTextArgb)
        else -> null
    }

    return if (resolvedTextPrimary != null) {
        val secondaryBlend = if (bgAdjusted.isDark) {
            androidx.compose.ui.graphics.lerp(resolvedTextPrimary, bgAdjusted.surface, 0.25f)
        } else {
            androidx.compose.ui.graphics.lerp(resolvedTextPrimary, bgAdjusted.background, 0.30f)
        }
        bgAdjusted.copy(
            textPrimary = resolvedTextPrimary,
            textSecondary = secondaryBlend
        )
    } else {
        bgAdjusted
    }
}
