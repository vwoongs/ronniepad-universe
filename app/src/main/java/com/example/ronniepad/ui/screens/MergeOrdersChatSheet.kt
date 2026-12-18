package com.example.ronniepad.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ronniepad.data.catalog.CompanionsCatalog
import com.example.ronniepad.data.catalog.CustomizationCatalog
import com.example.ronniepad.data.catalog.MergeCatalog
import com.example.ronniepad.data.catalog.OrdersChatCatalog
import com.example.ronniepad.data.local.ThemeAppearancePrefs
import com.example.ronniepad.model.BoardCellDoc
import com.example.ronniepad.model.LoveOrderDoc
import com.example.ronniepad.ui.components.ronniepadButtonBrush
import com.example.ronniepad.ui.components.ronniepadContrastOnBrush
import com.example.ronniepad.ui.theme.GoldCoinColor
import com.example.ronniepad.ui.theme.LocalRonniepadAppearance
import com.example.ronniepad.ui.theme.LocalRonniepadPalette
import com.example.ronniepad.ui.theme.MintSuccess
import com.example.ronniepad.ui.theme.effectiveColor
import com.example.ronniepad.ui.viewmodel.OrderCompletionCelebration

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OrdersChatModalSheet(
    orders: List<LoveOrderDoc>,
    boardCells: List<BoardCellDoc>,
    nowEpochMs: Long,
    canFulfill: (LoveOrderDoc) -> Boolean,
    onConfirmDeliverOrder: (LoveOrderDoc) -> Unit,
    onRejectOrder: (LoveOrderDoc) -> Unit,
    onUpdateAppearance: ((ThemeAppearancePrefs) -> ThemeAppearancePrefs) -> Unit = {}
) {
    val palette = LocalRonniepadPalette.current
    val appearance = LocalRonniepadAppearance.current
    val chatThemeId = appearance.ordersChatThemeId.ifBlank { "android" }
    val chatFont = if (chatThemeId == "retro") FontFamily.Monospace else null
    var filter by remember { mutableStateOf("all") }
    var openedOrderId by remember { mutableStateOf<String?>(null) }
    var pendingDeliverOrder by remember { mutableStateOf<LoveOrderDoc?>(null) }
    var pendingRejectOrder by remember { mutableStateOf<LoveOrderDoc?>(null) }
    var showChatThemeDialog by remember { mutableStateOf(false) }

    val activeOrders = orders.filter { !it.completed }.take(5)
    val filtered = activeOrders.filter { ord ->
        when (filter) {
            "boys" -> ord.specialOrder
            "npcs" -> !ord.specialOrder
            "ready" -> canFulfill(ord)
            else -> true
        }
    }

    val ownedCounts = remember(boardCells) {
        boardCells.groupingBy { "${it.chainId}:${it.tier}" }.eachCount()
    }

    val openedOrder = remember(openedOrderId, activeOrders) {
        activeOrders.firstOrNull { it.id == openedOrderId }
    }

    if (openedOrder != null) {
        BackHandler { openedOrderId = null }
        ChatConversationThreadView(
            order = openedOrder,
            ownedCounts = ownedCounts,
            ready = canFulfill(openedOrder),
            nowEpochMs = nowEpochMs,
            appearance = appearance,
            onOpenThemePicker = { showChatThemeDialog = true },
            onBack = { openedOrderId = null },
            onRequestDeliver = { pendingDeliverOrder = openedOrder },
            onRequestReject = { pendingRejectOrder = openedOrder }
        )
    } else {
        // Customizable Phone Messaging App Inbox
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            PhoneDeviceStatusStrip(
                chatThemeId = chatThemeId,
                accentColor = palette.primary
            )

            val headerModifier = Modifier.fillMaxWidth()
            val headerShape = when (chatThemeId) {
                "retro" -> RoundedCornerShape(8.dp)
                "whatsapp" -> RoundedCornerShape(18.dp)
                else -> RoundedCornerShape(16.dp)
            }
            val headerBrush = if (chatThemeId == "whatsapp") {
                ronniepadButtonBrush(palette, appearance)
            } else {
                null
            }
            val onHeaderColor = if (chatThemeId == "whatsapp") {
                ronniepadContrastOnBrush(palette, appearance)
            } else {
                palette.textPrimary
            }

            Surface(
                modifier = headerModifier,
                shape = headerShape,
                color = if (chatThemeId == "whatsapp") Color.Transparent else palette.surfaceVariant.copy(alpha = 0.55f),
                border = if (chatThemeId == "retro") BorderStroke(1.5.dp, palette.primary.copy(alpha = 0.6f)) else null
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(if (headerBrush != null) Modifier.background(headerBrush) else Modifier)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = when (chatThemeId) {
                                "whatsapp" -> "WhatsApp ♡"
                                "retro" -> "[BANDEJA SMS]"
                                "ios" -> "Mensajes"
                                "android" -> "Mensajes ♡"
                                else -> "Mensajes ♡"
                            },
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontFamily = chatFont ?: MaterialTheme.typography.titleLarge.fontFamily
                            ),
                            color = onHeaderColor
                        )
                        Text(
                            text = "Pedidos con Amor • ${OrdersChatThemeCatalog.byId(chatThemeId).label}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = chatFont ?: MaterialTheme.typography.labelSmall.fontFamily
                            ),
                            color = if (chatThemeId == "whatsapp") onHeaderColor.copy(alpha = 0.88f) else palette.primary
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        val readyTotal = activeOrders.count { canFulfill(it) }
                        Surface(
                            shape = if (chatThemeId == "retro") RoundedCornerShape(6.dp) else RoundedCornerShape(50),
                            color = if (readyTotal > 0) MintSuccess.copy(alpha = 0.22f) else palette.surface.copy(alpha = 0.85f),
                            border = BorderStroke(1.dp, if (readyTotal > 0) MintSuccess.copy(alpha = 0.5f) else palette.border)
                        ) {
                            Text(
                                text = if (readyTotal > 0) "$readyTotal listo${if (readyTotal > 1) "s" else ""} ✓" else "${activeOrders.size} chats",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = chatFont ?: MaterialTheme.typography.labelSmall.fontFamily
                                ),
                                color = if (readyTotal > 0) MintSuccess else palette.textSecondary,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                            )
                        }
                        IconButton(
                            onClick = { showChatThemeDialog = true },
                            modifier = Modifier.testTag("orders_chat_theme_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Palette,
                                contentDescription = "Tema y fondo de chats",
                                tint = if (chatThemeId == "whatsapp") onHeaderColor else palette.primary
                            )
                        }
                    }
                }
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                val filterTabs = listOf(
                    "all" to "Todos (${activeOrders.size})",
                    "boys" to "Chicos (${activeOrders.count { it.specialOrder }})",
                    "npcs" to "Vecinos (${activeOrders.count { !it.specialOrder }})",
                    "ready" to "Listos (${activeOrders.count { canFulfill(it) }})"
                )
                items(filterTabs, key = { it.first }) { (id, label) ->
                    FilterChip(
                        selected = filter == id,
                        onClick = { filter = id },
                        label = {
                            Text(
                                text = label,
                                textAlign = TextAlign.Center,
                                fontFamily = chatFont
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = palette.primary.copy(alpha = 0.16f),
                            selectedLabelColor = palette.primary
                        ),
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }

            val inboxShape = when (chatThemeId) {
                "retro" -> RoundedCornerShape(8.dp)
                "ios" -> RoundedCornerShape(18.dp)
                "android" -> RoundedCornerShape(24.dp)
                else -> RoundedCornerShape(22.dp)
            }

            OrdersChatWallpaperSurface(
                appearance = appearance,
                chatThemeId = chatThemeId,
                shape = inboxShape,
                borderColor = if (chatThemeId == "retro") palette.primary.copy(alpha = 0.6f) else palette.border,
                modifier = Modifier.fillMaxWidth()
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 420.dp),
                    contentPadding = PaddingValues(vertical = if (chatThemeId == "android") 6.dp else 0.dp),
                    verticalArrangement = Arrangement.spacedBy(if (chatThemeId == "android") 6.dp else 0.dp)
                ) {
                    items(filtered, key = { it.id }) { order ->
                        val remainingMs = (order.cooldownUntilEpochMs - nowEpochMs).coerceAtLeast(0L)
                        if (remainingMs > 0L) {
                            val totalSec = remainingMs / 1000L
                            val mm = (totalSec / 60L).toString().padStart(2, '0')
                            val ss = (totalSec % 60L).toString().padStart(2, '0')
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = palette.surfaceVariant,
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(Icons.Filled.HourglassTop, contentDescription = null, tint = palette.primary)
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (order.specialOrder) "Nuevo mensaje especial..." else "Nuevo chat en camino...",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = palette.textPrimary
                                    )
                                    Text(
                                        text = "Se conectará en $mm:$ss",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = palette.primary
                                    )
                                }
                            }
                        } else {
                            val ready = canFulfill(order)
                            val template = remember(order.id, order.templateId, order.requesterId) {
                                OrdersChatCatalog.resolveTemplate(order)
                            }
                            val comp = if (order.specialOrder) CompanionsCatalog.byId(order.requesterId) else null
                            val npc = if (!order.specialOrder) CompanionsCatalog.npcById(order.requesterId) else null
                            val requesterName = comp?.name ?: npc?.name ?: order.requesterId
                            val avatarRes = comp?.portraitRes ?: npc?.avatarRes ?: CompanionsCatalog.companions.first().portraitRes
                            val accentColor = comp?.effectiveColor() ?: npc?.effectiveColor() ?: palette.primary
                            val itemEmojis = remember(order.requiredItemKeys) {
                                order.requiredItemKeys.joinToString(" ") { key ->
                                    val p = key.split(":")
                                    MergeCatalog.tierDef(p.first(), p.getOrNull(1)?.toIntOrNull() ?: 1)?.emoji ?: "🎁"
                                }
                            }

                            val rowContent: @Composable () -> Unit = {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { openedOrderId = order.id }
                                        .padding(horizontal = 14.dp, vertical = 12.dp)
                                        .testTag("order_chat_card_${order.id}"),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(modifier = Modifier.size(50.dp)) {
                                        Image(
                                            painter = painterResource(id = avatarRes),
                                            contentDescription = requesterName,
                                            modifier = Modifier
                                                .size(50.dp)
                                                .clip(if (chatThemeId == "retro") RoundedCornerShape(8.dp) else CircleShape)
                                                .border(
                                                    1.5.dp,
                                                    accentColor.copy(alpha = 0.55f),
                                                    if (chatThemeId == "retro") RoundedCornerShape(8.dp) else CircleShape
                                                ),
                                            contentScale = ContentScale.Crop
                                        )
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.BottomEnd)
                                                .size(14.dp)
                                                .clip(CircleShape)
                                                .background(palette.surface)
                                                .padding(2.dp)
                                                .clip(CircleShape)
                                                .background(if (ready) MintSuccess else GoldCoinColor)
                                        )
                                    }

                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = requesterName + if (order.specialOrder) " ♡" else "",
                                                style = MaterialTheme.typography.titleSmall.copy(
                                                    fontWeight = FontWeight.Bold,
                                                    fontFamily = chatFont ?: MaterialTheme.typography.titleSmall.fontFamily
                                                ),
                                                color = palette.textPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                                            ) {
                                                if (chatThemeId == "whatsapp") {
                                                    Icon(
                                                        imageVector = Icons.Filled.DoneAll,
                                                        contentDescription = null,
                                                        tint = if (ready) MintSuccess else palette.primary,
                                                        modifier = Modifier.size(14.dp)
                                                    )
                                                }
                                                Text(
                                                    text = when {
                                                        chatThemeId == "retro" && ready -> "[OK]"
                                                        chatThemeId == "retro" -> "[SMS]"
                                                        ready -> "Listo ✓"
                                                        else -> "Ahora"
                                                    },
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        fontWeight = if (ready) FontWeight.Bold else FontWeight.Normal,
                                                        fontFamily = chatFont ?: MaterialTheme.typography.labelSmall.fontFamily
                                                    ),
                                                    color = if (ready) MintSuccess else palette.textSecondary
                                                )
                                            }
                                        }
                                        Text(
                                            text = if (chatThemeId == "retro") "> ${template.requestMessage}" else template.requestMessage,
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                fontFamily = chatFont ?: MaterialTheme.typography.bodySmall.fontFamily
                                            ),
                                            color = palette.textSecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "Pide: $itemEmojis",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontFamily = chatFont ?: MaterialTheme.typography.labelSmall.fontFamily
                                                ),
                                                color = palette.textPrimary
                                            )
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Text(
                                                    text = if (order.rewardType == "boy_coin" && comp != null) {
                                                        "+${order.rewardAmount} ${comp.currencyEmoji}"
                                                    } else {
                                                        "+${order.rewardAmount} 🪙"
                                                    },
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        fontWeight = FontWeight.Bold,
                                                        fontFamily = chatFont ?: MaterialTheme.typography.labelSmall.fontFamily
                                                    ),
                                                    color = accentColor
                                                )
                                                Surface(
                                                    shape = if (chatThemeId == "retro") RoundedCornerShape(4.dp) else CircleShape,
                                                    color = if (ready) MintSuccess else palette.primary,
                                                    modifier = Modifier.size(18.dp)
                                                ) {
                                                    Box(contentAlignment = Alignment.Center) {
                                                        Text(
                                                            text = "1",
                                                            style = MaterialTheme.typography.labelSmall.copy(
                                                                fontSize = 10.sp,
                                                                fontWeight = FontWeight.Bold
                                                            ),
                                                            color = Color.White
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            if (chatThemeId == "android") {
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 8.dp),
                                    shape = RoundedCornerShape(18.dp),
                                    color = palette.surface.copy(alpha = 0.92f),
                                    border = BorderStroke(1.dp, palette.border.copy(alpha = 0.65f))
                                ) {
                                    rowContent()
                                }
                            } else {
                                rowContent()
                                HorizontalDivider(
                                    color = palette.border.copy(alpha = 0.5f),
                                    modifier = Modifier.padding(
                                        start = if (chatThemeId == "ios") 76.dp else 14.dp,
                                        end = 14.dp
                                    )
                                )
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
    }

    if (showChatThemeDialog) {
        OrdersChatThemePickerDialog(
            appearance = appearance,
            onUpdateAppearance = onUpdateAppearance,
            onDismiss = { showChatThemeDialog = false }
        )
    }

    // Delivery confirmation dialog
    val deliverTarget = pendingDeliverOrder
    if (deliverTarget != null) {
        val template = OrdersChatCatalog.resolveTemplate(deliverTarget)
        val reqName = if (deliverTarget.specialOrder) {
            CompanionsCatalog.byId(deliverTarget.requesterId).name
        } else {
            CompanionsCatalog.npcById(deliverTarget.requesterId)?.name ?: deliverTarget.requesterId
        }
        AlertDialog(
            onDismissRequest = { pendingDeliverOrder = null },
            title = { Text("Enviar respuesta a $reqName ♡", textAlign = TextAlign.Center) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "¿Entregar estos objetos y enviar tu mensaje?",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = deliverTarget.requiredItemKeys.joinToString(" • ") { k ->
                            val p = k.split(":")
                            val d = MergeCatalog.tierDef(p.first(), p.getOrNull(1)?.toIntOrNull() ?: 1)
                            "${d?.emoji ?: "🎁"} ${d?.name ?: k}"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = palette.primary
                    )
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = palette.surfaceVariant
                    ) {
                        Text(
                            text = "\"${template.ronnieReplyMessage}\"",
                            style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                            color = palette.textPrimary,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onConfirmDeliverOrder(deliverTarget)
                        pendingDeliverOrder = null
                        openedOrderId = null
                    },
                    modifier = Modifier.testTag("confirm_deliver_order")
                ) {
                    Text("Enviar y entregar ♡", textAlign = TextAlign.Center)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeliverOrder = null }) {
                    Text("Cancelar", textAlign = TextAlign.Center)
                }
            }
        )
    }

    // Reject confirmation dialog
    val rejectTarget = pendingRejectOrder
    if (rejectTarget != null) {
        AlertDialog(
            onDismissRequest = { pendingRejectOrder = null },
            title = { Text("¿Rechazar pedido?", textAlign = TextAlign.Center) },
            text = {
                Text(
                    text = "Responderás \"Lo siento, ahora no puedo\" y este chat volverá en 15 minutos con un nuevo pedido.",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onRejectOrder(rejectTarget)
                        pendingRejectOrder = null
                        openedOrderId = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.testTag("confirm_reject_order")
                ) {
                    Text("Sí, rechazar", textAlign = TextAlign.Center)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingRejectOrder = null }) {
                    Text("Volver", textAlign = TextAlign.Center)
                }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ChatConversationThreadView(
    order: LoveOrderDoc,
    ownedCounts: Map<String, Int>,
    ready: Boolean,
    nowEpochMs: Long,
    appearance: ThemeAppearancePrefs,
    onOpenThemePicker: () -> Unit,
    onBack: () -> Unit,
    onRequestDeliver: () -> Unit,
    onRequestReject: () -> Unit
) {
    val palette = LocalRonniepadPalette.current
    val chatThemeId = appearance.ordersChatThemeId.ifBlank { "whatsapp" }
    val chatFont = if (chatThemeId == "retro") FontFamily.Monospace else null
    val template = remember(order.id, order.templateId, order.requesterId) {
        OrdersChatCatalog.resolveTemplate(order)
    }
    val comp = if (order.specialOrder) CompanionsCatalog.byId(order.requesterId) else null
    val npc = if (!order.specialOrder) CompanionsCatalog.npcById(order.requesterId) else null
    val requesterName = comp?.name ?: npc?.name ?: order.requesterId
    val avatarRes = comp?.portraitRes ?: npc?.avatarRes ?: CompanionsCatalog.companions.first().portraitRes
    val accentColor = comp?.effectiveColor() ?: npc?.effectiveColor() ?: palette.primary
    val tempPool = remember(order.id, ownedCounts) { ownedCounts.toMutableMap() }

    val incomingBubbleShape = when (chatThemeId) {
        "retro" -> RoundedCornerShape(6.dp)
        "ios" -> RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomEnd = 20.dp, bottomStart = 6.dp)
        "whatsapp" -> RoundedCornerShape(topStart = 4.dp, topEnd = 16.dp, bottomEnd = 16.dp, bottomStart = 16.dp)
        else -> RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomEnd = 18.dp, bottomStart = 4.dp)
    }
    val outgoingBubbleShape = when (chatThemeId) {
        "retro" -> RoundedCornerShape(6.dp)
        "ios" -> RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomStart = 20.dp, bottomEnd = 6.dp)
        "whatsapp" -> RoundedCornerShape(topStart = 16.dp, topEnd = 4.dp, bottomStart = 16.dp, bottomEnd = 16.dp)
        else -> RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomStart = 18.dp, bottomEnd = 4.dp)
    }

    val incomingBubbleBg = when (chatThemeId) {
        "ios", "android" -> palette.surface.copy(alpha = 0.96f)
        else -> accentColor.copy(alpha = if (palette.isDark) 0.28f else 0.16f)
    }
    val outgoingBubbleBg = when (chatThemeId) {
        "ios" -> palette.primary.copy(alpha = 0.90f)
        "whatsapp" -> palette.primary.copy(alpha = if (palette.isDark) 0.34f else 0.20f)
        else -> palette.primary.copy(alpha = 0.16f)
    }
    val outgoingTextColor = if (chatThemeId == "ios") Color.White else palette.textPrimary

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        PhoneDeviceStatusStrip(
            chatThemeId = chatThemeId,
            accentColor = accentColor
        )

        // Phone Top Chat Bar
        val topBarBrush = if (chatThemeId == "whatsapp") ronniepadButtonBrush(palette, appearance) else null
        val onTopBarColor = if (chatThemeId == "whatsapp") ronniepadContrastOnBrush(palette, appearance) else palette.textPrimary

        Surface(
            shape = if (chatThemeId == "retro") RoundedCornerShape(8.dp) else RoundedCornerShape(18.dp),
            color = if (chatThemeId == "whatsapp") Color.Transparent else palette.surfaceVariant.copy(alpha = 0.78f),
            border = BorderStroke(if (chatThemeId == "retro") 1.5.dp else 1.dp, if (chatThemeId == "retro") palette.primary else palette.border)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(if (topBarBrush != null) Modifier.background(topBarBrush) else Modifier)
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("chat_thread_back")) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Volver a Mensajes",
                        tint = onTopBarColor
                    )
                }
                Box(modifier = Modifier.size(38.dp)) {
                    Image(
                        painter = painterResource(id = avatarRes),
                        contentDescription = requesterName,
                        modifier = Modifier
                            .size(38.dp)
                            .clip(if (chatThemeId == "retro") RoundedCornerShape(8.dp) else CircleShape),
                        contentScale = ContentScale.Crop
                    )
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(11.dp)
                            .clip(CircleShape)
                            .background(if (ready) MintSuccess else GoldCoinColor)
                            .border(1.5.dp, palette.surface, CircleShape)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = requesterName,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontFamily = chatFont ?: MaterialTheme.typography.titleSmall.fontFamily
                        ),
                        color = onTopBarColor
                    )
                    Text(
                        text = if (ready) "En línea • Listo para entregar" else if (order.specialOrder) "En línea • Chat especial ♡" else npc?.role ?: "Vecino • En línea",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = chatFont ?: MaterialTheme.typography.labelSmall.fontFamily
                        ),
                        color = if (chatThemeId == "whatsapp") onTopBarColor.copy(alpha = 0.9f) else if (ready) MintSuccess else accentColor
                    )
                }
                Surface(
                    shape = if (chatThemeId == "retro") RoundedCornerShape(6.dp) else RoundedCornerShape(50),
                    color = if (chatThemeId == "whatsapp") Color.Black.copy(alpha = 0.18f) else accentColor.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = if (order.rewardType == "boy_coin" && comp != null) {
                            "+${order.rewardAmount} ${comp.currencyEmoji}" + if (order.affinityReward > 0L) " +${order.affinityReward}♡" else ""
                        } else {
                            "+${order.rewardAmount} 🪙"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontFamily = chatFont ?: MaterialTheme.typography.labelSmall.fontFamily
                        ),
                        color = if (chatThemeId == "whatsapp") onTopBarColor else accentColor,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }
                IconButton(onClick = onOpenThemePicker) {
                    Icon(
                        imageVector = Icons.Filled.Palette,
                        contentDescription = "Tema y fondo del chat",
                        tint = if (chatThemeId == "whatsapp") onTopBarColor else palette.primary
                    )
                }
            }
        }

        // Chat Transcript Area with WhatsApp/Custom Background Wallpaper
        OrdersChatWallpaperSurface(
            appearance = appearance,
            chatThemeId = chatThemeId,
            shape = if (chatThemeId == "retro") RoundedCornerShape(8.dp) else RoundedCornerShape(22.dp),
            borderColor = if (chatThemeId == "retro") palette.primary else palette.border,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 210.dp, max = 300.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                    shape = if (chatThemeId == "retro") RoundedCornerShape(6.dp) else RoundedCornerShape(50),
                    color = palette.surface.copy(alpha = 0.88f)
                ) {
                    Text(
                        text = if (chatThemeId == "retro") "--- HOY ---" else "Hoy ♡",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = chatFont ?: MaterialTheme.typography.labelSmall.fontFamily
                        ),
                        color = palette.textSecondary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                    )
                }

                // Incoming Message Bubble
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Start,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Surface(
                        shape = incomingBubbleShape,
                        color = incomingBubbleBg,
                        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.35f)),
                        shadowElevation = 1.dp,
                        modifier = Modifier.widthIn(max = 310.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = template.requestMessage,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontFamily = chatFont ?: MaterialTheme.typography.bodyMedium.fontFamily
                                ),
                                color = palette.textPrimary
                            )
                            Text(
                                text = if (chatThemeId == "whatsapp") "Recibido ✓✓" else "Recibido ✓",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.sp,
                                    fontFamily = chatFont ?: MaterialTheme.typography.labelSmall.fontFamily
                                ),
                                color = accentColor,
                                modifier = Modifier.align(Alignment.End)
                            )
                        }
                    }
                }

                // Shared Attachment Card inside Chat: Requested Items
                Surface(
                    shape = if (chatThemeId == "retro") RoundedCornerShape(8.dp) else RoundedCornerShape(18.dp),
                    color = palette.surface.copy(alpha = 0.96f),
                    border = BorderStroke(1.dp, if (ready) MintSuccess.copy(alpha = 0.6f) else palette.border),
                    shadowElevation = 1.dp,
                    modifier = Modifier.widthIn(max = 320.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Adjunto • Objetos solicitados",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontFamily = chatFont ?: MaterialTheme.typography.labelSmall.fontFamily
                            ),
                            color = palette.textSecondary
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            order.requiredItemKeys.forEach { key ->
                                val have = (tempPool[key] ?: 0) > 0
                                if (have) tempPool[key] = (tempPool[key] ?: 1) - 1
                                val parts = key.split(":")
                                val tier = parts.getOrNull(1)?.toIntOrNull() ?: 1
                                val def = MergeCatalog.tierDef(parts.first(), tier)
                                Surface(
                                    shape = RoundedCornerShape(if (chatThemeId == "retro") 6.dp else 12.dp),
                                    color = if (have) MintSuccess.copy(alpha = 0.14f) else palette.surfaceVariant,
                                    border = BorderStroke(1.dp, if (have) MintSuccess else palette.border)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Text(def?.emoji ?: "🎁", fontSize = 16.sp)
                                        Text(
                                            text = "${def?.name ?: key} ${if (have) "1/1 ✓" else "0/1"}",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.SemiBold,
                                                fontFamily = chatFont ?: MaterialTheme.typography.labelSmall.fontFamily
                                            ),
                                            color = if (have) MintSuccess else palette.textSecondary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Outgoing Ronnie Preview Bubble when Ready
                if (ready) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Surface(
                            shape = outgoingBubbleShape,
                            color = outgoingBubbleBg,
                            border = BorderStroke(1.dp, palette.primary.copy(alpha = 0.45f)),
                            shadowElevation = 1.dp,
                            modifier = Modifier.widthIn(max = 290.dp)
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                                Text(
                                    text = "Borrador de Ronnie:",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = chatFont ?: MaterialTheme.typography.labelSmall.fontFamily
                                    ),
                                    color = if (chatThemeId == "ios") Color.White.copy(alpha = 0.88f) else palette.primary
                                )
                                Text(
                                    text = template.ronnieReplyMessage,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontStyle = FontStyle.Italic,
                                        fontFamily = chatFont ?: MaterialTheme.typography.bodySmall.fontFamily
                                    ),
                                    color = outgoingTextColor
                                )
                            }
                        }
                    }
                }
            }
        }

        // Bottom Modern Messaging Composer + Quick Actions
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = onRequestReject,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("btn_reject_order_${order.id}"),
                shape = RoundedCornerShape(50),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Icon(Icons.Filled.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("No puedo", style = MaterialTheme.typography.labelMedium, textAlign = TextAlign.Center)
            }

            Surface(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(50))
                    .clickable(enabled = ready, onClick = onRequestDeliver)
                    .testTag("btn_reply_order_${order.id}"),
                shape = RoundedCornerShape(50),
                color = if (ready) MintSuccess else palette.surfaceVariant,
                border = BorderStroke(1.dp, if (ready) MintSuccess else palette.border)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = if (ready) "Enviar mensaje ♡" else "Faltan objetos",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = if (ready) Color.White else palette.textSecondary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Contestar mensaje",
                        tint = if (ready) Color.White else palette.textSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
    }
}

