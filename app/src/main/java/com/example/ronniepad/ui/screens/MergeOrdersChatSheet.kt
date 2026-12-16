package com.example.ronniepad.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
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
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ronniepad.R
import com.example.ronniepad.data.catalog.CompanionsCatalog
import com.example.ronniepad.data.catalog.MergeCatalog
import com.example.ronniepad.data.catalog.OrdersChatCatalog
import com.example.ronniepad.model.BoardCellDoc
import com.example.ronniepad.model.LoveOrderDoc
import com.example.ronniepad.ui.theme.GemPurpleColor
import com.example.ronniepad.ui.theme.GoldCoinColor
import com.example.ronniepad.ui.theme.LocalRonniepadPalette
import com.example.ronniepad.ui.theme.MintSuccess
import com.example.ronniepad.ui.viewmodel.OrderCompletionCelebration

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OrdersChatModalSheet(
    orders: List<LoveOrderDoc>,
    boardCells: List<BoardCellDoc>,
    nowEpochMs: Long,
    canFulfill: (LoveOrderDoc) -> Boolean,
    onConfirmDeliverOrder: (LoveOrderDoc) -> Unit,
    onRejectOrder: (LoveOrderDoc) -> Unit
) {
    val palette = LocalRonniepadPalette.current
    var filter by remember { mutableStateOf("all") }
    var pendingDeliverOrder by remember { mutableStateOf<LoveOrderDoc?>(null) }
    var pendingRejectOrder by remember { mutableStateOf<LoveOrderDoc?>(null) }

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

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = "Pedidos con Amor ♡ (Chats)",
            style = MaterialTheme.typography.titleLarge,
            color = palette.secondary
        )
        Text(
            text = "Máximo 5 chats activos (2 intereses amorosos y 3 NPCs). Contesta cuando tengas los objetos o rechaza para esperar otro en 15 min.",
            style = MaterialTheme.typography.bodySmall,
            color = palette.textSecondary
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            item {
                FilterChip(
                    selected = filter == "all",
                    onClick = { filter = "all" },
                    label = { Text("Todos (${activeOrders.size})") },
                    modifier = Modifier.heightIn(min = 48.dp)
                )
            }
            item {
                FilterChip(
                    selected = filter == "boys",
                    onClick = { filter = "boys" },
                    label = { Text("Chicos (${activeOrders.count { it.specialOrder }})") },
                    modifier = Modifier.heightIn(min = 48.dp)
                )
            }
            item {
                FilterChip(
                    selected = filter == "npcs",
                    onClick = { filter = "npcs" },
                    label = { Text("NPCs (${activeOrders.count { !it.specialOrder }})") },
                    modifier = Modifier.heightIn(min = 48.dp)
                )
            }
            item {
                FilterChip(
                    selected = filter == "ready",
                    onClick = { filter = "ready" },
                    label = { Text("Listos (${activeOrders.count { canFulfill(it) }})") },
                    modifier = Modifier.heightIn(min = 48.dp)
                )
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 430.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(filtered, key = { it.id }) { order ->
                val remainingMs = (order.cooldownUntilEpochMs - nowEpochMs).coerceAtLeast(0L)
                if (remainingMs > 0L) {
                    val totalSec = remainingMs / 1000L
                    val mm = (totalSec / 60L).toString().padStart(2, '0')
                    val ss = (totalSec % 60L).toString().padStart(2, '0')
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = palette.surfaceVariant,
                        border = BorderStroke(1.dp, palette.border)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.HourglassTop,
                                contentDescription = null,
                                tint = palette.primary,
                                modifier = Modifier.size(28.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (order.specialOrder) {
                                        "Nuevo chat especial en camino..."
                                    } else {
                                        "Nuevo chat vecinal en camino..."
                                    },
                                    style = MaterialTheme.typography.titleSmall,
                                    color = palette.textPrimary
                                )
                                Text(
                                    text = "Disponible en $mm:$ss",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = palette.primary
                                )
                            }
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
                    val accentColor = comp?.signatureColor ?: palette.primary

                    // Track item counts sequentially for accurate 1/1 display
                    val tempPool = ownedCounts.toMutableMap()

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("order_chat_card_${order.id}"),
                        shape = RoundedCornerShape(20.dp),
                        color = palette.background,
                        border = BorderStroke(1.5.dp, if (ready) MintSuccess else palette.border)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // Header: Sender + Reward pill
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Image(
                                    painter = painterResource(id = avatarRes),
                                    contentDescription = requesterName,
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape),
                                    contentScale = ContentScale.Crop
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = requesterName,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = palette.textPrimary
                                    )
                                    Text(
                                        text = if (order.specialOrder) "Interés amoroso ♡ • Especial" else npc?.role ?: "Vecino • NPC",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = accentColor
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = palette.surfaceVariant,
                                    border = BorderStroke(1.dp, palette.border)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        if (order.rewardType == "boy_coin" && comp != null) {
                                            Text(comp.currencyEmoji, fontSize = 13.sp)
                                            Text(
                                                text = "+${order.rewardAmount}",
                                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                                color = comp.signatureColor
                                            )
                                            if (order.affinityReward > 0L) {
                                                Text(
                                                    text = "+${order.affinityReward}♡",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = palette.primary
                                                )
                                            }
                                        } else {
                                            Icon(
                                                imageVector = Icons.Filled.MonetizationOn,
                                                contentDescription = null,
                                                tint = GoldCoinColor,
                                                modifier = Modifier.size(15.dp)
                                            )
                                            Text(
                                                text = "+${order.rewardAmount}",
                                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                                color = palette.textPrimary
                                            )
                                        }
                                    }
                                }
                            }

                            // Chat Message Bubble from Character / NPC
                            Surface(
                                shape = RoundedCornerShape(topStart = 4.dp, topEnd = 16.dp, bottomStart = 16.dp, bottomEnd = 16.dp),
                                color = accentColor.copy(alpha = 0.12f),
                                border = BorderStroke(1.dp, accentColor.copy(alpha = 0.30f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "“${template.requestMessage}”",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = palette.textPrimary,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }

                            // Requested Items Row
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
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (have) MintSuccess.copy(alpha = 0.14f) else palette.surface,
                                        border = BorderStroke(1.dp, if (have) MintSuccess else palette.border)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            Text(def?.emoji ?: "🎁", fontSize = 16.sp)
                                            Text(
                                                text = "${def?.name ?: key} ${if (have) "1/1 ✓" else "0/1"}",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                                color = if (have) MintSuccess else palette.textSecondary
                                            )
                                        }
                                    }
                                }
                            }

                            // Reply ("Contestar") & Decline ("Lo siento, ahora no puedo") buttons
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { pendingRejectOrder = order },
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("btn_reject_order_${order.id}"),
                                    shape = RoundedCornerShape(14.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                                ) {
                                    Icon(Icons.Filled.Close, contentDescription = null, modifier = Modifier.size(15.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = "Lo siento, ahora no puedo",
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 2,
                                        textAlign = TextAlign.Center
                                    )
                                }
                                Button(
                                    onClick = { pendingDeliverOrder = order },
                                    enabled = ready,
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("btn_reply_order_${order.id}"),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (ready) MintSuccess else palette.surfaceVariant,
                                        contentColor = if (ready) Color.White else palette.textSecondary
                                    )
                                ) {
                                    Icon(Icons.Filled.Send, contentDescription = null, modifier = Modifier.size(15.dp))
                                    Spacer(Modifier.width(5.dp))
                                    Text("Contestar")
                                }
                            }
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
    }

    // Delivery confirmation notification before consuming items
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
            title = { Text("Confirmar entrega a $reqName ♡") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "¿Entregar estos objetos del tablero/almacén y enviar tu respuesta?",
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
                        shape = RoundedCornerShape(12.dp),
                        color = palette.surfaceVariant
                    ) {
                        Text(
                            text = "Ronnie responderá: \"${template.ronnieReplyMessage}\"",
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
                    },
                    modifier = Modifier.testTag("confirm_deliver_order")
                ) {
                    Text("Confirmar entrega ♡")
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeliverOrder = null }) {
                    Text("Cancelar")
                }
            }
        )
    }

    // Reject confirmation dialog ("Lo siento, ahora no puedo")
    val rejectTarget = pendingRejectOrder
    if (rejectTarget != null) {
        AlertDialog(
            onDismissRequest = { pendingRejectOrder = null },
            title = { Text("¿Rechazar pedido?") },
            text = {
                Text(
                    text = "Ronnie responderá \"Lo siento, ahora no puedo\" y este espacio tardará 15 minutos en recibir un nuevo pedido del mismo tipo.",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onRejectOrder(rejectTarget)
                        pendingRejectOrder = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.testTag("confirm_reject_order")
                ) {
                    Text("Sí, rechazar")
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingRejectOrder = null }) {
                    Text("Volver")
                }
            }
        )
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
    val ronnieSkin = com.example.ronniepad.data.catalog.CustomizationCatalog.ronnieSkinById(ronnieSkinId)
    val imageRes = comp?.happyRes ?: ronnieSkin.portraitRes
    val accent = comp?.signatureColor ?: palette.primary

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
                Text("Aceptar ♡")
            }
        }
    )
}
