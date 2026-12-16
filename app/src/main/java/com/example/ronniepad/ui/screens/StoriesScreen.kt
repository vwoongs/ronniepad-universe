package com.example.ronniepad.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CollectionsBookmark
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ronniepad.R
import com.example.ronniepad.data.catalog.CompanionsCatalog
import com.example.ronniepad.data.catalog.CustomizationCatalog
import com.example.ronniepad.data.catalog.StoriesCatalog
import com.example.ronniepad.data.local.CustomStoriesStore
import com.example.ronniepad.model.CompanionInfo
import com.example.ronniepad.model.CompanionProgressDoc
import com.example.ronniepad.model.StoryChoiceDef
import com.example.ronniepad.model.StoryEpisodeDef
import com.example.ronniepad.model.UserStateDoc
import com.example.ronniepad.ui.components.RonniepadPatternBackground
import com.example.ronniepad.ui.components.RonniepadSectionBanner
import com.example.ronniepad.ui.theme.LocalRonniepadPalette
import com.example.ronniepad.ui.viewmodel.TrueRouteCelebration
import kotlinx.coroutines.delay

private enum class StoriesSubView {
    GRID, MAP, READER, MEMORIES, STUDIO
}

@Composable
fun StoriesScreen(
    user: UserStateDoc,
    companionsProgress: Map<String, CompanionProgressDoc>,
    trueRouteCelebration: TrueRouteCelebration?,
    onUnlockBranch: (String, StoryEpisodeDef) -> Unit,
    onRecordChoice: (String, String, String, Int) -> Unit,
    onCompleteEpisode: (String, StoryEpisodeDef) -> Unit,
    onDismissTrueRouteCelebration: () -> Unit,
    onSelectCompanionForRoom: (String) -> Unit
) {
    val palette = LocalRonniepadPalette.current
    val appContext = LocalContext.current.applicationContext
    val customStore = remember(appContext) { CustomStoriesStore(appContext) }
    val customRecords by customStore.records.collectAsStateWithLifecycle()

    var subView by remember { mutableStateOf(StoriesSubView.GRID) }
    var selectedCompanionId by remember { mutableStateOf("jasper") }
    var activeEpisode by remember { mutableStateOf<StoryEpisodeDef?>(null) }
    var branchToUnlock by remember { mutableStateOf<StoryEpisodeDef?>(null) }

    when (subView) {
        StoriesSubView.MAP -> {
            BackHandler { subView = StoriesSubView.GRID }
            val comp = CompanionsCatalog.byId(selectedCompanionId)
            val baseEps = remember(selectedCompanionId) { StoriesCatalog.episodesFor(selectedCompanionId) }
            val customForComp = remember(customRecords, selectedCompanionId) {
                customRecords.filter { it.companionId == selectedCompanionId }
            }
            StoryBranchTreeMap(
                companion = comp,
                progress = companionsProgress[selectedCompanionId]
                    ?: CompanionProgressDoc(companionId = selectedCompanionId),
                baseEpisodes = baseEps,
                customRecords = customForComp,
                onBack = { subView = StoriesSubView.GRID },
                onStartEpisode = { episode ->
                    activeEpisode = episode
                    subView = StoriesSubView.READER
                },
                onRequestUnlockBranch = { branchToUnlock = it },
                onOpenCreatorStudio = { subView = StoriesSubView.STUDIO }
            )
        }
        StoriesSubView.READER -> {
            val ep = activeEpisode
            if (ep != null) {
                BackHandler { subView = StoriesSubView.MAP }
                VisualNovelReaderSubScreen(
                    companion = CompanionsCatalog.byId(selectedCompanionId),
                    episode = ep,
                    onExit = { subView = StoriesSubView.MAP },
                    onChoiceSelected = { choice ->
                        onRecordChoice(selectedCompanionId, ep.id, choice.id, choice.affinityDelta)
                    },
                    onFinishEpisode = {
                        onCompleteEpisode(selectedCompanionId, ep)
                        subView = StoriesSubView.MAP
                    }
                )
            } else {
                subView = StoriesSubView.MAP
            }
        }
        StoriesSubView.MEMORIES -> {
            BackHandler { subView = StoriesSubView.GRID }
            MyMemoriesSubScreen(
                user = user,
                onBack = { subView = StoriesSubView.GRID }
            )
        }
        StoriesSubView.STUDIO -> {
            BackHandler { subView = StoriesSubView.GRID }
            StoriesCreatorStudioSubScreen(
                customEpisodes = customRecords,
                exportJsonText = customStore.exportAsJson(),
                onPublishEpisode = { compId, slot, epTitle, epSub, cost, minAff, nodes ->
                    customStore.publishEpisode(compId, slot, epTitle, epSub, cost, minAff, nodes)
                },
                onDeleteEpisode = { epId -> customStore.deleteEpisode(epId) },
                onBack = { subView = StoriesSubView.GRID }
            )
        }
        StoriesSubView.GRID -> {
            RonniepadPatternBackground {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                RonniepadSectionBanner(
                    eyebrow = "CAPÍTULOS Y RUTAS",
                    title = "Stories ♡",
                    subtitle = "Explora rutas, desbloquea capítulos y crea historias",
                    icon = Icons.Filled.CollectionsBookmark,
                    accentColor = palette.primary,
                    modifier = Modifier.widthIn(max = 700.dp),
                    trailing = {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedButton(
                                onClick = { subView = StoriesSubView.STUDIO },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("stories_studio_button"),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, palette.primary.copy(alpha = 0.55f)),
                                contentPadding = PaddingValues(horizontal = 8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.EditNote,
                                    contentDescription = "Studio Creadora",
                                    tint = palette.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.size(3.dp))
                                Text("Studio", color = palette.primary, style = MaterialTheme.typography.labelMedium)
                            }
                            OutlinedButton(
                                onClick = { subView = StoriesSubView.MEMORIES },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("stories_memories_button"),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, palette.border),
                                contentPadding = PaddingValues(horizontal = 8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CollectionsBookmark,
                                    contentDescription = "Mis Recuerdos",
                                    tint = palette.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.size(3.dp))
                                Text("CGs", color = palette.primary, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                )

                Spacer(modifier = Modifier.height(10.dp))

                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 152.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .widthIn(max = 700.dp),
                    contentPadding = PaddingValues(bottom = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(CompanionsCatalog.companions, key = { it.id }) { comp ->
                        val prog = companionsProgress[comp.id]
                            ?: CompanionProgressDoc(companionId = comp.id)
                        val baseEpisodes = remember(comp.id) { StoriesCatalog.episodesFor(comp.id) }
                        val extraCount = remember(customRecords, comp.id) {
                            customRecords.count { it.companionId == comp.id }
                        }
                        val totalCount = (baseEpisodes.size + extraCount).coerceAtLeast(1)
                        val pct = ((prog.completedEpisodes.size.toFloat() / totalCount) * 100f)
                            .toInt()
                            .coerceIn(0, 100)
                        val badgeText = when {
                            prog.trueRouteCompleted -> "Completada ♡"
                            prog.completedEpisodes.isNotEmpty() -> "En progreso"
                            comp.id == "jasper" || comp.id == "johannes" -> "Nuevo"
                            else -> "Disponible"
                        }

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(20.dp))
                                .clickable {
                                    selectedCompanionId = comp.id
                                    subView = StoriesSubView.MAP
                                }
                                .testTag("story_card_${comp.id}"),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = palette.surface),
                            border = BorderStroke(1.5.dp, comp.signatureColor.copy(alpha = 0.45f)),
                            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(modifier = Modifier.fillMaxWidth()) {
                                    Image(
                                        painter = painterResource(id = comp.portraitRes),
                                        contentDescription = comp.name,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(132.dp)
                                            .clip(RoundedCornerShape(14.dp)),
                                        contentScale = ContentScale.Crop
                                    )
                                    Surface(
                                        modifier = Modifier
                                            .align(Alignment.TopStart)
                                            .padding(6.dp),
                                        shape = CircleShape,
                                        color = palette.surface.copy(alpha = 0.92f)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            Text(comp.currencyEmoji, fontSize = 11.sp)
                                            Text(
                                                text = "${prog.specialCoins}",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = comp.signatureColor
                                            )
                                        }
                                    }
                                    Surface(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(6.dp),
                                        shape = CircleShape,
                                        color = palette.surface.copy(alpha = 0.92f)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Favorite,
                                                contentDescription = null,
                                                tint = comp.signatureColor,
                                                modifier = Modifier.size(12.dp)
                                            )
                                            Text(
                                                text = "Nv.${prog.affinityLevel}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = palette.textPrimary
                                            )
                                        }
                                    }
                                }

                                Text(
                                    text = comp.name,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = palette.textPrimary,
                                    maxLines = 1
                                )
                                Text(
                                    text = "T.1 • ${prog.completedEpisodes.size}/$totalCount ($pct%)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.textSecondary,
                                    maxLines = 1
                                )
                                LinearProgressIndicator(
                                    progress = { pct / 100f },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(4.dp)),
                                    color = comp.signatureColor,
                                    trackColor = palette.surfaceVariant
                                )
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = comp.signatureColor.copy(alpha = 0.14f)
                                ) {
                                    Text(
                                        text = badgeText,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = comp.signatureColor,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
            }
        }
    }

    val pendingBranch = branchToUnlock
    if (pendingBranch != null) {
        val comp = CompanionsCatalog.byId(selectedCompanionId)
        val prog = companionsProgress[selectedCompanionId]
            ?: CompanionProgressDoc(companionId = selectedCompanionId)
        UnlockBranchDialog(
            episode = pendingBranch,
            companion = comp,
            userSpecialCoins = prog.specialCoins,
            onConfirm = {
                onUnlockBranch(selectedCompanionId, pendingBranch)
                branchToUnlock = null
            },
            onDismiss = { branchToUnlock = null }
        )
    }

    if (trueRouteCelebration != null) {
        TrueRouteCelebrationDialog(
            celebration = trueRouteCelebration,
            onClaimAndGoRoom = {
                onSelectCompanionForRoom(trueRouteCelebration.companionId)
                onDismissTrueRouteCelebration()
            },
            onDismiss = onDismissTrueRouteCelebration
        )
    }
}

