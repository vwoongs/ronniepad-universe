package com.example.ronniepad.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.MailOutline
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.ronniepad.data.local.CalendarRemindersState
import com.example.ronniepad.data.local.CycleTrackerState
import com.example.ronniepad.data.local.MyworldTweet
import com.example.ronniepad.model.LoveOrderDoc
import com.example.ronniepad.ui.theme.LocalRonniepadPalette
import com.example.ronniepad.ui.theme.MintSuccess
import java.time.LocalDate
import java.util.Locale

data class BoyPendingNotificationItem(
    val key: String,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val isOrderOrMessage: Boolean = false
)

fun buildBoyPendingNotifications(
    boyId: String,
    isActiveCompanion: Boolean,
    orders: List<LoveOrderDoc>,
    tweets: List<MyworldTweet>,
    calendarState: CalendarRemindersState,
    cycleState: CycleTrackerState,
    todayIso: String = LocalDate.now().toString()
): List<BoyPendingNotificationItem> {
    val result = mutableListOf<BoyPendingNotificationItem>()

    // 1. Pending Love Orders from this boy -> "Tienes (1) mensaje sin leer"
    val pendingOrders = orders.filter { !it.completed && it.requesterId == boyId }
    pendingOrders.forEach { ord ->
        result += BoyPendingNotificationItem(
            key = "order:${ord.id}",
            title = "Tienes un mensaje sin leer",
            subtitle = if (ord.specialOrder) "Pedido especial pendiente en Pedidos con Amor" else "Pedido pendiente en Pedidos con Amor",
            icon = Icons.Filled.ShoppingBag,
            isOrderOrMessage = true
        )
    }

    // 2. Unreplied interactive Myworld message/tweet from this boy
    val unreadTweets = tweets.filter {
        it.authorId == boyId && it.authorType == "boy" && !it.hasReplied && it.replyOptions.isNotEmpty()
    }
    unreadTweets.forEach { tw ->
        val snippet = tw.body.trim().let { if (it.length > 52) it.take(52) + "…" else it }
        result += BoyPendingNotificationItem(
            key = "tweet:${tw.id}",
            title = "Te envió un mensaje",
            subtitle = snippet.ifBlank { "Publicación en Myworld esperando respuesta" },
            icon = Icons.Filled.ChatBubble,
            isOrderOrMessage = true
        )
    }

    // 3. Today's Character Reminders assigned to this boy
    calendarState.reminders
        .filter { it.enabled && it.dateIso == todayIso && it.characterId == boyId }
        .forEach { rem ->
            val timeStr = String.format(Locale.getDefault(), "%02d:%02d", rem.hour.coerceIn(0, 23), rem.minute.coerceIn(0, 59))
            result += BoyPendingNotificationItem(
                key = "rem:${rem.id}:$todayIso",
                title = "Recordatorio hoy · $timeStr",
                subtitle = rem.title.ifBlank { "Pendiente del día" },
                icon = Icons.Filled.NotificationsActive
            )
        }

    // 4. Today's Custom Calendar Events together with this boy
    calendarState.customEvents
        .filter { it.dateIso == todayIso && it.characterId == boyId }
        .forEach { ev ->
            val timeStr = String.format(Locale.getDefault(), "%02d:%02d", ev.hour.coerceIn(0, 23), ev.minute.coerceIn(0, 59))
            result += BoyPendingNotificationItem(
                key = "ev:${ev.id}:$todayIso",
                title = "Evento juntos hoy · $timeStr",
                subtitle = ev.title.ifBlank { "Cita o plan del día" },
                icon = Icons.Filled.CalendarToday
            )
        }

    // 5. Today's Medical Appointments (surfaced on active companion so it's never missed)
    if (isActiveCompanion) {
        cycleState.medicalAppointments
            .filter { it.enabled && it.dateIso == todayIso }
            .forEach { ap ->
                val timeStr = String.format(Locale.getDefault(), "%02d:%02d", ap.hour.coerceIn(0, 23), ap.minute.coerceIn(0, 59))
                val location = if (ap.doctorOrLocation.isNotBlank()) " · ${ap.doctorOrLocation}" else ""
                result += BoyPendingNotificationItem(
                    key = "med:${ap.id}:$todayIso",
                    title = "Cita médica hoy · $timeStr",
                    subtitle = "${ap.title.ifBlank { ap.category }}$location",
                    icon = Icons.Filled.MedicalServices
                )
            }
    }

    return result
}

