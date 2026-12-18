package com.example.ronniepad.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val title = intent.getStringExtra(ReminderNotificationHelper.EXTRA_TITLE) ?: ""
        val characterName = intent.getStringExtra(ReminderNotificationHelper.EXTRA_CHARACTER_NAME) ?: "Ronnie"
        val dialogue = intent.getStringExtra(ReminderNotificationHelper.EXTRA_DIALOGUE)
            ?: "¡Hora de revisar tu recordatorio! ♡"
        val notifId = intent.getIntExtra(
            ReminderNotificationHelper.EXTRA_NOTIFICATION_ID,
            System.currentTimeMillis().toInt()
        )
        ReminderNotificationHelper.showReminderNotificationNow(
            context = context,
            notificationId = notifId,
            characterName = characterName,
            title = title,
            dialogue = dialogue
        )
    }
}
