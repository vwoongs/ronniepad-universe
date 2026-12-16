package com.example.ronniepad.data.local

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class ThemeAppearancePrefs(
    val patternId: String = "hearts",
    val useCustomAccent: Boolean = false,
    val customAccentArgb: Long = 0xFFC06C9BL,
    val useCustomBackground: Boolean = false,
    val customBackgroundArgb: Long = 0xFFFFF4F9L,
    val textColorMode: String = "auto",
    val customTextArgb: Long = 0xFF4A3147L,
    val fontFamilyId: String = "sans_serif",
    val boldTextEnabled: Boolean = false,
    val relaxedReadingEnabled: Boolean = false,
    val hapticFeedbackEnabled: Boolean = true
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

object ThemeAppearanceCatalog {
    val patterns = listOf(
        ThemePatternDef("none", "Liso", "Fondo limpio sin patrón"),
        ThemePatternDef("dots", "Lunares", "Puntos suaves decorativos"),
        ThemePatternDef("hearts", "Corazones", "Corazoncitos sutiles"),
        ThemePatternDef("grid", "Cuadrícula", "Rejilla minimalista de diario"),
        ThemePatternDef("stripes", "Rayas", "Líneas diagonales suaves"),
        ThemePatternDef("sparkles", "Destellos", "Estrellitas y brillos")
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
        "Lavanda medio" to 0xFFEBE2F8L,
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
        patternId = prefs.getString("patternId", "hearts") ?: "hearts",
        useCustomAccent = prefs.getBoolean("useCustomAccent", false),
        customAccentArgb = prefs.getLong("customAccentArgb", 0xFFC06C9BL),
        useCustomBackground = prefs.getBoolean("useCustomBackground", false),
        customBackgroundArgb = prefs.getLong("customBackgroundArgb", 0xFFFFF4F9L),
        textColorMode = prefs.getString("textColorMode", "auto") ?: "auto",
        customTextArgb = prefs.getLong("customTextArgb", 0xFF4A3147L),
        fontFamilyId = prefs.getString("fontFamilyId", "sans_serif") ?: "sans_serif",
        boldTextEnabled = prefs.getBoolean("boldTextEnabled", false),
        relaxedReadingEnabled = prefs.getBoolean("relaxedReadingEnabled", false),
        hapticFeedbackEnabled = prefs.getBoolean("hapticFeedbackEnabled", true)
    )

    fun update(transform: (ThemeAppearancePrefs) -> ThemeAppearancePrefs) {
        val next = transform(_state.value)
        _state.value = next
        prefs.edit()
            .putString("patternId", next.patternId)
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
            .apply()
    }
}
