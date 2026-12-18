package com.example.ronniepad.ui.screens

import android.Manifest
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ronniepad.data.catalog.CompanionsCatalog
import com.example.ronniepad.data.local.CalendarRemindersStore
import com.example.ronniepad.data.local.CycleDialogueCatalog
import com.example.ronniepad.data.local.CycleReminderItem
import com.example.ronniepad.data.local.CycleTrackerState
import com.example.ronniepad.data.local.CycleTrackerStore
import com.example.ronniepad.data.local.MedicalAppointmentItem
import com.example.ronniepad.model.UserStateDoc
import com.example.ronniepad.notifications.ReminderNotificationHelper
import com.example.ronniepad.ui.components.RonniepadActionButton
import com.example.ronniepad.ui.components.RonniepadCollapsibleCard
import com.example.ronniepad.ui.components.RonniepadPatternBackground
import com.example.ronniepad.ui.theme.LocalRonniepadPalette
import com.example.ronniepad.ui.theme.effectiveColor
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CycleTrackerSubScreen(
    user: UserStateDoc,
    cycleStore: CycleTrackerStore,
    onBack: () -> Unit,
    onStatusMessage: (String) -> Unit = {}
) {
    val palette = LocalRonniepadPalette.current
    val context = LocalContext.current
    val appContext = context.applicationContext
    val state by cycleStore.state.collectAsStateWithLifecycle()
    val calendarStore = remember(appContext) { CalendarRemindersStore(appContext) }
    val calSyncRev by com.example.ronniepad.data.firebase.RonniepadCloudSyncSignals.calendarRevision.collectAsStateWithLifecycle()
    LaunchedEffect(calSyncRev) { if (calSyncRev > 0L) calendarStore.reloadFromDisk() }
    val cycleRose = Color(0xFFE56B8D)

    var hasNotifPerm by remember { mutableStateOf(ReminderNotificationHelper.hasNotificationPermission(context)) }
    var showAddReminderDialog by remember { mutableStateOf(false) }
    var showAddAppointmentDialog by remember { mutableStateOf(false) }

    var selectedMood by remember { mutableStateOf("Tranquila") }
    var selectedFlow by remember { mutableStateOf("Sin flujo") }
    var selectedSymptoms by remember { mutableStateOf(setOf<String>()) }
    var checkInCustomInfo by remember { mutableStateOf("") }
    var cycleStartNote by remember { mutableStateOf("") }

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotifPerm = granted
        if (granted) {
            cycleStore.setNotificationsEnabled(true)
            ReminderNotificationHelper.syncAllCycleReminders(
                context = context,
                state = cycleStore.state.value,
                userDisplayName = user.displayName
            )
            onStatusMessage("Notificaciones de ciclo activadas ♡")
        } else {
            cycleStore.setNotificationsEnabled(false)
            onStatusMessage("Permiso de notificaciones denegado; puedes activarlo luego.")
        }
    }

    val dateFormatter = remember { DateTimeFormatter.ofPattern("d MMM yyyy", Locale("es", "ES")) }

    RonniepadPatternBackground {
        Column(modifier = Modifier.fillMaxSize()) {
            MoreHeader("Ciclo y Cuidado ♡", onBack)

            if (!state.isModuleEnabled && !state.isMedicalModuleEnabled) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth().widthIn(max = 560.dp).testTag("cycle_tracker_opt_in_card"),
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = palette.surface),
                            border = BorderStroke(1.5.dp, cycleRose.copy(alpha = 0.4f))
                        ) {
                            Column(
                                modifier = Modifier.padding(22.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = cycleRose.copy(alpha = 0.14f),
                                    modifier = Modifier.size(64.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Filled.WaterDrop,
                                            contentDescription = "Seguimiento de ciclo",
                                            tint = cycleRose,
                                            modifier = Modifier.size(32.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = "Tracker de Ciclo Menstrual Opcional ♡",
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                    color = palette.textPrimary,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = "Privado y 100% en tu dispositivo. Registra tu inicio de ciclo, check-ins de ánimo, síntomas y recordatorios de los chicos.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = palette.textSecondary,
                                    textAlign = TextAlign.Center
                                )
                                RonniepadActionButton(
                                    text = "Activar Tracker de Ciclo ♡",
                                    icon = Icons.Filled.Spa,
                                    overridePrimary = cycleRose,
                                    overrideSecondary = palette.primary,
                                    cornerRadius = 16.dp,
                                    modifier = Modifier.fillMaxWidth().testTag("cycle_enable_button"),
                                    onClick = {
                                        cycleStore.setModuleEnabled(true)
                                        onStatusMessage("Tracker de ciclo activado ♡")
                                    }
                                )
                            }
                        }
                    }

                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth().widthIn(max = 560.dp).testTag("medical_tracker_opt_in_card"),
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = palette.surface),
                            border = BorderStroke(1.5.dp, palette.primary.copy(alpha = 0.4f))
                        ) {
                            Column(
                                modifier = Modifier.padding(22.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = palette.primary.copy(alpha = 0.14f),
                                    modifier = Modifier.size(64.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Filled.LocalHospital,
                                            contentDescription = "Citas médicas",
                                            tint = palette.primary,
                                            modifier = Modifier.size(32.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = "Tracker de Citas Médicas y Salud Opcional ♡",
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                    color = palette.textPrimary,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = "Gestiona tus citas médicas con categorías (Salud Física, Salud Mental, Personal), notas y recordatorios sincronizados al calendario.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = palette.textSecondary,
                                    textAlign = TextAlign.Center
                                )
                                RonniepadActionButton(
                                    text = "Activar Tracker de Citas ♡",
                                    icon = Icons.Filled.LocalHospital,
                                    overridePrimary = palette.primary,
                                    cornerRadius = 16.dp,
                                    modifier = Modifier.fillMaxWidth().testTag("medical_enable_button"),
                                    onClick = {
                                        cycleStore.setMedicalModuleEnabled(true)
                                        onStatusMessage("Tracker de citas médicas activado ♡")
                                    }
                                )
                            }
                        }
                    }
                }
            } else {
                val today = remember { LocalDate.now() }
                val latestStart = state.latestStartDate()
                val cycleDay = state.currentCycleDay(today)
                val predictedNext = state.predictedNextStart()
                val daysUntil = state.daysUntilNextStart(today)
                val inPeriod = state.isInPeriodWindow(today)

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Medical Section (if inactive or active)
                    if (!state.isMedicalModuleEnabled) {
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth().widthIn(max = 680.dp),
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = palette.surface),
                                border = BorderStroke(1.dp, palette.primary.copy(alpha = 0.35f))
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Tracker de Citas Médicas (Desactivado)",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = palette.textPrimary
                                        )
                                        Text(
                                            text = "Actívalo para gestionar citas y sincronizar con el calendario",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = palette.textSecondary
                                        )
                                    }
                                    RonniepadActionButton(
                                        text = "Activar",
                                        overridePrimary = palette.primary,
                                        cornerRadius = 12.dp,
                                        onClick = { cycleStore.setMedicalModuleEnabled(true) }
                                    )
                                }
                            }
                        }
                    } else {
                        item {
                            RonniepadCollapsibleCard(
                                title = "Tracker de Citas Médicas y Salud",
                                subtitle = "${state.medicalAppointments.size} citas registradas • Sincronizadas al calendario",
                                icon = Icons.Filled.LocalHospital,
                                accentColor = palette.primary,
                                initiallyExpanded = true,
                                headerTag = "medical_section_card"
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("Desactivar este tracker", color = palette.textPrimary, fontWeight = FontWeight.Bold)
                                        Switch(
                                            checked = state.isMedicalModuleEnabled,
                                            onCheckedChange = { cycleStore.setMedicalModuleEnabled(false) }
                                        )
                                    }
                                    RonniepadActionButton(
                                        text = "Añadir Cita Médica",
                                        icon = Icons.Filled.Add,
                                        overridePrimary = palette.primary,
                                        cornerRadius = 14.dp,
                                        modifier = Modifier.fillMaxWidth().testTag("cycle_add_appointment_button"),
                                        onClick = { showAddAppointmentDialog = true }
                                    )
                                }
                            }
                        }

                        items(state.medicalAppointments, key = { it.id }) { apt ->
                            Card(
                                modifier = Modifier.fillMaxWidth().widthIn(max = 680.dp),
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = palette.surface),
                                border = BorderStroke(1.dp, palette.primary.copy(alpha = 0.3f))
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Text(
                                                text = apt.title.ifBlank { "Cita" },
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                color = palette.textPrimary
                                            )
                                            Surface(
                                                shape = RoundedCornerShape(50),
                                                color = palette.primary.copy(alpha = 0.16f)
                                            ) {
                                                Text(
                                                    text = apt.category,
                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                    color = palette.primary,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                        Text(
                                            text = "${apt.dateIso} • ${String.format(Locale.US, "%02d:%02d", apt.hour, apt.minute)}${if (apt.doctorOrLocation.isNotBlank()) " • ${apt.doctorOrLocation}" else ""}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = palette.textSecondary
                                        )
                                        if (apt.notes.isNotBlank()) {
                                            Text(
                                                text = apt.notes,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = palette.textPrimary
                                            )
                                        }
                                    }
                                    Switch(
                                        checked = apt.enabled,
                                        onCheckedChange = { cycleStore.toggleAppointment(apt.id) }
                                    )
                                    IconButton(
                                        onClick = {
                                            calendarStore.deleteCustomEvent(apt.id)
                                            cycleStore.deleteAppointment(apt.id)
                                            onStatusMessage("Cita eliminada")
                                        }
                                    ) {
                                        Icon(Icons.Filled.Delete, contentDescription = "Eliminar cita", tint = palette.textSecondary)
                                    }
                                }
                            }
                        }
                    }

                    // Cycle Section (if inactive or active)
                    if (!state.isModuleEnabled) {
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth().widthIn(max = 680.dp),
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = palette.surface),
                                border = BorderStroke(1.dp, cycleRose.copy(alpha = 0.35f))
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Tracker de Ciclo Menstrual (Desactivado)",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = palette.textPrimary
                                        )
                                        Text(
                                            text = "Actívalo para registro de periodo, ánimo y avisos",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = palette.textSecondary
                                        )
                                    }
                                    RonniepadActionButton(
                                        text = "Activar",
                                        overridePrimary = cycleRose,
                                        cornerRadius = 12.dp,
                                        onClick = { cycleStore.setModuleEnabled(true) }
                                    )
                                }
                            }
                        }
                    } else {
                        item {
                            RonniepadCollapsibleCard(
                                title = "Tracker de Ciclo Menstrual y Bienestar",
                                subtitle = "Registro de inicio, check-ins de ánimo y recordatorios",
                                icon = Icons.Filled.WaterDrop,
                                accentColor = cycleRose,
                                initiallyExpanded = true,
                                headerTag = "cycle_section_card"
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("Desactivar este tracker", color = palette.textPrimary, fontWeight = FontWeight.Bold)
                                        Switch(
                                            checked = state.isModuleEnabled,
                                            onCheckedChange = { cycleStore.setModuleEnabled(false) }
                                        )
                                    }

                                    HorizontalDivider(color = palette.border)

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "Notificaciones fuera de la app",
                                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                                color = palette.textPrimary
                                            )
                                            Text(
                                                text = "Avisos de los chicos",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = palette.textSecondary
                                            )
                                        }
                                        Switch(
                                            checked = state.notificationsEnabled,
                                            onCheckedChange = { wantsOn ->
                                                if (wantsOn) {
                                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                                        !ReminderNotificationHelper.hasNotificationPermission(context)
                                                    ) {
                                                        notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                                    } else {
                                                        hasNotifPerm = true
                                                        cycleStore.setNotificationsEnabled(true)
                                                        ReminderNotificationHelper.syncAllCycleReminders(
                                                            context = context,
                                                            state = cycleStore.state.value,
                                                            userDisplayName = user.displayName
                                                        )
                                                        onStatusMessage("Notificaciones externas de ciclo activadas ♡")
                                                    }
                                                } else {
                                                    cycleStore.setNotificationsEnabled(false)
                                                    ReminderNotificationHelper.syncAllCycleReminders(
                                                        context = context,
                                                        state = cycleStore.state.value,
                                                        userDisplayName = user.displayName
                                                    )
                                                    onStatusMessage("Notificaciones externas desactivadas")
                                                }
                                            },
                                            modifier = Modifier.testTag("cycle_notifications_switch")
                                        )
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "Diálogos especiales en Home",
                                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                                color = palette.textPrimary
                                            )
                                            Text(
                                                text = "Los chicos te preguntan cómo te sientes",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = palette.textSecondary
                                            )
                                        }
                                        Switch(
                                            checked = state.homeDialoguesEnabled,
                                            onCheckedChange = { enabled ->
                                                cycleStore.setHomeDialoguesEnabled(enabled)
                                                onStatusMessage(
                                                    if (enabled) "Diálogos especiales en Home activados ♡"
                                                    else "Diálogos especiales en Home desactivados"
                                                )
                                            },
                                            modifier = Modifier.testTag("cycle_home_dialogues_switch")
                                        )
                                    }
                                }
                            }
                        }

                        // Summary & Cycle Start Card
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth().widthIn(max = 680.dp),
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = palette.surface),
                                border = BorderStroke(1.dp, palette.border)
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    ThemedMiniBannerHeader(
                                        icon = Icons.Filled.WaterDrop,
                                        title = "Resumen e Inicio de Ciclo",
                                        accentColor = cycleRose
                                    )

                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = cycleRose.copy(alpha = 0.10f),
                                        border = BorderStroke(1.dp, cycleRose.copy(alpha = 0.30f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(14.dp),
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            val headline = when {
                                                cycleDay == null -> "Aún no registras un inicio de ciclo"
                                                inPeriod -> "Día $cycleDay del ciclo • Periodo activo ♡"
                                                else -> "Día $cycleDay del ciclo"
                                            }
                                            Text(
                                                text = headline,
                                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                                color = cycleRose
                                            )
                                            if (latestStart != null && predictedNext != null && daysUntil != null) {
                                                val nextLabel = when {
                                                    daysUntil < 0 -> "Fecha estimada anterior: ${predictedNext.format(dateFormatter)}"
                                                    daysUntil == 0 -> "Próximo inicio estimado: Hoy (${predictedNext.format(dateFormatter)})"
                                                    daysUntil == 1 -> "Próximo inicio estimado: Mañana (${predictedNext.format(dateFormatter)})"
                                                    else -> "Próximo inicio estimado: en $daysUntil días (${predictedNext.format(dateFormatter)})"
                                                }
                                                Text(
                                                    text = "Último inicio: ${latestStart.format(dateFormatter)}\n$nextLabel",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = palette.textPrimary
                                                )
                                            } else {
                                                Text(
                                                    text = "Registra la fecha en que comenzó tu último ciclo para calcular tus días.",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = palette.textSecondary
                                                )
                                            }
                                        }
                                    }

                                    OutlinedTextField(
                                        value = cycleStartNote,
                                        onValueChange = { cycleStartNote = it.take(180) },
                                        label = { Text("Nota opcional del inicio de ciclo") },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth().testTag("cycle_start_note_input")
                                    )

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        RonniepadActionButton(
                                            text = "Inició hoy",
                                            icon = Icons.Filled.Add,
                                            overridePrimary = cycleRose,
                                            overrideSecondary = palette.primary,
                                            cornerRadius = 14.dp,
                                            modifier = Modifier.weight(1f).testTag("cycle_log_today_button"),
                                            onClick = {
                                                cycleStore.addCycleStart(today.toString(), cycleStartNote)
                                                cycleStartNote = ""
                                                onStatusMessage("Inicio de ciclo guardado para hoy ♡")
                                            }
                                        )
                                        OutlinedButton(
                                            onClick = {
                                                DatePickerDialog(
                                                    context,
                                                    { _, y, m, d ->
                                                        val picked = LocalDate.of(y, m + 1, d)
                                                        cycleStore.addCycleStart(picked.toString(), cycleStartNote)
                                                        cycleStartNote = ""
                                                        onStatusMessage("Inicio de ciclo guardado (${picked.format(dateFormatter)}) ♡")
                                                    },
                                                    today.year,
                                                    today.monthValue - 1,
                                                    today.dayOfMonth
                                                ).show()
                                            },
                                            modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("cycle_log_date_button"),
                                            shape = RoundedCornerShape(14.dp)
                                        ) {
                                            Icon(Icons.Filled.CalendarMonth, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.size(6.dp))
                                            Text("Otra fecha", textAlign = TextAlign.Center)
                                        }
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        CycleStepperBox(
                                            label = "Ciclo (días)",
                                            value = state.cycleLengthDays,
                                            onMinus = { cycleStore.updateCycleSettings(state.cycleLengthDays - 1, state.periodDurationDays) },
                                            onPlus = { cycleStore.updateCycleSettings(state.cycleLengthDays + 1, state.periodDurationDays) },
                                            modifier = Modifier.weight(1f)
                                        )
                                        CycleStepperBox(
                                            label = "Periodo (días)",
                                            value = state.periodDurationDays,
                                            onMinus = { cycleStore.updateCycleSettings(state.cycleLengthDays, state.periodDurationDays - 1) },
                                            onPlus = { cycleStore.updateCycleSettings(state.cycleLengthDays, state.periodDurationDays + 1) },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                        }

                        // Mood / Symptoms Check-in Card
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth().widthIn(max = 680.dp),
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = palette.surface),
                                border = BorderStroke(1.dp, palette.border)
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    ThemedMiniBannerHeader(
                                        icon = Icons.Filled.Favorite,
                                        title = "¿Cómo te sientes?",
                                        accentColor = palette.primary
                                    )
                                    Text(
                                        text = "Registra tu ánimo, síntomas o cualquier info que desees guardar:",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = palette.textSecondary
                                    )

                                    Text("Ánimo", style = MaterialTheme.typography.labelLarge, color = palette.textPrimary)
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        CycleDialogueCatalog.moodOptions.forEach { mood ->
                                            val selected = selectedMood == mood
                                            FilterChip(
                                                selected = selected,
                                                onClick = { selectedMood = mood },
                                                label = { Text(mood) },
                                                colors = FilterChipDefaults.filterChipColors(
                                                    selectedContainerColor = cycleRose.copy(alpha = 0.20f),
                                                    selectedLabelColor = cycleRose
                                                )
                                            )
                                        }
                                    }

                                    Text("Flujo", style = MaterialTheme.typography.labelLarge, color = palette.textPrimary)
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        CycleDialogueCatalog.flowOptions.forEach { flow ->
                                            val selected = selectedFlow == flow
                                            FilterChip(
                                                selected = selected,
                                                onClick = { selectedFlow = flow },
                                                label = { Text(flow) },
                                                colors = FilterChipDefaults.filterChipColors(
                                                    selectedContainerColor = palette.primary.copy(alpha = 0.20f),
                                                    selectedLabelColor = palette.primary
                                                )
                                            )
                                        }
                                    }

                                    Text("Síntomas / Detalles", style = MaterialTheme.typography.labelLarge, color = palette.textPrimary)
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        CycleDialogueCatalog.symptomOptions.forEach { sym ->
                                            val selected = sym in selectedSymptoms
                                            FilterChip(
                                                selected = selected,
                                                onClick = {
                                                    selectedSymptoms = if (selected) selectedSymptoms - sym else selectedSymptoms + sym
                                                },
                                                label = { Text(sym) }
                                            )
                                        }
                                    }

                                    OutlinedTextField(
                                        value = checkInCustomInfo,
                                        onValueChange = { checkInCustomInfo = it.take(280) },
                                        label = { Text("Info extra o nota personal (opcional)") },
                                        placeholder = { Text("Ej. Dormí poco, quiero algo calientito, antojo de chocolate...") },
                                        minLines = 2,
                                        maxLines = 4,
                                        modifier = Modifier.fillMaxWidth().testTag("cycle_checkin_notes_input")
                                    )

                                    RonniepadActionButton(
                                        text = "Guardar check-in ♡",
                                        overridePrimary = palette.primary,
                                        cornerRadius = 14.dp,
                                        modifier = Modifier.fillMaxWidth().testTag("cycle_save_checkin_button"),
                                        onClick = {
                                            cycleStore.addCheckIn(
                                                dateIso = today.toString(),
                                                moodLabel = selectedMood,
                                                flowLevel = selectedFlow,
                                                symptoms = selectedSymptoms.toList(),
                                                customInfo = checkInCustomInfo
                                            )
                                            checkInCustomInfo = ""
                                            selectedSymptoms = emptySet()
                                            onStatusMessage("Check-in guardado en tu tracker ♡")
                                        }
                                    )
                                }
                            }
                        }

                        // Reminders Card
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth().widthIn(max = 680.dp),
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = palette.surface),
                                border = BorderStroke(1.dp, palette.border)
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    ThemedMiniBannerHeader(
                                        icon = Icons.Filled.NotificationsActive,
                                        title = "Recordatorios de los Chicos",
                                        accentColor = palette.secondary
                                    )
                                    Text(
                                        text = if (state.notificationsEnabled) {
                                            "Los recordatorios activos enviarán notificaciones fuera de la app en la fecha y hora elegidas."
                                        } else {
                                            "Activa arriba \"Notificaciones fuera de la app\" cuando quieras recibir estos avisos."
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = palette.textSecondary
                                    )

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        RonniepadActionButton(
                                            text = "Crear recordatorio",
                                            icon = Icons.Filled.Add,
                                            cornerRadius = 14.dp,
                                            modifier = Modifier.weight(1f).testTag("cycle_add_reminder_button"),
                                            onClick = { showAddReminderDialog = true }
                                        )
                                        if (state.notificationsEnabled) {
                                            OutlinedButton(
                                                onClick = {
                                                    if (!ReminderNotificationHelper.hasNotificationPermission(context)) {
                                                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                                            notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                                        }
                                                    } else {
                                                        val boy = CompanionsCatalog.byId(user.activeCompanionId)
                                                        val sample = CycleReminderItem(
                                                            id = "preview",
                                                            title = "¿Cómo te sientes hoy?",
                                                            dateIso = today.toString(),
                                                            hour = 9,
                                                            minute = 0,
                                                            characterId = boy.id,
                                                            reminderType = "how_are_you"
                                                        )
                                                        val (t, msg) = CycleDialogueCatalog.buildNotificationTitleAndMessage(
                                                            reminder = sample,
                                                            userDisplayName = user.displayName,
                                                            state = state
                                                        )
                                                        ReminderNotificationHelper.showReminderNotificationNow(
                                                            context = context,
                                                            notificationId = 9021,
                                                            characterName = boy.name,
                                                            title = t,
                                                            dialogue = msg
                                                        )
                                                        onStatusMessage("Notificación de prueba enviada ♡")
                                                    }
                                                },
                                                modifier = Modifier.heightIn(min = 48.dp).testTag("cycle_test_notif_button"),
                                                shape = RoundedCornerShape(14.dp)
                                            ) {
                                                Text("Probar", textAlign = TextAlign.Center)
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        items(state.reminders, key = { it.id }) { rem ->
                            val boy = CompanionsCatalog.byId(rem.characterId)
                            val boyColor = boy.effectiveColor()
                            val (resolvedTitle, resolvedMsg) = CycleDialogueCatalog.buildNotificationTitleAndMessage(
                                reminder = rem,
                                userDisplayName = user.displayName,
                                state = state
                            )
                            Card(
                                modifier = Modifier.fillMaxWidth().widthIn(max = 680.dp),
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = palette.surface),
                                border = BorderStroke(1.dp, boyColor.copy(alpha = 0.40f))
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(
                                            text = "${boy.name} • $resolvedTitle",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = boyColor
                                        )
                                        Text(
                                            text = "${rem.dateIso} • ${String.format(Locale.US, "%02d:%02d", rem.hour, rem.minute)}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = palette.textSecondary
                                        )
                                        Text(
                                            text = "\"$resolvedMsg\"",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = palette.textPrimary
                                        )
                                    }
                                    Switch(
                                        checked = rem.enabled,
                                        onCheckedChange = {
                                            val updated = cycleStore.toggleReminder(rem.id)
                                            if (updated != null) {
                                                ReminderNotificationHelper.scheduleCycleReminder(
                                                    context = context,
                                                    reminder = updated,
                                                    state = cycleStore.state.value,
                                                    userDisplayName = user.displayName
                                                )
                                            }
                                        }
                                    )
                                    IconButton(
                                        onClick = {
                                            ReminderNotificationHelper.cancelReminder(context, rem.id)
                                            cycleStore.deleteReminder(rem.id)
                                        }
                                    ) {
                                        Icon(Icons.Filled.Delete, contentDescription = "Eliminar recordatorio", tint = palette.textSecondary)
                                    }
                                }
                            }
                        }
                    }

                    // 6. Historial reciente (plegable)
                    if (state.cycleStarts.isNotEmpty() || state.checkIns.isNotEmpty() || state.medicalAppointments.isNotEmpty()) {
                        item {
                            RonniepadCollapsibleCard(
                                title = "Historial de Ciclo y Citas",
                                subtitle = "${state.medicalAppointments.size} citas • ${state.cycleStarts.size} inicios • ${state.checkIns.size} registros",
                                icon = Icons.Filled.CalendarMonth,
                                accentColor = cycleRose,
                                initiallyExpanded = false,
                                modifier = Modifier.widthIn(max = 680.dp)
                            ) {
                                state.cycleStarts.take(10).forEach { start ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "Inicio: ${start.startDateIso}",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = cycleRose
                                            )
                                            if (start.notes.isNotBlank()) {
                                                Text(start.notes, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                                            }
                                        }
                                        IconButton(onClick = { cycleStore.deleteCycleStart(start.id) }) {
                                            Icon(Icons.Filled.Delete, contentDescription = "Borrar inicio", tint = palette.textSecondary)
                                        }
                                    }
                                }
                                if (state.cycleStarts.isNotEmpty() && state.checkIns.isNotEmpty()) {
                                    HorizontalDivider(color = palette.border)
                                }
                                state.checkIns.take(12).forEach { check ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            val meta = buildString {
                                                append("${check.dateIso} • ${check.moodLabel}")
                                                if (check.flowLevel.isNotBlank() && check.flowLevel != "Sin flujo") {
                                                    append(" • Flujo ${check.flowLevel}")
                                                }
                                            }
                                            Text(meta, style = MaterialTheme.typography.labelLarge, color = palette.textPrimary)
                                            if (check.symptoms.isNotEmpty()) {
                                                Text(
                                                    text = check.symptoms.joinToString(", "),
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = palette.primary
                                                )
                                            }
                                            if (check.customInfo.isNotBlank()) {
                                                Text(check.customInfo, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                                            }
                                        }
                                        IconButton(onClick = { cycleStore.deleteCheckIn(check.id) }) {
                                            Icon(Icons.Filled.Delete, contentDescription = "Borrar registro", tint = palette.textSecondary)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddReminderDialog) {
        AddCycleReminderDialog(
            initialDate = state.predictedNextStart() ?: LocalDate.now(),
            initialBoyId = user.activeCompanionId,
            onDismiss = { showAddReminderDialog = false },
            onSave = { title, dateIso, hour, minute, boyId, type, customMsg ->
                val item = cycleStore.addReminder(
                    title = title,
                    dateIso = dateIso,
                    hour = hour,
                    minute = minute,
                    characterId = boyId,
                    reminderType = type,
                    customMessage = customMsg
                )
                ReminderNotificationHelper.scheduleCycleReminder(
                    context = context,
                    reminder = item,
                    state = cycleStore.state.value,
                    userDisplayName = user.displayName
                )
                showAddReminderDialog = false
                onStatusMessage(
                    if (cycleStore.state.value.notificationsEnabled) {
                        "Recordatorio programado ♡"
                    } else {
                        "Recordatorio guardado (activa notificaciones externas cuando quieras recibirlo)"
                    }
                )
            }
        )
    }

    if (showAddAppointmentDialog) {
        AddMedicalAppointmentDialog(
            initialDate = LocalDate.now(),
            onDismiss = { showAddAppointmentDialog = false },
            onSave = { title, category, dateIso, hour, minute, doctor, notes ->
                val apt = cycleStore.addAppointment(
                    title = title,
                    category = category,
                    dateIso = dateIso,
                    hour = hour,
                    minute = minute,
                    doctorOrLocation = doctor,
                    notes = notes
                )
                // Sincronizar automáticamente al calendario de la app
                calendarStore.addCustomEvent(
                    title = "${apt.title} (${apt.category})",
                    description = buildString {
                        if (apt.doctorOrLocation.isNotBlank()) append("Lugar/Doctor: ${apt.doctorOrLocation}. ")
                        if (apt.notes.isNotBlank()) append(apt.notes)
                    },
                    dateIso = apt.dateIso,
                    hour = apt.hour,
                    minute = apt.minute,
                    characterId = user.activeCompanionId
                )
                showAddAppointmentDialog = false
                onStatusMessage("Cita médica guardada y sincronizada al calendario ♡")
            }
        )
    }
}

@Composable
private fun CycleStepperBox(
    label: String,
    value: Int,
    onMinus: () -> Unit,
    onPlus: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalRonniepadPalette.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = palette.surfaceVariant,
        border = BorderStroke(1.dp, palette.border)
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                IconButton(onClick = onMinus) {
                    Text("-", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = palette.primary)
                }
                Text(
                    text = "$value",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = palette.textPrimary
                )
                IconButton(onClick = onPlus) {
                    Text("+", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = palette.primary)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddMedicalAppointmentDialog(
    initialDate: LocalDate,
    onDismiss: () -> Unit,
    onSave: (
        title: String,
        category: String,
        dateIso: String,
        hour: Int,
        minute: Int,
        doctor: String,
        notes: String
    ) -> Unit
) {
    val palette = LocalRonniepadPalette.current
    val context = LocalContext.current

    var title by remember { mutableStateOf("Cita") }
    var category by remember { mutableStateOf("Salud Física") }
    var date by remember { mutableStateOf(initialDate) }
    var hour by remember { mutableIntStateOf(10) }
    var minute by remember { mutableIntStateOf(0) }
    var doctor by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }

    val categories = listOf("Salud Física", "Salud Mental", "Personal", "Ginecología", "Nutrición", "Odontología")

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.surface,
        title = {
            Text(
                text = "Nueva Cita Médica ♡",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = palette.primary
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it.take(80) },
                    label = { Text("Título (ej. Cita, Ginecólogo, Terapia...)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("apt_title_input")
                )

                Text("Categoría", style = MaterialTheme.typography.labelLarge, color = palette.textPrimary)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    categories.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = palette.primary.copy(alpha = 0.22f),
                                selectedLabelColor = palette.primary
                            )
                        )
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            DatePickerDialog(
                                context,
                                { _, y, m, d -> date = LocalDate.of(y, m + 1, d) },
                                date.year,
                                date.monthValue - 1,
                                date.dayOfMonth
                            ).show()
                        },
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Filled.CalendarMonth, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.size(4.dp))
                        Text(date.toString())
                    }
                    OutlinedButton(
                        onClick = {
                            TimePickerDialog(
                                context,
                                { _, h, min -> hour = h; minute = min },
                                hour,
                                minute,
                                true
                            ).show()
                        },
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Filled.Schedule, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.size(4.dp))
                        Text(String.format(Locale.US, "%02d:%02d", hour, minute))
                    }
                }

                OutlinedTextField(
                    value = doctor,
                    onValueChange = { doctor = it.take(100) },
                    label = { Text("Doctor, clínica o lugar (opcional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it.take(240) },
                    label = { Text("Notas o preparación (opcional)") },
                    minLines = 2,
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        title.ifBlank { "Cita" },
                        category,
                        date.toString(),
                        hour,
                        minute,
                        doctor,
                        notes
                    )
                },
                modifier = Modifier.heightIn(min = 48.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Guardar y Sincronizar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text("Cancelar")
            }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddCycleReminderDialog(
    initialDate: LocalDate,
    initialBoyId: String,
    onDismiss: () -> Unit,
    onSave: (
        title: String,
        dateIso: String,
        hour: Int,
        minute: Int,
        boyId: String,
        type: String,
        customMsg: String
    ) -> Unit
) {
    val palette = LocalRonniepadPalette.current
    val context = LocalContext.current

    var selectedBoyId by remember { mutableStateOf(initialBoyId) }
    var reminderType by remember { mutableStateOf("how_are_you") }
    var title by remember { mutableStateOf("¿Cómo te sientes hoy?") }
    var date by remember { mutableStateOf(initialDate) }
    var hour by remember { mutableIntStateOf(9) }
    var minute by remember { mutableIntStateOf(0) }
    var customMsg by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.surface,
        title = {
            Text(
                text = "Recordatorio de Ciclo ♡",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = palette.primary
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("¿Qué chico te recuerda?", style = MaterialTheme.typography.labelLarge, color = palette.textPrimary)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    CompanionsCatalog.companions.forEach { comp ->
                        val c = comp.effectiveColor()
                        FilterChip(
                            selected = selectedBoyId == comp.id,
                            onClick = { selectedBoyId = comp.id },
                            label = { Text(comp.name) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = c.copy(alpha = 0.22f),
                                selectedLabelColor = c
                            )
                        )
                    }
                }

                Text("Tipo de aviso", style = MaterialTheme.typography.labelLarge, color = palette.textPrimary)
                val typeOptions = listOf(
                    "cycle_start" to "Inicio de ciclo",
                    "how_are_you" to "¿Cómo te sientes?",
                    "care" to "Cuidado/Descanso",
                    "custom" to "Personalizado"
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    typeOptions.forEach { (id, label) ->
                        FilterChip(
                            selected = reminderType == id,
                            onClick = {
                                reminderType = id
                                title = when (id) {
                                    "cycle_start" -> "Posible inicio de ciclo"
                                    "how_are_you" -> "¿Cómo te sientes hoy?"
                                    "care" -> "Hidratación y descanso"
                                    else -> ""
                                }
                            },
                            label = { Text(label) }
                        )
                    }
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it.take(80) },
                    label = { Text("Título del recordatorio") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            DatePickerDialog(
                                context,
                                { _, y, m, d -> date = LocalDate.of(y, m + 1, d) },
                                date.year,
                                date.monthValue - 1,
                                date.dayOfMonth
                            ).show()
                        },
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Filled.CalendarMonth, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.size(4.dp))
                        Text(date.toString())
                    }
                    OutlinedButton(
                        onClick = {
                            TimePickerDialog(
                                context,
                                { _, h, min -> hour = h; minute = min },
                                hour,
                                minute,
                                true
                            ).show()
                        },
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Filled.Schedule, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.size(4.dp))
                        Text(String.format(Locale.US, "%02d:%02d", hour, minute))
                    }
                }

                OutlinedTextField(
                    value = customMsg,
                    onValueChange = { customMsg = it.take(240) },
                    label = { Text("Mensaje o nota personalizada (opcional)") },
                    minLines = 2,
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        title.ifBlank { "Recordatorio de ciclo" },
                        date.toString(),
                        hour,
                        minute,
                        selectedBoyId,
                        reminderType,
                        customMsg
                    )
                },
                modifier = Modifier.heightIn(min = 48.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text("Cancelar")
            }
        }
    )
}
