package com.example.ronniepad.ui.screens

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.ronniepad.data.catalog.CompanionsCatalog
import com.example.ronniepad.data.local.ReminderDialogueCatalog
import com.example.ronniepad.ui.theme.LocalRonniepadPalette
import com.example.ronniepad.ui.theme.effectiveColor
import java.time.LocalDate
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddCalendarEventDialog(
    initialDate: LocalDate,
    userDisplayName: String,
    defaultCharacterId: String,
    onConfirm: (
        title: String,
        description: String,
        dateIso: String,
        hour: Int,
        minute: Int,
        createCharacterReminder: Boolean,
        characterId: String,
        category: String,
        customDialogue: String
    ) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalRonniepadPalette.current
    val context = LocalContext.current
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var pickedDate by remember { mutableStateOf(initialDate) }
    var hour by remember { mutableIntStateOf(10) }
    var minute by remember { mutableIntStateOf(0) }
    var attachReminder by remember { mutableStateOf(true) }
    var characterId by remember { mutableStateOf(defaultCharacterId.ifBlank { "ronnie" }) }
    var category by remember { mutableStateOf("study") }
    var customDialogue by remember { mutableStateOf("") }

    val timeLabel = remember(hour, minute) { String.format(Locale.getDefault(), "%02d:%02d", hour, minute) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = palette.surface),
            border = BorderStroke(1.5.dp, palette.primary.copy(alpha = 0.5f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Nuevo Evento en Calendario ♡",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = palette.textPrimary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it.take(80) },
                    label = { Text("Título del evento") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("calendar_event_title_input")
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it.take(200) },
                    label = { Text("Detalles (opcional)") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            DatePickerDialog(
                                context,
                                { _, y, m, d -> pickedDate = LocalDate.of(y, m + 1, d) },
                                pickedDate.year,
                                pickedDate.monthValue - 1,
                                pickedDate.dayOfMonth
                            ).show()
                        },
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Filled.CalendarToday, contentDescription = null)
                        Spacer(Modifier.size(4.dp))
                        Text(pickedDate.toString(), textAlign = TextAlign.Center, maxLines = 1)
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
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Filled.AccessTime, contentDescription = null)
                        Spacer(Modifier.size(4.dp))
                        Text(timeLabel, textAlign = TextAlign.Center)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Recordatorio de personaje", style = MaterialTheme.typography.labelLarge, color = palette.textPrimary)
                        Text("Enviar notificación a la hora elegida", style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
                    }
                    Switch(checked = attachReminder, onCheckedChange = { attachReminder = it })
                }

                if (attachReminder) {
                    CharacterAndCategorySelector(
                        userDisplayName = userDisplayName,
                        characterId = characterId,
                        category = category,
                        title = title,
                        customDialogue = customDialogue,
                        onCharacterChange = { characterId = it },
                        onCategoryChange = { category = it },
                        onCustomDialogueChange = { customDialogue = it }
                    )
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
                        Text("Cancelar", textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                    }
                    Button(
                        onClick = {
                            if (title.isNotBlank()) {
                                onConfirm(
                                    title,
                                    description,
                                    pickedDate.toString(),
                                    hour,
                                    minute,
                                    attachReminder,
                                    characterId,
                                    category,
                                    customDialogue
                                )
                            }
                        },
                        enabled = title.isNotBlank(),
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("calendar_save_event_btn")
                    ) {
                        Text("Guardar", textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                    }
                }
            }
        }
    }
}

