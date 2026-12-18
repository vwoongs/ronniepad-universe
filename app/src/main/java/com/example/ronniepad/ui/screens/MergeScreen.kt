package com.example.ronniepad.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyHorizontalGrid
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.MailOutline
import androidx.compose.material.icons.filled.Sell
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ronniepad.R
import com.example.ronniepad.data.catalog.CompanionsCatalog
import com.example.ronniepad.data.catalog.MergeCatalog
import com.example.ronniepad.data.local.ThemeAppearancePrefs
import com.example.ronniepad.model.BoardCellDoc
import com.example.ronniepad.model.LoveOrderDoc
import com.example.ronniepad.model.MergeGeneratorDef
import com.example.ronniepad.model.UserStateDoc
import com.example.ronniepad.ui.components.RonniepadPatternBackground
import com.example.ronniepad.ui.components.ronniepadButtonBrush
import com.example.ronniepad.ui.theme.EnergyAmberColor
import com.example.ronniepad.ui.theme.LocalRonniepadAppearance
import com.example.ronniepad.ui.theme.LocalRonniepadPalette
import com.example.ronniepad.ui.theme.MintSuccess
import com.example.ronniepad.ui.viewmodel.BoardSortOrder
import com.example.ronniepad.ui.viewmodel.OrderCompletionCelebration
import com.example.ronniepad.ui.viewmodel.RonniepadViewModel
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MergeScreen(
    user: UserStateDoc,
    effectiveEnergy: Long,
    secondsToNextEnergy: Long,
    nowEpochMs: Long,
    boardCells: List<BoardCellDoc>,
    orders: List<LoveOrderDoc>,
    selectedCellId: String?,
    multiplier: Int,
    priorityChainByGen: Map<String, String>,
    sortOrder: BoardSortOrder,
    storageCapacity: Int,
    storageSlotIndex: (BoardCellDoc) -> Int,
    celebration: OrderCompletionCelebration?,
    canFulfill: (LoveOrderDoc) -> Boolean,
    onCellTap: (row: Int, col: Int, isStorage: Boolean) -> Unit,
    onCellDrag: (sourceRow: Int, sourceCol: Int, targetRow: Int, targetCol: Int) -> Unit = { _, _, _, _ -> },
    onMoveSelectedToStorage: () -> Unit,
    onGenerate: (String) -> Unit,
    onMultiplierChange: (Int) -> Unit,
    onSetPriorityChain: (String, String?) -> Unit,
    onOrganize: () -> Unit,
    onSellSelected: () -> Unit,
    onDeliverOrder: (LoveOrderDoc) -> Unit,
    onRejectOrder: (LoveOrderDoc) -> Unit,
    onDismissCelebration: () -> Unit,
    onWatchEnergyAd: () -> Unit,
    isSimplifiedBoard: Boolean = false,
    simplifiedBoardAlertMessage: String? = null,
    onToggleSimplifiedBoard: () -> Unit = {},
    onDismissSimplifiedBoardAlert: () -> Unit = {},
    onUpdateAppearance: ((ThemeAppearancePrefs) -> ThemeAppearancePrefs) -> Unit = {}
) {
    val palette = LocalRonniepadPalette.current
    val appearance = LocalRonniepadAppearance.current
    val haptic = LocalHapticFeedback.current
    var showOrdersSheet by remember { mutableStateOf(false) }
    var isStorageExpanded by remember { mutableStateOf(false) }
    var infoGenerator by remember { mutableStateOf<MergeGeneratorDef?>(null) }
    var infoItemCell by remember { mutableStateOf<BoardCellDoc?>(null) }

    val activeOrders = orders.filter { !it.completed }.take(5)
    val readyCount = activeOrders.count { canFulfill(it) }

    val boardMap = remember(boardCells) {
        boardCells.filter { !it.storageSlot }.associateBy { it.row.toInt() to it.col.toInt() }
    }
    val storageMap = remember(boardCells) {
        boardCells.filter { it.storageSlot }.associateBy { storageSlotIndex(it) }
    }
    val selectedCell = remember(boardCells, selectedCellId) {
        boardCells.firstOrNull { it.id == selectedCellId }
    }

    RonniepadPatternBackground {
        // Subtle replaceable scenic stock overlay blended with chosen theme pattern
        Image(
            painter = painterResource(id = R.drawable.img_my_room_scene),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
            alpha = if (palette.isDark) 0.05f else 0.09f
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 560.dp)
                .align(Alignment.Center)
                .padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            // 1. Compact Accent Banner: "Pedidos con Amor ♡" + Circular Simplified Board Toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(18.dp))
                        .clickable { showOrdersSheet = true }
                        .testTag("orders_banner"),
                    shape = RoundedCornerShape(18.dp),
                    color = palette.primary.copy(alpha = if (palette.isDark) 0.22f else 0.14f),
                    border = BorderStroke(1.dp, if (readyCount > 0) MintSuccess else palette.primary.copy(alpha = 0.42f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = palette.primary,
                            modifier = Modifier.size(28.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.MailOutline,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Pedidos con Amor ♡",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = palette.textPrimary,
                                maxLines = 1
                            )
                            Text(
                                text = if (readyCount > 0) {
                                    "¡$readyCount listo para contestar!"
                                } else {
                                    "¡Tienes ${activeOrders.size} pedidos activos!"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = if (readyCount > 0) MintSuccess else palette.textSecondary,
                                maxLines = 1
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy((-6).dp)) {
                            activeOrders.take(3).forEach { ord ->
                                val isCooling = ord.cooldownUntilEpochMs > nowEpochMs
                                if (isCooling) {
                                    Surface(
                                        modifier = Modifier.size(26.dp),
                                        shape = CircleShape,
                                        color = palette.surfaceVariant,
                                        border = BorderStroke(1.dp, palette.border)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text("⏳", fontSize = 11.sp)
                                        }
                                    }
                                } else {
                                    val avatar = if (ord.specialOrder) {
                                        CompanionsCatalog.byId(ord.requesterId).portraitRes
                                    } else {
                                        CompanionsCatalog.npcById(ord.requesterId)?.avatarRes
                                            ?: CompanionsCatalog.companions.first().portraitRes
                                    }
                                    Image(
                                        painter = painterResource(id = avatar),
                                        contentDescription = ord.requesterId,
                                        modifier = Modifier
                                            .size(26.dp)
                                            .clip(CircleShape),
                                        contentScale = ContentScale.Crop
                                    )
                                }
                            }
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = "Abrir pedidos",
                            tint = palette.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                // Intuitive circular button to toggle Simplified (5x6 big items) vs Default (7x9) board
                Surface(
                    onClick = {
                        if (appearance.hapticFeedbackEnabled) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                        onToggleSimplifiedBoard()
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("btn_toggle_simplified_board"),
                    shape = CircleShape,
                    color = if (isSimplifiedBoard) palette.primary else palette.surface.copy(alpha = 0.96f),
                    border = BorderStroke(
                        width = if (isSimplifiedBoard) 1.5.dp else 1.dp,
                        color = if (isSimplifiedBoard) palette.primary else palette.primary.copy(alpha = 0.45f)
                    ),
                    shadowElevation = 2.dp
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isSimplifiedBoard) Icons.Filled.GridOn else Icons.Filled.GridView,
                            contentDescription = if (isSimplifiedBoard) {
                                "Volver al tablero completo (7×9)"
                            } else {
                                "Simplificar tablero (5×6)"
                            },
                            tint = if (isSimplifiedBoard) Color.White else palette.primary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            // Ultra-compact Selection Bar (with dedicated Info icon button)
            if (selectedCell != null) {
                val tierDef = MergeCatalog.tierDef(selectedCell.chainId, selectedCell.tier.toInt())
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = palette.surfaceVariant.copy(alpha = 0.96f),
                    border = BorderStroke(1.dp, palette.primary)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 1.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "${tierDef?.emoji ?: "✨"} ${tierDef?.name ?: selectedCell.chainId} (Nv.${selectedCell.tier})",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = palette.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = { infoItemCell = selectedCell },
                            modifier = Modifier.testTag("btn_selected_item_info")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Info,
                                contentDescription = "Info del ítem",
                                tint = palette.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        if (!selectedCell.storageSlot) {
                            TextButton(
                                onClick = onMoveSelectedToStorage,
                                modifier = Modifier.testTag("btn_store_selected"),
                                contentPadding = PaddingValues(horizontal = 6.dp)
                            ) {
                                Icon(Icons.Filled.Inventory2, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(3.dp))
                                Text("Almacén", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                        TextButton(
                            onClick = onSellSelected,
                            modifier = Modifier.testTag("btn_sell_selected"),
                            contentPadding = PaddingValues(horizontal = 6.dp)
                        ) {
                            Icon(Icons.Filled.Sell, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(3.dp))
                            Text("+${tierDef?.sellCoins ?: 5}", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }

            // 2. Single-Page 7x9 Board (strictly sized within remaining height, zero scroll)
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                val cols = if (isSimplifiedBoard) RonniepadViewModel.SIMPLIFIED_COLS else RonniepadViewModel.BOARD_COLS
                val rows = if (isSimplifiedBoard) RonniepadViewModel.SIMPLIFIED_ROWS else RonniepadViewModel.BOARD_ROWS
                val gridGap = if (isSimplifiedBoard) 4.dp else 2.dp
                val framePad = if (isSimplifiedBoard) 7.dp else 5.dp
                val availW = (maxWidth - framePad * 2 - gridGap * (cols - 1)).coerceAtLeast(140.dp)
                val availH = (maxHeight - framePad * 2 - gridGap * (rows - 1)).coerceAtLeast(162.dp)
                val maxCellCap = if (isSimplifiedBoard) 76.dp else 54.dp
                val cellSize = minOf(availW / cols, availH / rows).coerceIn(18.dp, maxCellCap)
                val boardWidth = cellSize * cols + gridGap * (cols - 1) + framePad * 2

                val density = LocalDensity.current
                val cellSizePx = with(density) { cellSize.toPx() }
                val gapPx = with(density) { gridGap.toPx() }
                val framePadPx = with(density) { framePad.toPx() }
                val stepPx = cellSizePx + gapPx

                var dragSourcePos by remember { mutableStateOf<Pair<Int, Int>?>(null) }
                var dragBoardOffset by remember { mutableStateOf(Offset.Zero) }
                var hoverTargetPos by remember { mutableStateOf<Pair<Int, Int>?>(null) }

                fun pointerToTargetCell(boardPt: Offset): Pair<Int, Int> {
                    val col = ((boardPt.x - framePadPx) / stepPx).toInt().coerceIn(0, cols - 1)
                    val row = ((boardPt.y - framePadPx) / stepPx).toInt().coerceIn(0, rows - 1)
                    return row to col
                }

                Box(modifier = Modifier.width(boardWidth)) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("merge_board_7x9"),
                        shape = RoundedCornerShape(18.dp),
                        color = palette.surface.copy(alpha = 0.92f),
                        border = BorderStroke(1.5.dp, palette.border),
                        shadowElevation = 2.dp
                    ) {
                        Column(
                            modifier = Modifier.padding(framePad),
                            verticalArrangement = Arrangement.spacedBy(gridGap)
                        ) {
                            for (r in 0 until rows) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(gridGap)
                                ) {
                                    for (c in 0 until cols) {
                                        val cell = boardMap[r to c]
                                        val cellId = "r${r}_c${c}"
                                        val isDragSrc = dragSourcePos == (r to c)
                                        val srcCell = dragSourcePos?.let { boardMap[it] }
                                        val hoverTint: Color? = if (hoverTargetPos == (r to c) && dragSourcePos != (r to c) && srcCell != null) {
                                            when {
                                                cell == null -> palette.primary
                                                cell.chainId == srcCell.chainId &&
                                                    cell.tier == srcCell.tier &&
                                                    cell.tier < MergeCatalog.maxTier(srcCell.chainId) -> MintSuccess
                                                else -> Color(0xFFF59E0B)
                                            }
                                        } else null

                                        MergeBoardCell(
                                            cell = cell,
                                            selected = selectedCellId == cellId,
                                            isDraggedSource = isDragSrc,
                                            hoverHighlightColor = hoverTint,
                                            cellSize = cellSize,
                                            onClick = {
                                                if (appearance.hapticFeedbackEnabled) {
                                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                }
                                                onCellTap(r, c, false)
                                            },
                                            onInfoClick = { tapped -> infoItemCell = tapped },
                                            onDragStart = { localPt ->
                                                val boardPt = Offset(
                                                    framePadPx + c * stepPx + localPt.x,
                                                    framePadPx + r * stepPx + localPt.y
                                                )
                                                dragSourcePos = r to c
                                                dragBoardOffset = boardPt
                                                hoverTargetPos = pointerToTargetCell(boardPt)
                                                if (appearance.hapticFeedbackEnabled) {
                                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                }
                                            },
                                            onDragMove = { localPt ->
                                                val boardPt = Offset(
                                                    framePadPx + c * stepPx + localPt.x,
                                                    framePadPx + r * stepPx + localPt.y
                                                )
                                                dragBoardOffset = boardPt
                                                hoverTargetPos = pointerToTargetCell(boardPt)
                                            },
                                            onDragEnd = { localPt ->
                                                val boardPt = Offset(
                                                    framePadPx + c * stepPx + localPt.x,
                                                    framePadPx + r * stepPx + localPt.y
                                                )
                                                val (tr, tc) = pointerToTargetCell(boardPt)
                                                dragSourcePos = null
                                                hoverTargetPos = null
                                                if (appearance.hapticFeedbackEnabled) {
                                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                }
                                                onCellDrag(r, c, tr, tc)
                                            },
                                            onDragCancel = {
                                                dragSourcePos = null
                                                hoverTargetPos = null
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Floating dragged piece preview following the player's finger
                    val draggedCell = dragSourcePos?.let { boardMap[it] }
                    if (draggedCell != null) {
                        val tierDef = MergeCatalog.tierDef(draggedCell.chainId, draggedCell.tier.toInt())
                        if (tierDef != null) {
                            Surface(
                                modifier = Modifier
                                    .offset {
                                        IntOffset(
                                            (dragBoardOffset.x - cellSizePx * 0.55f).roundToInt(),
                                            (dragBoardOffset.y - cellSizePx * 0.65f).roundToInt()
                                        )
                                    }
                                    .size(cellSize * 1.15f),
                                shape = RoundedCornerShape(10.dp),
                                color = palette.surface.copy(alpha = 0.96f),
                                border = BorderStroke(2.dp, palette.primary),
                                shadowElevation = 8.dp
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    if (tierDef.spriteRes != null) {
                                        Image(
                                            painter = painterResource(id = tierDef.spriteRes),
                                            contentDescription = null,
                                            modifier = Modifier.fillMaxSize().padding(3.dp),
                                            contentScale = ContentScale.Fit
                                        )
                                    } else {
                                        Text(
                                            text = tierDef.emoji,
                                            fontSize = (cellSize.value * 0.54f).coerceIn(13f, 26f).sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 3. Inline Collapsible ("Plegable") Almacén Drawer (zero page scroll!)
            AnimatedVisibility(
                visible = isStorageExpanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("collapsible_storage_drawer"),
                    shape = RoundedCornerShape(16.dp),
                    color = palette.surface.copy(alpha = 0.96f),
                    border = BorderStroke(1.dp, palette.primary.copy(alpha = 0.45f)),
                    shadowElevation = 2.dp
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Filled.Inventory2, contentDescription = null, tint = palette.primary, modifier = Modifier.size(16.dp))
                                Text(
                                    text = "Almacén (${storageMap.size}/$storageCapacity) • +3/nivel",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = palette.textPrimary
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = palette.surfaceVariant,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { isStorageExpanded = false }
                                    .testTag("btn_collapse_storage")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text("Plegar", style = MaterialTheme.typography.labelSmall, color = palette.primary)
                                    Icon(Icons.Filled.ExpandLess, contentDescription = "Plegar almacén", tint = palette.primary, modifier = Modifier.size(16.dp))
                                }
                            }
                        }

                        LazyHorizontalGrid(
                            rows = GridCells.Fixed(2),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(84.dp),
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            items(storageCapacity) { slotIdx ->
                                val sCell = storageMap[slotIdx]
                                MergeBoardCell(
                                    cell = sCell,
                                    selected = selectedCellId == "s_$slotIdx",
                                    cellSize = 38.dp,
                                    onClick = { onCellTap(0, slotIdx, true) },
                                    onInfoClick = { tapped -> infoItemCell = tapped }
                                )
                            }
                        }
                    }
                }
            }

            // 4. Condensed Dock: [Almacén (plegable)] + [3 Generadores] + [Organizar]
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier
                        .weight(0.88f)
                        .height(58.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { isStorageExpanded = !isStorageExpanded }
                        .testTag("btn_open_storage"),
                    shape = RoundedCornerShape(14.dp),
                    color = if (isStorageExpanded) palette.primary.copy(alpha = 0.16f) else palette.surface.copy(alpha = 0.95f),
                    border = BorderStroke(1.dp, if (isStorageExpanded) palette.primary else palette.border),
                    shadowElevation = 1.dp
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(3.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("🎒", fontSize = 15.sp)
                            Icon(
                                imageVector = if (isStorageExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                contentDescription = null,
                                tint = palette.primary,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                        Text(
                            text = "Almacén",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 10.sp),
                            color = palette.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${storageMap.size}/$storageCapacity",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                            color = palette.primary
                        )
                    }
                }

                MergeCatalog.generators.forEach { gen ->
                    val genInteraction = remember(gen.id) { MutableInteractionSource() }
                    Card(
                        modifier = Modifier
                            .weight(1.1f)
                            .height(58.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .indication(genInteraction, LocalIndication.current)
                            .pointerInput(gen.id, appearance.hapticFeedbackEnabled) {
                                detectTapGestures(
                                    onPress = { offset ->
                                        val press = PressInteraction.Press(offset)
                                        genInteraction.emit(press)
                                        val released = tryAwaitRelease()
                                        genInteraction.emit(
                                            if (released) PressInteraction.Release(press)
                                            else PressInteraction.Cancel(press)
                                        )
                                    },
                                    onTap = { offset ->
                                        if (offset.x >= size.width * 0.74f && offset.y <= size.height * 0.36f) {
                                            infoGenerator = gen
                                        } else {
                                            if (appearance.hapticFeedbackEnabled) {
                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            }
                                            onGenerate(gen.id)
                                        }
                                    },
                                    onLongPress = {
                                        infoGenerator = gen
                                    }
                                )
                            }
                            .testTag("gen_${gen.id}"),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = palette.surface.copy(alpha = 0.96f)),
                        border = BorderStroke(1.5.dp, Color(gen.accentHex).copy(alpha = 0.65f))
                    ) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 3.dp, vertical = 2.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                if (gen.spriteRes != null) {
                                    Image(
                                        painter = painterResource(id = gen.spriteRes),
                                        contentDescription = gen.title,
                                        modifier = Modifier.size(24.dp)
                                    )
                                } else {
                                    Text(
                                        text = when (gen.id) {
                                            "gen_treasures" -> "🎁"
                                            "gen_vanity" -> "🪞"
                                            else -> "☁️"
                                        },
                                        fontSize = 19.sp
                                    )
                                }
                                Text(
                                    text = gen.title,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 9.5.sp),
                                    color = palette.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Surface(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(top = 2.dp, end = 2.dp)
                                    .size(14.dp)
                                    .testTag("gen_info_${gen.id}"),
                                shape = CircleShape,
                                color = palette.surfaceVariant.copy(alpha = 0.92f),
                                border = BorderStroke(0.5.dp, palette.border.copy(alpha = 0.7f))
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Filled.Info,
                                        contentDescription = "Info de ${gen.title}",
                                        tint = palette.textSecondary,
                                        modifier = Modifier.size(10.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                Surface(
                    modifier = Modifier
                        .weight(0.88f)
                        .height(58.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onOrganize() }
                        .testTag("btn_organize_board"),
                    shape = RoundedCornerShape(14.dp),
                    color = palette.surface.copy(alpha = 0.95f),
                    border = BorderStroke(1.dp, palette.border),
                    shadowElevation = 1.dp
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(3.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.AutoFixHigh,
                                contentDescription = "Organizar tablero",
                                tint = palette.primary,
                                modifier = Modifier.size(15.dp)
                            )
                            Icon(
                                imageVector = if (sortOrder == BoardSortOrder.DESCENDING) {
                                    Icons.Filled.ArrowDownward
                                } else {
                                    Icons.Filled.ArrowUpward
                                },
                                contentDescription = null,
                                tint = palette.secondary,
                                modifier = Modifier.size(11.dp)
                            )
                        }
                        Text(
                            text = "Organizar",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 10.sp),
                            color = palette.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (sortOrder == BoardSortOrder.DESCENDING) "May→Men" else "Men→May",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp),
                            color = palette.primary
                        )
                    }
                }
            }

            // 5. Condensed Bottom Pill Bar: [ x1 | x2 | x3 | ⚡ +30 ]
            Surface(
                shape = RoundedCornerShape(50),
                color = palette.surface.copy(alpha = 0.95f),
                border = BorderStroke(1.dp, palette.border),
                shadowElevation = 1.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf(1, 2, 3).forEach { m ->
                        val active = multiplier == m
                        val pillBrush = if (active) ronniepadButtonBrush(palette, appearance) else SolidColor(Color.Transparent)
                        Surface(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(50))
                                .clickable { onMultiplierChange(m) }
                                .testTag("mult_x$m"),
                            shape = RoundedCornerShape(50),
                            color = Color.Transparent
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .background(pillBrush)
                                    .padding(horizontal = 13.dp, vertical = 5.dp)
                            ) {
                                Text(
                                    text = "x$m",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = if (active) Color.White else palette.textPrimary
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(2.dp))

                    Surface(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(50))
                            .clickable(onClick = onWatchEnergyAd)
                            .testTag("btn_watch_energy_ad"),
                        shape = RoundedCornerShape(50),
                        color = palette.surfaceVariant,
                        border = BorderStroke(1.dp, palette.border)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Bolt,
                                contentDescription = "Ganar +30 energía",
                                tint = EnergyAmberColor,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "+30",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = palette.textPrimary
                            )
                        }
                    }
                }
            }
        }
    }

    // Item Info Dialog (opened via `i` icon on any item or selection bar)
    if (simplifiedBoardAlertMessage != null) {
        AlertDialog(
            onDismissRequest = onDismissSimplifiedBoardAlert,
            title = {
                Text(
                    text = "Tablero simplificado",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = palette.primary
                )
            },
            text = {
                Text(
                    text = simplifiedBoardAlertMessage,
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textPrimary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = onDismissSimplifiedBoardAlert,
                    modifier = Modifier.heightIn(min = 48.dp).testTag("btn_dismiss_simplified_alert")
                ) {
                    Text("Entendido ♡", fontWeight = FontWeight.Bold, color = palette.primary)
                }
            }
        )
    }

    if (infoItemCell != null) {
        val itemCell = infoItemCell!!
        val chain = MergeCatalog.chainById(itemCell.chainId)
        val tierDef = MergeCatalog.tierDef(itemCell.chainId, itemCell.tier.toInt())
        if (chain != null && tierDef != null) {
            AlertDialog(
                onDismissRequest = { infoItemCell = null },
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(tierDef.emoji, fontSize = 24.sp)
                        Column {
                            Text(tierDef.name, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                            Text(
                                text = "${chain.familyName} • ${tierDef.rarity.label}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(chain.accentHex)
                            )
                        }
                    }
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Surface(shape = RoundedCornerShape(10.dp), color = palette.surfaceVariant) {
                                Text(
                                    text = "Nivel ${tierDef.tier}/${chain.tiers.size}",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    color = palette.primary
                                )
                            }
                            Surface(shape = RoundedCornerShape(10.dp), color = palette.surfaceVariant) {
                                Text(
                                    text = "Venta: +${tierDef.sellCoins} monedas",
                                    style = MaterialTheme.typography.labelMedium,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    color = palette.textPrimary
                                )
                            }
                        }
                        Text(
                            text = "Cadena de fusión (${chain.familyName}):",
                            style = MaterialTheme.typography.labelLarge,
                            color = palette.primary
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(chain.tiers) { step ->
                                val isCurrent = step.tier == tierDef.tier
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isCurrent) palette.primary.copy(alpha = 0.2f) else palette.surfaceVariant,
                                    border = BorderStroke(if (isCurrent) 2.dp else 1.dp, if (isCurrent) palette.primary else palette.border)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(step.emoji, fontSize = 18.sp)
                                        Text("Nv.${step.tier}", style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp))
                                    }
                                }
                            }
                        }
                        Text(
                            text = "Combina dos iguales para evolucionar al siguiente nivel.",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textSecondary
                        )
                    }
                },
                confirmButton = {
                    TextButton(onClick = { infoItemCell = null }) { Text("Cerrar") }
                }
            )
        }
    }

    // Generator Info & Priority Family Dialog
    if (infoGenerator != null) {
        val gen = infoGenerator!!
        val selectedPriority = priorityChainByGen[gen.id]
        AlertDialog(
            onDismissRequest = { infoGenerator = null },
            title = { Text("${gen.title} (${gen.associatedWith})") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(gen.subtitle, style = MaterialTheme.typography.bodyMedium)
                    Text(
                        "Rarezas: Common 55% • Uncommon 27% • Rare 14% • Special 4%",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textSecondary
                    )
                    Text("Familia prioritaria (70%):", style = MaterialTheme.typography.titleSmall)
                    FilterChip(
                        selected = selectedPriority == null,
                        onClick = { onSetPriorityChain(gen.id, null) },
                        label = { Text("Aleatoria (Todas)") },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                    gen.chainIds.forEach { cId ->
                        val chain = MergeCatalog.chainById(cId)
                        if (chain != null) {
                            FilterChip(
                                selected = selectedPriority == cId,
                                onClick = { onSetPriorityChain(gen.id, cId) },
                                label = { Text("${chain.tiers.first().emoji} ${chain.familyName}") },
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { infoGenerator = null }) { Text("Cerrar") }
            }
        )
    }

    if (showOrdersSheet) {
        ModalBottomSheet(
            onDismissRequest = { showOrdersSheet = false },
            containerColor = palette.surface
        ) {
            OrdersChatModalSheet(
                orders = orders,
                boardCells = boardCells,
                nowEpochMs = nowEpochMs,
                canFulfill = canFulfill,
                onConfirmDeliverOrder = onDeliverOrder,
                onRejectOrder = onRejectOrder,
                onUpdateAppearance = onUpdateAppearance
            )
        }
    }

    if (celebration != null) {
        OrderCompletionCelebrationDialog(
            celebration = celebration,
            ronnieSkinId = user.ronnieSkinId,
            onAccept = onDismissCelebration
        )
    }
}

@Composable
private fun MergeBoardCell(
    cell: BoardCellDoc?,
    selected: Boolean,
    cellSize: Dp,
    onClick: () -> Unit,
    onInfoClick: (BoardCellDoc) -> Unit,
    isDraggedSource: Boolean = false,
    hoverHighlightColor: Color? = null,
    onDragStart: ((Offset) -> Unit)? = null,
    onDragMove: ((Offset) -> Unit)? = null,
    onDragEnd: ((Offset) -> Unit)? = null,
    onDragCancel: (() -> Unit)? = null
) {
    val palette = LocalRonniepadPalette.current
    val appearance = LocalRonniepadAppearance.current
    val scale by animateFloatAsState(
        targetValue = if (selected && !appearance.boldTextEnabled) 1.05f else 1f,
        animationSpec = spring(),
        label = "cell_scale"
    )
    val tierDef = cell?.let { MergeCatalog.tierDef(it.chainId, it.tier.toInt()) }
    val chain = cell?.let { MergeCatalog.chainById(it.chainId) }

    Surface(
        modifier = Modifier
            .size(cellSize)
            .scale(scale)
            .clip(RoundedCornerShape(8.dp))
            .pointerInput(cell?.id, onDragStart != null) {
                if (onDragStart == null) {
                    detectTapGestures(
                        onTap = { offset ->
                            if (cell != null && offset.x >= size.width * 0.62f && offset.y <= size.height * 0.42f) {
                                onInfoClick(cell)
                            } else {
                                onClick()
                            }
                        },
                        onLongPress = {
                            if (cell != null) onInfoClick(cell)
                        }
                    )
                } else {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        if (cell == null) {
                            val up = waitForUpOrCancellation()
                            if (up != null) onClick()
                            return@awaitEachGesture
                        }
                        var dragged = false
                        var lastPos = down.position
                        val downTime = System.currentTimeMillis()
                        while (true) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull { it.id == down.id }
                            if (change == null) {
                                if (dragged) onDragCancel?.invoke()
                                break
                            }
                            if (!change.pressed) {
                                if (dragged) {
                                    onDragEnd?.invoke(lastPos)
                                } else {
                                    val heldMs = System.currentTimeMillis() - downTime
                                    if (heldMs >= 420L) {
                                        onInfoClick(cell)
                                    } else if (down.position.x >= size.width * 0.62f && down.position.y <= size.height * 0.42f) {
                                        onInfoClick(cell)
                                    } else {
                                        onClick()
                                    }
                                }
                                break
                            }
                            val delta = change.position - down.position
                            if (!dragged && delta.getDistance() > viewConfiguration.touchSlop) {
                                dragged = true
                                onDragStart.invoke(change.position)
                            }
                            if (dragged) {
                                change.consume()
                                lastPos = change.position
                                onDragMove?.invoke(change.position)
                            }
                        }
                    }
                }
            },
        shape = RoundedCornerShape(8.dp),
        color = when {
            hoverHighlightColor != null -> hoverHighlightColor.copy(alpha = 0.24f)
            selected -> palette.primary.copy(alpha = 0.24f)
            cell != null -> Color(chain?.accentHex ?: 0xFFF3E8FF).copy(alpha = 0.22f)
            else -> palette.surfaceVariant.copy(alpha = 0.44f)
        },
        border = BorderStroke(
            width = if (selected || hoverHighlightColor != null) 2.dp else 1.dp,
            color = hoverHighlightColor ?: if (selected) palette.primary else palette.border.copy(alpha = 0.85f)
        )
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.alpha(if (isDraggedSource) 0.24f else 1f)
        ) {
            if (cell != null && tierDef != null) {
                if (tierDef.spriteRes != null) {
                    Image(
                        painter = painterResource(id = tierDef.spriteRes),
                        contentDescription = tierDef.name,
                        modifier = Modifier.fillMaxSize().padding(3.dp),
                        contentScale = ContentScale.Fit
                    )
                } else {
                    Text(
                        text = tierDef.emoji,
                        fontSize = (cellSize.value * 0.46f).coerceIn(11f, 22f).sp
                    )
                }
                // Info `i` icon on every occupied item (top-right corner)
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(1.dp)
                        .size(12.dp),
                    shape = CircleShape,
                    color = palette.surface.copy(alpha = 0.90f)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.Info,
                            contentDescription = "Info de ${tierDef.name}",
                            tint = palette.primary,
                            modifier = Modifier.size(9.dp)
                        )
                    }
                }
                // Tier level pill (bottom-right corner)
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(1.dp),
                    shape = CircleShape,
                    color = palette.surface.copy(alpha = 0.92f)
                ) {
                    Text(
                        text = "${cell.tier}",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp, fontWeight = FontWeight.Bold),
                        color = palette.textPrimary,
                        modifier = Modifier.padding(horizontal = 2.5.dp)
                    )
                }
            }
        }
    }
}