@Composable
fun OrderCompletionCelebrationDialog(
    celebration: OrderCompletionCelebration,
    ronnieSkinId: String = "skin_ronnie_classic",
    onAccept: () -> Unit
) {
    val palette = LocalRonniepadPalette.current
    val comp = if (celebration.isLoveInterest) CompanionsCatalog.byId(celebration.requesterId) else null
    val ronnieSkin = CustomizationCatalog.ronnieSkinById(ronnieSkinId)
    val imageRes = comp?.happyRes ?: ronnieSkin.portraitRes
    val accent = comp?.effectiveColor() ?: palette.primary

    val rewardLabel = when (celebration.rewardType) {
        "boy_coin" -> "+${celebration.rewardAmount} ${comp?.currencyEmoji ?: "✨"} ${comp?.currencyName ?: "Monedas"}"
        "gems" -> "+${celebration.rewardAmount} 💎 Gemas"
        else -> "+${celebration.rewardAmount} 🪙 Monedas"
    }

    AlertDialog(
        onDismissRequest = onAccept,
        title = {
            Text(
                text = if (celebration.isLoveInterest) {
                    "¡Pedido especial completado! ♡"
                } else {
                    "¡Ronnie ayudó con éxito! ♡"
                },
                textAlign = TextAlign.Center
            )
        },
        text = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Image(
                    painter = painterResource(id = imageRes),
                    contentDescription = if (celebration.isLoveInterest) celebration.requesterName else "Ronnie orgullosa",
                    modifier = Modifier
                        .size(136.dp)
                        .clip(RoundedCornerShape(20.dp)),
                    contentScale = ContentScale.Crop
                )
                Text(
                    text = if (celebration.isLoveInterest) {
                        "¡Felicidades! ${celebration.requesterName} quedó encantado con tu respuesta ♡"
                    } else {
                        "¡Felicidades! Ronnie se siente muy orgullosa de sí misma por haber ayudado a ${celebration.requesterName} ♡"
                    },
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = palette.textPrimary,
                    textAlign = TextAlign.Center
                )
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = palette.surfaceVariant,
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Ronnie respondió: \"${celebration.ronnieReply}\"",
                        style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                        color = palette.textPrimary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(10.dp)
                    )
                }
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = accent.copy(alpha = 0.14f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = rewardLabel,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = accent
                        )
                        if (celebration.affinityReward > 0L) {
                            Icon(Icons.Filled.Favorite, contentDescription = null, tint = accent, modifier = Modifier.size(15.dp))
                            Text(
                                text = "+${celebration.affinityReward}",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = accent
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onAccept,
                colors = ButtonDefaults.buttonColors(containerColor = accent),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("accept_order_celebration")
            ) {
                Text("Aceptar ♡", textAlign = TextAlign.Center)
            }
        }
    )
}
