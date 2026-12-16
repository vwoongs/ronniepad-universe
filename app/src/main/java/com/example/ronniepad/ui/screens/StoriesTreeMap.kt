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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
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
import com.example.ronniepad.ui.theme.LocalRonniepadPalette
import com.example.ronniepad.ui.theme.MintSuccess

/**
 * Árbol / mapa visual interactivo de episodios y ramificaciones (Prólogo -> Ep01 -> Rama A / Rama B -> Capítulos Extra -> Ruta Verdadera).
 */
@Composable
fun StoryBranchTreeMap(
    companion: CompanionInfo,
    progress: CompanionProgressDoc,
    baseEpisodes: List<StoryEpisodeDef>,
    customRecords: List<CreatorEpisodeRecord>,
    onBack: () -> Unit,
    onStartEpisode: (StoryEpisodeDef) -> Unit,
    onRequestUnlockBranch: (StoryEpisodeDef) -> Unit,
    onOpenCreatorStudio: () -> Unit
) {
    val palette = LocalRonniepadPalette.current
    val prologue = baseEpisodes.firstOrNull { it.id.endsWith("_prologue") }
    val ep01 = baseEpisodes.firstOrNull { it.id.endsWith("_ep01") }
    val branchAEps = listOfNotNull(baseEpisodes.firstOrNull { it.id.endsWith("_ep02a") }) +
        customRecords.filter { it.branchSlot == "branch_a" }.map { it.episode }
    val branchBEps = listOfNotNull(baseEpisodes.firstOrNull { it.id.endsWith("_ep02b") }) +
        customRecords.filter { it.branchSlot == "branch_b" }.map { it.episode }
    val extraMainEps = customRecords.filter { it.branchSlot == "main" }.map { it.episode }
    val finaleEps = listOfNotNull(baseEpisodes.firstOrNull { it.isTrueRouteFinale }) +
        customRecords.filter { it.branchSlot == "finale" }.map { it.episode }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background),
        contentPadding = PaddingValues(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header Bar with Back + Boy Name + Special Coins + Affinity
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
                        style = MaterialTheme.typography.titleLarge,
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
                        color = companion.signatureColor.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, companion.signatureColor.copy(alpha = 0.5f)),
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
                                color = companion.signatureColor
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
                            Icon(Icons.Filled.Favorite, contentDescription = null, tint = companion.signatureColor, modifier = Modifier.size(14.dp))
                            Text("Nv.${progress.affinityLevel}", style = MaterialTheme.typography.labelMedium, color = palette.textPrimary)
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
        }

        // Character Banner Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth().widthIn(max = 700.dp),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = palette.surface),
                border = BorderStroke(1.dp, companion.signatureColor.copy(alpha = 0.45f))
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(id = companion.bannerRes ?: companion.portraitRes),
                        contentDescription = companion.name,
                        modifier = Modifier.size(84.dp).clip(RoundedCornerShape(16.dp)),
                        contentScale = ContentScale.Crop
                    )
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(companion.archetype, style = MaterialTheme.typography.labelLarge, color = companion.signatureColor)
                        Text(companion.roleSummary, style = MaterialTheme.typography.bodySmall, color = palette.textPrimary)
                        Text(
                            text = "Moneda de ruta: ${companion.currencyEmoji} ${companion.currencyName}",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.textSecondary
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
        }

        // Tree Title + Studio Shortcut
        item {
            Row(
                modifier = Modifier.fillMaxWidth().widthIn(max = 700.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Mapa de Historia y Ramificaciones",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = palette.primary
                )
                OutlinedButton(
                    onClick = onOpenCreatorStudio,
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("+ Capítulo")
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        // Node 1: Prólogo
        if (prologue != null) {
            item {
                TreeTrunkNode(
                    ep = prologue,
                    companion = companion,
                    progress = progress,
                    onPlay = { onStartEpisode(prologue) },
                    onUnlock = { onRequestUnlockBranch(prologue) },
                    modifier = Modifier.widthIn(max = 460.dp)
                )
                VerticalTreeStem(color = companion.signatureColor)
            }
        }

        // Node 2: Episodio 01
        if (ep01 != null) {
            item {
                TreeTrunkNode(
                    ep = ep01,
                    companion = companion,
                    progress = progress,
                    onPlay = { onStartEpisode(ep01) },
                    onUnlock = { onRequestUnlockBranch(ep01) },
                    modifier = Modifier.widthIn(max = 460.dp)
                )
                ForkBranchConnector(color = companion.signatureColor)
            }
        }

        // Fork Row: Rama A (Left) vs Rama B (Right)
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
                            onPlay = { onStartEpisode(epA) },
                            onUnlock = { onRequestUnlockBranch(epA) }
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
                            onPlay = { onStartEpisode(epB) },
                            onUnlock = { onRequestUnlockBranch(epB) }
                        )
                    }
                }
            }
            ConvergeBranchConnector(color = companion.signatureColor)
        }

        // Extra Main Chapters from Creator Studio
        extraMainEps.forEach { epExtra ->
            item(key = epExtra.id) {
                TreeTrunkNode(
                    ep = epExtra,
                    companion = companion,
                    progress = progress,
                    onPlay = { onStartEpisode(epExtra) },
                    onUnlock = { onRequestUnlockBranch(epExtra) },
                    modifier = Modifier.widthIn(max = 460.dp)
                )
                VerticalTreeStem(color = companion.signatureColor)
            }
        }

        // Finale Nodes: Ruta Verdadera
        finaleEps.forEach { finale ->
            item(key = finale.id) {
                TreeFinaleNode(
                    ep = finale,
                    companion = companion,
                    progress = progress,
                    onPlay = { onStartEpisode(finale) },
                    modifier = Modifier.widthIn(max = 520.dp)
                )
                Spacer(modifier = Modifier.height(10.dp))
            }
        }
    }
}