@Composable
private fun VisualNovelReaderSubScreen(
    companion: CompanionInfo,
    episode: StoryEpisodeDef,
    onExit: () -> Unit,
    onChoiceSelected: (StoryChoiceDef) -> Unit,
    onFinishEpisode: () -> Unit
) {
    val palette = LocalRonniepadPalette.current
    var currentNodeId by remember(episode.id) { mutableStateOf(episode.nodes.first().id) }
    var autoPlay by remember { mutableStateOf(false) }

    val node = episode.nodes.firstOrNull { it.id == currentNodeId } ?: episode.nodes.last()
    val portrait = if (node.useHappyPortrait) companion.happyRes else companion.vnPortraitRes

    LaunchedEffect(autoPlay, currentNodeId) {
        if (autoPlay && node.choices.isEmpty()) {
            delay(2800L)
            val next = node.nextNodeId
            if (next != null) {
                currentNodeId = next
            } else {
                autoPlay = false
                onFinishEpisode()
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(palette.surfaceVariant, palette.background)
                )
            )
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_my_room_scene),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
            alpha = 0.28f
        )

        Image(
            painter = painterResource(id = portrait),
            contentDescription = companion.name,
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth(0.88f)
                .height(380.dp)
                .padding(bottom = 48.dp)
                .clip(RoundedCornerShape(24.dp)),
            contentScale = ContentScale.Crop
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onExit,
                modifier = Modifier.testTag("vn_exit_button")
            ) {
                Surface(shape = CircleShape, color = palette.surface.copy(alpha = 0.9f)) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Salir de la lectura",
                        tint = palette.textPrimary,
                        modifier = Modifier.padding(8.dp)
                    )
                }
            }

            OutlinedButton(
                onClick = { autoPlay = !autoPlay },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("vn_auto_toggle"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = if (autoPlay) companion.signatureColor else palette.surface.copy(alpha = 0.9f),
                    contentColor = if (autoPlay) Color.White else palette.textPrimary
                )
            ) {
                Text(if (autoPlay) "Auto: ON" else "Auto ▶")
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .widthIn(max = 680.dp)
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (node.choices.isNotEmpty()) {
                node.choices.forEachIndexed { idx, choice ->
                    Button(
                        onClick = {
                            onChoiceSelected(choice)
                            currentNodeId = choice.nextNodeId
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 50.dp)
                            .testTag("vn_choice_$idx"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.surface.copy(alpha = 0.96f),
                            contentColor = palette.textPrimary
                        ),
                        border = BorderStroke(1.5.dp, companion.signatureColor)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = choice.label,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                modifier = Modifier.weight(1f)
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = null,
                                tint = companion.signatureColor
                            )
                        }
                    }
                }
            }

            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = palette.surface.copy(alpha = 0.96f)),
                border = BorderStroke(1.5.dp, companion.signatureColor.copy(alpha = 0.6f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = companion.signatureColor
                    ) {
                        Text(
                            text = node.speaker,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                    }
                    Text(
                        text = node.text,
                        style = MaterialTheme.typography.bodyLarge,
                        color = palette.textPrimary
                    )
                    if (node.choices.isEmpty()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            Button(
                                onClick = {
                                    val next = node.nextNodeId
                                    if (next != null) {
                                        currentNodeId = next
                                    } else {
                                        onFinishEpisode()
                                    }
                                },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("vn_continue_button"),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = companion.signatureColor)
                            ) {
                                Text(if (node.nextNodeId != null) "Continuar ♡" else "Finalizar episodio ♡")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TrueRouteCelebrationDialog(
    celebration: TrueRouteCelebration,
    onClaimAndGoRoom: () -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalRonniepadPalette.current
    val comp = CompanionsCatalog.byId(celebration.companionId)
    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = palette.surface),
            border = BorderStroke(2.dp, comp.signatureColor)
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "¡Ruta Verdadera Completada! ♡",
                    style = MaterialTheme.typography.titleLarge,
                    color = comp.signatureColor,
                    textAlign = TextAlign.Center
                )
                Image(
                    painter = painterResource(id = comp.trueCgRes ?: R.drawable.img_cg_jasper_beloved),
                    contentDescription = celebration.titleAwarded,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clip(RoundedCornerShape(16.dp)),
                    contentScale = ContentScale.Crop
                )
                Text(
                    text = celebration.titleAwarded,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = palette.textPrimary
                )
                Text(
                    text = "Desbloqueaste: Título especial, Recuerdo CG y el estado especial de pareja en tu Blog ♡",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary,
                    textAlign = TextAlign.Center
                )
                Button(
                    onClick = onClaimAndGoRoom,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("claim_true_route_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = comp.signatureColor)
                ) {
                    Text("Reclamar recompensas ♡")
                }
            }
        }
    }
}

