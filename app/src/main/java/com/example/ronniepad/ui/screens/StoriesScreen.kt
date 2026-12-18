package com.example.ronniepad.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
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
import com.example.ronniepad.data.local.ThemeAppearancePrefs
import com.example.ronniepad.model.CompanionInfo
import com.example.ronniepad.model.CompanionProgressDoc
import com.example.ronniepad.model.StoryChoiceDef
import com.example.ronniepad.model.StoryEpisodeDef
import com.example.ronniepad.model.UserStateDoc
import com.example.ronniepad.ui.components.RonniepadActionButton
import com.example.ronniepad.ui.components.RonniepadPatternBackground
import com.example.ronniepad.ui.components.RonniepadSectionBanner
import com.example.ronniepad.ui.theme.LocalRonniepadPalette
import com.example.ronniepad.ui.theme.effectiveColor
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
    isCreatorAdmin: Boolean = false,
    appearance: ThemeAppearancePrefs = ThemeAppearancePrefs(),
    initialMapCompanionId: String? = null,
    onConsumeInitialMapCompanion: () -> Unit = {},
    onUpdateAppearance: ((ThemeAppearancePrefs) -> ThemeAppearancePrefs) -> Unit = {},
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
    val hiddenBaseIds by customStore.hiddenEpisodeIds.collectAsStateWithLifecycle()
    val creatorSyncRev by com.example.ronniepad.data.firebase.RonniepadCloudSyncSignals.creatorStoriesRevision.collectAsStateWithLifecycle()
    LaunchedEffect(creatorSyncRev) { if (creatorSyncRev > 0L) customStore.reloadFromDisk() }

    var subView by remember { mutableStateOf(StoriesSubView.GRID) }
    var selectedCompanionId by remember { mutableStateOf("jasper") }
    var activeEpisode by remember { mutableStateOf<StoryEpisodeDef?>(null) }
    var branchToUnlock by remember { mutableStateOf<StoryEpisodeDef?>(null) }
    var studioEditTarget by remember { mutableStateOf<Triple<String, String, StoryEpisodeDef>?>(null) }

    LaunchedEffect(initialMapCompanionId) {
        if (!initialMapCompanionId.isNullOrBlank()) {
            val nowMs = System.currentTimeMillis()
            onUpdateAppearance { prefs ->
                prefs.copy(storiesLastOpenedMs = prefs.storiesLastOpenedMs + (initialMapCompanionId to nowMs))
            }
            selectedCompanionId = initialMapCompanionId
            subView = StoriesSubView.MAP
            onConsumeInitialMapCompanion()
        }
    }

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
                hiddenBaseIds = hiddenBaseIds,
                isCreatorAdmin = isCreatorAdmin,
                onBack = { subView = StoriesSubView.GRID },
                onStartEpisode = { episode ->
                    val nowMs = System.currentTimeMillis()
                    onUpdateAppearance { prefs ->
                        prefs.copy(storiesLastOpenedMs = prefs.storiesLastOpenedMs + (selectedCompanionId to nowMs))
                    }
                    activeEpisode = episode
                    subView = StoriesSubView.READER
                },
                onRequestUnlockBranch = { branchToUnlock = it },
                onOpenCreatorStudio = {
                    if (isCreatorAdmin) {
                        studioEditTarget = null
                        subView = StoriesSubView.STUDIO
                    }
                },
                onEditEpisode = { slot, ep ->
                    if (isCreatorAdmin) {
                        studioEditTarget = Triple(selectedCompanionId, slot, ep)
                        subView = StoriesSubView.STUDIO
                    }
                },
                onDeleteEpisode = { epId ->
                    if (isCreatorAdmin) {
                        customStore.deleteEpisode(epId)
                    }
                }
            )
        }
        StoriesSubView.READER -> {
            val ep = activeEpisode
            if (ep != null) {
                BackHandler { subView = StoriesSubView.MAP }
                VisualNovelReaderSubScreen(
                    companion = CompanionsCatalog.byId(selectedCompanionId),
                    episode = ep,
                    ronnieSkinId = user.ronnieSkinId,
                    appearance = appearance,
                    onUpdateAppearance = onUpdateAppearance,
                    onExit = { subView = StoriesSubView.MAP },
                    onChoiceSelected = { choice ->
                        onRecordChoice(selectedCompanionId, ep.id, choice.id, choice.affinityDelta)
                    },
                    onFinishEpisode = {
                        val nowMs = System.currentTimeMillis()
                        onUpdateAppearance { prefs ->
                            prefs.copy(storiesLastOpenedMs = prefs.storiesLastOpenedMs + (selectedCompanionId to nowMs))
                        }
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
            if (!isCreatorAdmin) {
                subView = StoriesSubView.GRID
            } else {
                BackHandler {
                    val backDest = if (studioEditTarget != null) StoriesSubView.MAP else StoriesSubView.GRID
                    studioEditTarget = null
                    subView = backDest
                }
                StoriesCreatorStudioSubScreen(
                    customEpisodes = customRecords,
                    hiddenBaseIds = hiddenBaseIds,
                    initialEditTarget = studioEditTarget,
                    exportJsonText = customStore.exportAsJson(),
                    onSaveEpisode = { editingId, compId, slot, epTitle, epSub, cost, minAff, nodes ->
                        customStore.saveOrUpdateEpisode(editingId, compId, slot, epTitle, epSub, cost, minAff, nodes)
                    },
                    onDeleteEpisode = { epId -> customStore.deleteEpisode(epId) },
                    onRestoreHiddenEpisode = { epId -> customStore.restoreHiddenEpisode(epId) },
                    onClearEditTarget = { studioEditTarget = null },
                    onBack = {
                        val backDest = if (studioEditTarget != null) StoriesSubView.MAP else StoriesSubView.GRID
                        studioEditTarget = null
                        subView = backDest
                    }
                )
            }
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
                    title = "Stories ♡",
                    subtitle = "Explora rutas, desbloquea capítulos y crea historias",
                    modifier = Modifier.widthIn(max = 700.dp),
                    trailing = {
                        val onBanner = LocalContentColor.current
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            if (isCreatorAdmin) {
                                OutlinedButton(
                                    onClick = {
                                        studioEditTarget = null
                                        subView = StoriesSubView.STUDIO
                                    },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("stories_studio_button"),
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, onBanner.copy(alpha = 0.65f)),
                                    contentPadding = PaddingValues(horizontal = 8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.EditNote,
                                        contentDescription = "Studio Creadora",
                                        tint = onBanner,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.size(3.dp))
                                    Text("Studio", color = onBanner, style = MaterialTheme.typography.labelMedium, textAlign = TextAlign.Center)
                                }
                            }
                            OutlinedButton(
                                onClick = { subView = StoriesSubView.MEMORIES },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("stories_memories_button"),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, onBanner.copy(alpha = 0.55f)),
                                contentPadding = PaddingValues(horizontal = 8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CollectionsBookmark,
                                    contentDescription = "Mis Recuerdos",
                                    tint = onBanner,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.size(3.dp))
                                Text("CGs", color = onBanner, style = MaterialTheme.typography.labelMedium, textAlign = TextAlign.Center)
                            }
                        }
                    }
                )

                Spacer(modifier = Modifier.height(10.dp))

                val storyEntries = remember(
                    companionsProgress,
                    customRecords,
                    hiddenBaseIds,
                    appearance.storiesLastOpenedMs
                ) {
                    CompanionsCatalog.companions.mapIndexed { index, comp ->
                        val prog = companionsProgress[comp.id]
                            ?: CompanionProgressDoc(companionId = comp.id)
                        val baseEpisodes = StoriesCatalog.episodesFor(comp.id)
                        val baseIds = baseEpisodes.map { it.id }.toSet()
                        val visibleBaseCount = baseEpisodes.count { it.id !in hiddenBaseIds }
                        val extraCount = customRecords.count { it.companionId == comp.id && it.episode.id !in baseIds }
                        val totalCount = (visibleBaseCount + extraCount).coerceAtLeast(1)
                        val pct = ((prog.completedEpisodes.size.toFloat() / totalCount) * 100f)
                            .toInt()
                            .coerceIn(0, 100)
                        val badgeText = when {
                            prog.trueRouteCompleted -> "Completada ♡"
                            prog.completedEpisodes.isNotEmpty() -> "En progreso"
                            comp.id == "jasper" || comp.id == "johannes" -> "Nuevo"
                            else -> "Disponible"
                        }
                        val localMs = appearance.storiesLastOpenedMs[comp.id] ?: 0L
                        val hasPlayedRoute = prog.completedEpisodes.isNotEmpty() || prog.savedChoices.isNotEmpty()
                        val activityMs = when {
                            localMs > 0L -> localMs
                            hasPlayedRoute -> prog.updatedAt?.toDate()?.time ?: 1L
                            else -> 0L
                        }
                        StoryCompanionRowStats(
                            comp = comp,
                            progress = prog,
                            totalCount = totalCount,
                            pct = pct,
                            badgeText = badgeText,
                            lastActivityMs = activityMs,
                            catalogIndex = index
                        )
                    }
                }
                val sortedEntries = remember(storyEntries, appearance.storiesSortMode) {
                    sortStoryEntries(storyEntries, appearance.storiesSortMode)
                }
                val pinnedEntry = remember(storyEntries, appearance.pinnedStoryCompanionId) {
                    if (appearance.pinnedStoryCompanionId.isBlank()) null
                    else storyEntries.firstOrNull { it.comp.id == appearance.pinnedStoryCompanionId }
                }

                val openCompanionRoute: (String) -> Unit = { compId ->
                    val nowMs = System.currentTimeMillis()
                    onUpdateAppearance { prefs ->
                        prefs.copy(storiesLastOpenedMs = prefs.storiesLastOpenedMs + (compId to nowMs))
                    }
                    selectedCompanionId = compId
                    subView = StoriesSubView.MAP
                }

                val togglePinCompanion: (String) -> Unit = { compId ->
                    onUpdateAppearance { prefs ->
                        val nextPinned = if (prefs.pinnedStoryCompanionId == compId) "" else compId
                        prefs.copy(pinnedStoryCompanionId = nextPinned)
                    }
                }

                AnimatedVisibility(
                    visible = pinnedEntry != null,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically(),
                    modifier = Modifier.widthIn(max = 700.dp)
                ) {
                    if (pinnedEntry != null) {
                        Column {
                            PinnedStoryQuickAccessBanner(
                                entry = pinnedEntry,
                                onOpenRoute = { openCompanionRoute(pinnedEntry.comp.id) },
                                onUnpin = { togglePinCompanion(pinnedEntry.comp.id) }
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                        }
                    }
                }

                StoriesFilterAndViewBar(
                    sortMode = appearance.storiesSortMode,
                    viewMode = appearance.storiesViewMode,
                    onSelectSort = { mode ->
                        onUpdateAppearance { it.copy(storiesSortMode = mode) }
                    },
                    onSelectView = { mode ->
                        onUpdateAppearance { it.copy(storiesViewMode = mode) }
                    },
                    modifier = Modifier.widthIn(max = 700.dp)
                )

                Spacer(modifier = Modifier.height(8.dp))

                if (sortedEntries.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .widthIn(max = 700.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Card(
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = palette.surface.copy(alpha = 0.94f)),
                            border = BorderStroke(1.dp, palette.border),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp)
                                .testTag("stories_recent_empty_state")
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp, vertical = 26.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = palette.primary.copy(alpha = 0.14f),
                                    modifier = Modifier.size(56.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Filled.History,
                                            contentDescription = null,
                                            tint = palette.primary,
                                            modifier = Modifier.size(28.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = "Aún no tienes rutas recientes",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = palette.textPrimary,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = "Cuando abras o juegues la historia de algún chico aparecerá aquí, ordenada de la más reciente a la más antigua ♡",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.textSecondary,
                                    textAlign = TextAlign.Center
                                )
                                Button(
                                    onClick = { onUpdateAppearance { it.copy(storiesSortMode = "affinity") } },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("btn_recent_back_to_affinity"),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Text("Explorar por afinidad")
                                }
                            }
                        }
                    }
                } else if (appearance.storiesViewMode == "list") {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .widthIn(max = 700.dp),
                        contentPadding = PaddingValues(bottom = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(sortedEntries, key = { it.comp.id }) { entry ->
                            StoryCompanionListCard(
                                entry = entry,
                                isPinned = entry.comp.id == appearance.pinnedStoryCompanionId,
                                onClick = { openCompanionRoute(entry.comp.id) },
                                onTogglePin = { togglePinCompanion(entry.comp.id) }
                            )
                        }
                    }
                } else {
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
                        items(sortedEntries, key = { it.comp.id }) { entry ->
                            StoryCompanionGridCard(
                                entry = entry,
                                isPinned = entry.comp.id == appearance.pinnedStoryCompanionId,
                                onClick = { openCompanionRoute(entry.comp.id) },
                                onTogglePin = { togglePinCompanion(entry.comp.id) }
                            )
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
            currentAffinityLevel = prog.affinityLevel,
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun VisualNovelReaderSubScreen(
    companion: CompanionInfo,
    episode: StoryEpisodeDef,
    ronnieSkinId: String = "skin_ronnie_classic",
    appearance: ThemeAppearancePrefs = ThemeAppearancePrefs(),
    onUpdateAppearance: ((ThemeAppearancePrefs) -> ThemeAppearancePrefs) -> Unit = {},
    onExit: () -> Unit,
    onChoiceSelected: (StoryChoiceDef) -> Unit,
    onFinishEpisode: () -> Unit
) {
    val palette = LocalRonniepadPalette.current
    var currentNodeId by remember(episode.id) { mutableStateOf(episode.nodes.first().id) }
    var autoPlay by remember { mutableStateOf(false) }
    var showDisplayEditor by remember { mutableStateOf(false) }

    val node = episode.nodes.firstOrNull { it.id == currentNodeId } ?: episode.nodes.last()
    var showChoicesPhase by remember(currentNodeId) {
        mutableStateOf(node.choices.isNotEmpty() && node.text.isBlank())
    }
    val effectiveAvatarType = remember(node) {
        when (node.speakerAvatarType) {
            "none", "boy", "ronnie", "npc" -> node.speakerAvatarType
            else -> when {
                node.frameType == "narration" && node.characterId.isBlank() -> "none"
                node.speaker.contains("Ronnie", ignoreCase = true) -> "ronnie"
                CompanionsCatalog.npcs.any { it.name.equals(node.speaker, ignoreCase = true) } -> "npc"
                node.speaker.contains("Narr", ignoreCase = true) -> "none"
                else -> "boy"
            }
        }
    }
    val nodeCompanion = remember(node.characterId, companion) {
        if (node.characterId.isNotBlank() && effectiveAvatarType == "boy") {
            CompanionsCatalog.byId(node.characterId)
        } else {
            companion
        }
    }
    val nodeNpc = remember(node.characterId, node.speaker, effectiveAvatarType) {
        if (effectiveAvatarType == "npc") {
            CompanionsCatalog.npcById(node.characterId)
                ?: CompanionsCatalog.npcs.firstOrNull { it.name.equals(node.speaker, ignoreCase = true) }
        } else null
    }
    val nodeSkin = remember(node.characterId, ronnieSkinId, effectiveAvatarType) {
        val skinId = if (effectiveAvatarType == "ronnie" && node.characterId.isNotBlank()) node.characterId else ronnieSkinId
        CustomizationCatalog.ronnieSkinById(skinId)
    }
    val companionOutfit = remember(node.outfitId, nodeCompanion.id) {
        CustomizationCatalog.outfitsForCompanion(nodeCompanion.id).firstOrNull { it.id == node.outfitId }
    }
    val ronnieOutfit = remember(node.outfitId) {
        CustomizationCatalog.outfits.firstOrNull { it.id == node.outfitId }
    }
    val effectiveExpr = remember(node.expressionId, node.useHappyPortrait) {
        if (node.expressionId != "neutral") node.expressionId
        else if (node.useHappyPortrait) "happy" else "neutral"
    }
    val portraitRes: Int? = remember(effectiveAvatarType, nodeCompanion, nodeNpc, nodeSkin, companionOutfit, ronnieOutfit, effectiveExpr) {
        when (effectiveAvatarType) {
            "none" -> null
            "npc" -> nodeNpc?.vnSpriteRes ?: nodeNpc?.avatarRes ?: R.drawable.img_npc_mika
            "ronnie" -> ronnieOutfit?.spriteRes ?: when (effectiveExpr) {
                "happy" -> R.drawable.img_expr_happy
                "shy" -> R.drawable.img_expr_shy
                "surprised" -> R.drawable.img_expr_surprised
                else -> nodeSkin.portraitRes
            }
            else -> companionOutfit?.spriteRes ?: when (effectiveExpr) {
                "happy" -> nodeCompanion.happyRes
                else -> nodeCompanion.vnPortraitRes
            }
        }
    }
    val showSpeakerName = node.frameType != "narration" && node.speaker.isNotBlank() && !node.speaker.equals("Narración", ignoreCase = true)
    val frameAccent = when (effectiveAvatarType) {
        "npc" -> nodeNpc?.effectiveColor() ?: Color(0xFFC06C9BL)
        "ronnie" -> palette.primary
        else -> nodeCompanion.effectiveColor()
    }

    // Visualización exclusiva de la zona de lectura: Claro, Beige, Tema, Oscuro
    val readerBgTop: Color
    val readerBgBottom: Color
    val readerCardSurface: Color
    val readerCardText: Color
    val readerCardBorder: Color
    when (appearance.vnReaderThemeMode) {
        "light" -> {
            readerBgTop = Color(0xFFFFFFFF)
            readerBgBottom = Color(0xFFF6F3F8)
            readerCardSurface = Color(0xFFFFFFFF).copy(alpha = 0.97f)
            readerCardText = Color(0xFF231F26)
            readerCardBorder = frameAccent.copy(alpha = 0.45f)
        }
        "beige" -> {
            readerBgTop = Color(0xFFF4E9D5)
            readerBgBottom = Color(0xFFEBDAC0)
            readerCardSurface = Color(0xFFF9F1E2).copy(alpha = 0.97f)
            readerCardText = Color(0xFF423022)
            readerCardBorder = Color(0xFFCBB18B)
        }
        "dark" -> {
            readerBgTop = Color(0xFF17131E)
            readerBgBottom = Color(0xFF0E0B14)
            readerCardSurface = Color(0xFF201A2B).copy(alpha = 0.96f)
            readerCardText = Color(0xFFF4ECF8)
            readerCardBorder = frameAccent.copy(alpha = 0.6f)
        }
        else -> {
            readerBgTop = palette.surfaceVariant
            readerBgBottom = palette.background
            readerCardSurface = palette.surface.copy(alpha = 0.96f)
            readerCardText = palette.textPrimary
            readerCardBorder = frameAccent.copy(alpha = 0.55f)
        }
    }
    val readerTextAlign = when (appearance.vnTextAlign) {
        "right" -> TextAlign.End
        "left" -> TextAlign.Start
        "center" -> TextAlign.Center
        else -> TextAlign.Justify
    }
    val readerFontSizeSp = appearance.vnTextSizeSp.coerceIn(13, 24)

    LaunchedEffect(autoPlay, currentNodeId, showChoicesPhase) {
        if (autoPlay && !showChoicesPhase) {
            delay(2800L)
            if (node.choices.isNotEmpty()) {
                showChoicesPhase = true
            } else {
                val next = node.nextNodeId
                if (next != null) {
                    currentNodeId = next
                } else {
                    autoPlay = false
                    onFinishEpisode()
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(readerBgTop, readerBgBottom)))
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_my_room_scene),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
            alpha = if (appearance.vnReaderThemeMode == "dark") 0.14f else 0.18f
        )

        // Centered character sprite without noisy floating labels
        if (portraitRes != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .fillMaxWidth(0.86f)
                    .height(390.dp)
                    .padding(bottom = 56.dp)
            ) {
                Image(
                    painter = painterResource(id = portraitRes),
                    contentDescription = if (showSpeakerName) node.speaker else companion.name,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(24.dp)),
                    contentScale = ContentScale.Crop
                )
            }
        }

        // Simplified Top Chrome: Back button + ("Aa" Display Editor & Auto)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = readerCardSurface,
                border = BorderStroke(1.dp, readerCardBorder)
            ) {
                IconButton(
                    onClick = onExit,
                    modifier = Modifier.testTag("vn_exit_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Salir de la lectura",
                        tint = readerCardText
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedButton(
                    onClick = { showDisplayEditor = true },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("vn_display_editor_button"),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, readerCardBorder),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = readerCardSurface,
                        contentColor = readerCardText
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp)
                ) {
                    Icon(Icons.Filled.TextFields, contentDescription = "Personalizar lectura", modifier = Modifier.size(16.dp))
                    Spacer(Modifier.size(4.dp))
                    Text("Aa", fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                }

                OutlinedButton(
                    onClick = { autoPlay = !autoPlay },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("vn_auto_toggle"),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, if (autoPlay) frameAccent else readerCardBorder),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (autoPlay) frameAccent else readerCardSurface,
                        contentColor = if (autoPlay) Color.White else readerCardText
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp)
                ) {
                    Text(
                        text = if (autoPlay) "Auto: ON" else "Auto ▶",
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        // Focused Bottom Reading Zone: Isolated Choice Estancia OR Dialogue Box (never stacked)
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .widthIn(max = 680.dp)
                .padding(14.dp)
        ) {
            if (node.choices.isNotEmpty() && showChoicesPhase) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("vn_choices_estancia"),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = readerCardSurface),
                    border = BorderStroke(1.5.dp, frameAccent)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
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
                                    containerColor = frameAccent.copy(alpha = 0.14f),
                                    contentColor = readerCardText
                                ),
                                border = BorderStroke(1.5.dp, frameAccent)
                            ) {
                                Text(
                                    text = choice.label,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }
            } else {
                val advanceDialogue = {
                    if (node.choices.isNotEmpty()) {
                        showChoicesPhase = true
                    } else {
                        val next = node.nextNodeId
                        if (next != null) {
                            currentNodeId = next
                        } else {
                            onFinishEpisode()
                        }
                    }
                }
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .clickable { advanceDialogue() }
                        .testTag("vn_dialogue_box"),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = readerCardSurface),
                    border = BorderStroke(1.5.dp, readerCardBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (showSpeakerName) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = frameAccent
                            ) {
                                Text(
                                    text = node.speaker,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                )
                            }
                        }
                        Text(
                            text = node.text,
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontSize = readerFontSizeSp.sp,
                                lineHeight = (readerFontSizeSp + 6).sp
                            ),
                            color = readerCardText,
                            textAlign = readerTextAlign,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = when {
                                    node.choices.isNotEmpty() -> "Toca para elegir ▾"
                                    node.nextNodeId != null -> "Toca para continuar ▾"
                                    else -> "Toca para finalizar ♡"
                                },
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = frameAccent.copy(alpha = 0.85f)
                            )
                        }
                    }
                }
            }
        }
    }

    if (showDisplayEditor) {
        ModalBottomSheet(
            onDismissRequest = { showDisplayEditor = false },
            containerColor = palette.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Editor de Lectura ♡",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = palette.textPrimary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = "Solo aplica a la zona de lectura del episodio",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.textSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Modo de lectura:", style = MaterialTheme.typography.labelLarge, color = palette.primary)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(
                        "light" to "Claro",
                        "beige" to "Beige",
                        "theme" to "Tema",
                        "dark" to "Oscuro"
                    ).forEach { (id, label) ->
                        FilterChip(
                            selected = appearance.vnReaderThemeMode == id,
                            onClick = { onUpdateAppearance { it.copy(vnReaderThemeMode = id) } },
                            label = {
                                Text(label, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth(), maxLines = 1)
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = frameAccent.copy(alpha = 0.18f),
                                selectedLabelColor = frameAccent
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("vn_mode_$id")
                        )
                    }
                }

                Text("Alineación del texto:", style = MaterialTheme.typography.labelLarge, color = palette.primary)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(
                        "justify" to "Justificado",
                        "right" to "Derecha",
                        "left" to "Izq.",
                        "center" to "Centro"
                    ).forEach { (id, label) ->
                        FilterChip(
                            selected = appearance.vnTextAlign == id,
                            onClick = { onUpdateAppearance { it.copy(vnTextAlign = id) } },
                            label = {
                                Text(label, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth(), maxLines = 1)
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = frameAccent.copy(alpha = 0.18f),
                                selectedLabelColor = frameAccent
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("vn_align_$id")
                        )
                    }
                }

                Text(
                    text = "Tamaño de letra: ${appearance.vnTextSizeSp} sp",
                    style = MaterialTheme.typography.labelLarge,
                    color = palette.primary
                )
                Slider(
                    value = appearance.vnTextSizeSp.toFloat(),
                    onValueChange = { v ->
                        onUpdateAppearance { it.copy(vnTextSizeSp = v.toInt().coerceIn(13, 24)) }
                    },
                    valueRange = 13f..24f,
                    colors = SliderDefaults.colors(thumbColor = frameAccent, activeTrackColor = frameAccent),
                    modifier = Modifier.testTag("vn_text_size_slider")
                )

                Button(
                    onClick = { showDisplayEditor = false },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = frameAccent)
                ) {
                    Text("Listo", textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                }
                Spacer(Modifier.height(6.dp))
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
            border = BorderStroke(2.dp, comp.effectiveColor())
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "¡Ruta Verdadera Completada! ♡",
                    style = MaterialTheme.typography.titleLarge,
                    color = comp.effectiveColor(),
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
                RonniepadActionButton(
                    text = "Reclamar recompensas ♡",
                    onClick = onClaimAndGoRoom,
                    overridePrimary = comp.effectiveColor(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("claim_true_route_button")
                )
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

    RonniepadPatternBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 14.dp)
        ) {
            MoreHeader("My Memories ♡", onBack)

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
