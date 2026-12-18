package com.example.ronniepad.ui.screens

import android.Manifest
import android.app.DatePickerDialog
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ronniepad.data.catalog.CompanionsCatalog
import com.example.ronniepad.data.local.CalendarRemindersStore
import com.example.ronniepad.data.local.GoogleCalendarBridge
import com.example.ronniepad.data.local.GoogleCalendarEventItem
import com.example.ronniepad.data.local.ReminderDialogueCatalog
import com.example.ronniepad.model.UserStateDoc
import com.example.ronniepad.notifications.ReminderNotificationHelper
import com.example.ronniepad.ui.components.RonniepadActionButton
import com.example.ronniepad.ui.components.RonniepadPatternBackground
import com.example.ronniepad.ui.components.RonniepadSoftPillButton
import com.example.ronniepad.ui.theme.DanteBlue
import com.example.ronniepad.ui.theme.GoldCoinColor
import com.example.ronniepad.ui.theme.LocalRonniepadPalette
import com.example.ronniepad.ui.theme.MintSuccess
import com.example.ronniepad.ui.theme.effectiveColor
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun CalendarRemindersSubScreen(
    user: UserStateDoc,
    onBack: () -> Unit,
    onStatusMessage: (String) -> Unit = {}
) {
    val palette = LocalRonniepadPalette.current
    val context = LocalContext.current
    val appContext = context.applicationContext
    val store = remember(appContext) { CalendarRemindersStore(appContext) }
    val storeState by store.state.collectAsStateWithLifecycle()
    val calendarSyncRev by com.example.ronniepad.data.firebase.RonniepadCloudSyncSignals.calendarRevision.collectAsStateWithLifecycle()
    LaunchedEffect(calendarSyncRev) { if (calendarSyncRev > 0L) store.reloadFromDisk() }

    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Calendario, 1 = Recordatorios
    var selectedDate by remember { mutableStateOf(LocalDate.now()) }
    var googleEvents by remember { mutableStateOf<List<GoogleCalendarEventItem>>(emptyList()) }
    var hasCalendarPerm by remember { mutableStateOf(GoogleCalendarBridge.hasReadCalendarPermission(context)) }
    var hasNotifPerm by remember { mutableStateOf(ReminderNotificationHelper.hasNotificationPermission(context)) }
    var showAddEventDialog by remember { mutableStateOf(false) }
    var showAddReminderDialog by remember { mutableStateOf(false) }

    val calendarPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCalendarPerm = granted
        if (granted) {
            val acc = GoogleCalendarBridge.findGoogleAccountLabel(context)
            store.setGoogleCalendarLinked(true, acc.ifBlank { "Google Calendar del dispositivo" })
            googleEvents = GoogleCalendarBridge.queryEventsForDate(context, selectedDate)
            onStatusMessage("Google Calendar vinculado ♡")
        } else {
            onStatusMessage("Permiso de calendario denegado; puedes usar eventos locales.")
        }
    }

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotifPerm = granted
        if (!granted) {
            onStatusMessage("Activa notificaciones para recibir recordatorios de los personajes.")
        }
    }

    LaunchedEffect(selectedDate, storeState.googleCalendarLinked, hasCalendarPerm) {
        googleEvents = if (storeState.googleCalendarLinked && hasCalendarPerm) {
            GoogleCalendarBridge.queryEventsForDate(context, selectedDate)
        } else {
            emptyList()
        }
    }

    val dateFormatter = remember { DateTimeFormatter.ofPattern("EEE d MMM yyyy", Locale("es", "ES")) }
    val selectedDateIso = selectedDate.toString()
    val todayIso = LocalDate.now().toString()
    val checkedInToday = user.lastDailyGiftDate == todayIso

    val dayEvents = remember(storeState.customEvents, selectedDateIso) {
        storeState.customEvents.filter { it.dateIso == selectedDateIso }
    }

    RonniepadPatternBackground {
        Column(modifier = Modifier.fillMaxSize()) {
            MoreHeader("Calendario & Recordatorios ♡", onBack)

            TabRow(selectedTabIndex = selectedTab, containerColor = palette.surface) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Calendario", textAlign = TextAlign.Center) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Recordatorios (${storeState.reminders.size})", textAlign = TextAlign.Center) }
                )
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Date Selector Bar (shared across Calendar & Reminders)
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth().widthIn(max = 680.dp),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = palette.surface),
                        border = BorderStroke(1.dp, palette.primary.copy(alpha = 0.35f))
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            IconButton(onClick = { selectedDate = selectedDate.minusDays(1) }) {
                                Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Día anterior", tint = palette.primary)
                            }
                            OutlinedButton(
                                onClick = {
                                    DatePickerDialog(
                                        context,
                                        { _, y, m, d -> selectedDate = LocalDate.of(y, m + 1, d) },
                                        selectedDate.year,
                                        selectedDate.monthValue - 1,
                                        selectedDate.dayOfMonth
                                    ).show()
                                },
                                modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(Icons.Filled.CalendarMonth, contentDescription = null, tint = palette.primary, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.size(6.dp))
                                Text(
                                    text = selectedDate.format(dateFormatter).replaceFirstChar { it.uppercase() },
                                    textAlign = TextAlign.Center,
                                    color = palette.textPrimary
                                )
                            }
                            IconButton(onClick = { selectedDate = selectedDate.plusDays(1) }) {
                                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Día siguiente", tint = palette.primary)
                            }
                        }
                    }
                }

                // Google Calendar Link Card
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth().widthIn(max = 680.dp),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = palette.surface),
                        border = BorderStroke(1.dp, DanteBlue.copy(alpha = 0.45f))
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(Icons.Filled.Sync, contentDescription = null, tint = DanteBlue)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (storeState.googleCalendarLinked && hasCalendarPerm) {
                                            "Google Calendar vinculado ♡"
                                        } else {
                                            "Vincular Google Calendar"
                                        },
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = palette.textPrimary
                                    )
                                    Text(
                                        text = if (storeState.googleCalendarLinked && hasCalendarPerm) {
                                            "${storeState.googleAccountLabel} · ${googleEvents.size} eventos este día"
                                        } else {
                                            "Sincroniza tus eventos de Google para verlos por día y hora"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = palette.textSecondary
                                    )
                                }
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                RonniepadActionButton(
                                    text = if (storeState.googleCalendarLinked && hasCalendarPerm) "Sincronizar" else "Vincular Google",
                                    icon = Icons.Filled.Sync,
                                    overridePrimary = DanteBlue,
                                    modifier = Modifier.weight(1f).testTag("link_google_calendar_btn"),
                                    cornerRadius = 14.dp,
                                    onClick = {
                                        if (hasCalendarPerm) {
                                            val acc = GoogleCalendarBridge.findGoogleAccountLabel(context)
                                            store.setGoogleCalendarLinked(true, acc.ifBlank { "Google Calendar" })
                                            googleEvents = GoogleCalendarBridge.queryEventsForDate(context, selectedDate)
                                            onStatusMessage("Eventos actualizados (${googleEvents.size}) ♡")
                                        } else {
                                            calendarPermissionLauncher.launch(Manifest.permission.READ_CALENDAR)
                                        }
                                    }
                                )
                                RonniepadSoftPillButton(
                                    text = "Abrir Google",
                                    icon = Icons.Filled.OpenInNew,
                                    accentColor = DanteBlue,
                                    onClick = {
                                        val startMs = selectedDate.atTime(10, 0)
                                            .atZone(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli()
                                        if (!GoogleCalendarBridge.openInsertInGoogleCalendar(context, "Evento Ronniepad", "", startMs)) {
                                            onStatusMessage("No se encontró la app de Google Calendar en este dispositivo.")
                                        }
                                    }
                                )
                            }
                        }
                    }
                }

                if (selectedTab == 0) {
                    item {
                        RonniepadActionButton(
                            text = "Añadir evento propio",
                            icon = Icons.Filled.Add,
                            modifier = Modifier.fillMaxWidth().widthIn(max = 680.dp).testTag("calendar_add_event_btn"),
                            cornerRadius = 16.dp,
                            onClick = { showAddEventDialog = true }
                        )
                    }

                    if (googleEvents.isNotEmpty()) {
                        item {
                            Text(
                                text = "Eventos de Google Calendar (${googleEvents.size})",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = DanteBlue,
                                modifier = Modifier.fillMaxWidth().widthIn(max = 680.dp)
                            )
                        }
                        items(googleEvents, key = { "g_${it.id}_${it.timeLabel}" }) { gEv ->
                            CalendarItemRowCard(
                                timeBadge = gEv.timeLabel,
                                title = gEv.title,
                                subtitle = "${gEv.calendarName} · Google Calendar",
                                accent = DanteBlue
                            )
                        }
                    }

                    if (dayEvents.isNotEmpty()) {
                        item {
                            Text(
                                text = "Tus eventos en Ronniepad (${dayEvents.size})",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = palette.primary,
                                modifier = Modifier.fillMaxWidth().widthIn(max = 680.dp)
                            )
                        }
                        items(dayEvents, key = { it.id }) { ev ->
                            val accent = if (ev.characterId == "ronnie") palette.primary else CompanionsCatalog.byId(ev.characterId).effectiveColor()
                            val charName = ReminderDialogueCatalog.characterDisplayName(ev.characterId, user.displayName)
                            val hhmm = String.format(Locale.getDefault(), "%02d:%02d", ev.hour, ev.minute)
                            CalendarItemRowCard(
                                timeBadge = hhmm,
                                title = ev.title,
                                subtitle = listOfNotNull(ev.description.takeIf { it.isNotBlank() }, "Con $charName").joinToString(" · "),
                                accent = accent,
                                onDelete = { store.deleteCustomEvent(ev.id) }
                            )
                        }
                    }

                    if (dayEvents.isEmpty() && googleEvents.isEmpty()) {
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth().widthIn(max = 680.dp),
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = palette.surface),
                                border = BorderStroke(1.dp, palette.border)
                            ) {
                                Text(
                                    text = "No hay eventos para este día aún. Toca \"Añadir evento propio\" o vincula Google Calendar ♡",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.textSecondary,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth().padding(16.dp)
                                )
                            }
                        }
                    }

                    item {
                        CalendarItemRowCard(
                            timeBadge = if (checkedInToday) "✓ Hoy" else "Diario",
                            title = if (checkedInToday) "Check-in diario completado" else "Regalo diario disponible en Regalos",
                            subtitle = "Resumen de Ronniepad",
                            accent = if (checkedInToday) MintSuccess else GoldCoinColor
                        )
                    }
                } else {
                    if (!hasNotifPerm && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth().widthIn(max = 680.dp),
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = palette.surfaceVariant),
                                border = BorderStroke(1.dp, palette.primary.copy(alpha = 0.5f))
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(
                                        text = "Activa el permiso de notificaciones para que Ronnie y los chicos puedan avisarte a la hora programada ♡",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = palette.textPrimary,
                                        textAlign = TextAlign.Center
                                    )
                                    RonniepadActionButton(
                                        text = "Permitir notificaciones",
                                        icon = Icons.Filled.NotificationsActive,
                                        modifier = Modifier.fillMaxWidth(),
                                        onClick = { notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) }
                                    )
                                }
                            }
                        }
                    }

                    item {
                        RonniepadActionButton(
                            text = "Crear recordatorio con personaje",
                            icon = Icons.Filled.Add,
                            modifier = Modifier.fillMaxWidth().widthIn(max = 680.dp).testTag("add_reminder_btn"),
                            cornerRadius = 16.dp,
                            onClick = { showAddReminderDialog = true }
                        )
                    }

                    items(storeState.reminders, key = { it.id }) { rem ->
                        val charName = ReminderDialogueCatalog.characterDisplayName(rem.characterId, user.displayName)
                        val accent = if (rem.characterId == "ronnie") palette.primary else CompanionsCatalog.byId(rem.characterId).effectiveColor()
                        val dialogue = ReminderDialogueCatalog.buildDialogue(
                            rem.characterId, rem.category, rem.title, rem.customDialogue, user.displayName
                        )
                        val hhmm = String.format(Locale.getDefault(), "%02d:%02d", rem.hour, rem.minute)
                        val catLabel = when (rem.category) {
                            "study" -> "Estudio"
                            "work" -> "Trabajo"
                            else -> "Personalizado"
                        }

                        Card(
                            modifier = Modifier.fillMaxWidth().widthIn(max = 680.dp),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = palette.surface),
                            border = BorderStroke(1.dp, accent.copy(alpha = 0.45f))
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${rem.dateIso} · $hhmm  •  $charName ($catLabel)",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = accent
                                        )
                                        Text(
                                            text = rem.title,
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = palette.textPrimary
                                        )
                                    }
                                    Switch(
                                        checked = rem.enabled,
                                        onCheckedChange = {
                                            val updated = store.toggleReminder(rem.id)
                                            if (updated != null) {
                                                if (updated.enabled) {
                                                    ReminderNotificationHelper.scheduleReminder(appContext, updated, user.displayName)
                                                } else {
                                                    ReminderNotificationHelper.cancelReminder(appContext, updated.id)
                                                }
                                            }
                                        }
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = accent.copy(alpha = 0.10f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "\"$dialogue\"",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = palette.textPrimary,
                                        modifier = Modifier.padding(10.dp)
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RonniepadSoftPillButton(
                                        text = "Probar aviso",
                                        icon = Icons.Filled.NotificationsActive,
                                        accentColor = accent,
                                        onClick = {
                                            if (!hasNotifPerm && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                                notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                            } else {
                                                ReminderNotificationHelper.showReminderNotificationNow(
                                                    context = appContext,
                                                    notificationId = rem.id.hashCode(),
                                                    characterName = charName,
                                                    title = rem.title,
                                                    dialogue = dialogue
                                                )
                                                onStatusMessage("Notificación de prueba enviada ♡")
                                            }
                                        }
                                    )
                                    IconButton(onClick = {
                                        ReminderNotificationHelper.cancelReminder(appContext, rem.id)
                                        store.deleteReminder(rem.id)
                                    }) {
                                        Icon(Icons.Filled.Delete, contentDescription = "Borrar recordatorio", tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddEventDialog) {
        AddCalendarEventDialog(
            initialDate = selectedDate,
            userDisplayName = user.displayName,
            defaultCharacterId = user.activeCompanionId,
            onConfirm = { title, desc, dateIso, h, m, attachRem, charId, cat, customDlg ->
                store.addCustomEvent(title, desc, dateIso, h, m, charId)
                if (attachRem) {
                    val rem = store.addReminder(title, dateIso, h, m, charId, cat, customDlg)
                    if (!hasNotifPerm && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                    ReminderNotificationHelper.scheduleReminder(appContext, rem, user.displayName)
                }
                selectedDate = LocalDate.parse(dateIso)
                showAddEventDialog = false
                onStatusMessage("Evento guardado ♡")
            },
            onDismiss = { showAddEventDialog = false }
        )
    }

    if (showAddReminderDialog) {
        AddCharacterReminderDialog(
            initialDate = selectedDate,
            userDisplayName = user.displayName,
            defaultCharacterId = user.activeCompanionId,
            onConfirm = { title, dateIso, h, m, charId, cat, customDlg ->
                val rem = store.addReminder(title, dateIso, h, m, charId, cat, customDlg)
                if (!hasNotifPerm && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
                ReminderNotificationHelper.scheduleReminder(appContext, rem, user.displayName)
                showAddReminderDialog = false
                onStatusMessage("Recordatorio programado ♡")
            },
            onDismiss = { showAddReminderDialog = false }
        )
    }
}

@Composable
private fun CalendarItemRowCard(
    timeBadge: String,
    title: String,
    subtitle: String,
    accent: Color,
    onDelete: (() -> Unit)? = null
) {
    val palette = LocalRonniepadPalette.current
    Card(
        modifier = Modifier.fillMaxWidth().widthIn(max = 680.dp),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = palette.surface),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = accent.copy(alpha = 0.14f)
            ) {
                Text(
                    text = timeBadge,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = accent,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = palette.textPrimary)
                if (subtitle.isNotBlank()) {
                    Text(subtitle, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                }
            }
            if (onDelete != null) {
                IconButton(onClick = onDelete) {
                    Icon(Icons.Filled.Delete, contentDescription = "Borrar evento", tint = MaterialTheme.colorScheme.error)
                }
            } else {
                Icon(Icons.Filled.EventAvailable, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
            }
        }
    }
}
