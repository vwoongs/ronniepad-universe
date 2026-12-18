package com.example.ronniepad.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Create
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Publish
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ronniepad.R
import com.example.ronniepad.data.catalog.CompanionsCatalog
import com.example.ronniepad.data.catalog.CustomizationCatalog
import com.example.ronniepad.data.local.CreatorEpisodeRecord
import com.example.ronniepad.model.StoryChoiceDef
import com.example.ronniepad.model.StoryEpisodeDef
import com.example.ronniepad.model.StoryNodeDef
import com.example.ronniepad.ui.components.RonniepadActionButton
import com.example.ronniepad.ui.components.RonniepadPatternBackground
import com.example.ronniepad.ui.components.RonniepadSectionBanner
import com.example.ronniepad.ui.theme.LocalRonniepadPalette
import com.example.ronniepad.ui.theme.MintSuccess
import com.example.ronniepad.ui.theme.effectiveColor

private data class VnChoiceDraft(
    val label: String,
    val replySpeaker: String,
    val replyText: String,
    val affinityDelta: Int = 20
)

private data class VnSceneFrame(
    val frameType: String, // "dialogue", "narration", "choice"
    val avatarType: String, // "boy", "ronnie", "npc", "none"
    val characterId: String,
    val outfitId: String,
    val expressionId: String, // "neutral", "happy", "shy", "surprised"
    val speakerLabel: String,
    val text: String,
    val choices: List<VnChoiceDraft> = emptyList()
)

