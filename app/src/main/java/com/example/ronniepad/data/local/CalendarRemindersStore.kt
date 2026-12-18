package com.example.ronniepad.data.local

import android.content.Context
import com.example.ronniepad.data.catalog.CompanionsCatalog
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.util.UUID

data class CustomCalendarEvent(
    val id: String,
    val title: String,
    val description: String = "",
    val dateIso: String,
    val hour: Int,
    val minute: Int,
    val characterId: String = "ronnie"
)

data class CharacterReminderItem(
    val id: String,
    val title: String,
    val dateIso: String,
    val hour: Int,
    val minute: Int,
    val characterId: String,
    val category: String, // "study", "work", "custom"
    val customDialogue: String = "",
    val enabled: Boolean = true
) {
    fun triggerEpochMs(): Long {
        return try {
            val d = LocalDate.parse(dateIso)
            val ldt = LocalDateTime.of(d.year, d.month, d.dayOfMonth, hour.coerceIn(0, 23), minute.coerceIn(0, 59))
            ldt.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        } catch (_: Exception) {
            System.currentTimeMillis() + 60_000L
        }
    }
}

data class CalendarRemindersState(
    val googleCalendarLinked: Boolean = false,
    val googleAccountLabel: String = "",
    val customEvents: List<CustomCalendarEvent> = emptyList(),
    val reminders: List<CharacterReminderItem> = emptyList()
)

object ReminderDialogueCatalog {
    fun characterDisplayName(characterId: String, userDisplayName: String): String =
        if (characterId == "ronnie") userDisplayName else CompanionsCatalog.byId(characterId).name

    fun buildDialogue(
        characterId: String,
        category: String,
        title: String,
        customDialogue: String,
        userDisplayName: String
    ): String {
        val cleanTitle = title.ifBlank { "tu pendiente" }
        if (category == "custom") {
            return customDialogue.trim().ifBlank { "No olvides: $cleanTitle ♡" }
        }
        return when (characterId) {
            "jasper" -> if (category == "study") {
                "Hora de estudiar \"$cleanTitle\". Abre tus apuntes, me quedo aquí contigo. ♡"
            } else {
                "Es momento de trabajar en \"$cleanTitle\". Cierra distracciones y avancemos juntos."
            }
            "johannes" -> if (category == "study") {
                "Te preparé un rincón lindo para \"$cleanTitle\" ♡ ¡A estudiar con calma!"
            } else {
                "Recuerda \"$cleanTitle\", $userDisplayName ♡ Luego nos damos un respiro dulce."
            }
            "june" -> if (category == "study") {
                "Tu bloque de estudio \"$cleanTitle\" comienza ahora. Respira profundo y enfócate."
            } else {
                "Es hora de \"$cleanTitle\". Un paso sereno a la vez basta para lograrlo."
            }
            "jiwan" -> if (category == "study") {
                "Shh... ya es hora de estudiar \"$cleanTitle\". Estaré leyendo contigo ♡"
            } else {
                "¿Listo el escritorio para \"$cleanTitle\"? Confío en todo tu talento ♡"
            }
            "dante" -> if (category == "study") {
                "¡A conquistar \"$cleanTitle\"! Es momento de demostrar esa mente brillante."
            } else {
                "Tu cita de trabajo \"$cleanTitle\" empieza ya. Nada puede detenerte hoy."
            }
            "jt" -> if (category == "study") {
                "¡Hora de apuntes! \"$cleanTitle\" te espera y estoy aquí animándote ♡"
            } else {
                "¡Vamos por \"$cleanTitle\"! Un bloque enfocado y luego celebramos ✨"
            }
            else -> if (category == "study") {
                "¡Es hora de estudiar \"$cleanTitle\"! Tú puedes lograrlo ♡"
            } else {
                "Recordatorio de trabajo: \"$cleanTitle\". ¡Hagamos un gran avance ahora! ✨"
            }
        }
    }
}

class CalendarRemindersStore(context: Context) {
    private val prefs = context.getSharedPreferences("ronniepad_calendar_reminders", Context.MODE_PRIVATE)
    private val _state = MutableStateFlow(read())
    val state: StateFlow<CalendarRemindersState> = _state.asStateFlow()

    private fun read(): CalendarRemindersState {
        val linked = prefs.getBoolean(KEY_GOOGLE_LINKED, false)
        val account = prefs.getString(KEY_GOOGLE_ACCOUNT, "") ?: ""
        val events = parseEvents(prefs.getString(KEY_EVENTS, null))
        val reminders = parseReminders(prefs.getString(KEY_REMINDERS, null))
        return CalendarRemindersState(
            googleCalendarLinked = linked,
            googleAccountLabel = account,
            customEvents = events,
            reminders = reminders
        )
    }

    fun reloadFromDisk() {
        _state.value = read()
    }

    fun setGoogleCalendarLinked(linked: Boolean, accountLabel: String) {
        val next = _state.value.copy(
            googleCalendarLinked = linked,
            googleAccountLabel = accountLabel
        )
        _state.value = next
        prefs.edit()
            .putBoolean(KEY_GOOGLE_LINKED, linked)
            .putString(KEY_GOOGLE_ACCOUNT, accountLabel)
            .apply()
    }

