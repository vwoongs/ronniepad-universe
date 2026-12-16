package com.example.ronniepad.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Create
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Publish
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ronniepad.data.catalog.CompanionsCatalog
import com.example.ronniepad.data.local.CreatorEpisodeRecord
import com.example.ronniepad.model.StoryChoiceDef
import com.example.ronniepad.model.StoryNodeDef
import com.example.ronniepad.ui.theme.LocalRonniepadPalette
import com.example.ronniepad.ui.theme.MintSuccess

private data class DraftLine(
    val speakerRole: String, // "boy", "ronnie", "narrator"
    val text: String,
    val happyPortrait: Boolean
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StoriesCreatorStudioSubScreen(
    customEpisodes: List<CreatorEpisodeRecord>,
    exportJsonText: String,
    onPublishEpisode: (
        companionId: String,
        branchSlot: String,
        title: String,
        subtitle: String,
        unlockSpecialCoins: Int,
        requiredAffinity: Int,
        nodes: List<StoryNodeDef>
    ) -> Unit,
    onDeleteEpisode: (String) -> Unit,
    onBack: () -> Unit
) {
    val palette = LocalRonniepadPalette.current
    val clipboard = LocalClipboardManager.current
    var tabIndex by remember { mutableIntStateOf(0) }
    val tabs = listOf("Escribir Capítulo", "Publicados (${customEpisodes.size})", "Guía Assets")

    var selectedCompanionId by remember { mutableStateOf("jasper") }
    var branchSlot by remember { mutableStateOf("branch_a") }
    var title by remember { mutableStateOf("") }
    var subtitle by remember { mutableStateOf("") }
    var coinCostText by remember { mutableStateOf("60") }
    var minAffinityText by remember { mutableStateOf("1") }

    val draftLines = remember {
        mutableStateListOf(
            DraftLine("boy", "No pensé encontrarte despierta a esta hora, Ronnie.", false),
            DraftLine("ronnie", "Estaba esperando para mostrarte algo especial.", false)
        )
    }
    var newLineSpeaker by remember { mutableStateOf("boy") }
    var newLineText by remember { mutableStateOf("") }
    var newLineHappy by remember { mutableStateOf(false) }

    var includeChoices by remember { mutableStateOf(true) }
    var choiceAText by remember { mutableStateOf("\"Quédate conmigo un momento más\"") }
    var choiceAReply by remember { mutableStateOf("...Solo por ti me quedo todo el tiempo que quieras.") }
    var choiceBText by remember { mutableStateOf("\"Te preparé algo dulce\"") }
    var choiceBReply by remember { mutableStateOf("¿Lo hiciste tú? Entonces es mi favorito desde ahora.") }
    var showExportDialog by remember { mutableStateOf(false) }
    var publishedBanner by remember { mutableStateOf(false) }

    val comp = CompanionsCatalog.byId(selectedCompanionId)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("creator_studio_back")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver a Stories", tint = palette.textPrimary)
                }
                Column {
                    Text(
                        text = "Studio Creadora (Admin)",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = palette.textPrimary
                    )
                    Text(
                        text = "Publica capítulos estilo Wattpad en tus rutas",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.textSecondary
                    )
                }
            }
            OutlinedButton(
                onClick = { showExportDialog = true },
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Icon(Icons.Filled.Code, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("JSON")
            }
        }

        TabRow(selectedTabIndex = tabIndex, containerColor = palette.surface) {
            tabs.forEachIndexed { idx, label ->
                Tab(
                    selected = tabIndex == idx,
                    onClick = { tabIndex = idx },
                    text = { Text(label, maxLines = 1) }
                )
            }
        }

        when (tabIndex) {
            0 -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (publishedBanner) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MintSuccess.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, MintSuccess),
                                modifier = Modifier.fillMaxWidth().widthIn(max = 700.dp)
                            ) {
                                Text(
                                    text = "Capítulo publicado en el árbol de ${comp.name}. Ya puedes leerlo en Stories.",
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                    color = MintSuccess,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }
                    }

                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth().widthIn(max = 700.dp),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = palette.surface),
                            border = BorderStroke(1.dp, palette.border)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("1. Ruta y ubicación en el árbol", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = palette.primary)
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    CompanionsCatalog.companions.forEach { c ->
                                        FilterChip(
                                            selected = selectedCompanionId == c.id,
                                            onClick = { selectedCompanionId = c.id },
                                            label = { Text(c.name) },
                                            modifier = Modifier.heightIn(min = 48.dp)
                                        )
                                    }
                                }
                                Text("Rama del árbol:", style = MaterialTheme.typography.labelLarge, color = palette.textPrimary)
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    listOf(
                                        "main" to "Troncal",
                                        "branch_a" to "Rama A (Gratis)",
                                        "branch_b" to "Rama B (${comp.currencyName})",
                                        "finale" to "Especial Final"
                                    ).forEach { (slot, label) ->
                                        FilterChip(
                                            selected = branchSlot == slot,
                                            onClick = { branchSlot = slot },
                                            label = { Text(label) },
                                            modifier = Modifier.heightIn(min = 48.dp)
                                        )
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    if (branchSlot == "branch_b") {
                                        OutlinedTextField(
                                            value = coinCostText,
                                            onValueChange = { coinCostText = it.filter { ch -> ch.isDigit() }.take(4) },
                                            label = { Text("Costo (${comp.currencyName})") },
                                            singleLine = true,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    OutlinedTextField(
                                        value = minAffinityText,
                                        onValueChange = { minAffinityText = it.filter { ch -> ch.isDigit() }.take(2) },
                                        label = { Text("Afinidad mín.") },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }

                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth().widthIn(max = 700.dp),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = palette.surface),
                            border = BorderStroke(1.dp, palette.border)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("2. Título y sinopsis (estilo Wattpad)", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = palette.primary)
                                OutlinedTextField(
                                    value = title,
                                    onValueChange = { title = it },
                                    label = { Text("Título del capítulo (ej. Cap. 04 · Bajo la lluvia)") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().testTag("studio_chapter_title")
                                )
                                OutlinedTextField(
                                    value = subtitle,
                                    onValueChange = { subtitle = it },
                                    label = { Text("Subtítulo o descripción corta") },
                                    modifier = Modifier.fillMaxWidth().testTag("studio_chapter_subtitle")
                                )
                            }
                        }
                    }

                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth().widthIn(max = 700.dp),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = palette.surface),
                            border = BorderStroke(1.dp, palette.border)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("3. Guion de escenas (${draftLines.size} líneas)", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = palette.primary)
                                draftLines.forEachIndexed { idx, line ->
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = palette.surfaceVariant,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(10.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                val who = when (line.speakerRole) {
                                                    "boy" -> comp.name
                                                    "ronnie" -> "Ronnie"
                                                    else -> "Narradora"
                                                }
                                                Text(
                                                    text = "${idx + 1}. $who${if (line.happyPortrait) " (Feliz)" else ""}",
                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                    color = palette.primary
                                                )
                                                Text(line.text, style = MaterialTheme.typography.bodySmall, color = palette.textPrimary)
                                            }
                                            IconButton(
                                                onClick = { if (draftLines.size > 1) draftLines.removeAt(idx) }
                                            ) {
                                                Icon(Icons.Filled.Delete, contentDescription = "Eliminar línea", tint = MaterialTheme.colorScheme.error)
                                            }
                                        }
                                    }
                                }

                                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    listOf("boy" to comp.name, "ronnie" to "Ronnie", "narrator" to "Narradora").forEach { (r, l) ->
                                        FilterChip(
                                            selected = newLineSpeaker == r,
                                            onClick = { newLineSpeaker = r },
                                            label = { Text(l) },
                                            modifier = Modifier.heightIn(min = 48.dp)
                                        )
                                    }
                                }
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                    Text("Usar expresión feliz del chico", style = MaterialTheme.typography.labelMedium, color = palette.textPrimary)
                                    Switch(checked = newLineHappy, onCheckedChange = { newLineHappy = it })
                                }
                                OutlinedTextField(
                                    value = newLineText,
                                    onValueChange = { newLineText = it },
                                    label = { Text("Escribe la siguiente línea de diálogo...") },
                                    modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedButton(
                                    onClick = {
                                        if (newLineText.isNotBlank()) {
                                            draftLines.add(DraftLine(newLineSpeaker, newLineText.trim(), newLineHappy))
                                            newLineText = ""
                                        }
                                    },
                                    enabled = newLineText.isNotBlank(),
                                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                                ) {
                                    Icon(Icons.Filled.Add, contentDescription = null)
                                    Spacer(Modifier.width(6.dp))
                                    Text("Agregar línea a la escena")
                                }
                            }
                        }
                    }

                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth().widthIn(max = 700.dp),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = palette.surface),
                            border = BorderStroke(1.dp, palette.border)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("4. Decisiones finales (opcional)", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = palette.primary)
                                    Switch(checked = includeChoices, onCheckedChange = { includeChoices = it })
                                }
                                if (includeChoices) {
                                    OutlinedTextField(value = choiceAText, onValueChange = { choiceAText = it }, label = { Text("Opción A (+20 afinidad)") }, modifier = Modifier.fillMaxWidth())
                                    OutlinedTextField(value = choiceAReply, onValueChange = { choiceAReply = it }, label = { Text("Respuesta a Opción A") }, modifier = Modifier.fillMaxWidth())
                                    OutlinedTextField(value = choiceBText, onValueChange = { choiceBText = it }, label = { Text("Opción B (+30 afinidad)") }, modifier = Modifier.fillMaxWidth())
                                    OutlinedTextField(value = choiceBReply, onValueChange = { choiceBReply = it }, label = { Text("Respuesta a Opción B") }, modifier = Modifier.fillMaxWidth())
                                }
                                Button(
                                    onClick = {
                                        val builtNodes = buildStudioNodes(
                                            boyName = comp.name,
                                            lines = draftLines.toList(),
                                            includeChoices = includeChoices,
                                            choiceAText = choiceAText,
                                            choiceAReply = choiceAReply,
                                            choiceBText = choiceBText,
                                            choiceBReply = choiceBReply
                                        )
                                        onPublishEpisode(
                                            selectedCompanionId,
                                            branchSlot,
                                            title.ifBlank { "Capítulo de ${comp.name}" },
                                            subtitle.ifBlank { "Escrito en Studio Creadora" },
                                            coinCostText.toIntOrNull() ?: 60,
                                            minAffinityText.toIntOrNull() ?: 1,
                                            builtNodes
                                        )
                                        title = ""
                                        subtitle = ""
                                        publishedBanner = true
                                    },
                                    modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp).testTag("studio_publish_button"),
                                    shape = RoundedCornerShape(16.dp)
                                ) {
                                    Icon(Icons.Filled.Publish, contentDescription = null)
                                    Spacer(Modifier.width(8.dp))
                                    Text("Publicar capítulo en árbol")
                                }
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
                    if (customEpisodes.isEmpty()) {
                        item {
                            Card(
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = palette.surface),
                                border = BorderStroke(1.dp, palette.border)
                            ) {
                                Column(modifier = Modifier.fillMaxWidth().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Icon(Icons.Filled.Create, contentDescription = null, tint = palette.primary, modifier = Modifier.size(32.dp))
                                    Text("Aún no has publicado capítulos desde Studio.", style = MaterialTheme.typography.titleSmall, color = palette.textPrimary)
                                    Text("Ve a la pestaña 'Escribir Capítulo' para crear tu primera historia interactiva.", style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                                }
                            }
                        }
                    } else {
                        items(customEpisodes, key = { it.episode.id }) { rec ->
                            val boy = CompanionsCatalog.byId(rec.companionId)
                            Card(
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = palette.surface),
                                border = BorderStroke(1.dp, boy.signatureColor.copy(alpha = 0.5f))
                            ) {
                                Row(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("${boy.name} • ${rec.branchSlot}", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = boy.signatureColor)
                                        Text(rec.episode.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = palette.textPrimary)
                                        Text("${rec.episode.nodes.size} escenas • ${rec.episode.subtitle}", style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                                    }
                                    IconButton(onClick = { onDeleteEpisode(rec.episode.id) }) {
                                        Icon(Icons.Filled.Delete, contentDescription = "Borrar capítulo", tint = MaterialTheme.colorScheme.error)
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
                            title = "1. Dónde poner tus imágenes (PNG / WEBP / JPG)",
                            body = "Coloca todos tus archivos nuevos dentro de app/src/main/res/drawable/. Usa únicamente minúsculas, números y guión bajo (ej: sprite_ronnie_invierno.png, mueble_sillon_lila.png)."
                        )
                    }
                    item {
                        AssetGuideCard(
                            title = "2. Cómo conectar sprites y muebles sin romper nada",
                            body = "En CustomizationCatalog.kt ya tienes campos `spriteRes` listos en cada prenda, conjunto, ropa de chico, mueble y sticker. Cambia `spriteRes = null` por `spriteRes = R.drawable.tu_archivo` o agrega nuevas líneas a las listas."
                        )
                    }
                    item {
                        AssetGuideCard(
                            title = "3. Skins de Ronnie, NPCs y Fondos",
                            body = "En CustomizationCatalog.ronnieSkins cambias los retratos/avatares de las 3 skins. En CompanionsCatalog.companions / npcs actualizas retratos y CGs de cada chico o NPC."
                        )
                    }
                    item {
                        AssetGuideCard(
                            title = "4. Pedidos y Capítulos",
                            body = "Para nuevos mensajes de Pedidos con Amor agrega entradas a OrdersChatCatalog.templates. Para capítulos permanentes puedes copiar tu JSON de Studio al archivo StoriesCatalog.kt."
                        )
                    }
                }
            }
        }
    }

    if (showExportDialog) {
        AlertDialog(
            onDismissRequest = { showExportDialog = false },
            title = { Text("Exportar capítulos (JSON)") },
            text = {
                Text(
                    text = exportJsonText.ifBlank { "[]" }.take(1400),
                    style = MaterialTheme.typography.bodySmall
                )
            },
            confirmButton = {
                Button(onClick = {
                    clipboard.setText(AnnotatedString(exportJsonText))
                    showExportDialog = false
                }) {
                    Text("Copiar JSON")
                }
            },
            dismissButton = {
                TextButton(onClick = { showExportDialog = false }) { Text("Cerrar") }
            }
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

private fun buildStudioNodes(
    boyName: String,
    lines: List<DraftLine>,
    includeChoices: Boolean,
    choiceAText: String,
    choiceAReply: String,
    choiceBText: String,
    choiceBReply: String
): List<StoryNodeDef> {
    val nodes = mutableListOf<StoryNodeDef>()
    lines.forEachIndexed { idx, line ->
        val isLastLine = idx == lines.lastIndex
        val speaker = when (line.speakerRole) {
            "boy" -> "$boyName ♡"
            "ronnie" -> "Ronnie"
            else -> "Narración"
        }
        val choices = if (isLastLine && includeChoices) {
            listOf(
                StoryChoiceDef("c1", choiceAText.ifBlank { "Responder con dulzura" }, "end_a", affinityDelta = 20),
                StoryChoiceDef("c2", choiceBText.ifBlank { "Compartir un detalle" }, "end_b", affinityDelta = 30)
            )
        } else {
            emptyList()
        }
        val nextId = if (!isLastLine) "n_${idx + 1}" else null
        nodes.add(
            StoryNodeDef(
                id = "n_$idx",
                speaker = speaker,
                text = line.text,
                useHappyPortrait = line.happyPortrait,
                choices = choices,
                nextNodeId = nextId
            )
        )
    }
    if (includeChoices) {
        nodes.add(
            StoryNodeDef(
                id = "end_a",
                speaker = "$boyName ♡",
                text = choiceAReply.ifBlank { "Me encanta pasar tiempo contigo, Ronnie." },
                useHappyPortrait = true,
                nextNodeId = null
            )
        )
        nodes.add(
            StoryNodeDef(
                id = "end_b",
                speaker = "$boyName ♡",
                text = choiceBReply.ifBlank { "Gracias por ese gesto tan bonito." },
                useHappyPortrait = true,
                nextNodeId = null
            )
        )
    }
    return nodes
}
