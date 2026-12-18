package com.example.ronniepad.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FontDownload
import androidx.compose.material.icons.filled.Gradient
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.SmartButton
import androidx.compose.material.icons.filled.Texture
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ronniepad.data.local.ProfileMediaStorage
import com.example.ronniepad.data.local.ThemeAppearanceCatalog
import com.example.ronniepad.data.local.ThemeAppearancePrefs
import com.example.ronniepad.model.CompanionProgressDoc
import com.example.ronniepad.model.UserStateDoc
import com.example.ronniepad.ui.components.RonniepadActionButton
import com.example.ronniepad.ui.components.RonniepadCollapsibleCard
import com.example.ronniepad.ui.components.RonniepadSoftPillButton
import com.example.ronniepad.ui.theme.LocalRonniepadBoyColors
import com.example.ronniepad.ui.theme.LocalRonniepadPalette
import com.example.ronniepad.ui.theme.RonniepadBoyThemeAccents
import com.example.ronniepad.ui.theme.RonniepadThemeAccents
import com.example.ronniepad.ui.theme.ThemeAccentOption
import com.example.ronniepad.ui.theme.fontFamilyForId
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsAppearanceSection(
    user: UserStateDoc,
    appearance: ThemeAppearancePrefs,
    companionsProgress: Map<String, CompanionProgressDoc> = emptyMap(),
    onUpdateAppearance: ((ThemeAppearancePrefs) -> ThemeAppearancePrefs) -> Unit,
    onPushSettings: (
        sound: Boolean,
        anim: Boolean,
        vol: Long,
        largeText: Boolean,
        highContrast: Boolean,
        shade: String,
        accent: String
    ) -> Unit
) {
    val palette = LocalRonniepadPalette.current
    val boyColors = LocalRonniepadBoyColors.current
    val context = LocalContext.current

    val bgImagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val fileName = ProfileMediaStorage.copyPickerUriToInternal(context, uri, "app_bg")
            if (fileName != null) {
                onUpdateAppearance {
                    it.copy(
                        backgroundStyleType = "image",
                        backgroundImageFileName = fileName,
                        useCustomBackground = false
                    )
                }
            }
        }
    }

    // 1. Theme & Appearance (Collapsed by default to avoid clutter)
    RonniepadCollapsibleCard(
        title = "Tema y Apariencia",
        subtitle = if (appearance.settingsAdvancedMode) {
            "Modo avanzado: fondos, gradientes, galería y botones"
        } else {
            "Modo sencillo: claro, normal, oscuro y temas de los chicos"
        },
        icon = Icons.Filled.Tune,
        accentColor = palette.primary,
        initiallyExpanded = false,
        headerTag = "settings_section_theme"
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = !appearance.settingsAdvancedMode,
                    onClick = { onUpdateAppearance { it.copy(settingsAdvancedMode = false) } },
                    label = { Text("Modo Sencillo", textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = palette.primary.copy(alpha = 0.16f),
                        selectedLabelColor = palette.primary
                    ),
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("settings_mode_simple")
                )
                FilterChip(
                    selected = appearance.settingsAdvancedMode,
                    onClick = { onUpdateAppearance { it.copy(settingsAdvancedMode = true) } },
                    label = { Text("Modo Avanzado", textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = palette.primary.copy(alpha = 0.16f),
                        selectedLabelColor = palette.primary
                    ),
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("settings_mode_advanced")
                )
            }

            // Brightness mode (shared cleanly across Simple & Advanced)
            Text("Modo del tema:", style = MaterialTheme.typography.labelLarge, color = palette.primary)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("light" to "Claro", "medium" to "Normal", "dark" to "Oscuro").forEach { (shadeId, label) ->
                    FilterChip(
                        selected = user.themeShadeMode == shadeId,
                        onClick = {
                            if (!appearance.settingsAdvancedMode) {
                                onUpdateAppearance {
                                    it.copy(
                                        useCustomBackground = false,
                                        backgroundStyleType = "solid"
                                    )
                                }
                            }
                            onPushSettings(
                                user.soundEnabled,
                                user.animationsEnabled,
                                user.volumeLevel,
                                user.largeTextEnabled,
                                user.highContrastEnabled,
                                shadeId,
                                user.themeAccentId
                            )
                        },
                        label = { Text(label, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = palette.primary.copy(alpha = 0.16f),
                            selectedLabelColor = palette.primary
                        ),
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("settings_shade_$shadeId")
                    )
                }
            }

            // Temas predeterminados de cada chico (always accessible in Simple and Advanced)
            Text("Temas predeterminados de los chicos:", style = MaterialTheme.typography.labelLarge, color = palette.primary)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                RonniepadBoyThemeAccents.forEach { accent ->
                    val boyId = accent.id.removePrefix("boy_")
                    val effectiveAccent = accent.copy(primary = boyColors[boyId] ?: accent.primary)
                    AccentSwatchButton(
                        accent = effectiveAccent,
                        selected = !appearance.useCustomAccent && user.themeAccentId == accent.id,
                        onClick = {
                            onUpdateAppearance {
                                it.copy(
                                    useCustomAccent = false,
                                    useCustomButtonColors = false,
                                    backgroundStyleType = if (!appearance.settingsAdvancedMode) "solid" else it.backgroundStyleType
                                )
                            }
                            onPushSettings(
                                user.soundEnabled,
                                user.animationsEnabled,
                                user.volumeLevel,
                                user.largeTextEnabled,
                                user.highContrastEnabled,
                                user.themeShadeMode,
                                accent.id
                            )
                        }
                    )
                }
            }

            Text("Paletas minimalistas base:", style = MaterialTheme.typography.labelLarge, color = palette.primary)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                RonniepadThemeAccents.forEach { accent ->
                    AccentSwatchButton(
                        accent = accent,
                        selected = !appearance.useCustomAccent && user.themeAccentId == accent.id,
                        onClick = {
                            onUpdateAppearance {
                                it.copy(
                                    useCustomAccent = false,
                                    useCustomButtonColors = false,
                                    useCustomBackground = if (!it.settingsAdvancedMode) false else it.useCustomBackground,
                                    backgroundStyleType = if (!it.settingsAdvancedMode) "solid" else it.backgroundStyleType
                                )
                            }
                            onPushSettings(
                                user.soundEnabled,
                                user.animationsEnabled,
                                user.volumeLevel,
                                user.largeTextEnabled,
                                user.highContrastEnabled,
                                user.themeShadeMode,
                                accent.id
                            )
                        }
                    )
                }
        }
    }

    // 1.5 Per-Boy Custom Colors (Unlocked when Story & Affinity Lv.12 completed)
    Spacer(Modifier.height(12.dp))
    SettingsBoyColorsSection(
        appearance = appearance,
        companionsProgress = companionsProgress,
        onUpdateAppearance = onUpdateAppearance
    )

    // 2. Subtle Cute / Deco Patterns (in BOTH Simple & Advanced)
    Spacer(Modifier.height(12.dp))
    RonniepadCollapsibleCard(
        title = "Patrón Sutil Cute / Deco",
        subtitle = "Decora suavemente sobre el fondo o déjalo liso",
        icon = Icons.Filled.Texture,
        accentColor = palette.primary,
        initiallyExpanded = false,
        headerTag = "settings_section_pattern"
    ) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ThemeAppearanceCatalog.patterns.forEach { pat ->
                    val selected = appearance.patternId == pat.id
                    FilterChip(
                        selected = selected,
                        onClick = { onUpdateAppearance { it.copy(patternId = pat.id) } },
                        label = { Text(pat.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = palette.primary.copy(alpha = 0.16f),
                            selectedLabelColor = palette.primary
                        ),
                        modifier = Modifier.heightIn(min = 48.dp).testTag("settings_pattern_${pat.id}")
                    )
                }
            }
            if (appearance.patternId != "none") {
                val pct = (appearance.patternScale * 100f).roundToInt()
                Text(
                    text = "Tamaño del patrón: $pct%",
                    style = MaterialTheme.typography.labelLarge,
                    color = palette.primary
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ThemeAppearanceCatalog.patternScales.forEach { (scaleVal, scaleLabel) ->
                        val isMatch = kotlin.math.abs(appearance.patternScale - scaleVal) < 0.12f
                        FilterChip(
                            selected = isMatch,
                            onClick = { onUpdateAppearance { it.copy(patternScale = scaleVal) } },
                            label = { Text("$scaleLabel (${String.format("%.1f", scaleVal)}x)") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = palette.primary.copy(alpha = 0.16f),
                                selectedLabelColor = palette.primary
                            ),
                            modifier = Modifier.heightIn(min = 48.dp).testTag("settings_pattern_scale_$scaleLabel")
                        )
                    }
                }
                Slider(
                    value = appearance.patternScale.coerceIn(1.0f, 3.0f),
                    onValueChange = { nextScale ->
                        onUpdateAppearance { it.copy(patternScale = nextScale.coerceIn(1.0f, 3.0f)) }
                    },
                    valueRange = 1.0f..3.0f,
                    colors = SliderDefaults.colors(
                        thumbColor = palette.primary,
                        activeTrackColor = palette.primary
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("settings_pattern_scale_slider")
                )
            }
        }

    // ADVANCED MODE ONLY CONTROLS
    if (appearance.settingsAdvancedMode) {
        Spacer(Modifier.height(12.dp))

        // A. Background Type: Solid / Gradient (+ Direction) / Gallery Image
        RonniepadCollapsibleCard(
            title = "Fondo Personalizado (Avanzado)",
            subtitle = "Color sólido, gradiente con dirección o foto de galería",
            icon = Icons.Filled.Gradient,
            accentColor = palette.primary,
            initiallyExpanded = false,
            headerTag = "settings_section_background"
        ) {

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        "solid" to "Sólido",
                        "gradient" to "Gradiente",
                        "image" to "Galería"
                    ).forEach { (bgType, label) ->
                        FilterChip(
                            selected = appearance.backgroundStyleType == bgType,
                            onClick = {
                                onUpdateAppearance { it.copy(backgroundStyleType = bgType) }
                            },
                            label = { Text(label, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = palette.primary.copy(alpha = 0.16f),
                                selectedLabelColor = palette.primary
                            ),
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("settings_bg_type_$bgType")
                        )
                    }
                }

                when (appearance.backgroundStyleType) {
                    "solid" -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Usar color sólido propio", color = palette.textPrimary, fontWeight = FontWeight.Bold)
                                Text("Desactiva para usar el fondo del tema Claro/Normal/Oscuro", style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                            }
                            Switch(
                                checked = appearance.useCustomBackground,
                                onCheckedChange = { enabled ->
                                    onUpdateAppearance { it.copy(useCustomBackground = enabled) }
                                }
                            )
                        }
                        if (appearance.useCustomBackground) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                ThemeAppearanceCatalog.customBackgroundSwatches.forEach { (label, argb) ->
                                    ColorHexSwatchChip(
                                        label = label,
                                        color = Color(argb),
                                        selected = appearance.customBackgroundArgb == argb,
                                        onClick = {
                                            onUpdateAppearance { it.copy(useCustomBackground = true, customBackgroundArgb = argb) }
                                        }
                                    )
                                }
                            }
                            RgbMiniSliders(
                                color = Color(appearance.customBackgroundArgb),
                                label = "Tono sólido personalizado:",
                                onColorChange = { newColor ->
                                    val argb = newColor.toArgb().toLong() and 0xFFFFFFFFL
                                    onUpdateAppearance { it.copy(useCustomBackground = true, customBackgroundArgb = argb) }
                                }
                            )
                        }
                    }

                    "gradient" -> {
                        Text("Tipo de gradiente:", style = MaterialTheme.typography.labelLarge, color = palette.primary)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            ThemeAppearanceCatalog.gradientTypes.forEach { (gId, gLabel) ->
                                FilterChip(
                                    selected = appearance.backgroundGradientType == gId,
                                    onClick = { onUpdateAppearance { it.copy(backgroundGradientType = gId) } },
                                    label = { Text(gLabel) },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                )
                            }
                        }
                        Text("Gradientes sugeridos:", style = MaterialTheme.typography.labelLarge, color = palette.primary)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            ThemeAppearanceCatalog.backgroundGradients.forEach { gp ->
                                val selected = appearance.backgroundGradientStartArgb == gp.startArgb &&
                                    appearance.backgroundGradientEndArgb == gp.endArgb
                                GradientSwatchChip(
                                    label = gp.label,
                                    startColor = Color(gp.startArgb),
                                    endColor = Color(gp.endArgb),
                                    selected = selected,
                                    onClick = {
                                        onUpdateAppearance {
                                            it.copy(
                                                backgroundStyleType = "gradient",
                                                backgroundGradientStartArgb = gp.startArgb,
                                                backgroundGradientEndArgb = gp.endArgb
                                            )
                                        }
                                    }
                                )
                            }
                        }
                        RgbMiniSliders(
                            color = Color(appearance.backgroundGradientStartArgb),
                            label = "Color inicial del gradiente:",
                            onColorChange = { c ->
                                val argb = c.toArgb().toLong() and 0xFFFFFFFFL
                                onUpdateAppearance { it.copy(backgroundGradientStartArgb = argb) }
                            }
                        )
                        RgbMiniSliders(
                            color = Color(appearance.backgroundGradientEndArgb),
                            label = "Color final del gradiente:",
                            onColorChange = { c ->
                                val argb = c.toArgb().toLong() and 0xFFFFFFFFL
                                onUpdateAppearance { it.copy(backgroundGradientEndArgb = argb) }
                            }
                        )
                    }

                    "image" -> {
                        val previewBmp = remember(appearance.backgroundImageFileName) {
                            if (appearance.backgroundImageFileName.isNotBlank()) {
                                ProfileMediaStorage.loadLocalBitmap(context, appearance.backgroundImageFileName)
                            } else null
                        }
                        if (previewBmp != null) {
                            Image(
                                bitmap = previewBmp,
                                contentDescription = "Fondo de galería seleccionado",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(120.dp)
                                    .clip(RoundedCornerShape(16.dp)),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Text(
                                text = "Aún no elegiste una imagen. Selecciona una foto de tu galería para usarla como fondo.",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textSecondary
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            RonniepadActionButton(
                                text = if (previewBmp == null) "Elegir de galería" else "Cambiar foto",
                                icon = Icons.Filled.Image,
                                modifier = Modifier.weight(1f).testTag("settings_pick_bg_image"),
                                onClick = {
                                    bgImagePicker.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                }
                            )
                            if (previewBmp != null) {
                                RonniepadSoftPillButton(
                                    text = "Quitar",
                                    icon = Icons.Filled.Delete,
                                    accentColor = MaterialTheme.colorScheme.error,
                                    onClick = {
                                        onUpdateAppearance {
                                            it.copy(backgroundStyleType = "solid", backgroundImageFileName = "")
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }

        Spacer(Modifier.height(12.dp))

        // B. Minimalist Button Style (Solid vs Gradient + Colors) & Accent
        RonniepadCollapsibleCard(
            title = "Botones Minimalistas y Color Principal",
            subtitle = "Personaliza tus botones con color sólido o gradiente",
            icon = Icons.Filled.SmartButton,
            accentColor = palette.primary,
            initiallyExpanded = false,
            headerTag = "settings_section_buttons"
        ) {

                Text("Estilo de botones en la app:", style = MaterialTheme.typography.labelLarge, color = palette.primary)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = appearance.buttonStyleType == "solid",
                        onClick = { onUpdateAppearance { it.copy(buttonStyleType = "solid") } },
                        label = { Text("Color Sólido", textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()) },
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("settings_btn_solid")
                    )
                    FilterChip(
                        selected = appearance.buttonStyleType == "gradient",
                        onClick = { onUpdateAppearance { it.copy(buttonStyleType = "gradient") } },
                        label = { Text("Gradiente", textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()) },
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("settings_btn_gradient")
                    )
                }

                if (appearance.buttonStyleType == "gradient") {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        ThemeAppearanceCatalog.buttonGradientTypes.forEach { (dirId, dirLabel) ->
                            FilterChip(
                                selected = appearance.buttonGradientType == dirId,
                                onClick = { onUpdateAppearance { it.copy(buttonGradientType = dirId) } },
                                label = { Text(dirLabel) },
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Colores personalizados para botones", color = palette.textPrimary, fontWeight = FontWeight.Bold)
                        Text("Si está apagado, usa automáticamente los colores del tema", style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                    }
                    Switch(
                        checked = appearance.useCustomButtonColors,
                        onCheckedChange = { enabled -> onUpdateAppearance { it.copy(useCustomButtonColors = enabled) } }
                    )
                }

                if (appearance.useCustomButtonColors) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        ThemeAppearanceCatalog.buttonGradients.forEach { bp ->
                            val selected = appearance.customButtonPrimaryArgb == bp.startArgb &&
                                appearance.customButtonSecondaryArgb == bp.endArgb
                            GradientSwatchChip(
                                label = bp.label,
                                startColor = Color(bp.startArgb),
                                endColor = Color(bp.endArgb),
                                selected = selected,
                                onClick = {
                                    onUpdateAppearance {
                                        it.copy(
                                            useCustomButtonColors = true,
                                            customButtonPrimaryArgb = bp.startArgb,
                                            customButtonSecondaryArgb = bp.endArgb
                                        )
                                    }
                                }
                            )
                        }
                    }
                    RgbMiniSliders(
                        color = Color(appearance.customButtonPrimaryArgb),
                        label = "Color 1 del botón:",
                        onColorChange = { c ->
                            val argb = c.toArgb().toLong() and 0xFFFFFFFFL
                            onUpdateAppearance { it.copy(useCustomButtonColors = true, customButtonPrimaryArgb = argb) }
                        }
                    )
                    if (appearance.buttonStyleType == "gradient") {
                        RgbMiniSliders(
                            color = Color(appearance.customButtonSecondaryArgb),
                            label = "Color 2 del botón:",
                            onColorChange = { c ->
                                val argb = c.toArgb().toLong() and 0xFFFFFFFFL
                                onUpdateAppearance { it.copy(useCustomButtonColors = true, customButtonSecondaryArgb = argb) }
                            }
                        )
                    }
                }

                RonniepadActionButton(
                    text = "Vista previa de botón minimalista",
                    icon = Icons.Filled.AutoAwesome,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {}
                )

                // Custom global accent toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Color principal (Accent) libre", color = palette.textPrimary, fontWeight = FontWeight.Bold)
                        Text("Aplica a banners, bordes e iconos", style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                    }
                    Switch(
                        checked = appearance.useCustomAccent,
                        onCheckedChange = { enabled -> onUpdateAppearance { it.copy(useCustomAccent = enabled) } }
                    )
                }

                if (appearance.useCustomAccent) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        ThemeAppearanceCatalog.customAccentSwatches.forEach { (label, argb) ->
                            ColorHexSwatchChip(
                                label = label,
                                color = Color(argb),
                                selected = appearance.customAccentArgb == argb,
                                onClick = {
                                    onUpdateAppearance { it.copy(useCustomAccent = true, customAccentArgb = argb) }
                                }
                            )
                        }
                    }
                    RgbMiniSliders(
                        color = Color(appearance.customAccentArgb),
                        label = "Ajustar color principal (Accent):",
                        onColorChange = { newColor ->
                            val argb = newColor.toArgb().toLong() and 0xFFFFFFFFL
                            onUpdateAppearance { it.copy(useCustomAccent = true, customAccentArgb = argb) }
                        }
                    )
                }
        }

        Spacer(Modifier.height(12.dp))

        // C. Typography & Normal Text Color
        RonniepadCollapsibleCard(
            title = "Tipografía y Color de Texto",
            subtitle = "Sans-Serif, Serif y color de lectura",
            icon = Icons.Filled.FontDownload,
            accentColor = palette.primary,
            initiallyExpanded = false,
            headerTag = "settings_section_typography"
        ) {

                Text("Tipo de fuente (Font):", style = MaterialTheme.typography.labelLarge, color = palette.primary)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ThemeAppearanceCatalog.fonts.forEach { fontDef ->
                        val selected = appearance.fontFamilyId == fontDef.id
                        val sampleFamily: FontFamily = fontFamilyForId(fontDef.id)
                        Surface(
                            modifier = Modifier
                                .heightIn(min = 52.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onUpdateAppearance { it.copy(fontFamilyId = fontDef.id) } }
                                .testTag("settings_font_${fontDef.id}"),
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) palette.primary.copy(alpha = 0.16f) else palette.surfaceVariant,
                            border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) palette.primary else palette.border)
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                                Text(
                                    text = fontDef.label,
                                    style = MaterialTheme.typography.labelLarge.copy(fontFamily = sampleFamily, fontWeight = FontWeight.Bold),
                                    color = if (selected) palette.primary else palette.textPrimary
                                )
                                Text(
                                    text = fontDef.subtitle,
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = sampleFamily),
                                    color = palette.textSecondary
                                )
                            }
                        }
                    }
                }

                Text("Color del texto normal:", style = MaterialTheme.typography.labelLarge, color = palette.primary)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ThemeAppearanceCatalog.textColors.forEach { tc ->
                        val selected = appearance.textColorMode == tc.id
                        val dotColor = if (tc.id == "auto") palette.textPrimary else Color(tc.argb)
                        ColorHexSwatchChip(
                            label = tc.label,
                            color = dotColor,
                            selected = selected,
                            onClick = { onUpdateAppearance { it.copy(textColorMode = tc.id) } }
                        )
                    }
                }

                if (appearance.textColorMode == "custom") {
                    RgbMiniSliders(
                        color = Color(appearance.customTextArgb),
                        label = "Ajustar color del texto:",
                        onColorChange = { newColor ->
                            val argb = newColor.toArgb().toLong() and 0xFFFFFFFFL
                            onUpdateAppearance { it.copy(textColorMode = "custom", customTextArgb = argb) }
                        }
                    )
                }

        }
    }

    // D. Accessibility Options (Collapsible, accessible in both Simple & Advanced)
    Spacer(Modifier.height(12.dp))
    RonniepadCollapsibleCard(
        title = "Opciones de Accesibilidad",
        subtitle = "Texto grande, negrita, espaciado y alto contraste",
        icon = Icons.Filled.AccessibilityNew,
        accentColor = palette.secondary,
        initiallyExpanded = false,
        headerTag = "settings_section_accessibility"
    ) {
        AccessibilitySwitchRow("Texto más grande", "Aumenta el tamaño general de textos y menús", user.largeTextEnabled) {
            onPushSettings(user.soundEnabled, user.animationsEnabled, user.volumeLevel, it, user.highContrastEnabled, user.themeShadeMode, user.themeAccentId)
        }
        AccessibilitySwitchRow("Texto en negrita", "Refuerza el grosor del texto", appearance.boldTextEnabled) { b ->
            onUpdateAppearance { it.copy(boldTextEnabled = b) }
        }
        AccessibilitySwitchRow("Lectura espaciada", "Más interlineado y espacio entre letras", appearance.relaxedReadingEnabled) { r ->
            onUpdateAppearance { it.copy(relaxedReadingEnabled = r) }
        }
        AccessibilitySwitchRow("Alto contraste", "Bordes y tipografía más marcados", user.highContrastEnabled) {
            onPushSettings(user.soundEnabled, user.animationsEnabled, user.volumeLevel, user.largeTextEnabled, it, user.themeShadeMode, user.themeAccentId)
        }
    }
}

