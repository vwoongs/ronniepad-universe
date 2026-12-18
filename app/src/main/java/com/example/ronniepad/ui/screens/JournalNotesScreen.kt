package com.example.ronniepad.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.graphics.toArgb
import com.example.ronniepad.data.local.JournalEntryExtras
import com.example.ronniepad.data.local.JournalExtrasStore
import com.example.ronniepad.data.local.JournalStickerCatalog
import com.example.ronniepad.data.local.ProfileMediaStorage
import com.example.ronniepad.model.PlayerNoteDoc
import com.example.ronniepad.ui.components.AdvancedColorPickerDialog
import com.example.ronniepad.ui.components.RonniepadActionButton
import com.example.ronniepad.ui.components.RonniepadPatternBackground
import com.example.ronniepad.ui.components.RonniepadSoftPillButton
import com.example.ronniepad.ui.theme.LocalRonniepadPalette

@Composable
fun JournalNotesSubScreen(
    notes: List<PlayerNoteDoc>,
    onBack: () -> Unit,
    onAddNote: (String, String, (String) -> Unit) -> Unit,
    onTogglePin: (PlayerNoteDoc) -> Unit,
    onDeleteNote: (String) -> Unit
) {
    val palette = LocalRonniepadPalette.current
    val context = LocalContext.current
    val appContext = context.applicationContext
    val extrasStore = remember(appContext) { JournalExtrasStore(appContext) }
    val extrasMap by extrasStore.extrasByNoteId.collectAsStateWithLifecycle()
    val extrasSyncRev by com.example.ronniepad.data.firebase.RonniepadCloudSyncSignals.journalExtrasRevision.collectAsStateWithLifecycle()
    LaunchedEffect(extrasSyncRev) { if (extrasSyncRev > 0L) extrasStore.reloadFromDisk() }

    var editorExpanded by remember(notes.isEmpty()) { mutableStateOf(true) }
    var editorAdvancedMode by remember { mutableStateOf(false) }
    var styleOptionsExpanded by remember { mutableStateOf(false) }
    var showPreview by remember { mutableStateOf(false) }

    var title by remember { mutableStateOf("") }
    var subtitle by remember { mutableStateOf("") }
    var contentField by remember { mutableStateOf(TextFieldValue("")) }
    var selectedStickers by remember { mutableStateOf<List<String>>(emptyList()) }
    var imageFileName by remember { mutableStateOf("") }

    var draftThemeId by remember { mutableStateOf("default") }
    var draftBgType by remember { mutableStateOf("theme") }
    var draftBgColorArgb by remember { mutableLongStateOf(0xFFFFFFFFL) }
    var draftBgImageFile by remember { mutableStateOf("") }
    var draftTextColorArgb by remember { mutableLongStateOf(0L) }
    var draftTitleColorArgb by remember { mutableLongStateOf(0L) }

    var stylingNote by remember { mutableStateOf<PlayerNoteDoc?>(null) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val saved = ProfileMediaStorage.copyPickerUriToInternal(context, uri, "journal")
            if (saved != null) imageFileName = saved
        }
    }

    val draftBgPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val saved = ProfileMediaStorage.copyPickerUriToInternal(context, uri, "journal_bg")
            if (saved != null) {
                draftBgType = "image"
                draftBgImageFile = saved
            }
        }
    }

    RonniepadPatternBackground {
        Column(modifier = Modifier.fillMaxSize()) {
            MoreHeader("Diario & Notas ♡", onBack)

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 700.dp)
                            .testTag("journal_editor_card"),
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = palette.surface),
                        border = BorderStroke(1.dp, palette.primary.copy(alpha = 0.35f))
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { editorExpanded = !editorExpanded }
                                    .padding(horizontal = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.EditNote,
                                        contentDescription = null,
                                        tint = palette.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = when {
                                            !editorExpanded -> "Escribir nueva entrada ♡"
                                            editorAdvancedMode -> "Editor avanzado (BBCode y estilo)"
                                            else -> "Editor simple ♡"
                                        },
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = palette.primary
                                    )
                                }
                                Icon(
                                    imageVector = if (editorExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                    contentDescription = if (editorExpanded) "Plegar editor" else "Abrir editor",
                                    tint = palette.primary
                                )
                            }

                            AnimatedVisibility(visible = editorExpanded) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        FilterChip(
                                            selected = !editorAdvancedMode,
                                            onClick = { editorAdvancedMode = false },
                                            label = { Text("Modo Simple", textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = palette.primary.copy(alpha = 0.16f),
                                                selectedLabelColor = palette.primary
                                            ),
                                            modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("journal_mode_simple")
                                        )
                                        FilterChip(
                                            selected = editorAdvancedMode,
                                            onClick = { editorAdvancedMode = true },
                                            label = { Text("Modo Avanzado", textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = palette.primary.copy(alpha = 0.16f),
                                                selectedLabelColor = palette.primary
                                            ),
                                            modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("journal_mode_advanced")
                                        )
                                    }

                                    if (editorAdvancedMode) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            OutlinedTextField(
                                                value = title,
                                                onValueChange = { title = it },
                                                label = { Text("Título") },
                                                singleLine = true,
                                                modifier = Modifier.weight(1f).testTag("note_title_input")
                                            )
                                            OutlinedTextField(
                                                value = subtitle,
                                                onValueChange = { subtitle = it },
                                                label = { Text("Subtítulo") },
                                                singleLine = true,
                                                modifier = Modifier.weight(1f).testTag("note_subtitle_input")
                                            )
                                        }

                                        Text(
                                            text = "Formato BBCode:",
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = palette.primary
                                        )
                                        BbCodeFormattingToolbar(
                                            value = contentField,
                                            onValueChange = { contentField = it }
                                        )

                                        OutlinedTextField(
                                            value = contentField,
                                            onValueChange = { contentField = it },
                                            label = { Text("Escribe tu entrada (usa BBCode [b], [i], [color=...])") },
                                            minLines = 3,
                                            maxLines = 6,
                                            modifier = Modifier.fillMaxWidth().testTag("note_content_input")
                                        )

                                        // Theme, background & text color collapsible toggle
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            FilterChip(
                                                selected = styleOptionsExpanded,
                                                onClick = { styleOptionsExpanded = !styleOptionsExpanded },
                                                leadingIcon = { Icon(Icons.Filled.Palette, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                                label = { Text("Tema y Colores") },
                                                modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("journal_toggle_style_options")
                                            )
                                            FilterChip(
                                                selected = showPreview,
                                                onClick = { showPreview = !showPreview },
                                                leadingIcon = { Icon(Icons.Filled.Visibility, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                                label = { Text("Vista previa") },
                                                modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("journal_toggle_preview")
                                            )
                                        }

                                        AnimatedVisibility(visible = styleOptionsExpanded) {
                                            JournalStylePickerPanel(
                                                themeId = draftThemeId,
                                                bgType = draftBgType,
                                                bgColorArgb = draftBgColorArgb,
                                                bgImageFileName = draftBgImageFile,
                                                textColorArgb = draftTextColorArgb,
                                                titleColorArgb = draftTitleColorArgb,
                                                onThemeChange = { draftThemeId = it },
                                                onBgTypeChange = { draftBgType = it },
                                                onBgColorChange = { draftBgColorArgb = it },
                                                onPickBgImage = {
                                                    draftBgPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                                },
                                                onClearBgImage = {
                                                    draftBgImageFile = ""
                                                    draftBgType = "theme"
                                                },
                                                onTextColorChange = { draftTextColorArgb = it },
                                                onTitleColorChange = { draftTitleColorArgb = it }
                                            )
                                        }

                                        if (showPreview) {
                                            Text(
                                                text = "Vista previa del post:",
                                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                                color = palette.primary
                                            )
                                            ThemedJournalEntryCard(
                                                note = PlayerNoteDoc(
                                                    id = "draft_preview",
                                                    title = title.trim().ifBlank { "Vista previa de diario ♡" },
                                                    content = contentField.text.ifBlank { "[b]Negrita[/b], [i]cursiva[/i] y [color=#D84B84]colores BBCode[/color] ♡" }
                                                ),
                                                extras = JournalEntryExtras(
                                                    subtitle = subtitle.trim(),
                                                    stickerIds = selectedStickers,
                                                    imageFileName = imageFileName,
                                                    themeId = draftThemeId,
                                                    customBgType = draftBgType,
                                                    customBgColorArgb = draftBgColorArgb,
                                                    customBgImageFileName = draftBgImageFile,
                                                    customTextColorArgb = draftTextColorArgb,
                                                    customTitleColorArgb = draftTitleColorArgb
                                                )
                                            )
                                        }

                                        Text(
                                            text = "Stickers (${selectedStickers.size}/6):",
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = palette.textSecondary
                                        )
                                        LazyRow(
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            items(JournalStickerCatalog.stickers, key = { it.id }) { st ->
                                                val active = st.id in selectedStickers
                                                Surface(
                                                    modifier = Modifier
                                                        .heightIn(min = 48.dp)
                                                        .clip(RoundedCornerShape(14.dp))
                                                        .clickable {
                                                            selectedStickers = if (active) {
                                                                selectedStickers - st.id
                                                            } else if (selectedStickers.size < 6) {
                                                                selectedStickers + st.id
                                                            } else {
                                                                selectedStickers
                                                            }
                                                        }
                                                        .testTag("journal_sticker_${st.id}"),
                                                    shape = RoundedCornerShape(14.dp),
                                                    color = if (active) palette.primary.copy(alpha = 0.2f) else palette.surfaceVariant,
                                                    border = BorderStroke(
                                                        if (active) 1.5.dp else 1.dp,
                                                        if (active) palette.primary else palette.border
                                                    )
                                                ) {
                                                    Row(
                                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                    ) {
                                                        Text(st.emoji, fontSize = 16.sp)
                                                        Text(
                                                            text = st.label,
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = if (active) palette.primary else palette.textPrimary
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    } else {
                                        OutlinedTextField(
                                            value = title,
                                            onValueChange = { title = it },
                                            label = { Text("Título (opcional)") },
                                            singleLine = true,
                                            modifier = Modifier.fillMaxWidth().testTag("note_title_input")
                                        )
                                        OutlinedTextField(
                                            value = contentField,
                                            onValueChange = { contentField = it },
                                            label = { Text("Escribe tu entrada de diario ♡") },
                                            minLines = 3,
                                            maxLines = 6,
                                            modifier = Modifier.fillMaxWidth().testTag("note_content_input")
                                        )
                                    }

                                    val draftBitmap = remember(imageFileName) {
                                        if (imageFileName.isNotBlank()) ProfileMediaStorage.loadLocalBitmap(context, imageFileName) else null
                                    }
                                    if (draftBitmap != null) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(128.dp)
                                                .clip(RoundedCornerShape(16.dp))
                                        ) {
                                            Image(
                                                bitmap = draftBitmap,
                                                contentDescription = "Foto seleccionada",
                                                modifier = Modifier.fillMaxSize(),
                                                contentScale = ContentScale.Crop
                                            )
                                            IconButton(
                                                onClick = { imageFileName = "" },
                                                modifier = Modifier
                                                    .align(Alignment.TopEnd)
                                                    .padding(4.dp)
                                                    .background(Color.Black.copy(alpha = 0.55f), CircleShape)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.Close,
                                                    contentDescription = "Quitar foto",
                                                    tint = Color.White,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        RonniepadSoftPillButton(
                                            text = if (imageFileName.isBlank()) "Agregar foto" else "Cambiar foto",
                                            icon = Icons.Filled.AddPhotoAlternate,
                                            modifier = Modifier.testTag("journal_pick_photo"),
                                            onClick = {
                                                photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                            }
                                        )
                                        RonniepadActionButton(
                                            text = "Guardar entrada",
                                            icon = Icons.Filled.Add,
                                            enabled = contentField.text.isNotBlank() || title.isNotBlank() || (editorAdvancedMode && subtitle.isNotBlank()) || imageFileName.isNotBlank(),
                                            modifier = Modifier.weight(1f).testTag("add_note_button"),
                                            cornerRadius = 16.dp,
                                            onClick = {
                                                val finalTitle = title.trim().ifBlank { "Entrada de diario ♡" }
                                                val finalContent = contentField.text.trim()
                                                val savedExtras = if (editorAdvancedMode) {
                                                    JournalEntryExtras(
                                                        subtitle = subtitle.trim(),
                                                        stickerIds = selectedStickers,
                                                        imageFileName = imageFileName,
                                                        themeId = draftThemeId,
                                                        customBgType = draftBgType,
                                                        customBgColorArgb = draftBgColorArgb,
                                                        customBgImageFileName = draftBgImageFile,
                                                        customTextColorArgb = draftTextColorArgb,
                                                        customTitleColorArgb = draftTitleColorArgb
                                                    )
                                                } else {
                                                    JournalEntryExtras(
                                                        imageFileName = imageFileName
                                                    )
                                                }
                                                onAddNote(finalTitle, finalContent) { noteId ->
                                                    if (savedExtras.hasAnyExtras()) {
                                                        extrasStore.saveExtras(noteId, savedExtras)
                                                    }
                                                }
                                                title = ""
                                                subtitle = ""
                                                contentField = TextFieldValue("")
                                                selectedStickers = emptyList()
                                                imageFileName = ""
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (notes.isEmpty()) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth().widthIn(max = 700.dp),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = palette.surface.copy(alpha = 0.9f)),
                            border = BorderStroke(1.dp, palette.border)
                        ) {
                            Text(
                                text = "Tu diario está listo para tus recuerdos, temas, BBCode, fotos y stickers ♡",
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.textSecondary,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth().padding(20.dp)
                            )
                        }
                    }
                }

                items(notes, key = { it.id }) { note ->
                    val extras = extrasMap[note.id]
                    ThemedJournalEntryCard(
                        note = note,
                        extras = extras,
                        onTogglePin = { onTogglePin(note) },
                        onEditStyle = { stylingNote = note },
                        onDelete = {
                            extrasStore.removeExtras(note.id)
                            onDeleteNote(note.id)
                        }
                    )
                }
            }
        }
    }

    val targetStyleNote = stylingNote
    if (targetStyleNote != null) {
        JournalEntryStyleModal(
            note = targetStyleNote,
            initialExtras = extrasMap[targetStyleNote.id] ?: JournalEntryExtras(),
            onDismiss = { stylingNote = null },
            onSave = { updated ->
                extrasStore.saveExtras(targetStyleNote.id, updated)
                stylingNote = null
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun JournalStylePickerPanel(
    themeId: String,
    bgType: String,
    bgColorArgb: Long,
    bgImageFileName: String,
    textColorArgb: Long,
    titleColorArgb: Long,
    onThemeChange: (String) -> Unit,
    onBgTypeChange: (String) -> Unit,
    onBgColorChange: (Long) -> Unit,
    onPickBgImage: () -> Unit,
    onClearBgImage: () -> Unit,
    onTextColorChange: (Long) -> Unit,
    onTitleColorChange: (Long) -> Unit
) {
    val palette = LocalRonniepadPalette.current
    val context = LocalContext.current
    var pickerTarget by remember { mutableStateOf<String?>(null) } // "bg", "text", "title"

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = palette.surfaceVariant.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, palette.border)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Tema / Marco del post:", style = MaterialTheme.typography.labelLarge, color = palette.primary)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(JournalThemeCatalog.themes, key = { it.id }) { t ->
                    FilterChip(
                        selected = themeId == t.id,
                        onClick = { onThemeChange(t.id) },
                        label = { Text("${t.emoji} ${t.label}") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = palette.primary.copy(alpha = 0.18f),
                            selectedLabelColor = palette.primary
                        ),
                        modifier = Modifier.heightIn(min = 48.dp).testTag("journal_theme_${t.id}")
                    )
                }
            }

            Text("Fondo del post:", style = MaterialTheme.typography.labelLarge, color = palette.primary)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("theme" to "Del tema", "color" to "Color", "image" to "Foto").forEach { (id, lbl) ->
                    FilterChip(
                        selected = bgType == id,
                        onClick = { onBgTypeChange(id) },
                        label = { Text(lbl, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()) },
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                    )
                }
            }

            if (bgType == "color") {
                val bgPresetArgbs = remember { JournalThemeCatalog.bgColorSwatches.map { it.argb }.toSet() }
                val isCustomBg = bgColorArgb != 0L && bgColorArgb !in bgPresetArgbs
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    JournalThemeCatalog.bgColorSwatches.forEach { sw ->
                        JournalSwatchChip(
                            label = sw.label,
                            color = Color(sw.argb),
                            selected = bgColorArgb == sw.argb,
                            onClick = { onBgColorChange(sw.argb) }
                        )
                    }
                    JournalSwatchChip(
                        label = "Avanzado",
                        color = if (isCustomBg) Color(bgColorArgb) else palette.primary,
                        selected = isCustomBg,
                        onClick = { pickerTarget = "bg" }
                    )
                }
            } else if (bgType == "image") {
                val bmp = remember(bgImageFileName) {
                    if (bgImageFileName.isNotBlank()) ProfileMediaStorage.loadLocalBitmap(context, bgImageFileName) else null
                }
                if (bmp != null) {
                    Image(
                        bitmap = bmp,
                        contentDescription = "Fondo seleccionado",
                        modifier = Modifier.fillMaxWidth().height(72.dp).clip(RoundedCornerShape(12.dp)),
                        contentScale = ContentScale.Crop
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = onPickBgImage, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
                        Icon(Icons.Filled.Image, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.size(6.dp))
                        Text(if (bmp == null) "Elegir fondo de galería" else "Cambiar fondo")
                    }
                    if (bmp != null) {
                        OutlinedButton(onClick = onClearBgImage, modifier = Modifier.heightIn(min = 48.dp)) {
                            Text("Quitar", color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }

            val textPresetArgbs = remember { JournalThemeCatalog.textColorSwatches.map { it.argb }.toSet() }
            val isCustomText = textColorArgb != 0L && textColorArgb !in textPresetArgbs
            val isCustomTitle = titleColorArgb != 0L && titleColorArgb !in textPresetArgbs

            Text("Color del texto:", style = MaterialTheme.typography.labelLarge, color = palette.primary)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                JournalThemeCatalog.textColorSwatches.forEach { sw ->
                    JournalSwatchChip(
                        label = sw.label,
                        color = if (sw.argb == 0L) palette.textPrimary else Color(sw.argb),
                        selected = textColorArgb == sw.argb,
                        onClick = { onTextColorChange(sw.argb) }
                    )
                }
                JournalSwatchChip(
                    label = "Avanzado",
                    color = if (isCustomText) Color(textColorArgb) else palette.primary,
                    selected = isCustomText,
                    onClick = { pickerTarget = "text" }
                )
            }

            Text("Color del título:", style = MaterialTheme.typography.labelLarge, color = palette.primary)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                JournalThemeCatalog.textColorSwatches.forEach { sw ->
                    JournalSwatchChip(
                        label = sw.label,
                        color = if (sw.argb == 0L) palette.primary else Color(sw.argb),
                        selected = titleColorArgb == sw.argb,
                        onClick = { onTitleColorChange(sw.argb) }
                    )
                }
                JournalSwatchChip(
                    label = "Avanzado",
                    color = if (isCustomTitle) Color(titleColorArgb) else palette.primary,
                    selected = isCustomTitle,
                    onClick = { pickerTarget = "title" }
                )
            }
        }
    }

    val activeTarget = pickerTarget
    if (activeTarget != null) {
        val (dialogTitle, initialColor) = when (activeTarget) {
            "bg" -> "Color avanzado de fondo" to (if (bgColorArgb != 0L) Color(bgColorArgb) else Color.White)
            "text" -> "Color avanzado del texto" to (if (textColorArgb != 0L) Color(textColorArgb) else palette.textPrimary)
            else -> "Color avanzado del título" to (if (titleColorArgb != 0L) Color(titleColorArgb) else palette.primary)
        }
        AdvancedColorPickerDialog(
            title = dialogTitle,
            initialColor = initialColor,
            onDismiss = { pickerTarget = null },
            onColorSelected = { selected ->
                val argb = selected.toArgb().toLong() and 0xFFFFFFFFL
                when (activeTarget) {
                    "bg" -> onBgColorChange(argb)
                    "text" -> onTextColorChange(argb)
                    else -> onTitleColorChange(argb)
                }
                pickerTarget = null
            }
        )
    }
}

@Composable
private fun JournalSwatchChip(
    label: String,
    color: Color,
    selected: Boolean,
    onClick: () -> Unit
) {
    val palette = LocalRonniepadPalette.current
    Surface(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = if (selected) palette.primary.copy(alpha = 0.18f) else palette.surface,
        border = BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) palette.primary else palette.border)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(14.dp)
                    .clip(CircleShape)
                    .background(color)
                    .border(1.dp, palette.border, CircleShape)
            )
            Text(label, style = MaterialTheme.typography.labelSmall, color = palette.textPrimary)
        }
    }
}