@Composable
fun BoyPendingNotificationsCard(
    boyName: String,
    accentColor: Color,
    items: List<BoyPendingNotificationItem>,
    acknowledgedIds: Set<String>,
    onToggleAcknowledge: (String) -> Unit
) {
    val palette = LocalRonniepadPalette.current
    val pendingItems = remember(items, acknowledgedIds) {
        items.filterNot { it.key in acknowledgedIds }
    }
    val checkedItems = remember(items, acknowledgedIds) {
        items.filter { it.key in acknowledgedIds }
    }
    val unreadMsgCount = remember(pendingItems) {
        pendingItems.count { it.isOrderOrMessage }
    }

    if (items.isEmpty()) return

    val headerText = when {
        pendingItems.isEmpty() -> "Todo al día con $boyName ♡"
        unreadMsgCount > 0 && pendingItems.size == unreadMsgCount ->
            "Tienes ($unreadMsgCount) ${if (unreadMsgCount == 1) "mensaje sin leer" else "mensajes sin leer"}"
        unreadMsgCount > 0 ->
            "Tienes ($unreadMsgCount) sin leer · ${pendingItems.size} pendientes"
        else ->
            "Tienes (${pendingItems.size}) ${if (pendingItems.size == 1) "pendiente" else "pendientes"} hoy"
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("boy_pending_notifications_card"),
        shape = RoundedCornerShape(16.dp),
        color = if (pendingItems.isNotEmpty()) accentColor.copy(alpha = 0.08f) else palette.surfaceVariant.copy(alpha = 0.6f),
        border = BorderStroke(
            1.dp,
            if (pendingItems.isNotEmpty()) accentColor.copy(alpha = 0.45f) else palette.border
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = if (pendingItems.isNotEmpty()) Icons.Filled.MailOutline else Icons.Filled.CheckCircle,
                    contentDescription = null,
                    tint = if (pendingItems.isNotEmpty()) accentColor else MintSuccess,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = headerText,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = if (pendingItems.isNotEmpty()) accentColor else MintSuccess
                )
            }

            if (pendingItems.isNotEmpty()) {
                Text(
                    text = "Toca el corazoncito para marcarlo como listo / revisado:",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.textSecondary
                )
            }

            (pendingItems + checkedItems).forEachIndexed { idx, notif ->
                val isChecked = notif.key in acknowledgedIds
                if (idx > 0) {
                    HorizontalDivider(color = palette.border.copy(alpha = 0.45f))
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onToggleAcknowledge(notif.key) }
                        .padding(vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = if (isChecked) palette.surfaceVariant else accentColor.copy(alpha = 0.16f),
                        modifier = Modifier.size(32.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = notif.icon,
                                contentDescription = null,
                                tint = if (isChecked) palette.textSecondary else accentColor,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = notif.title,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (isChecked) FontWeight.Normal else FontWeight.Bold,
                                textDecoration = if (isChecked) TextDecoration.LineThrough else TextDecoration.None
                            ),
                            color = if (isChecked) palette.textSecondary else palette.textPrimary
                        )
                        Text(
                            text = notif.subtitle,
                            style = MaterialTheme.typography.bodySmall.copy(
                                textDecoration = if (isChecked) TextDecoration.LineThrough else TextDecoration.None
                            ),
                            color = palette.textSecondary,
                            maxLines = 2
                        )
                    }
                    IconButton(
                        onClick = { onToggleAcknowledge(notif.key) },
                        modifier = Modifier.testTag("btn_ack_notif_${notif.key}")
                    ) {
                        Icon(
                            imageVector = if (isChecked) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                            contentDescription = if (isChecked) "Marcado como listo" else "Marcar como listo con corazón",
                            tint = if (isChecked) accentColor else palette.textSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}
