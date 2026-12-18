package com.example.ronniepad.data.local

import android.content.Context
import com.example.ronniepad.data.catalog.CompanionsCatalog
import com.example.ronniepad.model.AffinityDialogueRank
import com.example.ronniepad.model.TieredDialogueLine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.temporal.ChronoUnit
import java.util.UUID

data class CycleStartEntry(
    val id: String,
    val startDateIso: String,
    val notes: String = ""
)

data class CycleCheckInEntry(
    val id: String,
    val dateIso: String,
    val moodLabel: String,
    val flowLevel: String = "",
    val symptoms: List<String> = emptyList(),
    val customInfo: String = "",
    val timestampMs: Long = System.currentTimeMillis()
)

data class CycleReminderItem(
    val id: String,
    val title: String,
    val dateIso: String,
    val hour: Int,
    val minute: Int,
    val characterId: String,
    val reminderType: String, // "cycle_start", "how_are_you", "care", "custom"
    val customMessage: String = "",
    val enabled: Boolean = true
) {
    fun triggerEpochMs(): Long {
        return try {
            val d = LocalDate.parse(dateIso)
            val ldt = LocalDateTime.of(
                d.year,
                d.month,
                d.dayOfMonth,
                hour.coerceIn(0, 23),
                minute.coerceIn(0, 59)
            )
            ldt.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        } catch (_: Exception) {
            System.currentTimeMillis() + 60_000L
        }
    }
}

data class CycleTrackerState(
    val isModuleEnabled: Boolean = false,
    val isMedicalModuleEnabled: Boolean = false,
    val notificationsEnabled: Boolean = false,
    val homeDialoguesEnabled: Boolean = false,
    val cycleLengthDays: Int = 28,
    val periodDurationDays: Int = 5,
    val cycleStarts: List<CycleStartEntry> = emptyList(),
    val checkIns: List<CycleCheckInEntry> = emptyList(),
    val reminders: List<CycleReminderItem> = emptyList(),
    val medicalAppointments: List<MedicalAppointmentItem> = emptyList()
) {
    fun latestStartDate(): LocalDate? =
        cycleStarts
            .mapNotNull { runCatching { LocalDate.parse(it.startDateIso) }.getOrNull() }
            .maxOrNull()

    fun currentCycleDay(today: LocalDate = LocalDate.now()): Int? {
        val latest = latestStartDate() ?: return null
        val diff = ChronoUnit.DAYS.between(latest, today).toInt() + 1
        return if (diff >= 1) diff else null
    }

    fun isInPeriodWindow(today: LocalDate = LocalDate.now()): Boolean {
        val day = currentCycleDay(today) ?: return false
        return day in 1..periodDurationDays.coerceIn(1, 12)
    }

    fun predictedNextStart(): LocalDate? {
        val latest = latestStartDate() ?: return null
        return latest.plusDays(cycleLengthDays.coerceIn(18, 45).toLong())
    }

    fun daysUntilNextStart(today: LocalDate = LocalDate.now()): Int? {
        val next = predictedNextStart() ?: return null
        return ChronoUnit.DAYS.between(today, next).toInt()
    }

    fun latestCheckIn(): CycleCheckInEntry? =
        checkIns.maxWithOrNull(compareBy<CycleCheckInEntry> { it.dateIso }.thenBy { it.timestampMs })
}

object CycleDialogueCatalog {
    val moodOptions = listOf(
        "Tranquila",
        "Feliz",
        "Sensible",
        "Cansada",
        "Con cólicos",
        "Con antojos",
        "Irritable"
    )

    val flowOptions = listOf(
        "Sin flujo",
        "Ligero",
        "Medio",
        "Abundante"
    )

    val symptomOptions = listOf(
        "Cólicos",
        "Dolor lumbar",
        "Dolor de cabeza",
        "Hinchazón",
        "Poca energía",
        "Antojos dulces",
        "Dormí mal"
    )