@Composable
fun AddCharacterReminderDialog(
    initialDate: LocalDate,
    userDisplayName: String,
    defaultCharacterId: String,
    onConfirm: (
        title: String,
        dateIso: String,
        hour: Int,
        minute: Int,
        characterId: String,
        category: String,
        customDialogue: String
    ) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalRonniepadPalette.current
    val context = LocalContext.current
    var title by remember { mutableStateOf("") }
    var pickedDate by remember { mutableStateOf(initialDate) }
    var hour by remember { mutableIntStateOf(16) }
    var minute by remember { mutableIntStateOf(0) }
    var characterId by remember { mutableStateOf(defaultCharacterId.ifBlank { "ronnie" }) }
    var category by remember { mutableStateOf("study") }
    var customDialogue by remember { mutableStateOf("") }

    val timeLabel = remember(hour, minute) { String.format(Locale.getDefault(), "%02d:%02d", hour, minute) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = palette.surface),
            border = BorderStroke(1.5.dp, palette.primary.copy(alpha = 0.5f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Nuevo Recordatorio ♡",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = palette.textPrimary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it.take(80) },
                    label = { Text("¿Qué quieres recordar?") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("reminder_title_input")
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            DatePickerDialog(
                                context,
                                { _, y, m, d -> pickedDate = LocalDate.of(y, m + 1, d) },
                                pickedDate.year,
                                pickedDate.monthValue - 1,
                                pickedDate.dayOfMonth
                            ).show()
                        },
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(pickedDate.toString(), textAlign = TextAlign.Center, maxLines = 1)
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
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(timeLabel, textAlign = TextAlign.Center)
                    }
                }

                CharacterAndCategorySelector(
                    userDisplayName = userDisplayName,
                    characterId = characterId,
                    category = category,
                    title = title,
                    customDialogue = customDialogue,
                    onCharacterChange = { characterId = it },
                    onCategoryChange = { category = it },
                    onCustomDialogueChange = { customDialogue = it }
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
                        Text("Cancelar", textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                    }
                    Button(
                        onClick = {
                            if (title.isNotBlank()) {
                                onConfirm(title, pickedDate.toString(), hour, minute, characterId, category, customDialogue)
                            }
                        },
                        enabled = title.isNotBlank(),
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("reminder_save_btn"),
                        colors = ButtonDefaults.buttonColors(containerColor = palette.primary)
                    ) {
                        Text("Programar", textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CharacterAndCategorySelector(
    userDisplayName: String,
    characterId: String,
    category: String,
    title: String,
    customDialogue: String,
    onCharacterChange: (String) -> Unit,
    onCategoryChange: (String) -> Unit,
    onCustomDialogueChange: (String) -> Unit
) {
    val palette = LocalRonniepadPalette.current
    val charName = ReminderDialogueCatalog.characterDisplayName(characterId, userDisplayName)
    val charAccent = if (characterId == "ronnie") palette.primary else CompanionsCatalog.byId(characterId).effectiveColor()

    Text("Personaje que avisa:", style = MaterialTheme.typography.labelLarge, color = palette.primary)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        FilterChip(
            selected = characterId == "ronnie",
            onClick = { onCharacterChange("ronnie") },
            label = { Text(userDisplayName, textAlign = TextAlign.Center) },
            modifier = Modifier.heightIn(min = 48.dp)
        )
        CompanionsCatalog.companions.forEach { c ->
            val boyColor = c.effectiveColor()
            FilterChip(
                selected = characterId == c.id,
                onClick = { onCharacterChange(c.id) },
                label = { Text(c.name, textAlign = TextAlign.Center) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = boyColor.copy(alpha = 0.16f),
                    selectedLabelColor = boyColor
                ),
                modifier = Modifier.heightIn(min = 48.dp)
            )
        }
    }

    Text("Categoría del diálogo:", style = MaterialTheme.typography.labelLarge, color = palette.primary)
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        listOf("study" to "Estudio", "work" to "Trabajo", "custom" to "Personal").forEach { (id, label) ->
            FilterChip(
                selected = category == id,
                onClick = { onCategoryChange(id) },
                label = { Text(label, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth(), maxLines = 1) },
                modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("reminder_cat_$id")
            )
        }
    }

    if (category == "custom") {
        OutlinedTextField(
            value = customDialogue,
            onValueChange = { onCustomDialogueChange(it.take(240)) },
            label = { Text("¿Qué quieres que diga $charName?") },
            minLines = 2,
            maxLines = 4,
            modifier = Modifier.fillMaxWidth().testTag("reminder_custom_dialogue_input")
        )
    } else {
        val preview = ReminderDialogueCatalog.buildDialogue(
            characterId = characterId,
            category = category,
            title = title.ifBlank { "Tu evento" },
            customDialogue = "",
            userDisplayName = userDisplayName
        )
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = charAccent.copy(alpha = 0.10f),
            border = BorderStroke(1.dp, charAccent.copy(alpha = 0.35f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Vista previa de notificación ($charName):",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = charAccent
                )
                Text(
                    text = "\"$preview\"",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textPrimary
                )
            }
        }
    }
    Spacer(Modifier.height(2.dp))
}
