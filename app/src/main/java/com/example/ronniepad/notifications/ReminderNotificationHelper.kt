package com.example.ronniepad.notifications

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.ronniepad.MainActivity
import com.example.ronniepad.R
import com.example.ronniepad.data.local.CharacterReminderItem
import com.example.ronniepad.data.local.ReminderDialogueCatalog

object ReminderNotificationHelper {
    const val CHANNEL_ID = "ronniepad_character_reminders"
    const val EXTRA_TITLE = "extra_reminder_title"
    const val EXTRA_CHARACTER_NAME = "extra_character_name"
    const val EXTRA_DIALOGUE = "extra_dialogue"
    const val EXTRA_NOTIFICATION_ID = "extra_notification_id"

    fun hasNotificationPermission(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun ensureChannel(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        if (manager.getNotificationChannel(CHANNEL_ID) == null) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Recordatorios de Personajes",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Avisos programados por Ronnie y los chicos para tus eventos"
            }
            manager.createNotificationChannel(channel)
        }
    }

    fun scheduleReminder(
        context: Context,
        reminder: CharacterReminderItem,
        userDisplayName: String
    ) {
        if (!reminder.enabled) {
            cancelReminder(context, reminder.id)
            return
        }
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val charName = ReminderDialogueCatalog.characterDisplayName(reminder.characterId, userDisplayName)
        val dialogue = ReminderDialogueCatalog.buildDialogue(
            characterId = reminder.characterId,
            category = reminder.category,
            title = reminder.title,
            customDialogue = reminder.customDialogue,
            userDisplayName = userDisplayName
        )
        val pendingIntent = buildPendingIntent(
            context = context,
            reminderId = reminder.id,
            title = reminder.title,
            characterName = charName,
            dialogue = dialogue
        )
        val triggerAt = reminder.triggerEpochMs().coerceAtLeast(System.currentTimeMillis() + 5_000L)
        // setAndAllowWhileIdle requires zero restricted exact-alarm permissions
        alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
    }

    fun cancelReminder(context: Context, reminderId: String) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val pi = buildPendingIntent(context, reminderId, "", "", "")
        alarmManager.cancel(pi)
        pi.cancel()
    }

    fun scheduleCycleReminder(
        context: Context,
        reminder: com.example.ronniepad.data.local.CycleReminderItem,
        state: com.example.ronniepad.data.local.CycleTrackerState,
        userDisplayName: String
    ) {
        if (!state.isModuleEnabled || !state.notificationsEnabled || !reminder.enabled) {
            cancelReminder(context, reminder.id)
            return
        }
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val charName = ReminderDialogueCatalog.characterDisplayName(reminder.characterId, userDisplayName)
        val (title, dialogue) = com.example.ronniepad.data.local.CycleDialogueCatalog.buildNotificationTitleAndMessage(
            reminder = reminder,
            userDisplayName = userDisplayName,
            state = state
        )
        val pendingIntent = buildPendingIntent(
            context = context,
            reminderId = reminder.id,
            title = title,
            characterName = charName,
            dialogue = dialogue
        )
        val triggerAt = reminder.triggerEpochMs().coerceAtLeast(System.currentTimeMillis() + 5_000L)
        alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
    }

    fun syncAllCycleReminders(
        context: Context,
        state: com.example.ronniepad.data.local.CycleTrackerState,
        userDisplayName: String
    ) {
        state.reminders.forEach { reminder ->
            if (state.isModuleEnabled && state.notificationsEnabled && reminder.enabled) {
                scheduleCycleReminder(context, reminder, state, userDisplayName)
            } else {
                cancelReminder(context, reminder.id)
            }
        }
    }

    fun showReminderNotificationNow(
        context: Context,
        notificationId: Int,
        characterName: String,
        title: String,
        dialogue: String
    ) {
        ensureChannel(context)
        if (!hasNotificationPermission(context)) return

        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val openPending = PendingIntent.getActivity(
            context,
            notificationId,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val headerTitle = if (title.isNotBlank()) {
            "$characterName te recuerda: $title ♡"
        } else {
            "Recordatorio de $characterName ♡"
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher_round)
            .setContentTitle(headerTitle)
            .setContentText("\"$dialogue\"")
            .setStyle(NotificationCompat.BigTextStyle().bigText("\"$dialogue\""))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(openPending)
            .build()

        NotificationManagerCompat.from(context).notify(notificationId, notification)
    }

    private fun buildPendingIntent(
        context: Context,
        reminderId: String,
        title: String,
        characterName: String,
        dialogue: String
    ): PendingIntent {
        val reqCode = reminderId.hashCode()
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra(EXTRA_TITLE, title)
            putExtra(EXTRA_CHARACTER_NAME, characterName)
            putExtra(EXTRA_DIALOGUE, dialogue)
            putExtra(EXTRA_NOTIFICATION_ID, reqCode)
        }
        return PendingIntent.getBroadcast(
            context,
            reqCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