@Composable
private fun VerticalTreeStem(color: Color) {
    Canvas(modifier = Modifier.fillMaxWidth().height(26.dp)) {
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
    Canvas(modifier = Modifier.fillMaxWidth().widthIn(max = 700.dp).height(42.dp)) {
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
    Canvas(modifier = Modifier.fillMaxWidth().widthIn(max = 700.dp).height(42.dp)) {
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
    onPlay: () -> Unit,
    onUnlock: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalRonniepadPalette.current
    val isCompleted = ep.id in progress.completedEpisodes
    val isBranchLocked = ep.isBranchB && ep.id !in progress.unlockedBranches
    val needsAffinity = progress.affinityLevel < ep.requiredAffinityLevel

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable {
                when {
                    isBranchLocked -> onUnlock()
                    !needsAffinity -> onPlay()
                }
            }
            .testTag("tree_node_${ep.id}"),
        shape = RoundedCornerShape(20.dp),
        color = palette.surface,
        border = BorderStroke(
            width = 1.5.dp,
            color = if (isCompleted) MintSuccess else companion.signatureColor.copy(alpha = 0.6f)
        ),
        shadowElevation = 3.dp
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = if (isCompleted) MintSuccess.copy(alpha = 0.16f) else companion.signatureColor.copy(alpha = 0.16f),
                modifier = Modifier.size(42.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = when {
                            isCompleted -> Icons.Filled.CheckCircle
                            isBranchLocked || needsAffinity -> Icons.Filled.Lock
                            else -> Icons.Filled.PlayArrow
                        },
                        contentDescription = null,
                        tint = if (isCompleted) MintSuccess else companion.signatureColor
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(ep.title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = palette.textPrimary)
                Text(ep.subtitle, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary, maxLines = 2)
            }
            when {
                isBranchLocked -> Button(
                    onClick = onUnlock,
                    modifier = Modifier.heightIn(min = 48.dp).testTag("unlock_${ep.id}"),
                    colors = ButtonDefaults.buttonColors(containerColor = companion.signatureColor),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("${ep.unlockSpecialCoins} ${companion.currencyEmoji}")
                }
                needsAffinity -> Text("Nv.${ep.requiredAffinityLevel} ♡", style = MaterialTheme.typography.labelMedium, color = palette.textSecondary)
                else -> Button(
                    onClick = onPlay,
                    modifier = Modifier.heightIn(min = 48.dp).testTag("play_${ep.id}"),
                    colors = ButtonDefaults.buttonColors(containerColor = companion.signatureColor),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(if (isCompleted) "Releer" else "Leer")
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
    onPlay: () -> Unit,
    onUnlock: () -> Unit
) {
    val palette = LocalRonniepadPalette.current
    val isCompleted = ep.id in progress.completedEpisodes
    val isBranchLocked = ep.isBranchB && ep.id !in progress.unlockedBranches
    val needsAffinity = progress.affinityLevel < ep.requiredAffinityLevel

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable {
                when {
                    isBranchLocked -> onUnlock()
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
                isBranchLocked -> companion.signatureColor.copy(alpha = 0.5f)
                else -> palette.primary.copy(alpha = 0.6f)
            }
        ),
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = when {
                    isCompleted -> Icons.Filled.CheckCircle
                    isBranchLocked || needsAffinity -> Icons.Filled.Lock
                    else -> Icons.Filled.PlayArrow
                },
                contentDescription = null,
                tint = if (isCompleted) MintSuccess else companion.signatureColor,
                modifier = Modifier.size(22.dp)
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
                isBranchLocked -> Button(
                    onClick = onUnlock,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("unlock_${ep.id}"),
                    colors = ButtonDefaults.buttonColors(containerColor = companion.signatureColor),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 6.dp)
                ) {
                    Text("${ep.unlockSpecialCoins} ${companion.currencyEmoji}", maxLines = 1)
                }
                needsAffinity -> Text("Requiere Nv.${ep.requiredAffinityLevel}", style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
                else -> Button(
                    onClick = onPlay,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("play_${ep.id}"),
                    colors = ButtonDefaults.buttonColors(containerColor = companion.signatureColor),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(if (isCompleted) "Releer" else "Leer")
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
    onPlay: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalRonniepadPalette.current
    val isCompleted = ep.id in progress.completedEpisodes
    val needsAffinity = progress.affinityLevel < ep.requiredAffinityLevel

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .clickable(enabled = !needsAffinity, onClick = onPlay)
            .testTag("tree_finale_${ep.id}"),
        shape = RoundedCornerShape(22.dp),
        color = palette.surfaceVariant,
        border = BorderStroke(2.dp, companion.signatureColor),
        shadowElevation = 4.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = companion.signatureColor, modifier = Modifier.size(30.dp))
            Text(ep.title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = companion.signatureColor)
            Text(ep.subtitle, style = MaterialTheme.typography.bodySmall, color = palette.textPrimary, textAlign = TextAlign.Center)
            if (needsAffinity) {
                Surface(shape = RoundedCornerShape(12.dp), color = palette.surface) {
                    Text(
                        text = "Requiere afinidad Nv.${ep.requiredAffinityLevel} (actual: Nv.${progress.affinityLevel})",
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.textSecondary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            } else {
                Button(
                    onClick = onPlay,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("play_${ep.id}"),
                    colors = ButtonDefaults.buttonColors(containerColor = companion.signatureColor),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(if (isCompleted) "Releer Final de Temporada ♡" else "Jugar Ruta Verdadera ♡")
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
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalRonniepadPalette.current
    val accent = companion.signatureColor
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
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Precio: ${episode.unlockSpecialCoins} ${companion.currencyEmoji}", color = palette.textPrimary)
                        Text("Tu saldo: $userSpecialCoins ${companion.currencyEmoji}", color = accent, fontWeight = FontWeight.Bold)
                    }
                }
                Text(
                    text = "Gana ${companion.currencyName} completando pedidos de ${companion.name} en Merge ♡",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.textSecondary,
                    textAlign = TextAlign.Center
                )
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
                        Text("Cancelar")
                    }
                    Button(
                        onClick = onConfirm,
                        enabled = userSpecialCoins >= episode.unlockSpecialCoins,
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("confirm_unlock_branch"),
                        colors = ButtonDefaults.buttonColors(containerColor = accent)
                    ) {
                        Text("Desbloquear")
                    }
                }
            }
        }
    }
}
