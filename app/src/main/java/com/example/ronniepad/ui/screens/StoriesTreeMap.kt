package com.example.ronniepad.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.ronniepad.data.local.CreatorEpisodeRecord
import com.example.ronniepad.model.CompanionInfo
import com.example.ronniepad.model.CompanionProgressDoc
import com.example.ronniepad.model.StoryEpisodeDef
import com.example.ronniepad.ui.components.RonniepadPatternBackground
import com.example.ronniepad.ui.components.RonniepadSectionBanner
import com.example.ronniepad.ui.theme.LocalRonniepadPalette
import com.example.ronniepad.ui.theme.MintSuccess
import com.example.ronniepad.ui.theme.effectiveColor

/**
 * Árbol / mapa visual interactivo de episodios y ramificaciones:
 * Banner del chico arriba -> Recuadro compacto de descripción -> Ramificaciones debajo.
 * Crear, editar y borrar episodios (principales y ramificaciones) está restringido al admin.
 */
@Composable
fun StoryBranchTreeMap(
    companion: CompanionInfo,
    progress: CompanionProgressDoc,
    baseEpisodes: List<StoryEpisodeDef>,
    customRecords: List<CreatorEpisodeRecord>,
    hiddenBaseIds: Set<String> = emptySet(),
    isCreatorAdmin: Boolean = false,
    onBack: () -> Unit,
    onStartEpisode: (StoryEpisodeDef) -> Unit,
    onRequestUnlockBranch: (StoryEpisodeDef) -> Unit,
    onOpenCreatorStudio: () -> Unit,
    onEditEpisode: (branchSlot: String, episode: StoryEpisodeDef) -> Unit = { _, _ -> },
    onDeleteEpisode: (episodeId: String) -> Unit = {}
) {
    val palette = LocalRonniepadPalette.current
    val companionColor = companion.effectiveColor()
    var pendingDeleteEp by remember { mutableStateOf<StoryEpisodeDef?>(null) }

    val baseIds = remember(baseEpisodes) { baseEpisodes.map { it.id }.toSet() }
    val overridesById = remember(customRecords) { customRecords.associate { it.episode.id to it.episode } }

    fun resolveBase(ep: StoryEpisodeDef?): StoryEpisodeDef? =
        ep?.takeIf { it.id !in hiddenBaseIds }?.let { overridesById[it.id] ?: it }

    val prologue = resolveBase(baseEpisodes.firstOrNull { it.id.endsWith("_prologue") })
    val ep01 = resolveBase(baseEpisodes.firstOrNull { it.id.endsWith("_ep01") })
    val branchAEps = listOfNotNull(resolveBase(baseEpisodes.firstOrNull { it.id.endsWith("_ep02a") })) +
        customRecords.filter { it.branchSlot == "branch_a" && it.episode.id !in baseIds }.map { it.episode }
    val branchBEps = listOfNotNull(resolveBase(baseEpisodes.firstOrNull { it.id.endsWith("_ep02b") })) +
        customRecords.filter { it.branchSlot == "branch_b" && it.episode.id !in baseIds }.map { it.episode }
    val extraMainEps = customRecords.filter { it.branchSlot == "main" && it.episode.id !in baseIds }.map { it.episode }
    val finaleEps = listOfNotNull(resolveBase(baseEpisodes.firstOrNull { it.isTrueRouteFinale })) +
        customRecords.filter { it.branchSlot == "finale" && it.episode.id !in baseIds }.map { it.episode }

    RonniepadPatternBackground {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 1. Header Bar with Back + Boy Name + Special Coins + Affinity
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 700.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("story_map_back")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver a Stories",
                            tint = palette.textPrimary
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${companion.name} ♡",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = palette.textPrimary
                        )
                        Text(
                            text = companion.seasonTitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = companionColor.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, companionColor.copy(alpha = 0.5f)),
                            modifier = Modifier.testTag("story_map_special_coins")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(companion.currencyEmoji, fontSize = 14.sp)
                                Text(
                                    text = "${progress.specialCoins}",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = companionColor
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = palette.surfaceVariant,
                            border = BorderStroke(1.dp, palette.border)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Filled.Favorite, contentDescription = null, tint = companionColor, modifier = Modifier.size(14.dp))
                                Text("Nv.${progress.affinityLevel}", style = MaterialTheme.typography.labelMedium, color = palette.textPrimary)
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
            }

            // 2. Banner del Chico (imagen panorámica destacada)
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 700.dp)
                        .testTag("story_boy_banner"),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = palette.surface),
                    border = BorderStroke(1.5.dp, companionColor.copy(alpha = 0.55f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(152.dp)
                    ) {
                        Image(
                            painter = painterResource(
                                id = companion.bannerRes ?: companion.trueCgRes ?: companion.portraitRes
                            ),
                            contentDescription = "Banner de ${companion.name}",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        0.3f to Color.Transparent,
                                        1.0f to Color.Black.copy(alpha = 0.62f)
                                    )
                                )
                        )
                        Row(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = companion.name,
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White
                                )
                                Text(
                                    text = companion.archetype,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = Color.White.copy(alpha = 0.9f)
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = companionColor
                            ) {
                                Text(
                                    text = "${companion.currencyEmoji} ${companion.currencyName}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            // 3. Pequeño recuadro de texto con la descripción debajo del banner
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 700.dp)
                        .testTag("story_boy_description_box"),
                    shape = RoundedCornerShape(16.dp),
                    color = palette.surface,
                    border = BorderStroke(1.dp, companionColor.copy(alpha = 0.35f)),
                    shadowElevation = 1.dp
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = companion.roleSummary,
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textPrimary
                        )
                        Text(
                            text = "${progress.completedEpisodes.size} capítulos leídos • Afinidad Nv.${progress.affinityLevel}",
                            style = MaterialTheme.typography.labelSmall,
                            color = companionColor,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
            }

            // 4. Encabezado de Ramificaciones (+ Capítulo visible SOLO para admin)
            item {
                RonniepadSectionBanner(
                    title = "Ramificaciones",
                    subtitle = if (isCreatorAdmin) "Modo Admin: puedes crear, editar o borrar capítulos" else "Sigue la historia principal y desbloquea sus rutas",
                    accentColor = companionColor,
                    modifier = Modifier.widthIn(max = 700.dp),
                    trailing = if (isCreatorAdmin) {
                        {
                            val onBanner = LocalContentColor.current
                            OutlinedButton(
                                onClick = onOpenCreatorStudio,
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("story_admin_add_chapter"),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, onBanner.copy(alpha = 0.65f)),
                                contentPadding = PaddingValues(horizontal = 10.dp)
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp), tint = onBanner)
                                Text("Capítulo", color = onBanner, textAlign = TextAlign.Center)
                            }
                        }
                    } else null
                )
                Spacer(modifier = Modifier.height(10.dp))
            }

            // Node 1: Prólogo (principal)
            if (prologue != null) {
                item(key = prologue.id) {
                    TreeTrunkNode(
                        ep = prologue,
                        companion = companion,
                        progress = progress,
                        isCreatorAdmin = isCreatorAdmin,
                        onPlay = { onStartEpisode(prologue) },
                        onUnlock = { onRequestUnlockBranch(prologue) },
                        onEdit = { onEditEpisode("main", prologue) },
                        onDelete = { pendingDeleteEp = prologue },
                        modifier = Modifier.widthIn(max = 480.dp)
                    )
                    VerticalTreeStem(color = companionColor)
                }
            }

            // Node 2: Episodio 01 (principal)
            if (ep01 != null) {
                item(key = ep01.id) {
                    TreeTrunkNode(
                        ep = ep01,
                        companion = companion,
                        progress = progress,
                        isCreatorAdmin = isCreatorAdmin,
                        onPlay = { onStartEpisode(ep01) },
                        onUnlock = { onRequestUnlockBranch(ep01) },
                        onEdit = { onEditEpisode("main", ep01) },
                        onDelete = { pendingDeleteEp = ep01 },
                        modifier = Modifier.widthIn(max = 480.dp)
                    )
                    ForkBranchConnector(color = companionColor)
                }
            }

            // Fork Row: Rama A (Left) vs Rama B (Right)
            if (branchAEps.isNotEmpty() || branchBEps.isNotEmpty()) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth().widthIn(max = 700.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            branchAEps.forEach { epA ->
                                TreeBranchCompactNode(
                                    ep = epA,
                                    companion = companion,
                                    progress = progress,
                                    isCreatorAdmin = isCreatorAdmin,
                                    onPlay = { onStartEpisode(epA) },
                                    onUnlock = { onRequestUnlockBranch(epA) },
                                    onEdit = { onEditEpisode("branch_a", epA) },
                                    onDelete = { pendingDeleteEp = epA }
                                )
                            }
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            branchBEps.forEach { epB ->
                                TreeBranchCompactNode(
                                    ep = epB,
                                    companion = companion,
                                    progress = progress,
                                    isCreatorAdmin = isCreatorAdmin,
                                    onPlay = { onStartEpisode(epB) },
                                    onUnlock = { onRequestUnlockBranch(epB) },
                                    onEdit = { onEditEpisode("branch_b", epB) },
                                    onDelete = { pendingDeleteEp = epB }
                                )
                            }
                        }
                    }
                    ConvergeBranchConnector(color = companionColor)
                }
            }

            // Extra Main Chapters from Creator Studio
            extraMainEps.forEach { epExtra ->
                item(key = epExtra.id) {
                    TreeTrunkNode(
                        ep = epExtra,
                        companion = companion,
                        progress = progress,
                        isCreatorAdmin = isCreatorAdmin,
                        onPlay = { onStartEpisode(epExtra) },
                        onUnlock = { onRequestUnlockBranch(epExtra) },
                        onEdit = { onEditEpisode("main", epExtra) },
                        onDelete = { pendingDeleteEp = epExtra },
                        modifier = Modifier.widthIn(max = 480.dp)
                    )
                    VerticalTreeStem(color = companionColor)
                }
            }

            // Finale Nodes: Ruta Verdadera
            finaleEps.forEach { finale ->
                item(key = finale.id) {
                    TreeFinaleNode(
                        ep = finale,
                        companion = companion,
                        progress = progress,
                        isCreatorAdmin = isCreatorAdmin,
                        onPlay = { onStartEpisode(finale) },
                        onUnlock = { onRequestUnlockBranch(finale) },
                        onEdit = { onEditEpisode("finale", finale) },
                        onDelete = { pendingDeleteEp = finale },
                        modifier = Modifier.widthIn(max = 520.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                }
            }
        }
    }

    val targetDelete = pendingDeleteEp
    if (targetDelete != null && isCreatorAdmin) {
        AlertDialog(
            onDismissRequest = { pendingDeleteEp = null },
            title = { Text("Eliminar capítulo") },
            text = { Text("¿Seguro que deseas borrar \"${targetDelete.title}\" del árbol de ${companion.name}? Puedes restaurar capítulos base luego desde Studio.") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteEpisode(targetDelete.id)
                        pendingDeleteEp = null
                    }
                ) {
                    Text("Borrar")
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteEp = null }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
private fun VerticalTreeStem(color: Color) {
    Canvas(modifier = Modifier.fillMaxWidth().height(24.dp)) {
        val cx = size.width / 2f
        drawLine(
            color = color.copy(alpha = 0.55f),
            start = Offset(cx, 0f),
            end = Offset(cx, size.height),
            strokeWidth = 5f
        )
        drawCircle(color = color, radius = 6f, center = Offset(cx, size.height / 2f))
    }
}

@Composable
private fun ForkBranchConnector(color: Color) {
    Canvas(modifier = Modifier.fillMaxWidth().widthIn(max = 700.dp).height(40.dp)) {
        val cx = size.width / 2f
        val leftX = size.width * 0.25f
        val rightX = size.width * 0.75f
        val stroke = Stroke(width = 5f)
        val pathLeft = Path().apply {
            moveTo(cx, 0f)
            cubicTo(cx, size.height * 0.55f, leftX, size.height * 0.45f, leftX, size.height)
        }
        val pathRight = Path().apply {
            moveTo(cx, 0f)
            cubicTo(cx, size.height * 0.55f, rightX, size.height * 0.45f, rightX, size.height)
        }
        drawPath(pathLeft, color = color.copy(alpha = 0.55f), style = stroke)
        drawPath(pathRight, color = color.copy(alpha = 0.55f), style = stroke)
        drawCircle(color = color, radius = 7f, center = Offset(cx, 4f))
    }
}

@Composable
private fun ConvergeBranchConnector(color: Color) {
    Canvas(modifier = Modifier.fillMaxWidth().widthIn(max = 700.dp).height(40.dp)) {
        val cx = size.width / 2f
        val leftX = size.width * 0.25f
        val rightX = size.width * 0.75f
        val stroke = Stroke(width = 5f)
        val pathLeft = Path().apply {
            moveTo(leftX, 0f)
            cubicTo(leftX, size.height * 0.55f, cx, size.height * 0.45f, cx, size.height)
        }
        val pathRight = Path().apply {
            moveTo(rightX, 0f)
            cubicTo(rightX, size.height * 0.55f, cx, size.height * 0.45f, cx, size.height)
        }
        drawPath(pathLeft, color = color.copy(alpha = 0.55f), style = stroke)
        drawPath(pathRight, color = color.copy(alpha = 0.55f), style = stroke)
        drawCircle(color = color, radius = 7f, center = Offset(cx, size.height - 4f))
    }
}

@Composable
private fun TreeTrunkNode(
    ep: StoryEpisodeDef,
    companion: CompanionInfo,
    progress: CompanionProgressDoc,
    isCreatorAdmin: Boolean,
    onPlay: () -> Unit,
    onUnlock: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalRonniepadPalette.current
    val companionColor = companion.effectiveColor()
    val isCompleted = ep.id in progress.completedEpisodes
    val isCoinLocked = ep.unlockSpecialCoins > 0 && ep.id !in progress.unlockedBranches
    val needsAffinity = progress.affinityLevel < ep.requiredAffinityLevel

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable {
                when {
                    isCoinLocked -> onUnlock()
                    !needsAffinity -> onPlay()
                }
            }
            .testTag("tree_node_${ep.id}"),
        shape = RoundedCornerShape(20.dp),
        color = palette.surface,
        border = BorderStroke(
            width = 1.5.dp,
            color = if (isCompleted) MintSuccess else companionColor.copy(alpha = 0.6f)
        ),
        shadowElevation = 3.dp
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = if (isCompleted) MintSuccess.copy(alpha = 0.16f) else companionColor.copy(alpha = 0.16f),
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = when {
                                isCompleted -> Icons.Filled.CheckCircle
                                isCoinLocked || needsAffinity -> Icons.Filled.Lock
                                else -> Icons.Filled.PlayArrow
                            },
                            contentDescription = null,
                            tint = if (isCompleted) MintSuccess else companionColor
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(ep.title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = palette.textPrimary)
                    Text(ep.subtitle, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary, maxLines = 2)
                    if (ep.requiredAffinityLevel > 1 && needsAffinity) {
                        Text(
                            text = if (ep.unlockSpecialCoins == 0) {
                                "Gratis • Req. Afinidad Nv.${ep.requiredAffinityLevel}"
                            } else {
                                "Req. Afinidad Nv.${ep.requiredAffinityLevel} + ${ep.unlockSpecialCoins} ${companion.currencyEmoji}"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = companionColor
                        )
                    }
                }
                when {
                    isCoinLocked -> Button(
                        onClick = onUnlock,
                        modifier = Modifier.heightIn(min = 48.dp).testTag("unlock_${ep.id}"),
                        colors = ButtonDefaults.buttonColors(containerColor = companionColor),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("${ep.unlockSpecialCoins} ${companion.currencyEmoji}", textAlign = TextAlign.Center)
                    }
                    needsAffinity -> Text(
                        text = "Nv.${ep.requiredAffinityLevel} ♡",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = companionColor,
                        textAlign = TextAlign.Center
                    )
                    else -> Button(
                        onClick = onPlay,
                        modifier = Modifier.heightIn(min = 48.dp).testTag("play_${ep.id}"),
                        colors = ButtonDefaults.buttonColors(containerColor = companionColor),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(if (isCompleted) "Releer" else "Leer", textAlign = TextAlign.Center)
                    }
                }
            }
            if (isCreatorAdmin) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onEdit, modifier = Modifier.testTag("admin_edit_${ep.id}")) {
                        Icon(Icons.Filled.Edit, contentDescription = "Editar episodio", tint = palette.primary, modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.testTag("admin_delete_${ep.id}")) {
                        Icon(Icons.Filled.Delete, contentDescription = "Borrar episodio", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun TreeBranchCompactNode(
    ep: StoryEpisodeDef,
    companion: CompanionInfo,
    progress: CompanionProgressDoc,
    isCreatorAdmin: Boolean,
    onPlay: () -> Unit,
    onUnlock: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val palette = LocalRonniepadPalette.current
    val companionColor = companion.effectiveColor()
    val isCompleted = ep.id in progress.completedEpisodes
    val isCoinLocked = ep.unlockSpecialCoins > 0 && ep.id !in progress.unlockedBranches
    val needsAffinity = progress.affinityLevel < ep.requiredAffinityLevel

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable {
                when {
                    isCoinLocked -> onUnlock()
                    !needsAffinity -> onPlay()
                }
            }
            .testTag("tree_branch_${ep.id}"),
        shape = RoundedCornerShape(18.dp),
        color = palette.surface,
        border = BorderStroke(
            width = 1.5.dp,
            color = when {
                isCompleted -> MintSuccess
                isCoinLocked -> companionColor.copy(alpha = 0.5f)
                else -> palette.primary.copy(alpha = 0.6f)
            }
        ),
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = when {
                    isCompleted -> Icons.Filled.CheckCircle
                    isCoinLocked || needsAffinity -> Icons.Filled.Lock
                    else -> Icons.Filled.PlayArrow
                },
                contentDescription = null,
                tint = if (isCompleted) MintSuccess else companionColor,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = ep.title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = palette.textPrimary,
                textAlign = TextAlign.Center
            )
            Text(
                text = ep.subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = palette.textSecondary,
                textAlign = TextAlign.Center,
                maxLines = 2
            )
            when {
                isCoinLocked -> {
                    if (needsAffinity) {
                        Text(
                            text = "Req. Af. Nv.${ep.requiredAffinityLevel} ♡",
                            style = MaterialTheme.typography.labelSmall,
                            color = companionColor,
                            textAlign = TextAlign.Center
                        )
                    }
                    Button(
                        onClick = onUnlock,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("unlock_${ep.id}"),
                        colors = ButtonDefaults.buttonColors(containerColor = companionColor),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 6.dp)
                    ) {
                        Text("${ep.unlockSpecialCoins} ${companion.currencyEmoji}", maxLines = 1, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                    }
                }
                needsAffinity -> Text(
                    text = if (ep.unlockSpecialCoins == 0) {
                        "Gratis • Requiere Nv.${ep.requiredAffinityLevel} ♡"
                    } else {
                        "Requiere Nv.${ep.requiredAffinityLevel} ♡"
                    },
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = companionColor,
                    textAlign = TextAlign.Center
                )
                else -> Button(
                    onClick = onPlay,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("play_${ep.id}"),
                    colors = ButtonDefaults.buttonColors(containerColor = companionColor),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(if (isCompleted) "Releer" else "Leer", textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                }
            }
            if (isCreatorAdmin) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    IconButton(onClick = onEdit, modifier = Modifier.testTag("admin_edit_${ep.id}")) {
                        Icon(Icons.Filled.Edit, contentDescription = "Editar rama", tint = palette.primary, modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.testTag("admin_delete_${ep.id}")) {
                        Icon(Icons.Filled.Delete, contentDescription = "Borrar rama", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun TreeFinaleNode(
    ep: StoryEpisodeDef,
    companion: CompanionInfo,
    progress: CompanionProgressDoc,
    isCreatorAdmin: Boolean,
    onPlay: () -> Unit,
    onUnlock: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalRonniepadPalette.current
    val companionColor = companion.effectiveColor()
    val isCompleted = ep.id in progress.completedEpisodes
    val isCoinLocked = ep.unlockSpecialCoins > 0 && ep.id !in progress.unlockedBranches
    val needsAffinity = progress.affinityLevel < ep.requiredAffinityLevel

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .clickable {
                when {
                    isCoinLocked -> onUnlock()
                    !needsAffinity -> onPlay()
                }
            }
            .testTag("tree_finale_${ep.id}"),
        shape = RoundedCornerShape(22.dp),
        color = palette.surfaceVariant,
        border = BorderStroke(2.dp, companionColor),
        shadowElevation = 4.dp
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = companionColor, modifier = Modifier.size(30.dp))
            Text(ep.title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = companionColor)
            Text(ep.subtitle, style = MaterialTheme.typography.bodySmall, color = palette.textPrimary, textAlign = TextAlign.Center)
            when {
                isCoinLocked -> {
                    if (needsAffinity) {
                        Surface(shape = RoundedCornerShape(12.dp), color = palette.surface) {
                            Text(
                                text = "Requiere afinidad Nv.${ep.requiredAffinityLevel} (actual: Nv.${progress.affinityLevel})",
                                style = MaterialTheme.typography.labelMedium,
                                color = palette.textSecondary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                    Button(
                        onClick = onUnlock,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("unlock_${ep.id}"),
                        colors = ButtonDefaults.buttonColors(containerColor = companionColor),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("Desbloquear (${ep.unlockSpecialCoins} ${companion.currencyEmoji})", textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                    }
                }
                needsAffinity -> {
                    Surface(shape = RoundedCornerShape(12.dp), color = palette.surface) {
                        Text(
                            text = if (ep.unlockSpecialCoins == 0) {
                                "Gratis • Requiere afinidad Nv.${ep.requiredAffinityLevel} (actual: Nv.${progress.affinityLevel})"
                            } else {
                                "Requiere afinidad Nv.${ep.requiredAffinityLevel} (actual: Nv.${progress.affinityLevel})"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.textSecondary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
                else -> {
                    Button(
                        onClick = onPlay,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("play_${ep.id}"),
                        colors = ButtonDefaults.buttonColors(containerColor = companionColor),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(
                            text = if (isCompleted) "Releer Final de Temporada ♡" else "Jugar Ruta Verdadera ♡",
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
            if (isCreatorAdmin) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    IconButton(onClick = onEdit, modifier = Modifier.testTag("admin_edit_${ep.id}")) {
                        Icon(Icons.Filled.Edit, contentDescription = "Editar final", tint = palette.primary, modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.testTag("admin_delete_${ep.id}")) {
                        Icon(Icons.Filled.Delete, contentDescription = "Borrar final", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun UnlockBranchDialog(
    episode: StoryEpisodeDef,
    companion: CompanionInfo,
    userSpecialCoins: Long,
    currentAffinityLevel: Long = 1L,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalRonniepadPalette.current
    val accent = companion.effectiveColor()
    val hasEnoughAffinity = currentAffinityLevel >= episode.requiredAffinityLevel
    val hasEnoughCoins = userSpecialCoins >= episode.unlockSpecialCoins
    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = palette.surface),
            border = BorderStroke(1.5.dp, accent)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = accent, modifier = Modifier.size(34.dp))
                Text(
                    text = "Desbloquear rama alternativa ♡",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = palette.textPrimary,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "${episode.title} — ${episode.subtitle}",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary,
                    textAlign = TextAlign.Center
                )
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = palette.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Precio: ${episode.unlockSpecialCoins} ${companion.currencyEmoji}", color = palette.textPrimary)
                            Text("Tu saldo: $userSpecialCoins ${companion.currencyEmoji}", color = accent, fontWeight = FontWeight.Bold)
                        }
                        if (episode.requiredAffinityLevel > 1) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Afinidad mín.: Nv.${episode.requiredAffinityLevel}", color = palette.textPrimary)
                                Text(
                                    text = "Actual: Nv.$currentAffinityLevel",
                                    color = if (hasEnoughAffinity) MintSuccess else MaterialTheme.colorScheme.error,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
                Text(
                    text = if (!hasEnoughAffinity) {
                        "Aumenta tu afinidad con ${companion.name} hasta Nv.${episode.requiredAffinityLevel} para poder desbloquear ♡"
                    } else {
                        "Gana ${companion.currencyName} completando pedidos de ${companion.name} en Merge ♡"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = if (!hasEnoughAffinity) MaterialTheme.colorScheme.error else palette.textSecondary,
                    textAlign = TextAlign.Center
                )
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
                        Text("Cancelar", textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                    }
                    Button(
                        onClick = onConfirm,
                        enabled = hasEnoughCoins && hasEnoughAffinity,
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("confirm_unlock_branch"),
                        colors = ButtonDefaults.buttonColors(containerColor = accent)
                    ) {
                        Text("Desbloquear", textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                    }
                }
            }
        }
    }
}