private val vnExpressions = listOf(
    "neutral" to "Neutral",
    "happy" to "Feliz",
    "shy" to "Tímida",
    "surprised" to "Sorpresa"
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StoriesCreatorStudioSubScreen(
    customEpisodes: List<CreatorEpisodeRecord>,
    hiddenBaseIds: Set<String> = emptySet(),
    initialEditTarget: Triple<String, String, StoryEpisodeDef>? = null,
    exportJsonText: String,
    onSaveEpisode: (
        editingEpisodeId: String?,
        companionId: String,
        branchSlot: String,
        title: String,
        subtitle: String,
        unlockSpecialCoins: Int,
        requiredAffinity: Int,
        nodes: List<StoryNodeDef>
    ) -> Unit,
    onDeleteEpisode: (String) -> Unit,
    onRestoreHiddenEpisode: (String) -> Unit = {},
    onClearEditTarget: () -> Unit = {},
    onBack: () -> Unit
) {
    val palette = LocalRonniepadPalette.current
    val clipboard = LocalClipboardManager.current
    var tabIndex by remember { mutableIntStateOf(0) }
    val tabs = listOf(
        if (initialEditTarget != null) "Editar Capítulo" else "Escribir Capítulo",
        "Publicados (${customEpisodes.size})",
        "Guía Assets"
    )

    val editKey = initialEditTarget?.third?.id
    var selectedCompanionId by remember(editKey) { mutableStateOf(initialEditTarget?.first ?: "jasper") }
    var branchSlot by remember(editKey) { mutableStateOf(initialEditTarget?.second ?: "branch_a") }
    var title by remember(editKey) { mutableStateOf(initialEditTarget?.third?.title ?: "") }
    var subtitle by remember(editKey) { mutableStateOf(initialEditTarget?.third?.subtitle ?: "") }
    var isPaidEpisode by remember(editKey) {
        mutableStateOf(
            if (initialEditTarget != null) initialEditTarget.third.unlockSpecialCoins > 0
            else false
        )
    }
    var coinCostText by remember(editKey) {
        mutableStateOf((initialEditTarget?.third?.unlockSpecialCoins?.takeIf { it > 0 } ?: 60).toString())
    }
    var minAffinityText by remember(editKey) {
        mutableStateOf((initialEditTarget?.third?.requiredAffinityLevel ?: 1).toString())
    }

    val comp = CompanionsCatalog.byId(selectedCompanionId)
    val compColor = comp.effectiveColor()

    val initialFrames = remember(editKey) {
        parseEpisodeToFrames(initialEditTarget?.third, initialEditTarget?.first ?: "jasper")
    }
    val frames = remember(editKey) { mutableStateListOf<VnSceneFrame>().apply { addAll(initialFrames) } }

    // Draft Composer State
    var draftFrameType by remember { mutableStateOf("dialogue") }
    var draftAvatarType by remember { mutableStateOf("boy") }
    var draftCharacterId by remember(selectedCompanionId) { mutableStateOf(selectedCompanionId) }
    var draftOutfitId by remember { mutableStateOf("") }
    var draftExpression by remember { mutableStateOf("neutral") }
    var draftSpeakerName by remember(selectedCompanionId) { mutableStateOf(comp.name) }
    var draftText by remember { mutableStateOf("") }

    // Decision box draft fields
    var choiceALabel by remember { mutableStateOf("Acercarme y sonreír") }
    var choiceAReply by remember { mutableStateOf("Me alegra muchísimo escucharte decir eso, Ronnie. ♡") }
    var choiceAAffinity by remember { mutableStateOf("20") }
    var choiceBLabel by remember { mutableStateOf("Responder con humor") }
    var choiceBReply by remember { mutableStateOf("Jaja, contigo nunca falta una sorpresa.") }
    var choiceBAffinity by remember { mutableStateOf("25") }

    var showExportDialog by remember { mutableStateOf(false) }
    var publishedBanner by remember(editKey) { mutableStateOf(false) }

    fun syncCharacterDefault(newAvatarType: String, newCharId: String) {
        draftAvatarType = newAvatarType
        draftCharacterId = newCharId
        draftOutfitId = ""
        draftSpeakerName = when (newAvatarType) {
            "boy" -> CompanionsCatalog.byId(newCharId).name
            "ronnie" -> "Ronnie"
            "npc" -> CompanionsCatalog.npcById(newCharId)?.name ?: "NPC"
            else -> ""
        }
    }

    RonniepadPatternBackground {
        Column(modifier = Modifier.fillMaxSize()) {
            RonniepadSectionBanner(
                title = if (editKey != null) "Editando Capítulo" else "Studio Creadora",
                subtitle = "Sprites, ropa, expresiones y decisiones",
                accentColor = compColor,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                leading = {
                    val onBanner = LocalContentColor.current
                    IconButton(onClick = onBack, modifier = Modifier.testTag("creator_studio_back")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver a Stories", tint = onBanner)
                    }
                },
                trailing = {
                    val onBanner = LocalContentColor.current
                    OutlinedButton(
                        onClick = { showExportDialog = true },
                        modifier = Modifier.heightIn(min = 48.dp),
                        border = BorderStroke(1.dp, onBanner.copy(alpha = 0.65f)),
                        contentPadding = PaddingValues(horizontal = 10.dp)
                    ) {
                        Icon(Icons.Filled.Code, contentDescription = null, modifier = Modifier.size(16.dp), tint = onBanner)
                        Spacer(Modifier.width(4.dp))
                        Text("JSON", color = onBanner)
                    }
                }
            )

            TabRow(selectedTabIndex = tabIndex, containerColor = palette.surface) {
                tabs.forEachIndexed { idx, label ->
                    Tab(selected = tabIndex == idx, onClick = { tabIndex = idx }, text = { Text(label, maxLines = 1) })
                }
            }

            when (tabIndex) {
                0 -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (editKey != null) {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = compColor.copy(alpha = 0.14f),
                                    border = BorderStroke(1.dp, compColor),
                                    modifier = Modifier.fillMaxWidth().widthIn(max = 700.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "Editando \"$title\"",
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                            color = compColor,
                                            modifier = Modifier.weight(1f)
                                        )
                                        TextButton(onClick = onClearEditTarget) { Text("Crear nuevo") }
                                    }
                                }
                            }
                        }

                        if (publishedBanner) {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MintSuccess.copy(alpha = 0.16f),
                                    border = BorderStroke(1.dp, MintSuccess),
                                    modifier = Modifier.fillMaxWidth().widthIn(max = 700.dp)
                                ) {
                                    Text(
                                        text = "Capítulo guardado en la ruta de ${comp.name}. ¡Listo para leer en Stories!",
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                        color = MintSuccess,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            }
                        }

                        // 1. Ruta y datos Wattpad
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth().widthIn(max = 700.dp),
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = palette.surface),
                                border = BorderStroke(1.dp, palette.border)
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text("1. Chico, rama y ficha del capítulo", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = palette.primary)
                                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        CompanionsCatalog.companions.forEach { c ->
                                            FilterChip(
                                                selected = selectedCompanionId == c.id,
                                                onClick = {
                                                    if (editKey == null) {
                                                        selectedCompanionId = c.id
                                                        if (draftAvatarType == "boy") syncCharacterDefault("boy", c.id)
                                                    }
                                                },
                                                label = { Text(c.name) },
                                                modifier = Modifier.heightIn(min = 48.dp)
                                            )
                                        }
                                    }
                                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        listOf(
                                            "main" to "Principal",
                                            "branch_a" to "Rama A",
                                            "branch_b" to "Rama B",
                                            "finale" to "Final Ruta"
                                        ).forEach { (slot, label) ->
                                            FilterChip(
                                                selected = branchSlot == slot,
                                                onClick = { branchSlot = slot },
                                                label = { Text(label) },
                                                modifier = Modifier.heightIn(min = 48.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = "Requisitos de lectura y costo:",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = palette.textPrimary
                                    )
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        FilterChip(
                                            selected = !isPaidEpisode,
                                            onClick = { isPaidEpisode = false },
                                            label = { Text("Gratis (0 monedas)") },
                                            modifier = Modifier
                                                .heightIn(min = 48.dp)
                                                .testTag("studio_access_free_chip")
                                        )
                                        FilterChip(
                                            selected = isPaidEpisode,
                                            onClick = {
                                                isPaidEpisode = true
                                                if ((coinCostText.toIntOrNull() ?: 0) <= 0) {
                                                    coinCostText = "60"
                                                }
                                            },
                                            label = { Text("Con costo (${comp.currencyName})") },
                                            modifier = Modifier
                                                .heightIn(min = 48.dp)
                                                .testTag("studio_access_paid_chip")
                                        )
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        if (isPaidEpisode) {
                                            OutlinedTextField(
                                                value = coinCostText,
                                                onValueChange = { coinCostText = it.filter { ch -> ch.isDigit() }.take(4) },
                                                label = { Text("Costo (${comp.currencyEmoji})") },
                                                singleLine = true,
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .testTag("studio_coin_cost_input")
                                            )
                                        }
                                        OutlinedTextField(
                                            value = minAffinityText,
                                            onValueChange = { minAffinityText = it.filter { ch -> ch.isDigit() }.take(3) },
                                            label = { Text("Afinidad mín. (Nv.1-100)") },
                                            singleLine = true,
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("studio_min_affinity_input")
                                        )
                                    }
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        listOf(1, 2, 3, 5, 8, 12).forEach { lvl ->
                                            FilterChip(
                                                selected = (minAffinityText.toIntOrNull() ?: 1) == lvl,
                                                onClick = { minAffinityText = lvl.toString() },
                                                label = { Text("Af. Nv.$lvl") },
                                                modifier = Modifier.heightIn(min = 48.dp)
                                            )
                                        }
                                    }
                                    val previewAff = (minAffinityText.toIntOrNull() ?: 1).coerceIn(1, 100)
                                    val previewCost = if (isPaidEpisode) (coinCostText.toIntOrNull() ?: 60).coerceAtLeast(1) else 0
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = compColor.copy(alpha = 0.11f),
                                        border = BorderStroke(1.dp, compColor.copy(alpha = 0.4f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = if (previewCost == 0) {
                                                "Acceso: Gratis • Requiere Afinidad Nv.$previewAff ♡"
                                            } else {
                                                "Acceso: $previewCost ${comp.currencyEmoji} ${comp.currencyName} • Requiere Afinidad Nv.$previewAff ♡"
                                            },
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                            color = compColor,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                                        )
                                    }
                                    OutlinedTextField(
                                        value = title,
                                        onValueChange = { title = it },
                                        label = { Text("Título del capítulo") },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth().testTag("studio_chapter_title")
                                    )
                                    OutlinedTextField(
                                        value = subtitle,
                                        onValueChange = { subtitle = it },
                                        label = { Text("Sinopsis o subtítulo") },
                                        modifier = Modifier.fillMaxWidth().testTag("studio_chapter_subtitle")
                                    )
                                }
                            }
                        }

                        // 2. Creador de Cuadros de Novela Visual
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth().widthIn(max = 700.dp),
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = palette.surface),
                                border = BorderStroke(1.dp, palette.primary.copy(alpha = 0.45f))
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Text("2. Añadir cuadro de novela visual", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = palette.primary)

                                    Text("Tipo de cuadro:", style = MaterialTheme.typography.labelLarge, color = palette.textPrimary)
                                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        listOf(
                                            "dialogue" to "Diálogo (con nombre)",
                                            "narration" to "Solo texto (sin nombre)",
                                            "choice" to "Selección / Decisión"
                                        ).forEach { (ft, label) ->
                                            FilterChip(
                                                selected = draftFrameType == ft,
                                                onClick = { draftFrameType = ft },
                                                label = { Text(label) },
                                                modifier = Modifier.heightIn(min = 48.dp).testTag("vn_frame_type_$ft")
                                            )
                                        }
                                    }

                                    Text("Personaje y sprite en escena:", style = MaterialTheme.typography.labelLarge, color = palette.textPrimary)
                                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        listOf(
                                            "boy" to "Chico",
                                            "ronnie" to "Ronnie",
                                            "npc" to "NPC Extra",
                                            "none" to "Sin sprite"
                                        ).forEach { (at, label) ->
                                            FilterChip(
                                                selected = draftAvatarType == at,
                                                onClick = {
                                                    val defaultChar = when (at) {
                                                        "boy" -> selectedCompanionId
                                                        "ronnie" -> CustomizationCatalog.ronnieSkins.first().id
                                                        "npc" -> CompanionsCatalog.npcs.first().id
                                                        else -> ""
                                                    }
                                                    syncCharacterDefault(at, defaultChar)
                                                },
                                                label = { Text(label) },
                                                modifier = Modifier.heightIn(min = 48.dp)
                                            )
                                        }
                                    }

                                    // Specific sprite picker
                                    when (draftAvatarType) {
                                        "boy" -> {
                                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                                CompanionsCatalog.companions.forEach { boy ->
                                                    FilterChip(
                                                        selected = draftCharacterId == boy.id,
                                                        onClick = { syncCharacterDefault("boy", boy.id) },
                                                        label = { Text(boy.name) },
                                                        modifier = Modifier.heightIn(min = 48.dp)
                                                    )
                                                }
                                            }
                                        }
                                        "ronnie" -> {
                                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                                CustomizationCatalog.ronnieSkins.forEach { skin ->
                                                    FilterChip(
                                                        selected = draftCharacterId == skin.id,
                                                        onClick = {
                                                            draftCharacterId = skin.id
                                                            if (draftSpeakerName.isBlank()) draftSpeakerName = "Ronnie"
                                                        },
                                                        label = { Text(skin.name) },
                                                        modifier = Modifier.heightIn(min = 48.dp)
                                                    )
                                                }
                                            }
                                        }
                                        "npc" -> {
                                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                                CompanionsCatalog.npcs.forEach { npc ->
                                                    FilterChip(
                                                        selected = draftCharacterId == npc.id,
                                                        onClick = { syncCharacterDefault("npc", npc.id) },
                                                        label = { Text(npc.name) },
                                                        modifier = Modifier.heightIn(min = 48.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    // Outfit selector
                                    if (draftAvatarType == "boy" || draftAvatarType == "ronnie") {
                                        Text("Ropa / Atuendo:", style = MaterialTheme.typography.labelLarge, color = palette.textPrimary)
                                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                            FilterChip(
                                                selected = draftOutfitId.isBlank(),
                                                onClick = { draftOutfitId = "" },
                                                label = { Text("Por defecto") },
                                                modifier = Modifier.heightIn(min = 48.dp)
                                            )
                                            if (draftAvatarType == "boy") {
                                                CustomizationCatalog.outfitsForCompanion(draftCharacterId).forEach { outfit ->
                                                    FilterChip(
                                                        selected = draftOutfitId == outfit.id,
                                                        onClick = { draftOutfitId = outfit.id },
                                                        label = { Text(outfit.name) },
                                                        modifier = Modifier.heightIn(min = 48.dp)
                                                    )
                                                }
                                            } else {
                                                CustomizationCatalog.outfits.forEach { outfit ->
                                                    FilterChip(
                                                        selected = draftOutfitId == outfit.id,
                                                        onClick = { draftOutfitId = outfit.id },
                                                        label = { Text(outfit.name) },
                                                        modifier = Modifier.heightIn(min = 48.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    // Expression selector
                                    if (draftAvatarType != "none") {
                                        Text("Expresión:", style = MaterialTheme.typography.labelLarge, color = palette.textPrimary)
                                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                            vnExpressions.forEach { (exprId, exprLabel) ->
                                                FilterChip(
                                                    selected = draftExpression == exprId,
                                                    onClick = { draftExpression = exprId },
                                                    label = { Text(exprLabel) },
                                                    modifier = Modifier.heightIn(min = 48.dp)
                                                )
                                            }
                                        }

                                        // Live mini preview of selected sprite
                                        val previewRes = resolvePreviewDrawable(draftAvatarType, draftCharacterId, draftExpression)
                                        if (previewRes != null) {
                                            Surface(
                                                shape = RoundedCornerShape(14.dp),
                                                color = palette.surfaceVariant.copy(alpha = 0.55f),
                                                border = BorderStroke(1.dp, palette.border),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(10.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                                ) {
                                                    Image(
                                                        painter = painterResource(id = previewRes),
                                                        contentDescription = "Vista previa sprite",
                                                        modifier = Modifier.size(56.dp).clip(RoundedCornerShape(12.dp)),
                                                        contentScale = ContentScale.Crop
                                                    )
                                                    Column {
                                                        Text(
                                                            text = if (draftFrameType == "narration") "Solo texto (sin nombre)" else draftSpeakerName.ifBlank { "Personaje" },
                                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                                            color = palette.primary
                                                        )
                                                        val outfitText = CustomizationCatalog.companionOutfits.firstOrNull { it.id == draftOutfitId }?.name
                                                            ?: CustomizationCatalog.outfits.firstOrNull { it.id == draftOutfitId }?.name
                                                            ?: "Atuendo base"
                                                        val exprText = vnExpressions.firstOrNull { it.first == draftExpression }?.second ?: "Neutral"
                                                        Text(
                                                            text = "$outfitText • Expresión: $exprText",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = palette.textSecondary
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    if (draftFrameType != "narration") {
                                        OutlinedTextField(
                                            value = draftSpeakerName,
                                            onValueChange = { draftSpeakerName = it },
                                            label = { Text("Nombre mostrado en el cuadro") },
                                            singleLine = true,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }

                                    OutlinedTextField(
                                        value = draftText,
                                        onValueChange = { draftText = it },
                                        label = {
                                            Text(
                                                when (draftFrameType) {
                                                    "narration" -> "Texto narrativo (sin caja de nombre)..."
                                                    "choice" -> "Pregunta o situación antes de elegir..."
                                                    else -> "Texto del cuadro de diálogo..."
                                                }
                                            )
                                        },
                                        modifier = Modifier.fillMaxWidth().testTag("studio_frame_text_input")
                                    )

                                    if (draftFrameType == "choice") {
                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = palette.surfaceVariant.copy(alpha = 0.45f),
                                            border = BorderStroke(1.dp, palette.border)
                                        ) {
                                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                                Text("Opciones de decisión:", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = palette.primary)
                                                OutlinedTextField(value = choiceALabel, onValueChange = { choiceALabel = it }, label = { Text("Opción A") }, modifier = Modifier.fillMaxWidth())
                                                OutlinedTextField(value = choiceAReply, onValueChange = { choiceAReply = it }, label = { Text("Respuesta si elige A") }, modifier = Modifier.fillMaxWidth())
                                                OutlinedTextField(value = choiceAAffinity, onValueChange = { choiceAAffinity = it.filter { c -> c.isDigit() }.take(3) }, label = { Text("Afinidad A (+)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                                                OutlinedTextField(value = choiceBLabel, onValueChange = { choiceBLabel = it }, label = { Text("Opción B") }, modifier = Modifier.fillMaxWidth())
                                                OutlinedTextField(value = choiceBReply, onValueChange = { choiceBReply = it }, label = { Text("Respuesta si elige B") }, modifier = Modifier.fillMaxWidth())
                                                OutlinedTextField(value = choiceBAffinity, onValueChange = { choiceBAffinity = it.filter { c -> c.isDigit() }.take(3) }, label = { Text("Afinidad B (+)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                                            }
                                        }
                                    }

                                    RonniepadActionButton(
                                        text = "Agregar cuadro a la escena",
                                        icon = Icons.Filled.Add,
                                        enabled = draftText.isNotBlank(),
                                        modifier = Modifier.fillMaxWidth().testTag("studio_add_frame_btn"),
                                        onClick = {
                                            val choices = if (draftFrameType == "choice") {
                                                listOf(
                                                    VnChoiceDraft(
                                                        label = choiceALabel.ifBlank { "Opción A" },
                                                        replySpeaker = draftSpeakerName.ifBlank { comp.name },
                                                        replyText = choiceAReply.ifBlank { "Me encanta tu respuesta ♡" },
                                                        affinityDelta = choiceAAffinity.toIntOrNull() ?: 20
                                                    ),
                                                    VnChoiceDraft(
                                                        label = choiceBLabel.ifBlank { "Opción B" },
                                                        replySpeaker = draftSpeakerName.ifBlank { comp.name },
                                                        replyText = choiceBReply.ifBlank { "Qué detalle tan lindo." },
                                                        affinityDelta = choiceBAffinity.toIntOrNull() ?: 25
                                                    )
                                                )
                                            } else emptyList()

                                            frames.add(
                                                VnSceneFrame(
                                                    frameType = draftFrameType,
                                                    avatarType = draftAvatarType,
                                                    characterId = draftCharacterId,
                                                    outfitId = draftOutfitId,
                                                    expressionId = draftExpression,
                                                    speakerLabel = if (draftFrameType == "narration") "" else draftSpeakerName.trim(),
                                                    text = draftText.trim(),
                                                    choices = choices
                                                )
                                            )
                                            draftText = ""
                                        }
                                    )
                                }
                            }
                        }

                        // 3. Guion actual y publicar
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth().widthIn(max = 700.dp),
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = palette.surface),
                                border = BorderStroke(1.dp, palette.border)
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text("3. Guion del capítulo (${frames.size} cuadros)", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = palette.primary)
                                    frames.forEachIndexed { idx, frame ->
                                        val frameTag = when (frame.frameType) {
                                            "narration" -> "Solo texto"
                                            "choice" -> "Decisión (${frame.choices.size})"
                                            else -> frame.speakerLabel.ifBlank { "Diálogo" }
                                        }
                                        val exprTag = vnExpressions.firstOrNull { it.first == frame.expressionId }?.second ?: "Neutral"
                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = palette.surfaceVariant.copy(alpha = 0.72f),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = "${idx + 1}. $frameTag • $exprTag",
                                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                        color = palette.primary,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    Text(frame.text, style = MaterialTheme.typography.bodySmall, color = palette.textPrimary)
                                                }
                                                IconButton(
                                                    onClick = {
                                                        if (idx > 0) {
                                                            val item = frames.removeAt(idx)
                                                            frames.add(idx - 1, item)
                                                        }
                                                    },
                                                    enabled = idx > 0
                                                ) {
                                                    Icon(Icons.Filled.ArrowUpward, contentDescription = "Subir cuadro", tint = palette.textSecondary)
                                                }
                                                IconButton(
                                                    onClick = {
                                                        if (idx < frames.lastIndex) {
                                                            val item = frames.removeAt(idx)
                                                            frames.add(idx + 1, item)
                                                        }
                                                    },
                                                    enabled = idx < frames.lastIndex
                                                ) {
                                                    Icon(Icons.Filled.ArrowDownward, contentDescription = "Bajar cuadro", tint = palette.textSecondary)
                                                }
                                                IconButton(onClick = { if (frames.size > 1) frames.removeAt(idx) }) {
                                                    Icon(Icons.Filled.Delete, contentDescription = "Eliminar cuadro", tint = MaterialTheme.colorScheme.error)
                                                }
                                            }
                                        }
                                    }

                                    Spacer(Modifier.height(4.dp))
                                    RonniepadActionButton(
                                        text = if (editKey != null) "Guardar cambios en capítulo" else "Publicar capítulo en árbol",
                                        icon = Icons.Filled.Publish,
                                        modifier = Modifier.fillMaxWidth().testTag("studio_publish_button"),
                                        onClick = {
                                            val builtNodes = buildClassicVnNodes(frames.toList(), comp.name)
                                            val finalCoinCost = if (isPaidEpisode) {
                                                (coinCostText.toIntOrNull() ?: 60).coerceAtLeast(1)
                                            } else {
                                                0
                                            }
                                            val finalAffinity = (minAffinityText.toIntOrNull() ?: 1).coerceIn(1, 100)
                                            onSaveEpisode(
                                                editKey,
                                                selectedCompanionId,
                                                branchSlot,
                                                title.ifBlank { "Capítulo de ${comp.name}" },
                                                subtitle.ifBlank { "Escrito en Studio Creadora" },
                                                finalCoinCost,
                                                finalAffinity,
                                                builtNodes
                                            )
                                            if (editKey == null) {
                                                title = ""
                                                subtitle = ""
                                            }
                                            publishedBanner = true
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                1 -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (customEpisodes.isEmpty() && hiddenBaseIds.isEmpty()) {
                            item {
                                Card(
                                    shape = RoundedCornerShape(18.dp),
                                    colors = CardDefaults.cardColors(containerColor = palette.surface),
                                    border = BorderStroke(1.dp, palette.border)
                                ) {
                                    Column(modifier = Modifier.fillMaxWidth().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Icon(Icons.Filled.Create, contentDescription = null, tint = palette.primary, modifier = Modifier.size(32.dp))
                                        Text("Aún no has publicado ni editado capítulos desde Studio.", style = MaterialTheme.typography.titleSmall, color = palette.textPrimary)
                                        Text("También puedes tocar Editar o Borrar directamente sobre cualquier episodio en el mapa de un chico.", style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                                    }
                                }
                            }
                        } else {
                            items(customEpisodes, key = { it.episode.id }) { rec ->
                                val boy = CompanionsCatalog.byId(rec.companionId)
                                val boyColor = boy.effectiveColor()
                                val accessLabel = if (rec.episode.unlockSpecialCoins > 0) {
                                    "${rec.episode.unlockSpecialCoins} ${boy.currencyEmoji} • Af. Nv.${rec.episode.requiredAffinityLevel}"
                                } else {
                                    "Gratis • Af. Nv.${rec.episode.requiredAffinityLevel}"
                                }
                                Card(
                                    shape = RoundedCornerShape(18.dp),
                                    colors = CardDefaults.cardColors(containerColor = palette.surface),
                                    border = BorderStroke(1.dp, boyColor.copy(alpha = 0.5f))
                                ) {
                                    Row(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("${boy.name} • ${rec.branchSlot} • $accessLabel", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = boyColor)
                                            Text(rec.episode.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = palette.textPrimary)
                                            Text("${rec.episode.nodes.size} escenas • ${rec.episode.subtitle}", style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                                        }
                                        IconButton(onClick = { onDeleteEpisode(rec.episode.id) }) {
                                            Icon(Icons.Filled.Delete, contentDescription = "Borrar capítulo", tint = MaterialTheme.colorScheme.error)
                                        }
                                    }
                                }
                            }

                            if (hiddenBaseIds.isNotEmpty()) {
                                item {
                                    ThemedMiniBannerHeader(
                                        icon = Icons.Filled.Restore,
                                        title = "Capítulos base ocultados (${hiddenBaseIds.size})",
                                        accentColor = palette.primary
                                    )
                                }
                                items(hiddenBaseIds.toList(), key = { "hidden_$it" }) { hiddenId ->
                                    Card(
                                        shape = RoundedCornerShape(16.dp),
                                        colors = CardDefaults.cardColors(containerColor = palette.surface),
                                        border = BorderStroke(1.dp, palette.border)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(hiddenId, style = MaterialTheme.typography.bodyMedium, color = palette.textPrimary)
                                            OutlinedButton(onClick = { onRestoreHiddenEpisode(hiddenId) }, modifier = Modifier.heightIn(min = 48.dp)) {
                                                Text("Restaurar")
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item {
                            AssetGuideCard(
                                title = "1. Carpeta de NPCs Extra (data/npcs/)",
                                body = "Abre app/src/main/java/com/example/ronniepad/data/npcs/ExtraNpcsCatalog.kt para añadir nuevos NPCs con su avatarRes, vnSpriteRes, bio y pedidos opcionales sin tocar nada más."
                            )
                        }
                        item {
                            AssetGuideCard(
                                title = "2. Imágenes PNG / WEBP / JPG",
                                body = "Coloca todos tus archivos nuevos en app/src/main/res/drawable/ usando solo minúsculas, números y guión bajo (ej: sprite_ronnie_invierno.png)."
                            )
                        }
                        item {
                            AssetGuideCard(
                                title = "3. Ropa, Skins y Muebles",
                                body = "En CustomizationCatalog.kt cambia `spriteRes = null` por `spriteRes = R.drawable.tu_archivo` en prendas, outfits de Ronnie o ropa de chicos."
                            )
                        }
                        item {
                            AssetGuideCard(
                                title = "4. Pedidos y Capítulos",
                                body = "Para chats en Pedidos con Amor usa OrdersChatCatalog.kt o ExtraNpcsCatalog.kt. Tus capítulos de Studio pueden copiarse desde JSON a StoriesCatalog.kt."
                            )
                        }
                        item {
                            AssetGuideCard(
                                title = "5. Sección Máster de Colores",
                                body = "Abre ui/theme/CharacterMasterColors.kt para editar en un solo lugar `boyBaseColorsHex` (los 6 chicos) y `npcBaseColorsHex` (Mika, Elliot, Clara, Sora, Noel y cualquier NPC/extra nuevo)."
                            )
                        }
                    }
                }
            }
        }
    }

    if (showExportDialog) {
        AlertDialog(
            onDismissRequest = { showExportDialog = false },
            title = { Text("Exportar capítulos (JSON)") },
            text = { Text(text = exportJsonText.ifBlank { "[]" }.take(1400), style = MaterialTheme.typography.bodySmall) },
            confirmButton = {
                Button(onClick = { clipboard.setText(AnnotatedString(exportJsonText)); showExportDialog = false }) { Text("Copiar JSON") }
            },
            dismissButton = { TextButton(onClick = { showExportDialog = false }) { Text("Cerrar") } }
        )
    }
}

@Composable
private fun AssetGuideCard(title: String, body: String) {
    val palette = LocalRonniepadPalette.current
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = palette.surface),
        border = BorderStroke(1.dp, palette.border)
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Filled.FolderOpen, contentDescription = null, tint = palette.primary, modifier = Modifier.size(18.dp))
                Text(title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = palette.primary)
            }
            Text(body, style = MaterialTheme.typography.bodySmall, color = palette.textPrimary)
        }
    }
}

private fun resolvePreviewDrawable(avatarType: String, characterId: String, exprId: String): Int? = when (avatarType) {
    "none" -> null
    "npc" -> CompanionsCatalog.npcById(characterId)?.let { it.vnSpriteRes ?: it.avatarRes } ?: R.drawable.img_npc_mika
    "ronnie" -> when (exprId) {
        "happy" -> R.drawable.img_expr_happy
        "shy" -> R.drawable.img_expr_shy
        "surprised" -> R.drawable.img_expr_surprised
        else -> CustomizationCatalog.ronnieSkinById(characterId).portraitRes
    }
    else -> {
        val boy = CompanionsCatalog.byId(characterId)
        if (exprId == "happy") boy.happyRes else boy.vnPortraitRes
    }
}

private fun parseEpisodeToFrames(ep: StoryEpisodeDef?, defaultBoyId: String): List<VnSceneFrame> {
    if (ep == null) {
        val boyName = CompanionsCatalog.byId(defaultBoyId).name
        return listOf(
            VnSceneFrame("dialogue", "boy", defaultBoyId, "", "neutral", boyName, "No pensé encontrarte despierta a esta hora, Ronnie."),
            VnSceneFrame("narration", "none", "", "", "neutral", "", "La habitación se ilumina con una luz tibia de atardecer.")
        )
    }
    val replyNodeIds = ep.nodes.flatMap { it.choices }.map { it.nextNodeId }.toSet()
    val nodeById = ep.nodes.associateBy { it.id }
    val parsed = ep.nodes.filter { it.id !in replyNodeIds }.map { n ->
        val inferredType = if (n.choices.isNotEmpty()) "choice" else n.frameType
        val inferredAvatar = when (n.speakerAvatarType) {
            "boy", "ronnie", "npc", "none" -> n.speakerAvatarType
            else -> when {
                inferredType == "narration" -> "none"
                n.speaker.contains("Ronnie", ignoreCase = true) -> "ronnie"
                CompanionsCatalog.npcs.any { it.name.equals(n.speaker, ignoreCase = true) } -> "npc"
                else -> "boy"
            }
        }
        val inferredCharId = n.characterId.ifBlank {
            when (inferredAvatar) {
                "boy" -> defaultBoyId
                "ronnie" -> CustomizationCatalog.ronnieSkins.first().id
                "npc" -> CompanionsCatalog.npcs.firstOrNull { it.name.equals(n.speaker, ignoreCase = true) }?.id ?: CompanionsCatalog.npcs.first().id
                else -> ""
            }
        }
        val choicesDraft = n.choices.map { c ->
            val reply = nodeById[c.nextNodeId]
            VnChoiceDraft(
                label = c.label,
                replySpeaker = reply?.speaker ?: CompanionsCatalog.byId(defaultBoyId).name,
                replyText = reply?.text ?: "Gracias por elegir eso ♡",
                affinityDelta = c.affinityDelta
            )
        }
        VnSceneFrame(
            frameType = inferredType,
            avatarType = inferredAvatar,
            characterId = inferredCharId,
            outfitId = n.outfitId,
            expressionId = n.expressionId.ifBlank { if (n.useHappyPortrait) "happy" else "neutral" },
            speakerLabel = if (inferredType == "narration") "" else n.speaker,
            text = n.text,
            choices = choicesDraft
        )
    }
    return parsed.ifEmpty {
        listOf(VnSceneFrame("narration", "none", "", "", "neutral", "", ep.subtitle))
    }
}

private fun buildClassicVnNodes(frames: List<VnSceneFrame>, fallbackBoyName: String): List<StoryNodeDef> {
    if (frames.isEmpty()) {
        return listOf(
            StoryNodeDef(id = "n_0", speaker = fallbackBoyName, text = "Una escena especial ♡", nextNodeId = null)
        )
    }
    val nodes = mutableListOf<StoryNodeDef>()
    frames.forEachIndexed { idx, frame ->
        val nodeId = "n_$idx"
        val nextMainId = if (idx < frames.lastIndex) "n_${idx + 1}" else null
        if (frame.frameType == "choice" && frame.choices.isNotEmpty()) {
            val choiceDefs = frame.choices.mapIndexed { cIdx, c ->
                val replyId = "n_${idx}_r_$cIdx"
                nodes.add(
                    StoryNodeDef(
                        id = replyId,
                        speaker = c.replySpeaker.ifBlank { fallbackBoyName },
                        text = c.replyText,
                        useHappyPortrait = true,
                        nextNodeId = nextMainId,
                        frameType = "dialogue",
                        speakerAvatarType = frame.avatarType,
                        characterId = frame.characterId,
                        outfitId = frame.outfitId,
                        expressionId = "happy"
                    )
                )
                StoryChoiceDef(
                    id = "c_${idx}_$cIdx",
                    label = c.label,
                    nextNodeId = replyId,
                    affinityDelta = c.affinityDelta
                )
            }
            nodes.add(
                StoryNodeDef(
                    id = nodeId,
                    speaker = frame.speakerLabel.ifBlank { fallbackBoyName },
                    text = frame.text,
                    useHappyPortrait = frame.expressionId == "happy",
                    choices = choiceDefs,
                    nextNodeId = null,
                    frameType = "choice",
                    speakerAvatarType = frame.avatarType,
                    characterId = frame.characterId,
                    outfitId = frame.outfitId,
                    expressionId = frame.expressionId
                )
            )
        } else {
            nodes.add(
                StoryNodeDef(
                    id = nodeId,
                    speaker = if (frame.frameType == "narration") "" else frame.speakerLabel.ifBlank { fallbackBoyName },
                    text = frame.text,
                    useHappyPortrait = frame.expressionId == "happy",
                    choices = emptyList(),
                    nextNodeId = nextMainId,
                    frameType = frame.frameType,
                    speakerAvatarType = frame.avatarType,
                    characterId = frame.characterId,
                    outfitId = frame.outfitId,
                    expressionId = frame.expressionId
                )
            )
        }
    }
    return nodes
}
