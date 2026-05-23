package com.example.util

import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.content.pm.PackageManager
import android.provider.CalendarContract
import android.util.Log
import androidx.core.content.ContextCompat
import com.example.data.Medication
import java.util.Calendar
import java.util.TimeZone

object CalendarSyncHelper {

    private const val TAG = "CalendarSyncHelper"

    fun hasCalendarPermission(context: Context): Boolean {
        val writeAllowed = ContextCompat.checkSelfPermission(
            context,
            android.Manifest.permission.WRITE_CALENDAR
        ) == PackageManager.PERMISSION_GRANTED
        
        val readAllowed = ContextCompat.checkSelfPermission(
            context,
            android.Manifest.permission.READ_CALENDAR
        ) == PackageManager.PERMISSION_GRANTED

        return writeAllowed && readAllowed
    }

    private fun getDefaultCalendarId(context: Context): Long {
        try {
            val projection = arrayOf(CalendarContract.Calendars._ID, CalendarContract.Calendars.IS_PRIMARY)
            val uri = CalendarContract.Calendars.CONTENT_URI
            val cursor = context.contentResolver.query(uri, projection, null, null, null)
            cursor?.use {
                if (it.moveToFirst()) {
                    // Try to find the primary calendar first
                    val primaryCol = it.getColumnIndex(CalendarContract.Calendars.IS_PRIMARY)
                    val idCol = it.getColumnIndex(CalendarContract.Calendars._ID)
                    
                    do {
                        val isPrimary = if (primaryCol >= 0) it.getInt(primaryCol) == 1 else false
                        if (isPrimary && idCol >= 0) {
                            return it.getLong(idCol)
                        }
                    } while (it.moveToNext())
                    
                    // Fallback to first calendar if no primary marked
                    if (idCol >= 0) {
                        it.moveToFirst()
                        return it.getLong(idCol)
                    }
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error querying calendar IDs", e)
        }
        return 1L // standard default calendar ID fallback
    }

    fun addMedicationToCalendar(context: Context, medication: Medication): Long? {
        if (!hasCalendarPermission(context)) {
            Log.e(TAG, "Missing calendar permissions")
            return null
        }

        try {
            val calendarId = getDefaultCalendarId(context)
            val parts = medication.timeOfDay.split(":")
            val hour = parts.getOrNull(0)?.toIntOrNull() ?: 8
            val minute = parts.getOrNull(1)?.toIntOrNull() ?: 0

            val calendar = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, hour)
                set(Calendar.MINUTE, minute)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
                if (timeInMillis <= System.currentTimeMillis()) {
                    add(Calendar.DAY_OF_YEAR, 1)
                }
            }

            val values = ContentValues().apply {
                put(CalendarContract.Events.DTSTART, calendar.timeInMillis)
                put(CalendarContract.Events.DTEND, calendar.timeInMillis + 15 * 60 * 1000) // 15 mins
                put(CalendarContract.Events.TITLE, "Medication Remind: ${medication.name}")
                put(CalendarContract.Events.DESCRIPTION, "Take ${medication.dosage}.\nInstructions: ${medication.instructions}\n(Scheduled in MedMinder App)")
                put(CalendarContract.Events.CALENDAR_ID, calendarId)
                put(CalendarContract.Events.EVENT_TIMEZONE, TimeZone.getDefault().id)
                
                // Frequency rule
                val rrule = if (medication.frequency.lowercase().contains("week")) {
                    "FREQ=WEEKLY;"
                } else {
                    "FREQ=DAILY;"
                }
                put(CalendarContract.Events.RRULE, rrule)
                
                // Add default reminder/alarm in calendar
                put(CalendarContract.Events.HAS_ALARM, 1)
            }

            val uri = context.contentResolver.insert(CalendarContract.Events.CONTENT_URI, values)
            val eventId = uri?.lastPathSegment?.toLongOrNull()
            if (eventId != null) {
                // Also insert automatic reminder/notification 5 mins before
                try {
                    val reminderValues = ContentValues().apply {
                        put(CalendarContract.Reminders.MINUTES, 5)
                        put(CalendarContract.Reminders.EVENT_ID, eventId)
                        put(CalendarContract.Reminders.METHOD, CalendarContract.Reminders.METHOD_ALERT)
                    }
                    context.contentResolver.insert(CalendarContract.Reminders.CONTENT_URI, reminderValues)
                } catch (re: Exception) {
                    Log.e(TAG, "Failed to write companion reminder", re)
                }
                
                Log.d(TAG, "Successfully added calendar event ID: $eventId")
                return eventId
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed code content resolver calendar write", e)
        }
        return null
    }

    fun removeMedicationFromCalendar(context: Context, eventId: Long): Boolean {
        if (!hasCalendarPermission(context)) {
            Log.e(TAG, "Missing calendar permissions")
            return false
        }

        try {
            val deleteUri = ContentUris.withAppendedId(CalendarContract.Events.CONTENT_URI, eventId)
            val deletedRows = context.contentResolver.delete(deleteUri, null, null)
            Log.d(TAG, "Deleted calendar event with ID: $eventId, rows affected: $deletedRows")
            return deletedRows > 0
        } catch (e: Exception) {
            Log.e(TAG, "Failed content resolver calendar delete", e)
        }
        return false
    }
}
