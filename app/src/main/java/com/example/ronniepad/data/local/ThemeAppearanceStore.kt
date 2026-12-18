package com.example.ronniepad.data.local

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONObject

data class ThemeAppearancePrefs(
    val settingsAdvancedMode: Boolean = false,
    val backgroundStyleType: String = "solid", // "solid", "gradient", "image"
    val backgroundGradientType: String = "vertical", // "vertical", "horizontal", "diagonal", "radial"
    val backgroundGradientStartArgb: Long = 0xFFFFF4F9L,
    val backgroundGradientEndArgb: Long = 0xFFEAD9FFL,
    val backgroundImageFileName: String = "",
    val buttonStyleType: String = "gradient", // "solid", "gradient"
    val buttonGradientType: String = "horizontal", // "vertical", "horizontal", "diagonal"
    val useCustomButtonColors: Boolean = false,
    val customButtonPrimaryArgb: Long = 0xFFC06C9BL,
    val customButtonSecondaryArgb: Long = 0xFF9B72CFL,
    val patternId: String = "hearts",
    val patternScale: Float = 1.6f,
    val useCustomAccent: Boolean = false,
    val customAccentArgb: Long = 0xFFC06C9BL,
    val useCustomBackground: Boolean = false,
    val customBackgroundArgb: Long = 0xFFFFF4F9L,
    val textColorMode: String = "auto",
    val customTextArgb: Long = 0xFF4A3147L,
    val fontFamilyId: String = "sans_serif",
    val boldTextEnabled: Boolean = false,
    val relaxedReadingEnabled: Boolean = false,
    val hapticFeedbackEnabled: Boolean = true,
    val vnReaderThemeMode: String = "theme", // "light", "beige", "theme", "dark"
    val vnTextAlign: String = "justify", // "justify", "right", "left", "center"
    val vnTextSizeSp: Int = 16,
    val roomName: String = "A cozy place",
    val ordersChatThemeId: String = "android", // "android", "ios", "retro", "whatsapp", "cozy"
    val ordersChatBgType: String = "doodle", // "default", "doodle", "color", "image"
    val ordersChatBgColorArgb: Long = 0L,
    val ordersChatBgDoodle: Boolean = true,
    val ordersChatBgImageFileName: String = "",
    val boyCustomColorsArgb: Map<String, Long> = emptyMap(),
    val mergeBoardSimplified: Boolean = false,
    val storiesViewMode: String = "grid", // "grid", "list"
    val storiesSortMode: String = "affinity", // "affinity", "progress", "recent"
    val pinnedStoryCompanionId: String = "",
    val storiesLastOpenedMs: Map<String, Long> = emptyMap()
)

data class ThemePatternDef(
    val id: String,
    val label: String,
    val description: String
)

data class AppFontDef(
    val id: String,
    val label: String,
    val subtitle: String
)

data class TextColorPresetDef(
    val id: String,
    val label: String,
    val argb: Long
)

data class GradientPresetDef(
    val id: String,
    val label: String,
    val startArgb: Long,
    val endArgb: Long
)

object ThemeAppearanceCatalog {
    val patterns = listOf(
        ThemePatternDef("none", "Liso", "Fondo limpio sin patrón"),
        ThemePatternDef("dots", "Lunares", "Puntos suaves decorativos"),
        ThemePatternDef("hearts", "Corazones", "Corazoncitos sutiles"),
        ThemePatternDef("grid", "Cuadrícula", "Rejilla minimalista de diario"),
        ThemePatternDef("notebooks", "Cuadernos", "Hojas rayadas estilo libreta"),
        ThemePatternDef("stripes", "Rayas", "Líneas diagonales suaves"),
        ThemePatternDef("sparkles", "Destellos", "Estrellitas y brillos"),
        ThemePatternDef("stars", "Estrellas", "Estrellas de cinco puntas"),
        ThemePatternDef("leaves", "Hojas / Plantas", "Hojitas botánicas suaves"),
        ThemePatternDef("flowers", "Flores", "Florecitas de cinco pétalos"),
        ThemePatternDef("moon", "Luna", "Medias lunas nocturnas"),
        ThemePatternDef("paws", "Huellitas", "Huellitas de perro y gato")
    )