    fun buildNotificationTitleAndMessage(
        reminder: CycleReminderItem,
        userDisplayName: String,
        state: CycleTrackerState
    ): Pair<String, String> {
        val name = userDisplayName.ifBlank { "Ronnie" }
        val custom = reminder.customMessage.trim()
        val boyName = CompanionsCatalog.byId(reminder.characterId).name
        val nextDateHint = state.predictedNextStart()?.toString()?.let { " (estimado: $it)" } ?: ""
        val title = when {
            reminder.title.isNotBlank() -> reminder.title
            reminder.reminderType == "cycle_start" -> "Inicio de ciclo"
            reminder.reminderType == "how_are_you" -> "¿Cómo te sientes hoy?"
            reminder.reminderType == "care" -> "Momento de cuidado"
            else -> "Recordatorio especial"
        }

        if (reminder.reminderType == "custom" && custom.isNotBlank()) {
            return title to custom
        }

        val generated = when (reminder.characterId) {
            "jasper" -> when (reminder.reminderType) {
                "cycle_start" -> "Oye, $name… según tus notas tu ciclo podría iniciar pronto$nextDateHint. Tómalo con calma hoy, ¿vale? ♡"
                "how_are_you" -> "¿Cómo te sientes hoy, $name? Si quieres anotar cómo va tu cuerpo o tu ánimo, aquí estoy para cuidarte."
                "care" -> "No te exijas de más hoy. Toma agua tibia, descansa un poco y deja que me quede contigo ♡"
                else -> "Solo pasaba a recordarte esto con cariño: \"$title\". Cuenta conmigo ♡"
            }
            "johannes" -> when (reminder.reminderType) {
                "cycle_start" -> "¡Hola, $name! ♡ Recuerda revisar tu inicio de ciclo$nextDateHint. Te guardo algo dulce por si te hace falta mimo."
                "how_are_you" -> "¿Cómo te sientes hoy, corazoncito? Cuéntamelo en tu tracker para cuidarte justo como necesitas ♡"
                "care" -> "Pausa obligatoria para consentirte, $name ♡ Hidrátate, ponte cómoda y descansa tus ojitos."
                else -> "Un recordatorio suave de $boyName: \"$title\" ♡"
            }
            "june" -> when (reminder.reminderType) {
                "cycle_start" -> "$name, se acerca tu fecha de inicio de ciclo$nextDateHint. Prepara tus cosas con calma y escucha a tu cuerpo."
                "how_are_you" -> "Solo quería preguntar: ¿cómo te sientes hoy? Anotar tus síntomas ayuda a entender tu ritmo."
                "care" -> "Tómate unos minutos para respirar, estirarte suave y tomar algo calentito. Yo vigilo que descanses ♡"
                else -> "Recordatorio atento de $boyName: \"$title\"."
            }
            "jiwan" -> when (reminder.reminderType) {
                "cycle_start" -> "$name… marqué tu inicio de ciclo en mente$nextDateHint. Si hoy necesitas silencio y cobijita, no te fuerces ♡"
                "how_are_you" -> "¿Cómo te sientes ahora mismo? Si estás cansada o sensible, puedes desahogarte conmigo."
                "care" -> "Shh… deja todo un momento. Agua, calorcito y cero presiones por hoy ♡"
                else -> "No quería que olvidaras \"$title\". Estoy a tu lado ♡"
            }
            "dante" -> when (reminder.reminderType) {
                "cycle_start" -> "Atención, $name: tu ciclo podría comenzar pronto$nextDateHint. Cuídate como prioridad absoluta hoy."
                "how_are_you" -> "¿Cómo te sientes hoy? Quiero saber cómo estás de energía y ánimo para apoyarte bien."
                "care" -> "Descansar también es cuidar tu fuerza. Bebe agua, abrigate bien y bájale al ritmo hoy ♡"
                else -> "Recordatorio importante de $boyName: \"$title\"."
            }
            else -> when (reminder.reminderType) { // J.T.
                "cycle_start" -> "¡Ey, $name! Aviso cariñoso por tu inicio de ciclo$nextDateHint. Hoy se vale consentirte al máximo ♡"
                "how_are_you" -> "¿Cómo te sientes hoy, $name? Pasa a tu tracker si quieres dejar una nota de cómo va tu día ✨"
                "care" -> "Hora de recargar pilas: mantita, algo rico y mucha paciencia contigo hoy ♡"
                else -> "Recordatorio de $boyName: \"$title\" ♡"
            }
        }
        val finalMsg = if (custom.isNotBlank()) "$generated ($custom)" else generated
        return title to finalMsg
    }

