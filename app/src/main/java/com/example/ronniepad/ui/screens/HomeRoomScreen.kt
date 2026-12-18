package com.example.ronniepad.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Chair
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ronniepad.data.catalog.CompanionsCatalog
import com.example.ronniepad.data.local.CompanionAffinityLimitStore
import com.example.ronniepad.data.local.CycleDialogueCatalog
import com.example.ronniepad.data.local.CycleTrackerState
import com.example.ronniepad.model.BoardCellDoc
import com.example.ronniepad.model.CompanionProgressDoc
import com.example.ronniepad.model.FurnitureSlot
import com.example.ronniepad.model.GarmentSlot
import com.example.ronniepad.model.UserStateDoc
import com.example.ronniepad.ui.components.InteractiveRoomCanvas
import com.example.ronniepad.ui.components.RonniepadActionButton
import com.example.ronniepad.ui.components.RonniepadPatternBackground
import com.example.ronniepad.ui.components.ronniepadButtonBrush
import com.example.ronniepad.ui.theme.LocalRonniepadAppearance
import com.example.ronniepad.ui.theme.LocalRonniepadPalette
import com.example.ronniepad.ui.theme.effectiveColor
import kotlinx.coroutines.delay

private enum class RoomClosetSheet {
    NONE, RONNIE, COMPANION, FURNITURE, STICKERS
}