    val patternScales: List<Pair<Float, String>> = listOf(
        1.0f to "Normal",
        1.6f to "Ampliado",
        2.2f to "Grande",
        2.8f to "Extra"
    )

    val gradientTypes = listOf(
        "vertical" to "Vertical",
        "horizontal" to "Horizontal",
        "diagonal" to "Diagonal",
        "radial" to "Radial"
    )

    val buttonGradientTypes = listOf(
        "horizontal" to "Horizontal",
        "vertical" to "Vertical",
        "diagonal" to "Diagonal"
    )

    val backgroundGradients = listOf(
        GradientPresetDef("sakura_milk", "Sakura Milk", 0xFFFFF0F6L, 0xFFF3E4FFL),
        GradientPresetDef("lavender_mist", "Lavanda Nube", 0xFFF4ECFFL, 0xFFE3EDFFL),
        GradientPresetDef("peach_cream", "Durazno Crema", 0xFFFFF3E8L, 0xFFFFE4EEL),
        GradientPresetDef("mint_sky", "Menta Cielo", 0xFFEBFAF3L, 0xFFEAF3FFL),
        GradientPresetDef("twilight_velvet", "Crepúsculo", 0xFF281A38L, 0xFF15192CL),
        GradientPresetDef("midnight_rose", "Rosa Noche", 0xFF2B1625L, 0xFF1A162AL)
    )

    val buttonGradients = listOf(
        GradientPresetDef("berry_orchid", "Berry Orquídea", 0xFFD96BA8L, 0xFF9B72CFL),
        GradientPresetDef("sunset_coral", "Coral Durazno", 0xFFE95C78L, 0xFFF29668L),
        GradientPresetDef("ocean_mint", "Océano Menta", 0xFF3E7CB1L, 0xFF47B39DL),
        GradientPresetDef("royal_sapphire", "Azul Real", 0xFF4F6FD8L, 0xFF7B5ACFL),
        GradientPresetDef("velvet_wine", "Vino Suave", 0xFFB03A64L, 0xFFD97288L),
        GradientPresetDef("pastel_lilac", "Lila Coquette", 0xFFB185E6L, 0xFFE68BBFL)
    )

    val fonts = listOf(
        AppFontDef("sans_serif", "Sans-Serif", "Limpia, moderna y legible"),
        AppFontDef("serif", "Serif", "Clásica estilo editorial"),
        AppFontDef("rounded", "Redondeada", "Coquette suave (Quicksand)"),
        AppFontDef("monospace", "Monospace", "Estilo libreta técnica")
    )

    val textColors = listOf(
        TextColorPresetDef("auto", "Automático", 0x00000000L),
        TextColorPresetDef("plum", "Ciruela", 0xFF563C52L),
        TextColorPresetDef("charcoal", "Carbón", 0xFF232129L),
        TextColorPresetDef("cocoa", "Cacao", 0xFF523E31L),
        TextColorPresetDef("navy", "Zafiro", 0xFF263E5CL),
        TextColorPresetDef("wine", "Vino", 0xFF6B2D48L),
        TextColorPresetDef("cream", "Crema", 0xFFF7EFF6L),
        TextColorPresetDef("custom", "Personalizado", 0xFF3F2B47L)
    )

    val customBackgroundSwatches: List<Pair<String, Long>> = listOf(
        "Rosa nube" to 0xFFFFF4F9L,
        "Lila sueño" to 0xFFF6F1FFL,
        "Crema tibia" to 0xFFFCF7EEL,
        "Menta aire" to 0xFFF1FBF6L,
        "Cielo suave" to 0xFFF2F7FFL,
        "Lavanda normal" to 0xFFEBE2F8L,
        "Malva oscuro" to 0xFF1D1524L,
        "Medianoche" to 0xFF141828L
    )

    val customAccentSwatches: List<Pair<String, Long>> = listOf(
        "Rosa berry" to 0xFFC06C9BL,
        "Orquídea" to 0xFF9D4EDDL,
        "Coral vivo" to 0xFFE55B76L,
        "Melocotón" to 0xFFE07A5FL,
        "Esmeralda" to 0xFF2E9E72L,
        "Océano" to 0xFF3B74B8L,
        "Dorado" to 0xFFD4892AL,
        "Bordo" to 0xFFA83254L
    )
}