    fun homeDialoguesFor(
        companionId: String,
        state: CycleTrackerState,
        userDisplayName: String,
        today: LocalDate = LocalDate.now()
    ): List<TieredDialogueLine> {
        if (!state.isModuleEnabled || !state.homeDialoguesEnabled) return emptyList()
        val name = userDisplayName.ifBlank { "Ronnie" }
        val inPeriod = state.isInPeriodWindow(today)
        val cycleDay = state.currentCycleDay(today)
        val daysUntil = state.daysUntilNextStart(today)
        val latestCheck = state.latestCheckIn()
        val lines = mutableListOf<String>()

        if (inPeriod && cycleDay != null) {
            lines += when (companionId) {
                "jasper" -> "Día $cycleDay de tu ciclo, $name… si tienes molestias, quédate cerquita y no te esfuerces de más. ♡"
                "johannes" -> "En tu día $cycleDay te mereces doble dosis de mimos, té calientito y algo dulce, $name ♡"
                "june" -> "Día $cycleDay del periodo: recuerda hidratarte bien y descansar si tu cuerpo lo pide, $name."
                "jiwan" -> "Día $cycleDay… preparé un rincón tranquilo y suave para que hoy descanses sin ruidos, $name ♡"
                "dante" -> "Sé que estás en tu día $cycleDay, $name. Déjame proteger tu descanso hoy; no cargues con todo sola."
                else -> "¡Día $cycleDay, $name! Hoy mandas tú: cobijita, algo rico y cero culpas por descansar ♡"
            }
        }

        if (daysUntil != null && daysUntil in -1..3 && !inPeriod) {
            val timing = when {
                daysUntil <= 0 -> "en cualquier momento"
                daysUntil == 1 -> "mañana"
                else -> "en $daysUntil días"
            }
            lines += when (companionId) {
                "jasper" -> "Según tus registros, tu ciclo podría empezar $timing. Ten tus cosas listas y cuídate mucho, $name."
                "johannes" -> "Ojo, $name ♡ Tu ciclo podría empezar $timing. ¡Vamos a consentirte desde ya!"
                "june" -> "Tu próximo inicio de ciclo se estima $timing. Observa cómo cambia tu energía hoy."
                "jiwan" -> "Tu ciclo viene $timing, $name… si te sientes más sensible de lo normal, es completamente válido ♡"
                "dante" -> "Tu ciclo está previsto $timing. Planea un día ligero para cuidarte como mereces."
                else -> "¡Hey $name! Tu ciclo podría iniciar $timing; ten a mano tu botellita de agua y snacks ♡"
            }
        }

        if (latestCheck != null) {
            val mood = latestCheck.moodLabel
            val hasCramps = "Cólicos" in latestCheck.symptoms || mood == "Con cólicos"
            val isTired = "Poca energía" in latestCheck.symptoms || mood == "Cansada"
            val hasCravings = "Antojos dulces" in latestCheck.symptoms || mood == "Con antojos"
            if (hasCramps) {
                lines += when (companionId) {
                    "jasper" -> "Vi que anotaste cólicos… ojalá pudiera quitarte ese dolor. Ponte algo tibio en el abdomen, ¿sí? ♡"
                    "johannes" -> "¿Cólicos hoy? Traigo bolsa térmica y abrazos suaves hasta que te sientas mejor, $name ♡"
                    "june" -> "Si los cólicos molestan hoy, prueba una infusión tibia y respirar lento. Aquí sigo contigo."
                    "jiwan" -> "Me preocupa saber que tienes cólicos… recuéstate un ratito conmigo en silencio ♡"
                    "dante" -> "Nada de exigirte si tienes cólicos, $name. Descansa primero, todo lo demás puede esperar."
                    else -> "¿Cólicos? Modo mimos activado al 100%, $name. Mantita y descanso obligatorio ♡"
                }
            }
            if (isTired) {
                lines += "Noté que te sientes cansada ($mood). Si hoy solo puedes dar un poquito, ya es más que suficiente ♡"
            }
            if (hasCravings) {
                lines += "¿Antojos hoy, $name? Dime qué se te antoja y hacemos de cuenta que ya lo compartimos juntos ♡"
            }
            if (!hasCramps && !isTired && !hasCravings) {
                lines += when (companionId) {
                    "jasper" -> "Me alegra saber cómo estás (\"$mood\"). Gracias por contarme cómo te sientes ♡"
                    "johannes" -> "Vi tu registro (\"$mood\"). ¡Qué lindo seguir cuidándonos día a día, $name! ♡"
                    else -> "¿Cómo te sientes hoy, $name? Lo último que anotaste fue \"$mood\" — sigo al pendiente de ti ♡"
                }
            }
        }

        // Always provide gentle check-in prompts when home dialogues are enabled
        lines += when (companionId) {
            "jasper" -> "¿Cómo te sientes hoy, $name? Si cambió algo en tu cuerpo o tu ánimo, anótalo cuando quieras ♡"
            "johannes" -> "¿Cómo te sientes hoy, $name? Estoy pendiente de ti y de tu bienestar en cada etapa del mes ♡"
            "june" -> "Recuerda escuchar cómo se siente tu cuerpo hoy, $name. Un pequeño check-in hace la diferencia."
            "jiwan" -> "¿Cómo te sientes ahora, $name? No tienes que fingir energía si hoy necesitas calma ♡"
            "dante" -> "¿Cómo te sientes hoy? Si tu ciclo te tiene agotada, permítete bajar el ritmo sin dudar."
            else -> "¿Cómo te sientes hoy, $name? Pasa por tu tracker si quieres actualizar tu ánimo o síntomas ♡"
        }

        return lines.distinct().map { text ->
            TieredDialogueLine(rank = AffinityDialogueRank.INDIFERENTE, text = text)
        }
    }
}

