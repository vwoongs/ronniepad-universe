package com.example.ronniepad.ui.screens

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
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ronniepad.data.catalog.CompanionsCatalog
import com.example.ronniepad.model.BoardCellDoc
import com.example.ronniepad.model.CompanionProgressDoc
import com.example.ronniepad.model.FurnitureSlot
import com.example.ronniepad.model.GarmentSlot
import com.example.ronniepad.model.UserStateDoc
import com.example.ronniepad.ui.components.InteractiveRoomCanvas
import com.example.ronniepad.ui.components.RonniepadPatternBackground
import com.example.ronniepad.ui.components.RonniepadSectionBanner
import com.example.ronniepad.ui.theme.LocalRonniepadPalette
import kotlinx.coroutines.delay

private enum class RoomClosetSheet {
    NONE, RONNIE, COMPANION, FURNITURE, STICKERS
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeRoomScreen(
    user: UserStateDoc,
    companionsProgress: Map<String, CompanionProgressDoc>,
    boardCells: List<BoardCellDoc>,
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
    val activeCompanion = CompanionsCatalog.byId(user.activeCompanionId)
    val companionProg = companionsProgress[activeCompanion.id]
        ?: CompanionProgressDoc(companionId = activeCompanion.id)

    var activeSheet by remember { mutableStateOf(RoomClosetSheet.NONE) }
    var dialogueBubble by remember(activeCompanion.id) { mutableStateOf(activeCompanion.roomGreeting) }
    var companionHappyPulse by remember { mutableStateOf(false) }

    LaunchedEffect(companionHappyPulse) {
        if (companionHappyPulse) {
            delay(1800L)
            companionHappyPulse = false
        }
    }

    RonniepadPatternBackground {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val stageHeight = (maxHeight * if (isGuestMode && showCloudInviteBanner) 0.50f else 0.58f)
                .coerceIn(300.dp, 540.dp)

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                RonniepadSectionBanner(
                    eyebrow = "YOUR LITTLE SPACE",
                    title = "My Room ♡",
                    subtitle = "Decora tu habitación y comparte con ${activeCompanion.name}",
                    icon = Icons.Filled.Spa,
                    accentColor = palette.primary,
                    modifier = Modifier.widthIn(max = 760.dp),
                    trailing = {
                        IconButton(
                            onClick = { activeSheet = RoomClosetSheet.FURNITURE },
                            modifier = Modifier.testTag("home_header_decorate")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Chair,
                                contentDescription = "Decorar habitación",
                                tint = palette.primary
                            )
                        }
                    }
                )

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
                        Button(
                            onClick = onConnectGoogleAccount,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("home_connect_google_button"),
                            contentPadding = PaddingValues(horizontal = 12.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("Nube")
                        }
                    }
                }
            }

            // Room Showcase Card wrapping the interactive Zoomable Room
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 760.dp),
                shape = RoundedCornerShape(26.dp),
                color = palette.surface,
                border = BorderStroke(1.dp, palette.border),
                shadowElevation = 2.dp
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Cozy Room Pill Row + Companion Affinity Mini Badge
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = palette.surfaceVariant,
                            border = BorderStroke(1.dp, palette.border)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Favorite,
                                    contentDescription = null,
                                    tint = palette.primary,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = "A cozy little place",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = palette.textPrimary
                                )
                            }
                        }

                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { activeSheet = RoomClosetSheet.COMPANION }
                                .testTag("room_companion_status_pill"),
                            shape = RoundedCornerShape(50),
                            color = activeCompanion.signatureColor.copy(alpha = 0.12f),
                            border = BorderStroke(1.dp, activeCompanion.signatureColor.copy(alpha = 0.45f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "${activeCompanion.name} • Nv.${companionProg.affinityLevel}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = activeCompanion.signatureColor
                                )
                                LinearProgressIndicator(
                                    progress = { (companionProg.affinityPoints % 50L) / 50f },
                                    modifier = Modifier
                                        .width(38.dp)
                                        .height(4.dp)
                                        .clip(RoundedCornerShape(4.dp)),
                                    color = activeCompanion.signatureColor,
                                    trackColor = palette.surfaceVariant
                                )
                            }
                        }
                    }

                    // Primary Zoomable Interactive Room Viewport
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(stageHeight)
                    ) {
                        InteractiveRoomCanvas(
                            user = user,
                            companionHappyPulse = companionHappyPulse,
                            onTapRonnie = { activeSheet = RoomClosetSheet.RONNIE },
                            onTapCompanion = {
                                dialogueBubble = activeCompanion.interactLines.random()
                                companionHappyPulse = true
                                onInteract(activeCompanion.id)
                            },
                            onMoveSticker = onMoveSticker,
                            onRemoveSticker = onRemoveSticker,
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
                                    dialogueBubble = activeCompanion.interactLines.random()
                                    companionHappyPulse = true
                                    onInteract(activeCompanion.id)
                                } else {
                                    activeSheet = RoomClosetSheet.RONNIE
                                }
                            }
                            .testTag("room_dialogue_banner"),
                        shape = RoundedCornerShape(18.dp),
                        color = palette.surfaceVariant.copy(alpha = 0.72f),
                        border = BorderStroke(
                            1.dp,
                            if (user.showCompanion) activeCompanion.signatureColor.copy(alpha = 0.35f)
                            else palette.border
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (user.showCompanion) {
                                        "${activeCompanion.name} ♡  (Toca para conversar)"
                                    } else {
                                        "Welcome home, ${user.displayName}! ♡"
                                    },
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = if (user.showCompanion) activeCompanion.signatureColor else palette.primary
                                )
                                Text(
                                    text = if (user.showCompanion) dialogueBubble else "Tu refugio pastel te espera. Personaliza tu habitación cuando quieras.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.textPrimary
                                )
                            }
                            Icon(
                                imageVector = Icons.Filled.Favorite,
                                contentDescription = "Interactuar",
                                tint = if (user.showCompanion) activeCompanion.signatureColor else palette.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            // Quick Visibility Toggles (Hide Ronnie, Hide Companion, or Hide Both -> Single sprite auto-centers!)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 760.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = user.showRonnie,
                    onClick = onToggleRonnie,
                    leadingIcon = {
                        Icon(
                            imageVector = if (user.showRonnie) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    label = {
                        Text(
                            text = if (user.showRonnie) "${user.displayName}: Visible" else "${user.displayName}: Oculta",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = palette.surfaceVariant,
                        selectedLabelColor = palette.primary
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("toggle_ronnie_chip")
                )
                FilterChip(
                    selected = user.showCompanion,
                    onClick = onToggleCompanion,
                    leadingIcon = {
                        Icon(
                            imageVector = if (user.showCompanion) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    label = {
                        Text(
                            text = if (user.showCompanion) "${activeCompanion.name}: Visible" else "${activeCompanion.name}: Oculto",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = palette.surfaceVariant,
                        selectedLabelColor = activeCompanion.signatureColor
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("toggle_companion_chip")
                )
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
                    accentColor = activeCompanion.signatureColor,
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
                        dialogueBubble = CompanionsCatalog.byId(id).roomGreeting
                    },
                    onEquipCompanionOutfit = onEquipCompanionOutfit,
                    onTalk = {
                        dialogueBubble = activeCompanion.interactLines.random()
                        companionHappyPulse = true
                        onInteract(activeCompanion.id)
                    },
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
    Surface(
        modifier = modifier
            .heightIn(min = 60.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag(tag),
        shape = RoundedCornerShape(18.dp),
        color = palette.surface,
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.35f)),
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = accentColor.copy(alpha = 0.14f),
                modifier = Modifier.size(30.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = accentColor,
                        modifier = Modifier.size(17.dp)
                    )
                }
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = palette.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
