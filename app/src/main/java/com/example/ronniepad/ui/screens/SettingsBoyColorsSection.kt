package com.example.ronniepad.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ronniepad.data.catalog.CompanionsCatalog
import com.example.ronniepad.data.local.ThemeAppearanceCatalog
import com.example.ronniepad.data.local.ThemeAppearancePrefs
import com.example.ronniepad.model.CompanionProgressDoc
import com.example.ronniepad.ui.components.RonniepadCollapsibleCard
import com.example.ronniepad.ui.components.RonniepadSoftPillButton
import com.example.ronniepad.ui.theme.CharacterMasterColors
import com.example.ronniepad.ui.theme.LocalRonniepadPalette
import com.example.ronniepad.ui.theme.MintSuccess
import com.example.ronniepad.ui.theme.effectiveColor

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsBoyColorsSection(
    appearance: ThemeAppearancePrefs,
    companionsProgress: Map<String, CompanionProgressDoc>,
    onUpdateAppearance: ((ThemeAppearancePrefs) -> ThemeAppearancePrefs) -> Unit
) {
    val palette = LocalRonniepadPalette.current
    val unlockedCount = CompanionsCatalog.companions.count { comp ->
        CharacterMasterColors.isBoyCustomColorUnlocked(companionsProgress[comp.id])
    }
    var selectedBoyId by remember { mutableStateOf(CompanionsCatalog.companions.first().id) }

    RonniepadCollapsibleCard(
        title = "Colores Personalizados de los Chicos",
        subtitle = "$unlockedCount/${CompanionsCatalog.companions.size} desbloqueados (Historia + Afinidad Nv.${CharacterMasterColors.REQUIRED_AFFINITY_FOR_CUSTOM_COLOR})",
        icon = Icons.Filled.Palette,
        accentColor = palette.primary,
        initiallyExpanded = false,
        headerTag = "settings_section_boy_colors"
    ) {
        Text(
            text = "Al completar la Ruta Verdadera y alcanzar Afinidad Nv.${CharacterMasterColors.REQUIRED_AFFINITY_FOR_CUSTOM_COLOR} (Obsesionado) con un chico, podrás personalizar su color para botones resaltados, perfiles y detalles.",
            style = MaterialTheme.typography.bodySmall,
            color = palette.textSecondary
        )

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CompanionsCatalog.companions.forEach { comp ->
                val prog = companionsProgress[comp.id]
                val unlocked = CharacterMasterColors.isBoyCustomColorUnlocked(prog)
                val activeColor = comp.effectiveColor()
                val isSelected = selectedBoyId == comp.id
                Surface(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { selectedBoyId = comp.id }
                        .testTag("settings_boy_color_select_${comp.id}"),
                    shape = RoundedCornerShape(14.dp),
                    color = if (isSelected) activeColor.copy(alpha = 0.18f) else palette.surfaceVariant,
                    border = BorderStroke(if (isSelected) 2.dp else 1.dp, if (isSelected) activeColor else palette.border)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Image(
                            painter = painterResource(comp.portraitRes),
                            contentDescription = comp.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .border(1.5.dp, activeColor, CircleShape)
                        )
                        Text(
                            text = comp.name,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = palette.textPrimary
                        )
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .clip(CircleShape)
                                .background(activeColor)
                        )
                        Icon(
                            imageVector = if (unlocked) Icons.Filled.CheckCircle else Icons.Filled.Lock,
                            contentDescription = if (unlocked) "Desbloqueado" else "Bloqueado",
                            tint = if (unlocked) MintSuccess else palette.textSecondary,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }

        val selectedComp = CompanionsCatalog.byId(selectedBoyId)
        val selectedProgress = companionsProgress[selectedBoyId] ?: CompanionProgressDoc(companionId = selectedBoyId)
        val isUnlocked = CharacterMasterColors.isBoyCustomColorUnlocked(selectedProgress)
        val baseColorHex = CharacterMasterColors.boyBaseColorHex(selectedBoyId)
        val currentHex = CharacterMasterColors.resolvedBoyColorArgb(selectedBoyId, appearance, companionsProgress)
        val currentColor = Color(currentHex)

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = palette.surfaceVariant.copy(alpha = 0.55f),
            border = BorderStroke(1.dp, currentColor.copy(alpha = 0.45f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(currentColor)
                                .border(1.5.dp, Color.White, CircleShape)
                        )
                        Column {
                            Text(
                                text = "${selectedComp.name} • Color activo",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = palette.textPrimary
                            )
                            Text(
                                text = if (isUnlocked) {
                                    "Desbloqueado: Historia + Afinidad Nv.${selectedProgress.affinityLevel}"
                                } else {
                                    "Bloqueado • Ruta Verdadera: ${if (selectedProgress.trueRouteCompleted) "Completa ✓" else "Pendiente"} • Afinidad: ${selectedProgress.affinityLevel}/${CharacterMasterColors.REQUIRED_AFFINITY_FOR_CUSTOM_COLOR}"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isUnlocked) MintSuccess else palette.textSecondary
                            )
                        }
                    }

                    if (isUnlocked && appearance.boyCustomColorsArgb.containsKey(selectedBoyId)) {
                        RonniepadSoftPillButton(
                            text = "Base",
                            icon = Icons.Filled.RestartAlt,
                            accentColor = currentColor,
                            onClick = {
                                onUpdateAppearance { prev ->
                                    prev.copy(boyCustomColorsArgb = prev.boyCustomColorsArgb - selectedBoyId)
                                }
                            },
                            modifier = Modifier.testTag("settings_boy_color_reset_$selectedBoyId")
                        )
                    }
                }

                if (isUnlocked) {
                    val quickSwatches = remember(selectedBoyId) {
                        listOf("Base ${selectedComp.name}" to baseColorHex) + ThemeAppearanceCatalog.customAccentSwatches
                    }
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        quickSwatches.forEach { (label, argb) ->
                            val isMatch = currentHex == argb &&
                                (argb != baseColorHex || !appearance.boyCustomColorsArgb.containsKey(selectedBoyId))
                            ColorHexSwatchChip(
                                label = label,
                                color = Color(argb),
                                selected = isMatch,
                                onClick = {
                                    onUpdateAppearance { prev ->
                                        val nextMap = if (argb == baseColorHex) {
                                            prev.boyCustomColorsArgb - selectedBoyId
                                        } else {
                                            prev.boyCustomColorsArgb + (selectedBoyId to argb)
                                        }
                                        prev.copy(boyCustomColorsArgb = nextMap)
                                    }
                                }
                            )
                        }
                    }

                    RgbMiniSliders(
                        color = currentColor,
                        label = "Personalizar color de ${selectedComp.name}:",
                        onColorChange = { newColor ->
                            val argb = newColor.toArgb().toLong() and 0xFFFFFFFFL
                            onUpdateAppearance { prev ->
                                prev.copy(boyCustomColorsArgb = prev.boyCustomColorsArgb + (selectedBoyId to argb))
                            }
                        }
                    )
                } else {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = palette.surface.copy(alpha = 0.7f),
                        border = BorderStroke(1.dp, palette.border)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Lock,
                                contentDescription = null,
                                tint = currentColor,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Completa la historia de ${selectedComp.name} (Ruta Verdadera) y sube su afinidad al nivel ${CharacterMasterColors.REQUIRED_AFFINITY_FOR_CUSTOM_COLOR} para desbloquear su paleta libre.",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textSecondary
                            )
                        }
                    }
                }
            }
        }
    }
}