class CycleTrackerStore(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val _state = MutableStateFlow(read())
    val state: StateFlow<CycleTrackerState> = _state.asStateFlow()

    private fun read(): CycleTrackerState {
        return CycleTrackerState(
            isModuleEnabled = prefs.getBoolean(KEY_MODULE_ENABLED, false),
            isMedicalModuleEnabled = prefs.getBoolean(KEY_MEDICAL_MODULE_ENABLED, false),
            notificationsEnabled = prefs.getBoolean(KEY_NOTIFS_ENABLED, false),
            homeDialoguesEnabled = prefs.getBoolean(KEY_HOME_DIALOGUES_ENABLED, false),
            cycleLengthDays = prefs.getInt(KEY_CYCLE_LEN, 28).coerceIn(18, 45),
            periodDurationDays = prefs.getInt(KEY_PERIOD_DAYS, 5).coerceIn(1, 12),
            cycleStarts = parseStarts(prefs.getString(KEY_STARTS, null)),
            checkIns = parseCheckIns(prefs.getString(KEY_CHECK_INS, null)),
            reminders = parseReminders(prefs.getString(KEY_REMINDERS, null)),
            medicalAppointments = parseAppointments(prefs.getString(KEY_APPOINTMENTS, null))
        )
    }

    fun reloadFromDisk() {
        _state.value = read()
    }

    fun setModuleEnabled(enabled: Boolean) {
        val next = _state.value.copy(isModuleEnabled = enabled)
        _state.value = next
        prefs.edit().putBoolean(KEY_MODULE_ENABLED, enabled).apply()
    }

    fun setMedicalModuleEnabled(enabled: Boolean) {
        val next = _state.value.copy(isMedicalModuleEnabled = enabled)
        _state.value = next
        prefs.edit().putBoolean(KEY_MEDICAL_MODULE_ENABLED, enabled).apply()
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        val next = _state.value.copy(notificationsEnabled = enabled)
        _state.value = next
        prefs.edit().putBoolean(KEY_NOTIFS_ENABLED, enabled).apply()
    }

    fun setHomeDialoguesEnabled(enabled: Boolean) {
        val next = _state.value.copy(homeDialoguesEnabled = enabled)
        _state.value = next
        prefs.edit().putBoolean(KEY_HOME_DIALOGUES_ENABLED, enabled).apply()
    }

    fun updateCycleSettings(cycleLengthDays: Int, periodDurationDays: Int) {
        val safeCycle = cycleLengthDays.coerceIn(18, 45)
        val safePeriod = periodDurationDays.coerceIn(1, 12)
        _state.value = _state.value.copy(
            cycleLengthDays = safeCycle,
            periodDurationDays = safePeriod
        )
        prefs.edit()
            .putInt(KEY_CYCLE_LEN, safeCycle)
            .putInt(KEY_PERIOD_DAYS, safePeriod)
            .apply()
    }

    fun addCycleStart(startDateIso: String, notes: String = ""): CycleStartEntry {
        val entry = CycleStartEntry(
            id = "cstart_${UUID.randomUUID().toString().replace("-", "").take(10)}",
            startDateIso = startDateIso,
            notes = notes.trim().take(200)
        )
        val next = (_state.value.cycleStarts.filterNot { it.startDateIso == startDateIso } + entry)
            .sortedByDescending { it.startDateIso }
        persistStarts(next)
        return entry
    }

    fun deleteCycleStart(entryId: String) {
        persistStarts(_state.value.cycleStarts.filterNot { it.id == entryId })
    }

    fun addCheckIn(
        dateIso: String,
        moodLabel: String,
        flowLevel: String,
        symptoms: List<String>,
        customInfo: String
    ): CycleCheckInEntry {
        val entry = CycleCheckInEntry(
            id = "ccheck_${UUID.randomUUID().toString().replace("-", "").take(10)}",
            dateIso = dateIso,
            moodLabel = moodLabel.ifBlank { "Tranquila" },
            flowLevel = flowLevel.trim(),
            symptoms = symptoms.distinct(),
            customInfo = customInfo.trim().take(280),
            timestampMs = System.currentTimeMillis()
        )
        val next = (listOf(entry) + _state.value.checkIns)
            .sortedWith(compareByDescending<CycleCheckInEntry> { it.dateIso }.thenByDescending { it.timestampMs })
            .take(60)
        persistCheckIns(next)
        return entry
    }

    fun deleteCheckIn(entryId: String) {
        persistCheckIns(_state.value.checkIns.filterNot { it.id == entryId })
    }

    fun addReminder(
        title: String,
        dateIso: String,
        hour: Int,
        minute: Int,
        characterId: String,
        reminderType: String,
        customMessage: String
    ): CycleReminderItem {
        val item = CycleReminderItem(
            id = "cyc_${UUID.randomUUID().toString().replace("-", "").take(10)}",
            title = title.trim().take(80),
            dateIso = dateIso,
            hour = hour.coerceIn(0, 23),
            minute = minute.coerceIn(0, 59),
            characterId = characterId,
            reminderType = reminderType,
            customMessage = customMessage.trim().take(240),
            enabled = true
        )
        val next = (_state.value.reminders + item)
            .sortedWith(compareBy({ it.dateIso }, { it.hour }, { it.minute }))
        persistReminders(next)
        return item
    }

    fun toggleReminder(reminderId: String): CycleReminderItem? {
        var updated: CycleReminderItem? = null
        val next = _state.value.reminders.map { r ->
            if (r.id == reminderId) r.copy(enabled = !r.enabled).also { updated = it } else r
        }
        persistReminders(next)
        return updated
    }

    fun deleteReminder(reminderId: String) {
        persistReminders(_state.value.reminders.filterNot { it.id == reminderId })
    }

    private fun persistStarts(list: List<CycleStartEntry>) {
        _state.value = _state.value.copy(cycleStarts = list)
        val arr = JSONArray()
        list.forEach { item ->
            arr.put(
                JSONObject().apply {
                    put("id", item.id)
                    put("startDateIso", item.startDateIso)
                    put("notes", item.notes)
                }
            )
        }
        prefs.edit().putString(KEY_STARTS, arr.toString()).apply()
    }

    private fun persistCheckIns(list: List<CycleCheckInEntry>) {
        _state.value = _state.value.copy(checkIns = list)
        val arr = JSONArray()
        list.forEach { item ->
            arr.put(
                JSONObject().apply {
                    put("id", item.id)
                    put("dateIso", item.dateIso)
                    put("moodLabel", item.moodLabel)
                    put("flowLevel", item.flowLevel)
                    put("symptoms", JSONArray(item.symptoms))
                    put("customInfo", item.customInfo)
                    put("timestampMs", item.timestampMs)
                }
            )
        }
        prefs.edit().putString(KEY_CHECK_INS, arr.toString()).apply()
    }

    private fun persistReminders(list: List<CycleReminderItem>) {
        _state.value = _state.value.copy(reminders = list)
        val arr = JSONArray()
        list.forEach { item ->
            arr.put(
                JSONObject().apply {
                    put("id", item.id)
                    put("title", item.title)
                    put("dateIso", item.dateIso)
                    put("hour", item.hour)
                    put("minute", item.minute)
                    put("characterId", item.characterId)
                    put("reminderType", item.reminderType)
                    put("customMessage", item.customMessage)
                    put("enabled", item.enabled)
                }
            )
        }
        prefs.edit().putString(KEY_REMINDERS, arr.toString()).apply()
    }

    private fun parseStarts(raw: String?): List<CycleStartEntry> {
        if (raw.isNullOrBlank()) return emptyList()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { i ->
                val obj = arr.optJSONObject(i) ?: return@mapNotNull null
                CycleStartEntry(
                    id = obj.optString("id"),
                    startDateIso = obj.optString("startDateIso"),
                    notes = obj.optString("notes")
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun parseCheckIns(raw: String?): List<CycleCheckInEntry> {
        if (raw.isNullOrBlank()) return emptyList()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { i ->
                val obj = arr.optJSONObject(i) ?: return@mapNotNull null
                val symArr = obj.optJSONArray("symptoms")
                val symptoms = if (symArr != null) {
                    (0 until symArr.length()).mapNotNull { j -> symArr.optString(j).takeIf { it.isNotBlank() } }
                } else emptyList()
                CycleCheckInEntry(
                    id = obj.optString("id"),
                    dateIso = obj.optString("dateIso"),
                    moodLabel = obj.optString("moodLabel", "Tranquila"),
                    flowLevel = obj.optString("flowLevel"),
                    symptoms = symptoms,
                    customInfo = obj.optString("customInfo"),
                    timestampMs = obj.optLong("timestampMs", 0L)
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun parseReminders(raw: String?): List<CycleReminderItem> {
        if (raw.isNullOrBlank()) return emptyList()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { i ->
                val obj = arr.optJSONObject(i) ?: return@mapNotNull null
                CycleReminderItem(
                    id = obj.optString("id"),
                    title = obj.optString("title"),
                    dateIso = obj.optString("dateIso"),
                    hour = obj.optInt("hour", 9),
                    minute = obj.optInt("minute", 0),
                    characterId = obj.optString("characterId", "jasper"),
                    reminderType = obj.optString("reminderType", "how_are_you"),
                    customMessage = obj.optString("customMessage"),
                    enabled = obj.optBoolean("enabled", true)
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun addAppointment(
        title: String,
        category: String,
        dateIso: String,
        hour: Int,
        minute: Int,
        doctorOrLocation: String,
        notes: String
    ): MedicalAppointmentItem {
        val item = MedicalAppointmentItem(
            id = "med_${UUID.randomUUID().toString().replace("-", "").take(10)}",
            title = title.trim().ifBlank { "Cita" }.take(80),
            category = category.trim().ifBlank { "Salud Física" }.take(40),
            dateIso = dateIso,
            hour = hour.coerceIn(0, 23),
            minute = minute.coerceIn(0, 59),
            doctorOrLocation = doctorOrLocation.trim().take(100),
            notes = notes.trim().take(240),
            enabled = true
        )
        val next = (_state.value.medicalAppointments + item)
            .sortedWith(compareBy({ it.dateIso }, { it.hour }, { it.minute }))
        persistAppointments(next)
        return item
    }

    fun toggleAppointment(appointmentId: String): MedicalAppointmentItem? {
        var updated: MedicalAppointmentItem? = null
        val next = _state.value.medicalAppointments.map { a ->
            if (a.id == appointmentId) a.copy(enabled = !a.enabled).also { updated = it } else a
        }
        persistAppointments(next)
        return updated
    }

    fun deleteAppointment(appointmentId: String) {
        persistAppointments(_state.value.medicalAppointments.filterNot { it.id == appointmentId })
    }

    private fun persistAppointments(list: List<MedicalAppointmentItem>) {
        _state.value = _state.value.copy(medicalAppointments = list)
        val arr = JSONArray()
        list.forEach { item ->
            arr.put(
                JSONObject().apply {
                    put("id", item.id)
                    put("title", item.title)
                    put("category", item.category)
                    put("dateIso", item.dateIso)
                    put("hour", item.hour)
                    put("minute", item.minute)
                    put("doctorOrLocation", item.doctorOrLocation)
                    put("notes", item.notes)
                    put("enabled", item.enabled)
                }
            )
        }
        prefs.edit().putString(KEY_APPOINTMENTS, arr.toString()).apply()
    }

    private fun parseAppointments(raw: String?): List<MedicalAppointmentItem> {
        if (raw.isNullOrBlank()) return emptyList()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { i ->
                val obj = arr.optJSONObject(i) ?: return@mapNotNull null
                MedicalAppointmentItem(
                    id = obj.optString("id"),
                    title = obj.optString("title", "Cita"),
                    category = obj.optString("category", "Salud Física"),
                    dateIso = obj.optString("dateIso"),
                    hour = obj.optInt("hour", 10),
                    minute = obj.optInt("minute", 0),
                    doctorOrLocation = obj.optString("doctorOrLocation"),
                    notes = obj.optString("notes"),
                    enabled = obj.optBoolean("enabled", true)
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    companion object {
        private const val PREFS_NAME = "ronniepad_cycle_tracker"
        private const val KEY_MODULE_ENABLED = "cycle_module_enabled"
        private const val KEY_MEDICAL_MODULE_ENABLED = "medical_module_enabled"
        private const val KEY_NOTIFS_ENABLED = "cycle_notifications_enabled"
        private const val KEY_HOME_DIALOGUES_ENABLED = "cycle_home_dialogues_enabled"
        private const val KEY_CYCLE_LEN = "cycle_length_days"
        private const val KEY_PERIOD_DAYS = "cycle_period_days"
        private const val KEY_STARTS = "cycle_starts_json"
        private const val KEY_CHECK_INS = "cycle_checkins_json"
        private const val KEY_REMINDERS = "cycle_reminders_json"
        private const val KEY_APPOINTMENTS = "cycle_appointments_json"
    }
}

data class MedicalAppointmentItem(
    val id: String,
    val title: String, // e.g. "Cita" or custom
    val category: String, // "Salud Física", "Salud Mental", "Personal", etc.
    val dateIso: String,
    val hour: Int,
    val minute: Int,
    val doctorOrLocation: String = "",
    val notes: String = "",
    val enabled: Boolean = true
) {
    fun triggerEpochMs(): Long {
        return try {
            val d = LocalDate.parse(dateIso)
            val ldt = LocalDateTime.of(
                d.year,
                d.month,
                d.dayOfMonth,
                hour.coerceIn(0, 23),
                minute.coerceIn(0, 59)
            )
            ldt.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        } catch (_: Exception) {
            System.currentTimeMillis() + 60_000L
        }
    }
}
