package com.example.ronniepad.data.local

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.ContentUris
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.provider.CalendarContract
import androidx.core.content.ContextCompat
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

data class GoogleCalendarEventItem(
    val id: Long,
    val title: String,
    val timeLabel: String,
    val calendarName: String,
    val accountName: String
)

object GoogleCalendarBridge {

    fun hasReadCalendarPermission(context: Context): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CALENDAR) ==
            PackageManager.PERMISSION_GRANTED

    /**
     * Finds Google (or synced device) calendar account names currently linked on this device.
     */
    fun findGoogleAccountLabel(context: Context): String {
        if (!hasReadCalendarPermission(context)) return ""
        return try {
            val projection = arrayOf(
                CalendarContract.Calendars.ACCOUNT_NAME,
                CalendarContract.Calendars.ACCOUNT_TYPE,
                CalendarContract.Calendars.CALENDAR_DISPLAY_NAME
            )
            var fallback = ""
            context.contentResolver.query(
                CalendarContract.Calendars.CONTENT_URI,
                projection,
                null,
                null,
                null
            )?.use { cursor ->
                val accNameIdx = cursor.getColumnIndex(CalendarContract.Calendars.ACCOUNT_NAME)
                val accTypeIdx = cursor.getColumnIndex(CalendarContract.Calendars.ACCOUNT_TYPE)
                val dispIdx = cursor.getColumnIndex(CalendarContract.Calendars.CALENDAR_DISPLAY_NAME)
                while (cursor.moveToNext()) {
                    val accName = if (accNameIdx >= 0) cursor.getString(accNameIdx) ?: "" else ""
                    val accType = if (accTypeIdx >= 0) cursor.getString(accTypeIdx) ?: "" else ""
                    val dispName = if (dispIdx >= 0) cursor.getString(dispIdx) ?: "" else ""
                    if (accType == "com.google" && accName.isNotBlank()) {
                        return accName
                    }
                    if (fallback.isBlank() && (accName.isNotBlank() || dispName.isNotBlank())) {
                        fallback = accName.ifBlank { dispName }
                    }
                }
            }
            fallback
        } catch (_: Exception) {
            ""
        }
    }

    /**
     * Reads synced Google / device calendar instances for the selected date.
     */
    fun queryEventsForDate(context: Context, date: LocalDate): List<GoogleCalendarEventItem> {
        if (!hasReadCalendarPermission(context)) return emptyList()
        val zone = ZoneId.systemDefault()
        val startMs = date.atStartOfDay(zone).toInstant().toEpochMilli()
        val endMs = date.atTime(LocalTime.MAX).atZone(zone).toInstant().toEpochMilli()
        val timeFmt = DateTimeFormatter.ofPattern("HH:mm")

        return try {
            val builder = CalendarContract.Instances.CONTENT_URI.buildUpon()
            ContentUris.appendId(builder, startMs)
            ContentUris.appendId(builder, endMs)
            val projection = arrayOf(
                CalendarContract.Instances.EVENT_ID,
                CalendarContract.Instances.TITLE,
                CalendarContract.Instances.BEGIN,
                CalendarContract.Instances.ALL_DAY,
                CalendarContract.Instances.CALENDAR_DISPLAY_NAME,
                CalendarContract.Calendars.ACCOUNT_NAME
            )
            val list = mutableListOf<GoogleCalendarEventItem>()
            context.contentResolver.query(
                builder.build(),
                projection,
                null,
                null,
                "${CalendarContract.Instances.BEGIN} ASC"
            )?.use { cursor ->
                val idIdx = cursor.getColumnIndex(CalendarContract.Instances.EVENT_ID)
                val titleIdx = cursor.getColumnIndex(CalendarContract.Instances.TITLE)
                val beginIdx = cursor.getColumnIndex(CalendarContract.Instances.BEGIN)
                val allDayIdx = cursor.getColumnIndex(CalendarContract.Instances.ALL_DAY)
                val calNameIdx = cursor.getColumnIndex(CalendarContract.Instances.CALENDAR_DISPLAY_NAME)
                val accIdx = cursor.getColumnIndex(CalendarContract.Calendars.ACCOUNT_NAME)
                while (cursor.moveToNext()) {
                    val eventId = if (idIdx >= 0) cursor.getLong(idIdx) else 0L
                    val title = if (titleIdx >= 0) cursor.getString(titleIdx) ?: "Evento" else "Evento"
                    val begin = if (beginIdx >= 0) cursor.getLong(beginIdx) else startMs
                    val allDay = if (allDayIdx >= 0) cursor.getInt(allDayIdx) == 1 else false
                    val calName = if (calNameIdx >= 0) cursor.getString(calNameIdx) ?: "Calendario" else "Calendario"
                    val accName = if (accIdx >= 0) cursor.getString(accIdx) ?: "" else ""
                    val timeLabel = if (allDay) {
                        "Todo el día"
                    } else {
                        Instant.ofEpochMilli(begin).atZone(zone).toLocalTime().format(timeFmt)
                    }
                    list.add(
                        GoogleCalendarEventItem(
                            id = eventId,
                            title = title,
                            timeLabel = timeLabel,
                            calendarName = calName,
                            accountName = accName
                        )
                    )
                }
            }
            list
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun openInsertInGoogleCalendar(
        context: Context,
        title: String,
        description: String,
        startEpochMs: Long
    ): Boolean {
        val intent = Intent(Intent.ACTION_INSERT).apply {
            data = CalendarContract.Events.CONTENT_URI
            putExtra(CalendarContract.Events.TITLE, title)
            putExtra(CalendarContract.Events.DESCRIPTION, description)
            putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, startEpochMs)
            putExtra(CalendarContract.EXTRA_EVENT_END_TIME, startEpochMs + 60L * 60_000L)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return try {
            context.startActivity(intent)
            true
        } catch (_: ActivityNotFoundException) {
            false
        }
    }
}