class ThemeAppearanceStore(context: Context) {
    private val prefs = context.getSharedPreferences("ronniepad_appearance_prefs", Context.MODE_PRIVATE)

    private val _state = MutableStateFlow(read())
    val state: StateFlow<ThemeAppearancePrefs> = _state.asStateFlow()

    private fun read(): ThemeAppearancePrefs = ThemeAppearancePrefs(
        settingsAdvancedMode = prefs.getBoolean("settingsAdvancedMode", false),
        backgroundStyleType = prefs.getString("backgroundStyleType", "solid") ?: "solid",
        backgroundGradientType = prefs.getString("backgroundGradientType", "vertical") ?: "vertical",
        backgroundGradientStartArgb = prefs.getLong("backgroundGradientStartArgb", 0xFFFFF4F9L),
        backgroundGradientEndArgb = prefs.getLong("backgroundGradientEndArgb", 0xFFEAD9FFL),
        backgroundImageFileName = prefs.getString("backgroundImageFileName", "") ?: "",
        buttonStyleType = prefs.getString("buttonStyleType", "gradient") ?: "gradient",
        buttonGradientType = prefs.getString("buttonGradientType", "horizontal") ?: "horizontal",
        useCustomButtonColors = prefs.getBoolean("useCustomButtonColors", false),
        customButtonPrimaryArgb = prefs.getLong("customButtonPrimaryArgb", 0xFFC06C9BL),
        customButtonSecondaryArgb = prefs.getLong("customButtonSecondaryArgb", 0xFF9B72CFL),
        patternId = prefs.getString("patternId", "hearts") ?: "hearts",
        patternScale = prefs.getFloat("patternScale", 1.6f).coerceIn(1.0f, 3.0f),
        useCustomAccent = prefs.getBoolean("useCustomAccent", false),
        customAccentArgb = prefs.getLong("customAccentArgb", 0xFFC06C9BL),
        useCustomBackground = prefs.getBoolean("useCustomBackground", false),
        customBackgroundArgb = prefs.getLong("customBackgroundArgb", 0xFFFFF4F9L),
        textColorMode = prefs.getString("textColorMode", "auto") ?: "auto",
        customTextArgb = prefs.getLong("customTextArgb", 0xFF4A3147L),
        fontFamilyId = prefs.getString("fontFamilyId", "sans_serif") ?: "sans_serif",
        boldTextEnabled = prefs.getBoolean("boldTextEnabled", false),
        relaxedReadingEnabled = prefs.getBoolean("relaxedReadingEnabled", false),
        hapticFeedbackEnabled = prefs.getBoolean("hapticFeedbackEnabled", true),
        vnReaderThemeMode = prefs.getString("vnReaderThemeMode", "theme") ?: "theme",
        vnTextAlign = prefs.getString("vnTextAlign", "justify") ?: "justify",
        vnTextSizeSp = prefs.getInt("vnTextSizeSp", 16).coerceIn(13, 24),
        roomName = (prefs.getString("roomName", "A cozy place") ?: "A cozy place")
            .trim()
            .take(24)
            .ifBlank { "A cozy place" },
        ordersChatThemeId = prefs.getString("ordersChatThemeId", "android") ?: "android",
        ordersChatBgType = prefs.getString("ordersChatBgType", "doodle") ?: "doodle",
        ordersChatBgColorArgb = prefs.getLong("ordersChatBgColorArgb", 0L),
        ordersChatBgDoodle = prefs.getBoolean("ordersChatBgDoodle", true),
        ordersChatBgImageFileName = prefs.getString("ordersChatBgImageFileName", "") ?: "",
        boyCustomColorsArgb = decodeBoyColors(prefs.getString("boyCustomColorsArgb", "") ?: ""),
        mergeBoardSimplified = prefs.getBoolean("mergeBoardSimplified", false),
        storiesViewMode = prefs.getString("storiesViewMode", "grid") ?: "grid",
        storiesSortMode = (prefs.getString("storiesSortMode", "affinity") ?: "affinity")
            .takeIf { it in setOf("affinity", "progress", "recent") } ?: "affinity",
        pinnedStoryCompanionId = prefs.getString("pinnedStoryCompanionId", "") ?: "",
        storiesLastOpenedMs = decodeBoyColors(prefs.getString("storiesLastOpenedMs", "") ?: "")
    )