@Composable
private fun JournalEntryStyleModal(
    note: PlayerNoteDoc,
    initialExtras: JournalEntryExtras,
    onDismiss: () -> Unit,
    onSave: (JournalEntryExtras) -> Unit
) {
    val palette = LocalRonniepadPalette.current
    val context = LocalContext.current
    var themeId by remember { mutableStateOf(initialExtras.themeId) }
    var bgType by remember { mutableStateOf(initialExtras.customBgType) }
    var bgColorArgb by remember { mutableLongStateOf(if (initialExtras.customBgColorArgb != 0L) initialExtras.customBgColorArgb else 0xFFFFFFFFL) }
    var bgImageFile by remember { mutableStateOf(initialExtras.customBgImageFileName) }
    var textColorArgb by remember { mutableLongStateOf(initialExtras.customTextColorArgb) }
    var titleColorArgb by remember { mutableLongStateOf(initialExtras.customTitleColorArgb) }

    val bgPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val saved = ProfileMediaStorage.copyPickerUriToInternal(context, uri, "journal_bg")
            if (saved != null) {
                bgType = "image"
                bgImageFile = saved
            }
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = palette.surface),
            border = BorderStroke(1.dp, palette.border)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 620.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Estilo de \"${note.title}\"",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = palette.primary
                )
                JournalStylePickerPanel(
                    themeId = themeId,
                    bgType = bgType,
                    bgColorArgb = bgColorArgb,
                    bgImageFileName = bgImageFile,
                    textColorArgb = textColorArgb,
                    titleColorArgb = titleColorArgb,
                    onThemeChange = { themeId = it },
                    onBgTypeChange = { bgType = it },
                    onBgColorChange = { bgColorArgb = it },
                    onPickBgImage = {
                        bgPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    onClearBgImage = {
                        bgImageFile = ""
                        bgType = "theme"
                    },
                    onTextColorChange = { textColorArgb = it },
                    onTitleColorChange = { titleColorArgb = it }
                )
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
                        Text("Cancelar")
                    }
                    Button(
                        onClick = {
                            onSave(
                                initialExtras.copy(
                                    themeId = themeId,
                                    customBgType = bgType,
                                    customBgColorArgb = bgColorArgb,
                                    customBgImageFileName = bgImageFile,
                                    customTextColorArgb = textColorArgb,
                                    customTitleColorArgb = titleColorArgb
                                )
                            )
                        },
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                    ) {
                        Text("Aplicar")
                    }
                }
            }
        }
    }
}