    fun addCustomEvent(
        title: String,
        description: String,
        dateIso: String,
        hour: Int,
        minute: Int,
        characterId: String
    ): CustomCalendarEvent {
        val item = CustomCalendarEvent(
            id = "ev_${UUID.randomUUID().toString().replace("-", "").take(10)}",
            title = title.trim().take(80),
            description = description.trim().take(200),
            dateIso = dateIso,
            hour = hour.coerceIn(0, 23),
            minute = minute.coerceIn(0, 59),
            characterId = characterId
        )
        val nextEvents = (_state.value.customEvents + item)
            .sortedWith(compareBy({ it.dateIso }, { it.hour }, { it.minute }))
        persistEvents(nextEvents)
        return item
    }

    fun deleteCustomEvent(eventId: String) {
        persistEvents(_state.value.customEvents.filterNot { it.id == eventId })
    }

    fun addReminder(
        title: String,
        dateIso: String,
        hour: Int,
        minute: Int,
        characterId: String,
        category: String,
        customDialogue: String
    ): CharacterReminderItem {
        val item = CharacterReminderItem(
            id = "rem_${UUID.randomUUID().toString().replace("-", "").take(10)}",
            title = title.trim().take(80),
            dateIso = dateIso,
            hour = hour.coerceIn(0, 23),
            minute = minute.coerceIn(0, 59),
            characterId = characterId,
            category = category,
            customDialogue = customDialogue.trim().take(240),
            enabled = true
        )
        val nextReminders = (_state.value.reminders + item)
            .sortedWith(compareBy({ it.dateIso }, { it.hour }, { it.minute }))
        persistReminders(nextReminders)
        return item
    }

    fun toggleReminder(reminderId: String): CharacterReminderItem? {
        var updatedItem: CharacterReminderItem? = null
        val next = _state.value.reminders.map { r ->
            if (r.id == reminderId) {
                r.copy(enabled = !r.enabled).also { updatedItem = it }
            } else r
        }
        persistReminders(next)
        return updatedItem
    }

    fun deleteReminder(reminderId: String) {
        persistReminders(_state.value.reminders.filterNot { it.id == reminderId })
    }

    private fun persistEvents(events: List<CustomCalendarEvent>) {
        _state.value = _state.value.copy(customEvents = events)
        val arr = JSONArray()
        events.forEach { ev ->
            arr.put(
                JSONObject().apply {
                    put("id", ev.id)
                    put("title", ev.title)
                    put("description", ev.description)
                    put("dateIso", ev.dateIso)
                    put("hour", ev.hour)
                    put("minute", ev.minute)
                    put("characterId", ev.characterId)
                }
            )
        }
        prefs.edit().putString(KEY_EVENTS, arr.toString()).apply()
    }

    private fun persistReminders(reminders: List<CharacterReminderItem>) {
        _state.value = _state.value.copy(reminders = reminders)
        val arr = JSONArray()
        reminders.forEach { rem ->
            arr.put(
                JSONObject().apply {
                    put("id", rem.id)
                    put("title", rem.title)
                    put("dateIso", rem.dateIso)
                    put("hour", rem.hour)
                    put("minute", rem.minute)
                    put("characterId", rem.characterId)
                    put("category", rem.category)
                    put("customDialogue", rem.customDialogue)
                    put("enabled", rem.enabled)
                }
            )
        }
        prefs.edit().putString(KEY_REMINDERS, arr.toString()).apply()
    }

    private fun parseEvents(raw: String?): List<CustomCalendarEvent> {
        if (raw.isNullOrBlank()) return emptyList()
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    add(
                        CustomCalendarEvent(
                            id = o.optString("id"),
                            title = o.optString("title"),
                            description = o.optString("description"),
                            dateIso = o.optString("dateIso"),
                            hour = o.optInt("hour", 9),
                            minute = o.optInt("minute", 0),
                            characterId = o.optString("characterId", "ronnie")
                        )
                    )
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun parseReminders(raw: String?): List<CharacterReminderItem> {
        if (raw.isNullOrBlank()) return emptyList()
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    add(
                        CharacterReminderItem(
                            id = o.optString("id"),
                            title = o.optString("title"),
                            dateIso = o.optString("dateIso"),
                            hour = o.optInt("hour", 9),
                            minute = o.optInt("minute", 0),
                            characterId = o.optString("characterId", "ronnie"),
                            category = o.optString("category", "study"),
                            customDialogue = o.optString("customDialogue", ""),
                            enabled = o.optBoolean("enabled", true)
                        )
                    )
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    companion object {
        private const val KEY_GOOGLE_LINKED = "google_calendar_linked"
        private const val KEY_GOOGLE_ACCOUNT = "google_account_label"
        private const val KEY_EVENTS = "custom_events_json"
        private const val KEY_REMINDERS = "character_reminders_json"
    }
}