@Composable
private fun MyMemoriesSubScreen(
    user: UserStateDoc,
    onBack: () -> Unit
) {
    val palette = LocalRonniepadPalette.current
    var tabIndex by remember { mutableIntStateOf(0) }
    val tabs = listOf("CGs", "Títulos", "Conjuntos", "Muebles")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .padding(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("memories_back_button")) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Volver a Stories",
                    tint = palette.textPrimary
                )
            }
            Text(
                text = "My Memories ♡",
                style = MaterialTheme.typography.titleLarge,
                color = palette.textPrimary
            )
        }

        TabRow(
            selectedTabIndex = tabIndex,
            containerColor = palette.surface,
            contentColor = palette.primary
        ) {
            tabs.forEachIndexed { idx, title ->
                Tab(
                    selected = tabIndex == idx,
                    onClick = { tabIndex = idx },
                    text = { Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            when (tabIndex) {
                0 -> {
                    if (user.unlockedCGs.isEmpty()) {
                        item {
                            MemoryEmptyCard("Completa cualquier Ruta Verdadera para desbloquear tu primer CG especial ♡")
                        }
                    } else {
                        items(user.unlockedCGs) { cgId ->
                            val compId = cgId.removeSuffix("_true_cg")
                            val comp = CompanionsCatalog.companions.firstOrNull { it.id == compId }
                            Card(
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = palette.surface),
                                border = BorderStroke(1.dp, palette.border)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Image(
                                        painter = painterResource(id = comp?.trueCgRes ?: R.drawable.img_cg_jasper_beloved),
                                        contentDescription = cgId,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(180.dp)
                                            .clip(RoundedCornerShape(14.dp)),
                                        contentScale = ContentScale.Crop
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = comp?.let { "Recuerdo Especial · ${it.name}" } ?: "Recuerdo Especial ($cgId)",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = palette.textPrimary
                                    )
                                }
                            }
                        }
                    }
                }
                1 -> {
                    if (user.unlockedTitles.isEmpty()) {
                        item {
                            MemoryEmptyCard("Aún no tienes títulos románticos. ¡Alcanza la Ruta Verdadera de un chico! ♡")
                        }
                    } else {
                        items(user.unlockedTitles) { title ->
                            MemorySimpleRow(title, "Título desbloqueado en Ruta Verdadera")
                        }
                    }
                }
                2 -> {
                    items(user.unlockedOutfits) { id ->
                        val outfit = CustomizationCatalog.outfitById(id)
                        MemorySimpleRow(
                            outfit?.name ?: id,
                            outfit?.description ?: "Conjunto desbloqueado"
                        )
                    }
                }
                else -> {
                    items(user.unlockedFurniture) { id ->
                        val furn = CustomizationCatalog.furnitureById(id)
                        MemorySimpleRow(
                            furn?.name ?: id,
                            furn?.description ?: "Mueble desbloqueado"
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MemoryEmptyCard(message: String) {
    val palette = LocalRonniepadPalette.current
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = palette.surface),
        border = BorderStroke(1.dp, palette.border)
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = palette.textSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
        )
    }
}

@Composable
private fun MemorySimpleRow(title: String, subtitle: String) {
    val palette = LocalRonniepadPalette.current
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = palette.surface),
        border = BorderStroke(1.dp, palette.border)
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = palette.textPrimary)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
        }
    }
}