@Composable
private fun AccessibilitySwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val palette = LocalRonniepadPalette.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = palette.textPrimary, fontWeight = FontWeight.Bold)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun GradientSwatchChip(
    label: String,
    startColor: Color,
    endColor: Color,
    selected: Boolean,
    onClick: () -> Unit
) {
    val palette = LocalRonniepadPalette.current
    Surface(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = if (selected) palette.primary.copy(alpha = 0.16f) else palette.surfaceVariant,
        border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) palette.primary else palette.border)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(Brush.horizontalGradient(listOf(startColor, endColor)))
                    .border(1.dp, palette.border, CircleShape)
            )
            Text(label, style = MaterialTheme.typography.labelMedium, color = palette.textPrimary)
        }
    }
}

@Composable
internal fun ColorHexSwatchChip(
    label: String,
    color: Color,
    selected: Boolean,
    onClick: () -> Unit
) {
    val palette = LocalRonniepadPalette.current
    Surface(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = if (selected) palette.primary.copy(alpha = 0.16f) else palette.surfaceVariant,
        border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) palette.primary else palette.border)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(color)
                    .border(1.dp, palette.border, CircleShape)
            )
            Text(label, style = MaterialTheme.typography.labelMedium, color = palette.textPrimary)
        }
    }
}

@Composable
internal fun RgbMiniSliders(
    color: Color,
    label: String,
    onColorChange: (Color) -> Unit
) {
    val palette = LocalRonniepadPalette.current
    val r = (color.red * 255f).roundToInt().coerceIn(0, 255)
    val g = (color.green * 255f).roundToInt().coerceIn(0, 255)
    val b = (color.blue * 255f).roundToInt().coerceIn(0, 255)

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = palette.surfaceVariant.copy(alpha = 0.5f),
        border = BorderStroke(1.dp, palette.border)
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(color)
                        .border(1.dp, palette.border, CircleShape)
                )
                Text(label, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = palette.textPrimary)
            }
            RgbSliderRow("R", r, Color(0xFFE5536A)) { newR -> onColorChange(Color(newR / 255f, color.green, color.blue, 1f)) }
            RgbSliderRow("G", g, Color(0xFF3FA672)) { newG -> onColorChange(Color(color.red, newG / 255f, color.blue, 1f)) }
            RgbSliderRow("B", b, Color(0xFF4B7BEC)) { newB -> onColorChange(Color(color.red, color.green, newB / 255f, 1f)) }
        }
    }
}

@Composable
private fun RgbSliderRow(channel: String, value: Int, tint: Color, onChange: (Int) -> Unit) {
    val palette = LocalRonniepadPalette.current
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(channel, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = tint)
        Slider(
            value = value.toFloat(),
            onValueChange = { onChange(it.roundToInt().coerceIn(0, 255)) },
            valueRange = 0f..255f,
            colors = SliderDefaults.colors(thumbColor = tint, activeTrackColor = tint),
            modifier = Modifier.weight(1f)
        )
        Text("$value", style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
    }
}

@Composable
private fun AccentSwatchButton(
    accent: ThemeAccentOption,
    selected: Boolean,
    onClick: () -> Unit
) {
    val palette = LocalRonniepadPalette.current
    Surface(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag("settings_accent_${accent.id}"),
        shape = RoundedCornerShape(14.dp),
        color = if (selected) accent.primary.copy(alpha = 0.16f) else palette.surfaceVariant,
        border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) accent.primary else palette.border)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(accent.primary)
                    .border(1.dp, Color.White, CircleShape)
            )
            Text(accent.label, style = MaterialTheme.typography.labelMedium, color = palette.textPrimary)
        }
    }
}
