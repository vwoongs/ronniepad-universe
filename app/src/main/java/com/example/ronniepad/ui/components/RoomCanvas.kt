package com.example.ronniepad.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import android.os.SystemClock
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.ronniepad.R
import com.example.ronniepad.data.catalog.CompanionsCatalog
import com.example.ronniepad.data.catalog.CustomizationCatalog
import com.example.ronniepad.model.CompanionInfo
import com.example.ronniepad.model.CompanionOutfitDef
import com.example.ronniepad.model.FurnitureItem
import com.example.ronniepad.model.PlacedSticker
import com.example.ronniepad.model.UserStateDoc
import com.example.ronniepad.ui.theme.LocalRonniepadPalette
import com.example.ronniepad.ui.theme.effectiveColor
import kotlin.math.roundToInt

@Composable
fun InteractiveRoomCanvas(
    user: UserStateDoc,
    companionHappyPulse: Boolean,
    onTapRonnie: () -> Unit,
    onTapCompanion: () -> Unit,
    onToggleRonnie: () -> Unit = {},
    onToggleCompanion: () -> Unit = {},
    onMoveSticker: (placementId: String, xRatio: Float, yRatio: Float) -> Unit,
    onRemoveSticker: (placementId: String) -> Unit,
    onEditRoomName: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val palette = LocalRonniepadPalette.current
    val density = LocalDensity.current
    val activeCompanion = CompanionsCatalog.byId(user.activeCompanionId)
    val companionOutfit = CustomizationCatalog.companionOutfitFor(activeCompanion.id, user.companionOutfits)
    val placedStickers = remember(user.placedStickers) {
        CustomizationCatalog.parsePlacedStickers(user.placedStickers)
    }

    var scale by remember { mutableFloatStateOf(1f) }
    var panX by remember { mutableFloatStateOf(0f) }
    var panY by remember { mutableFloatStateOf(0f) }
    var selectedStickerId by remember { mutableStateOf<String?>(null) }
    var showViewMenu by remember { mutableStateOf(false) }
    var lastViewMenuDismissUptimeMs by remember { mutableLongStateOf(0L) }

    val ronnieTargetX = when {
        user.showRonnie && user.showCompanion -> 0.34f
        else -> 0.50f
    }
    val companionTargetX = when {
        user.showRonnie && user.showCompanion -> 0.66f
        else -> 0.50f
    }
    val ronnieX by animateFloatAsState(
        targetValue = ronnieTargetX,
        animationSpec = spring(stiffness = 380f, dampingRatio = 0.78f),
        label = "ronnieX"
    )
    val companionX by animateFloatAsState(
        targetValue = companionTargetX,
        animationSpec = spring(stiffness = 380f, dampingRatio = 0.78f),
        label = "companionX"
    )

    BoxWithConstraints(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .clipToBounds()
            .background(palette.surface)
            .border(BorderStroke(1.5.dp, palette.border), RoundedCornerShape(24.dp))
            .testTag("interactive_room_canvas")
    ) {
        val widthPx = with(density) { maxWidth.toPx() }.coerceAtLeast(1f)
        val heightPx = with(density) { maxHeight.toPx() }.coerceAtLeast(1f)

        fun clampPan(nx: Float, ny: Float, s: Float): Pair<Float, Float> {
            val maxPanX = ((s - 1f) * widthPx) / 2f
            val maxPanY = ((s - 1f) * heightPx) / 2f
            return nx.coerceIn(-maxPanX, maxPanX) to ny.coerceIn(-maxPanY, maxPanY)
        }

        // Zoom & Pan container
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTransformGestures { _, pan, zoom, _ ->
                        val nextScale = (scale * zoom).coerceIn(1.0f, 2.6f)
                        val (cx, cy) = clampPan(panX + pan.x, panY + pan.y, nextScale)
                        scale = nextScale
                        panX = cx
                        panY = cy
                    }
                }
                .clickable(
                    interactionSource = null,
                    indication = null,
                    onClick = { selectedStickerId = null }
                )
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                    translationX = panX
                    translationY = panY
                }
        ) {
            // 1. Base Cozy Room Backdrop
            Image(
                painter = painterResource(id = R.drawable.img_my_room_scene),
                contentDescription = "Habitación My Room",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.Transparent,
                                palette.background.copy(alpha = 0.16f)
                            )
                        )
                    )
            )

            // 2. Fixed Anchor Furniture Slots (visually updates when changed in Armario Muebles)
            val wallFurn = CustomizationCatalog.furnitureById(user.wallFurnitureId)
            val lampFurn = CustomizationCatalog.furnitureById(user.lampFurnitureId)
            val bedFurn = CustomizationCatalog.furnitureById(user.bedFurnitureId)
            val plantFurn = CustomizationCatalog.furnitureById(user.plantFurnitureId)
            val rugFurn = CustomizationCatalog.furnitureById(user.rugFurnitureId)

            if (wallFurn != null && wallFurn.id != "none") {
                FixedWallFurnitureSlot(
                    item = wallFurn,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 14.dp)
                )
            }

            if (bedFurn != null && bedFurn.id != "none") {
                FixedBedFurnitureSlot(
                    item = bedFurn,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(start = 14.dp, bottom = 56.dp)
                )
            }

            if (lampFurn != null && lampFurn.id != "none") {
                FixedLampFurnitureSlot(
                    item = lampFurn,
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(start = 12.dp, bottom = 20.dp)
                )
            }

            if (plantFurn != null && plantFurn.id != "none") {
                FixedPlantFurnitureSlot(
                    item = plantFurn,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 14.dp, bottom = 58.dp)
                )
            }

            if (rugFurn != null && rugFurn.id != "none") {
                FixedRugFurnitureSlot(
                    item = rugFurn,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 14.dp)
                )
            }

            // 3. Editable Ronnie Sprite (auto-centers when companion is hidden)
            if (user.showRonnie) {
                val rWidthDp = 128.dp
                val rHeightDp = 212.dp
                val rWidthPx = with(density) { rWidthDp.toPx() }
                val rHeightPx = with(density) { rHeightDp.toPx() }
                val rx = (ronnieX * widthPx - rWidthPx / 2f).roundToInt()
                val ry = (0.58f * heightPx - rHeightPx / 2f).roundToInt()

                RonnieLayeredSprite(
                    user = user,
                    onClick = onTapRonnie,
                    modifier = Modifier
                        .offset { IntOffset(rx, ry) }
                        .size(rWidthDp, rHeightDp)
                        .zIndex(2f)
                )
            }

            // 4. Selectable & Dressable Companion Sprite (auto-centers when Ronnie is hidden)
            if (user.showCompanion) {
                val cWidthDp = 132.dp
                val cHeightDp = 218.dp
                val cWidthPx = with(density) { cWidthDp.toPx() }
                val cHeightPx = with(density) { cHeightDp.toPx() }
                val cx = (companionX * widthPx - cWidthPx / 2f).roundToInt()
                val cy = (0.57f * heightPx - cHeightPx / 2f).roundToInt()

                CompanionLayeredSprite(
                    companion = activeCompanion,
                    outfit = companionOutfit,
                    isHappy = companionHappyPulse,
                    onClick = onTapCompanion,
                    modifier = Modifier
                        .offset { IntOffset(cx, cy) }
                        .size(cWidthDp, cHeightDp)
                        .zIndex(2f)
                )
            }

            // 5. Movable Accessory Stickers (freely draggable anywhere in the room!)
            placedStickers.forEach { sticker ->
                val def = CustomizationCatalog.stickerById(sticker.stickerId) ?: return@forEach
                val isSelected = selectedStickerId == sticker.placementId
                var dragX by remember(sticker.placementId, sticker.xRatio) {
                    mutableFloatStateOf(sticker.xRatio)
                }
                var dragY by remember(sticker.placementId, sticker.yRatio) {
                    mutableFloatStateOf(sticker.yRatio)
                }
                val sizeDp = 54.dp
                val sizePx = with(density) { sizeDp.toPx() }
                val px = (dragX * widthPx - sizePx / 2f).roundToInt()
                val py = (dragY * heightPx - sizePx / 2f).roundToInt()

                Box(
                    modifier = Modifier
                        .offset { IntOffset(px, py) }
                        .zIndex(if (isSelected) 5f else 3f)
                        .pointerInput(sticker.placementId, widthPx, heightPx, scale) {
                            detectDragGestures(
                                onDragStart = { selectedStickerId = sticker.placementId },
                                onDrag = { change, dragAmount ->
                                    change.consume()
                                    dragX = (dragX + (dragAmount.x / (widthPx * scale))).coerceIn(0.08f, 0.92f)
                                    dragY = (dragY + (dragAmount.y / (heightPx * scale))).coerceIn(0.12f, 0.90f)
                                },
                                onDragEnd = {
                                    onMoveSticker(sticker.placementId, dragX, dragY)
                                }
                            )
                        }
                ) {
                    Surface(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(sizeDp)
                            .clip(CircleShape)
                            .clickable {
                                selectedStickerId = if (isSelected) null else sticker.placementId
                            }
                            .testTag("room_sticker_${sticker.placementId}"),
                        shape = CircleShape,
                        color = Color(def.bgHex).copy(alpha = 0.92f),
                        border = BorderStroke(
                            width = if (isSelected) 2.5.dp else 1.5.dp,
                            color = if (isSelected) palette.primary else Color.White.copy(alpha = 0.9f)
                        ),
                        shadowElevation = if (isSelected) 8.dp else 4.dp
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            if (def.spriteRes != null) {
                                Image(
                                    painter = painterResource(id = def.spriteRes),
                                    contentDescription = def.name,
                                    modifier = Modifier.fillMaxSize().padding(6.dp),
                                    contentScale = ContentScale.Fit
                                )
                            } else {
                                Text(text = def.emoji, fontSize = 24.sp)
                            }
                        }
                    }

                    if (isSelected) {
                        IconButton(
                            onClick = {
                                selectedStickerId = null
                                onRemoveSticker(sticker.placementId)
                            },
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .offset(x = 12.dp, y = (-12).dp)
                                .testTag("remove_sticker_${sticker.placementId}")
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(22.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = "Guardar sticker en armario",
                                    tint = Color.White,
                                    modifier = Modifier.padding(3.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Single Corner Menu Button (Ronnie visibility, Selected Companion visibility & Zoom)
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(6.dp)
        ) {
            IconButton(
                onClick = {
                    val now = SystemClock.uptimeMillis()
                    if (showViewMenu) {
                        showViewMenu = false
                    } else if (now - lastViewMenuDismissUptimeMs > 250L) {
                        showViewMenu = true
                    }
                },
                modifier = Modifier.testTag("room_view_menu_button")
            ) {
                Surface(
                    shape = CircleShape,
                    color = palette.surface.copy(alpha = 0.92f),
                    border = BorderStroke(1.dp, palette.border),
                    shadowElevation = 3.dp,
                    modifier = Modifier.size(38.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.Tune,
                            contentDescription = "Controles de vista y zoom",
                            tint = palette.primary,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }

            DropdownMenu(
                expanded = showViewMenu,
                onDismissRequest = {
                    showViewMenu = false
                    lastViewMenuDismissUptimeMs = SystemClock.uptimeMillis()
                },
                containerColor = palette.surface
            ) {
                Text(
                    text = "Vista de habitación ♡",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = palette.primary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                )
                HorizontalDivider(color = palette.border)
                DropdownMenuItem(
                    text = {
                        Row(
                            modifier = Modifier.widthIn(min = 210.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Edit,
                                contentDescription = null,
                                tint = palette.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Editar nombre de habitación",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                color = palette.textPrimary
                            )
                        }
                    },
                    onClick = {
                        showViewMenu = false
                        onEditRoomName()
                    },
                    modifier = Modifier.testTag("room_edit_name_menu_item")
                )
                HorizontalDivider(color = palette.border)
                DropdownMenuItem(
                    text = {
                        Row(
                            modifier = Modifier.widthIn(min = 210.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = if (user.showRonnie) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                                    contentDescription = null,
                                    tint = if (user.showRonnie) palette.primary else palette.textSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = user.displayName,
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = palette.textPrimary
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (user.showRonnie) palette.primary.copy(alpha = 0.14f) else palette.surfaceVariant
                            ) {
                                Text(
                                    text = if (user.showRonnie) "Visible" else "Oculta",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (user.showRonnie) palette.primary else palette.textSecondary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    },
                    onClick = onToggleRonnie,
                    modifier = Modifier.testTag("toggle_ronnie_chip")
                )
                DropdownMenuItem(
                    text = {
                        Row(
                            modifier = Modifier.widthIn(min = 210.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = if (user.showCompanion) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                                    contentDescription = null,
                                    tint = if (user.showCompanion) activeCompanion.effectiveColor() else palette.textSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = activeCompanion.name,
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = palette.textPrimary
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (user.showCompanion) activeCompanion.effectiveColor().copy(alpha = 0.14f) else palette.surfaceVariant
                            ) {
                                Text(
                                    text = if (user.showCompanion) "Visible" else "Oculto",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (user.showCompanion) activeCompanion.effectiveColor() else palette.textSecondary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    },
                    onClick = onToggleCompanion,
                    modifier = Modifier.testTag("toggle_companion_chip")
                )
                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), color = palette.border)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Zoom de habitación",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = palette.textSecondary,
                        textAlign = TextAlign.Center
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        IconButton(
                            onClick = {
                                val next = (scale - 0.35f).coerceIn(1.0f, 2.6f)
                                val (cx, cy) = clampPan(panX, panY, next)
                                scale = next
                                panX = cx
                                panY = cy
                            },
                            modifier = Modifier.testTag("room_zoom_out")
                        ) {
                            Icon(Icons.Filled.Remove, contentDescription = "Alejar habitación", tint = palette.textPrimary)
                        }
                        Text(
                            text = "${(scale * 100).roundToInt()}%",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = palette.primary,
                            modifier = Modifier.padding(horizontal = 6.dp)
                        )
                        IconButton(
                            onClick = {
                                val next = (scale + 0.35f).coerceIn(1.0f, 2.6f)
                                val (cx, cy) = clampPan(panX, panY, next)
                                scale = next
                                panX = cx
                                panY = cy
                            },
                            modifier = Modifier.testTag("room_zoom_in")
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = "Acercar habitación", tint = palette.textPrimary)
                        }
                        if (scale > 1.02f) {
                            IconButton(
                                onClick = {
                                    scale = 1f
                                    panX = 0f
                                    panY = 0f
                                },
                                modifier = Modifier.testTag("room_zoom_reset")
                            ) {
                                Icon(Icons.Filled.RestartAlt, contentDescription = "Restablecer zoom", tint = palette.secondary)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RonnieLayeredSprite(
    user: UserStateDoc,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalRonniepadPalette.current
    val skin = CustomizationCatalog.ronnieSkinById(user.ronnieSkinId)
    val outfitBundle = CustomizationCatalog.outfitById(user.equippedOutfitId)
    val hair = CustomizationCatalog.garmentById(user.equippedHairId)
    val top = CustomizationCatalog.garmentById(user.equippedTopId)
    val bottom = CustomizationCatalog.garmentById(user.equippedBottomId)
    val shoes = CustomizationCatalog.garmentById(user.equippedShoesId)
    val acc = CustomizationCatalog.garmentById(user.equippedAccessoryId)

    val hairColor = Color(hair?.colorHex ?: 0xFF7B4F3E)
    val skinAccent = Color(skin.baseAccentHex)
    val topColor = Color(top?.colorHex ?: 0xFFF9A8D4)
    val bottomColor = Color(bottom?.colorHex ?: 0xFFFDF2F8)
    val shoesColor = Color(shoes?.colorHex ?: 0xFF684D60)
    val accEmoji = when (acc?.id) {
        "acc_carrot_clip" -> "🥕"
        "acc_star_beret" -> "⭐"
        "acc_none" -> ""
        else -> "🎀"
    }

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .testTag("sprite_ronnie"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Bottom
    ) {
        if (outfitBundle?.spriteRes != null) {
            Image(
                painter = painterResource(id = outfitBundle.spriteRes),
                contentDescription = "Sprite de Ronnie",
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentScale = ContentScale.Fit
            )
        } else {
            // Head + Skin base + Hair layer + Accessory layer
            Box(
                modifier = Modifier.size(76.dp),
                contentAlignment = Alignment.Center
            ) {
                // Back hair halo reflecting chosen hair color + skin accent
                Box(
                    modifier = Modifier
                        .size(74.dp)
                        .clip(CircleShape)
                        .background(hairColor.copy(alpha = 0.88f))
                        .border(2.dp, skinAccent, CircleShape)
                )
                Image(
                    painter = painterResource(id = skin.portraitRes),
                    contentDescription = "${skin.name} (${hair?.name ?: "Peinado"})",
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
                // Subtle hair tint glaze so hair color swaps read immediately
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(hairColor.copy(alpha = 0.20f))
                )
                if (accEmoji.isNotEmpty()) {
                    Surface(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .size(24.dp),
                        shape = CircleShape,
                        color = palette.surface.copy(alpha = 0.94f),
                        border = BorderStroke(1.dp, palette.border)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(accEmoji, fontSize = 12.sp)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(2.dp))

            // Torso / Top garment layer
            Surface(
                modifier = Modifier
                    .width(56.dp)
                    .height(44.dp),
                shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomStart = 6.dp, bottomEnd = 6.dp),
                color = topColor,
                border = BorderStroke(1.5.dp, Color.White)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text("♡", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
            }

            // Skirt / Bottom garment layer
            Surface(
                modifier = Modifier
                    .width(64.dp)
                    .height(28.dp),
                shape = RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp, bottomStart = 14.dp, bottomEnd = 14.dp),
                color = bottomColor,
                border = BorderStroke(1.5.dp, Color.White)
            ) {}

            // Legs + Shoes layer
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.padding(top = 2.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 14.dp, height = 12.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(shoesColor)
                        .border(1.dp, Color.White, RoundedCornerShape(6.dp))
                )
                Box(
                    modifier = Modifier
                        .size(width = 14.dp, height = 12.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(shoesColor)
                        .border(1.dp, Color.White, RoundedCornerShape(6.dp))
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = palette.surface.copy(alpha = 0.92f),
            border = BorderStroke(1.dp, palette.primary.copy(alpha = 0.45f))
        ) {
            Text(
                text = "${user.displayName} ♡",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = palette.primary,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
            )
        }
    }
}

@Composable
private fun CompanionLayeredSprite(
    companion: CompanionInfo,
    outfit: CompanionOutfitDef,
    isHappy: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalRonniepadPalette.current
    val portraitRes = if (isHappy) companion.happyRes else companion.portraitRes
    val primaryOutfit = Color(outfit.primaryHex)
    val accentOutfit = Color(outfit.accentHex)

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .testTag("sprite_companion"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Bottom
    ) {
        if (outfit.spriteRes != null) {
            Image(
                painter = painterResource(id = outfit.spriteRes),
                contentDescription = companion.name,
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentScale = ContentScale.Fit
            )
        } else {
            Box(
                modifier = Modifier.size(78.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(76.dp)
                        .clip(CircleShape)
                        .background(companion.effectiveColor().copy(alpha = 0.25f))
                        .border(2.dp, companion.effectiveColor(), CircleShape)
                )
                Image(
                    painter = painterResource(id = portraitRes),
                    contentDescription = companion.name,
                    modifier = Modifier
                        .size(68.dp)
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
                if (isHappy) {
                    Icon(
                        imageVector = Icons.Filled.Favorite,
                        contentDescription = null,
                        tint = companion.effectiveColor(),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .size(22.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(2.dp))

            // Companion Jacket / Outfit torso layer
            Surface(
                modifier = Modifier
                    .width(62.dp)
                    .height(50.dp),
                shape = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomStart = 8.dp, bottomEnd = 8.dp),
                color = primaryOutfit,
                border = BorderStroke(1.5.dp, Color.White)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .width(26.dp)
                            .height(6.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(accentOutfit)
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(outfit.badgeEmoji, fontSize = 14.sp)
                }
            }

            // Pants + Boots layer
            Surface(
                modifier = Modifier
                    .width(56.dp)
                    .height(34.dp),
                shape = RoundedCornerShape(bottomStart = 10.dp, bottomEnd = 10.dp),
                color = primaryOutfit.copy(alpha = 0.78f),
                border = BorderStroke(1.dp, Color.White)
            ) {}
        }

        Spacer(modifier = Modifier.height(4.dp))
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = palette.surface.copy(alpha = 0.92f),
            border = BorderStroke(1.dp, companion.effectiveColor().copy(alpha = 0.6f))
        ) {
            Text(
                text = "${companion.name} • ${outfit.badgeEmoji}",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = companion.effectiveColor(),
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
            )
        }
    }
}

@Composable
private fun FixedWallFurnitureSlot(item: FurnitureItem, modifier: Modifier = Modifier) {
    if (item.spriteRes != null) {
        Image(
            painter = painterResource(id = item.spriteRes),
            contentDescription = item.name,
            modifier = modifier.size(160.dp, 46.dp),
            contentScale = ContentScale.Fit
        )
        return
    }
    val primary = Color(item.primaryHex)
    val accent = Color(item.accentHex)
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = primary.copy(alpha = 0.85f),
        border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.9f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(accent))
            Text(
                text = item.name,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = Color(0xFF4C3B69)
            )
            Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(accent))
        }
    }
}

@Composable
private fun FixedBedFurnitureSlot(item: FurnitureItem, modifier: Modifier = Modifier) {
    if (item.spriteRes != null) {
        Image(
            painter = painterResource(id = item.spriteRes),
            contentDescription = item.name,
            modifier = modifier.size(124.dp, 86.dp),
            contentScale = ContentScale.Fit
        )
        return
    }
    val primary = Color(item.primaryHex)
    val accent = Color(item.accentHex)
    Canvas(modifier = modifier.size(116.dp, 72.dp)) {
        // Headboard
        drawRoundRect(
            color = accent,
            topLeft = Offset(0f, 6f),
            size = Size(size.width * 0.30f, size.height * 0.82f),
            cornerRadius = CornerRadius(14f, 14f)
        )
        // Mattress / blanket
        drawRoundRect(
            color = primary,
            topLeft = Offset(size.width * 0.14f, size.height * 0.34f),
            size = Size(size.width * 0.84f, size.height * 0.54f),
            cornerRadius = CornerRadius(16f, 16f)
        )
        // Pillow
        drawRoundRect(
            color = Color.White.copy(alpha = 0.92f),
            topLeft = Offset(size.width * 0.18f, size.height * 0.24f),
            size = Size(size.width * 0.24f, size.height * 0.20f),
            cornerRadius = CornerRadius(10f, 10f)
        )
    }
}

@Composable
private fun FixedLampFurnitureSlot(item: FurnitureItem, modifier: Modifier = Modifier) {
    if (item.spriteRes != null) {
        Image(
            painter = painterResource(id = item.spriteRes),
            contentDescription = item.name,
            modifier = modifier.size(48.dp, 68.dp),
            contentScale = ContentScale.Fit
        )
        return
    }
    val glow = Color(item.primaryHex)
    val shade = Color(item.accentHex)
    Canvas(modifier = modifier.size(46.dp, 58.dp)) {
        drawCircle(color = glow.copy(alpha = 0.35f), radius = size.minDimension * 0.52f, center = Offset(size.width / 2f, size.height * 0.32f))
        drawRoundRect(
            color = shade,
            topLeft = Offset(size.width * 0.20f, size.height * 0.14f),
            size = Size(size.width * 0.60f, size.height * 0.36f),
            cornerRadius = CornerRadius(12f, 12f)
        )
        drawRoundRect(
            color = Color(0xFF936582),
            topLeft = Offset(size.width * 0.44f, size.height * 0.50f),
            size = Size(size.width * 0.12f, size.height * 0.42f),
            cornerRadius = CornerRadius(6f, 6f)
        )
    }
}

@Composable
private fun FixedPlantFurnitureSlot(item: FurnitureItem, modifier: Modifier = Modifier) {
    if (item.spriteRes != null) {
        Image(
            painter = painterResource(id = item.spriteRes),
            contentDescription = item.name,
            modifier = modifier.size(56.dp, 74.dp),
            contentScale = ContentScale.Fit
        )
        return
    }
    val bloom = Color(item.primaryHex)
    val pot = Color(item.accentHex)
    Canvas(modifier = modifier.size(52.dp, 68.dp)) {
        drawCircle(color = bloom, radius = size.width * 0.32f, center = Offset(size.width * 0.36f, size.height * 0.28f))
        drawCircle(color = Color(0xFF34D399), radius = size.width * 0.30f, center = Offset(size.width * 0.62f, size.height * 0.34f))
        drawRoundRect(
            color = pot,
            topLeft = Offset(size.width * 0.22f, size.height * 0.52f),
            size = Size(size.width * 0.56f, size.height * 0.44f),
            cornerRadius = CornerRadius(10f, 10f)
        )
    }
}

@Composable
private fun FixedRugFurnitureSlot(item: FurnitureItem, modifier: Modifier = Modifier) {
    if (item.spriteRes != null) {
        Image(
            painter = painterResource(id = item.spriteRes),
            contentDescription = item.name,
            modifier = modifier.size(200.dp, 44.dp),
            contentScale = ContentScale.Fit
        )
        return
    }
    val rugColor = Color(item.primaryHex)
    val borderColor = Color(item.accentHex)
    Box(
        modifier = modifier
            .width(196.dp)
            .height(34.dp)
            .clip(RoundedCornerShape(50))
            .background(rugColor.copy(alpha = 0.88f))
            .border(2.dp, borderColor.copy(alpha = 0.8f), RoundedCornerShape(50))
    )
}