private const val MAX_ROOM_NAME_CHARS = 24

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeRoomScreen(
    user: UserStateDoc,
    companionsProgress: Map<String, CompanionProgressDoc>,
    boardCells: List<BoardCellDoc>,
    roomName: String = "A cozy place",
    cycleState: CycleTrackerState = CycleTrackerState(),
    onUpdateRoomName: (String) -> Unit = {},
    isGuestMode: Boolean = false,
    showCloudInviteBanner: Boolean = false,
    onConnectGoogleAccount: () -> Unit = {},
    onDismissCloudInvite: () -> Unit = {},
    onToggleRonnie: () -> Unit,
    onToggleCompanion: () -> Unit,
    onSelectRonnieSkin: (String) -> Unit,
    onSelectCompanion: (String) -> Unit,
    onEquipCompanionOutfit: (String, String) -> Unit,
    onEquipOutfit: (String) -> Unit,
    onEquipGarment: (GarmentSlot, String) -> Unit,
    onEquipFurniture: (FurnitureSlot, String) -> Unit,
    onPlaceSticker: (String) -> Unit,
    onMoveSticker: (String, Float, Float) -> Unit,
    onRemoveSticker: (String) -> Unit,
    onInteract: (String) -> Unit,
    onGiftItem: (BoardCellDoc, String) -> Unit
) {
    val palette = LocalRonniepadPalette.current
    val appContext = LocalContext.current.applicationContext
    val affinityLimitStore = remember(appContext) { CompanionAffinityLimitStore(appContext) }
    val activeCompanion = CompanionsCatalog.byId(user.activeCompanionId)
    val companionProg = companionsProgress[activeCompanion.id]
        ?: CompanionProgressDoc(companionId = activeCompanion.id)

    var activeSheet by remember { mutableStateOf(RoomClosetSheet.NONE) }
    var showEditRoomNameDialog by remember { mutableStateOf(false) }
    val activeRank = remember(companionProg.affinityLevel) {
        CompanionsCatalog.currentDialogueRank(companionProg.affinityLevel)
    }
    val activeDialoguePool = remember(activeCompanion.id, companionProg.affinityLevel) {
        CompanionsCatalog.activeDialoguesFor(activeCompanion.id, companionProg.affinityLevel)
    }
    val cycleDialoguePool = remember(activeCompanion.id, cycleState, user.displayName) {
        CycleDialogueCatalog.homeDialoguesFor(activeCompanion.id, cycleState, user.displayName)
    }
    val combinedDialoguePool = remember(activeDialoguePool, cycleDialoguePool) {
        activeDialoguePool + cycleDialoguePool
    }
    val cycleDialogueTexts = remember(cycleDialoguePool) {
        cycleDialoguePool.map { it.text }.toSet()
    }
    var dialogueBubble by remember(activeCompanion.id, companionProg.affinityLevel, cycleState.isModuleEnabled, cycleState.homeDialoguesEnabled) {
        val initialGreeting = if (cycleDialoguePool.isNotEmpty() &&
            (cycleState.isInPeriodWindow() || (cycleState.daysUntilNextStart() ?: 99) in -1..2)
        ) {
            cycleDialoguePool.first().text
        } else {
            CompanionsCatalog.greetingForAffinity(activeCompanion.id, companionProg.affinityLevel)
        }
        mutableStateOf(initialGreeting)
    }
    var companionHappyPulse by remember { mutableStateOf(false) }
    var affinityHeartTrigger by remember(activeCompanion.id) { mutableIntStateOf(0) }
    var showBlinkingAffinityHeart by remember(activeCompanion.id) { mutableStateOf(false) }

    val triggerCompanionDialogue: () -> Unit = {
        val useCycleLine = cycleDialoguePool.isNotEmpty() &&
            dialogueBubble !in cycleDialogueTexts &&
            kotlin.random.Random.nextFloat() < 0.45f
        val sourcePool = if (useCycleLine) cycleDialoguePool else combinedDialoguePool
        val nextLine = sourcePool
            .filter { it.text != dialogueBubble }
            .ifEmpty { sourcePool }
            .random()
        dialogueBubble = nextLine.text
        companionHappyPulse = true
        val gainedAffinity = affinityLimitStore.tryConsumeDialogueAffinityChance(activeCompanion.id)
        if (gainedAffinity) {
            onInteract(activeCompanion.id)
            affinityHeartTrigger++
        } else {
            showBlinkingAffinityHeart = false
        }
    }

    LaunchedEffect(companionHappyPulse) {
        if (companionHappyPulse) {
            delay(1800L)
            companionHappyPulse = false
        }
    }

    LaunchedEffect(affinityHeartTrigger) {
        if (affinityHeartTrigger > 0) {
            showBlinkingAffinityHeart = true
            delay(2800L)
            showBlinkingAffinityHeart = false
        }
    }

    RonniepadPatternBackground {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val fillViewport = maxHeight >= 500.dp

            Column(
                modifier = if (fillViewport) {
                    Modifier
                        .fillMaxSize()
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                } else {
                    Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {

                if (isGuestMode && showCloudInviteBanner) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 760.dp)
                            .testTag("guest_cloud_invite_card"),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = palette.surfaceVariant),
                        border = BorderStroke(1.dp, palette.primary.copy(alpha = 0.45f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CloudUpload,
                                contentDescription = null,
                                tint = palette.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Modo Invitado (guardado local)",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = palette.primary
                                )
                                Text(
                                    text = "Conecta Google cuando quieras para respaldar en la nube",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.textPrimary
                                )
                            }
                            TextButton(
                                onClick = onDismissCloudInvite,
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Text("Ocultar", color = palette.textSecondary)
                            }
                            RonniepadActionButton(
                                text = "Nube",
                                onClick = onConnectGoogleAccount,
                                modifier = Modifier.testTag("home_connect_google_button"),
                                cornerRadius = 14.dp,
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
                            )
                        }
                    }
                }

                // Room Showcase Card wrapping the interactive Zoomable Room (expands to fill space cleanly)
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 760.dp)
                        .then(if (fillViewport) Modifier.weight(1f) else Modifier),
                    shape = RoundedCornerShape(26.dp),
                    color = palette.surface,
                    border = BorderStroke(1.dp, palette.border),
                    shadowElevation = 2.dp
                ) {
                    Column(
                        modifier = Modifier
                            .then(if (fillViewport) Modifier.fillMaxSize() else Modifier.fillMaxWidth())
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Editable Room Name Pill ("A cozy place") + Companion Affinity Mini Badge
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                modifier = Modifier
                                    .weight(1f, fill = false)
                                    .padding(end = 8.dp)
                                    .testTag("room_name_pill"),
                                shape = RoundedCornerShape(50),
                                color = palette.surfaceVariant,
                                border = BorderStroke(1.dp, palette.border)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Favorite,
                                        contentDescription = null,
                                        tint = palette.primary,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = roomName.ifBlank { "A cozy place" },
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = palette.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                }
                            }

                            if (user.showCompanion) {
                                Surface(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .clickable { activeSheet = RoomClosetSheet.COMPANION }
                                        .testTag("room_companion_status_pill"),
                                    shape = RoundedCornerShape(50),
                                    color = activeCompanion.effectiveColor().copy(alpha = 0.12f),
                                    border = BorderStroke(1.dp, activeCompanion.effectiveColor().copy(alpha = 0.45f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = "${activeCompanion.name} • Nv.${companionProg.affinityLevel}",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = activeCompanion.effectiveColor()
                                        )
                                        LinearProgressIndicator(
                                            progress = { (companionProg.affinityPoints % 50L) / 50f },
                                            modifier = Modifier
                                                .width(38.dp)
                                                .height(4.dp)
                                                .clip(RoundedCornerShape(4.dp)),
                                            color = activeCompanion.effectiveColor(),
                                            trackColor = palette.surfaceVariant
                                        )
                                    }
                                }
                            }
                        }

                        // Primary Zoomable Interactive Room Viewport
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .then(if (fillViewport) Modifier.weight(1f) else Modifier.height(290.dp))
                        ) {
                            InteractiveRoomCanvas(
                                user = user,
                                companionHappyPulse = companionHappyPulse,
                                onTapRonnie = { activeSheet = RoomClosetSheet.RONNIE },
                                onTapCompanion = triggerCompanionDialogue,
                                onToggleRonnie = onToggleRonnie,
                                onToggleCompanion = onToggleCompanion,
                                onMoveSticker = onMoveSticker,
                                onRemoveSticker = onRemoveSticker,
                                onEditRoomName = { showEditRoomNameDialog = true },
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        // Minimalist Welcome / Companion Dialogue Strip (matching HTML room-message)
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .clickable {
                                    if (user.showCompanion) {
                                        triggerCompanionDialogue()
                                    } else {
                                        activeSheet = RoomClosetSheet.RONNIE
                                    }
                                }
                                .testTag("room_dialogue_banner"),
                            shape = RoundedCornerShape(18.dp),
                            color = palette.surfaceVariant.copy(alpha = 0.72f),
                            border = BorderStroke(
                                1.dp,
                                if (user.showCompanion) activeCompanion.effectiveColor().copy(alpha = 0.35f)
                                else palette.border
                            )
                        ) {
                            Box(modifier = Modifier.fillMaxWidth()) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 14.dp, top = 10.dp, bottom = 10.dp, end = 28.dp),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = if (user.showCompanion) {
                                                "${activeCompanion.name} ♡"
                                            } else {
                                                "Welcome home, ${user.displayName}! ♡"
                                            },
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                            color = if (user.showCompanion) activeCompanion.effectiveColor() else palette.primary
                                        )
                                        if (user.showCompanion) {
                                            Surface(
                                                shape = RoundedCornerShape(50),
                                                color = activeCompanion.effectiveColor().copy(alpha = 0.14f)
                                            ) {
                                                Text(
                                                    text = activeRank.label,
                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                    color = activeCompanion.effectiveColor(),
                                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                                )
                                            }
                                            if (dialogueBubble in cycleDialogueTexts) {
                                                Surface(
                                                    shape = RoundedCornerShape(50),
                                                    color = Color(0xFFE56B8D).copy(alpha = 0.16f)
                                                ) {
                                                    Text(
                                                        text = "Cuidado ♡",
                                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                        color = Color(0xFFE56B8D),
                                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    Text(
                                        text = if (user.showCompanion) dialogueBubble else "Tu refugio pastel te espera. Personaliza tu habitación cuando quieras.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = palette.textPrimary
                                    )
                                }

                                androidx.compose.animation.AnimatedVisibility(
                                    visible = user.showCompanion && showBlinkingAffinityHeart,
                                    enter = fadeIn(tween(150)),
                                    exit = fadeOut(tween(300)),
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(top = 8.dp, end = 10.dp)
                                ) {
                                    BlinkingAffinityCornerHeart(color = activeCompanion.effectiveColor())
                                }
                            }
                        }
                    }
                }

                // 4 Colorful Minimalist Quick Action Pills (matching HTML quick-actions aesthetic)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 760.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    RoomClosetButton(
                        icon = Icons.Filled.Face,
                        label = "Ronnie",
                        accentColor = palette.primary,
                        onClick = { activeSheet = RoomClosetSheet.RONNIE },
                        tag = "btn_closet_ronnie",
                        modifier = Modifier.weight(1f)
                    )
                    RoomClosetButton(
                        icon = Icons.Filled.Groups,
                        label = "Chico",
                        accentColor = activeCompanion.effectiveColor(),
                        onClick = { activeSheet = RoomClosetSheet.COMPANION },
                        tag = "btn_closet_companion",
                        modifier = Modifier.weight(1f)
                    )
                    RoomClosetButton(
                        icon = Icons.Filled.Chair,
                        label = "Muebles",
                        accentColor = Color(0xFF9B72CF),
                        onClick = { activeSheet = RoomClosetSheet.FURNITURE },
                        tag = "btn_closet_furniture",
                        modifier = Modifier.weight(1f)
                    )
                    RoomClosetButton(
                        icon = Icons.Filled.AutoAwesome,
                        label = "Stickers",
                        accentColor = Color(0xFFF59E0B),
                        onClick = { activeSheet = RoomClosetSheet.STICKERS },
                        tag = "btn_closet_stickers",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }

    if (activeSheet != RoomClosetSheet.NONE) {
        ModalBottomSheet(
            onDismissRequest = { activeSheet = RoomClosetSheet.NONE },
            containerColor = palette.surface
        ) {
            when (activeSheet) {
                RoomClosetSheet.RONNIE -> RonnieWardrobeSheet(
                    user = user,
                    onToggleRonnie = onToggleRonnie,
                    onSelectRonnieSkin = onSelectRonnieSkin,
                    onEquipOutfit = onEquipOutfit,
                    onEquipGarment = onEquipGarment
                )
                RoomClosetSheet.COMPANION -> CompanionWardrobeSheet(
                    user = user,
                    activeCompanion = activeCompanion,
                    companionsProgress = companionsProgress,
                    boardCells = boardCells,
                    onToggleCompanion = onToggleCompanion,
                    onSelectCompanion = { id ->
                        onSelectCompanion(id)
                        val level = companionsProgress[id]?.affinityLevel ?: 1L
                        dialogueBubble = CompanionsCatalog.greetingForAffinity(id, level)
                    },
                    onEquipCompanionOutfit = onEquipCompanionOutfit,
                    onTalk = triggerCompanionDialogue,
                    onGift = { cell ->
                        dialogueBubble = activeCompanion.giftReactionLine
                        companionHappyPulse = true
                        onGiftItem(cell, activeCompanion.id)
                    }
                )
                RoomClosetSheet.FURNITURE -> FurnitureClosetSheet(
                    user = user,
                    onEquipFurniture = onEquipFurniture
                )
                RoomClosetSheet.STICKERS -> StickersClosetSheet(
                    user = user,
                    onPlaceSticker = onPlaceSticker,
                    onRemovePlacedSticker = onRemoveSticker
                )
                RoomClosetSheet.NONE -> Unit
            }
        }
    }

    if (showEditRoomNameDialog) {
        var draftRoomName by remember(roomName) { mutableStateOf(roomName) }
        AlertDialog(
            onDismissRequest = { showEditRoomNameDialog = false },
            containerColor = palette.surface,
            title = {
                Text(
                    text = "Nombre de tu habitación ♡",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = palette.primary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(
                        value = draftRoomName,
                        onValueChange = { draftRoomName = it.take(MAX_ROOM_NAME_CHARS) },
                        label = { Text("Nombre personalizado") },
                        singleLine = true,
                        supportingText = {
                            Text(
                                text = "${draftRoomName.length}/$MAX_ROOM_NAME_CHARS caracteres",
                                color = palette.textSecondary
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("room_name_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateRoomName(draftRoomName.trim().take(MAX_ROOM_NAME_CHARS).ifBlank { "A cozy place" })
                        showEditRoomNameDialog = false
                    },
                    modifier = Modifier.heightIn(min = 48.dp).testTag("room_name_save"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Guardar", textAlign = TextAlign.Center)
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { showEditRoomNameDialog = false },
                    modifier = Modifier.heightIn(min = 48.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Cancelar", textAlign = TextAlign.Center)
                }
            }
        )
    }
}

@Composable
private fun RoomClosetButton(
    icon: ImageVector,
    label: String,
    accentColor: Color,
    onClick: () -> Unit,
    tag: String,
    modifier: Modifier = Modifier
) {
    val palette = LocalRonniepadPalette.current
    val appearance = LocalRonniepadAppearance.current
    val iconBrush = ronniepadButtonBrush(
        palette = palette,
        appearance = appearance,
        overridePrimary = if (appearance.useCustomButtonColors) null else accentColor,
        overrideSecondary = if (appearance.useCustomButtonColors) null else palette.secondary
    )
    Surface(
        modifier = modifier
            .heightIn(min = 60.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag(tag),
        shape = RoundedCornerShape(18.dp),
        color = palette.surface.copy(alpha = 0.94f),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.38f)),
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(iconBrush),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = Color.White,
                    modifier = Modifier.size(17.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = palette.textPrimary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun BlinkingAffinityCornerHeart(color: Color) {
    val transition = rememberInfiniteTransition(label = "affinity_heart_blink")
    val blinkAlpha by transition.animateFloat(
        initialValue = 1f,
        targetValue = 0.18f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 280),
            repeatMode = RepeatMode.Reverse
        ),
        label = "affinity_heart_alpha"
    )
    val blinkScale by transition.animateFloat(
        initialValue = 1.12f,
        targetValue = 0.86f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 280),
            repeatMode = RepeatMode.Reverse
        ),
        label = "affinity_heart_scale"
    )
    Icon(
        imageVector = Icons.Filled.Favorite,
        contentDescription = "Afinidad aumentada",
        tint = color,
        modifier = Modifier
            .size(14.dp)
            .scale(blinkScale)
            .alpha(blinkAlpha)
            .testTag("room_affinity_blink_heart")
    )
}