    private fun decodeBoyColors(raw: String): Map<String, Long> {
        if (raw.isBlank()) return emptyMap()
        return runCatching {
            val obj = JSONObject(raw)
            buildMap {
                val keys = obj.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    put(key, obj.getLong(key))
                }
            }
        }.getOrDefault(emptyMap())
    }

    private fun encodeBoyColors(map: Map<String, Long>): String {
        if (map.isEmpty()) return ""
        val obj = JSONObject()
        map.forEach { (k, v) -> obj.put(k, v) }
        return obj.toString()
    }

    fun update(transform: (ThemeAppearancePrefs) -> ThemeAppearancePrefs) {
        val next = transform(_state.value)
        _state.value = next
        prefs.edit()
            .putBoolean("settingsAdvancedMode", next.settingsAdvancedMode)
            .putString("backgroundStyleType", next.backgroundStyleType)
            .putString("backgroundGradientType", next.backgroundGradientType)
            .putLong("backgroundGradientStartArgb", next.backgroundGradientStartArgb)
            .putLong("backgroundGradientEndArgb", next.backgroundGradientEndArgb)
            .putString("backgroundImageFileName", next.backgroundImageFileName)
            .putString("buttonStyleType", next.buttonStyleType)
            .putString("buttonGradientType", next.buttonGradientType)
            .putBoolean("useCustomButtonColors", next.useCustomButtonColors)
            .putLong("customButtonPrimaryArgb", next.customButtonPrimaryArgb)
            .putLong("customButtonSecondaryArgb", next.customButtonSecondaryArgb)
            .putString("patternId", next.patternId)
            .putFloat("patternScale", next.patternScale.coerceIn(1.0f, 3.0f))
            .putBoolean("useCustomAccent", next.useCustomAccent)
            .putLong("customAccentArgb", next.customAccentArgb)
            .putBoolean("useCustomBackground", next.useCustomBackground)
            .putLong("customBackgroundArgb", next.customBackgroundArgb)
            .putString("textColorMode", next.textColorMode)
            .putLong("customTextArgb", next.customTextArgb)
            .putString("fontFamilyId", next.fontFamilyId)
            .putBoolean("boldTextEnabled", next.boldTextEnabled)
            .putBoolean("relaxedReadingEnabled", next.relaxedReadingEnabled)
            .putBoolean("hapticFeedbackEnabled", next.hapticFeedbackEnabled)
            .putString("vnReaderThemeMode", next.vnReaderThemeMode)
            .putString("vnTextAlign", next.vnTextAlign)
            .putInt("vnTextSizeSp", next.vnTextSizeSp.coerceIn(13, 24))
            .putString(
                "roomName",
                next.roomName.trim().take(24).ifBlank { "A cozy place" }
            )
            .putString("ordersChatThemeId", next.ordersChatThemeId)
            .putString("ordersChatBgType", next.ordersChatBgType)
            .putLong("ordersChatBgColorArgb", next.ordersChatBgColorArgb)
            .putBoolean("ordersChatBgDoodle", next.ordersChatBgDoodle)
            .putString("ordersChatBgImageFileName", next.ordersChatBgImageFileName)
            .putString("boyCustomColorsArgb", encodeBoyColors(next.boyCustomColorsArgb))
            .putBoolean("mergeBoardSimplified", next.mergeBoardSimplified)
            .putString("storiesViewMode", next.storiesViewMode)
            .putString("storiesSortMode", next.storiesSortMode)
            .putString("pinnedStoryCompanionId", next.pinnedStoryCompanionId)
            .putString("storiesLastOpenedMs", encodeBoyColors(next.storiesLastOpenedMs))
            .apply()
    }

    fun reloadFromDisk() {
        _state.value = read()
    }
}
