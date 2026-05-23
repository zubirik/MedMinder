package com.example.receiver

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.room.Room
import com.example.MainActivity
import com.example.data.AppDatabase
import com.example.data.MedicineLog
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class AlarmReceiver : BroadcastReceiver() {

    companion object {
        const val ACTION_ALARM_TRIGGERED = "com.example.medminder.ACTION_ALARM_TRIGGERED"
        const val ACTION_TAKE_MEDICINE = "com.example.medminder.ACTION_TAKE_MEDICINE"
        const val ACTION_SKIP_MEDICINE = "com.example.medminder.ACTION_SKIP_MEDICINE"

        const val EXTRA_MED_ID = "extra_med_id"
        const val EXTRA_MED_NAME = "extra_med_name"
        const val EXTRA_MED_DOSAGE = "extra_med_dosage"
        const val EXTRA_MED_TIME = "extra_med_time"

        private const val CHANNEL_ID = "med_reminders_channel"
        private const val CHANNEL_NAME = "Medication Alarms"
    }

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action
        val medId = intent.getIntExtra(EXTRA_MED_ID, -1)
        val medName = intent.getStringExtra(EXTRA_MED_NAME) ?: "Medication"
        val dosage = intent.getStringExtra(EXTRA_MED_DOSAGE) ?: ""
        val time = intent.getStringExtra(EXTRA_MED_TIME) ?: ""

        when (action) {
            ACTION_ALARM_TRIGGERED -> {
                showAlarmNotification(context, medId, medName, dosage, time)
            }
            ACTION_TAKE_MEDICINE -> {
                logMedicationStatus(context, medId, medName, "Taken")
                cancelNotification(context, medId)
            }
            ACTION_SKIP_MEDICINE -> {
                logMedicationStatus(context, medId, medName, "Skipped")
                cancelNotification(context, medId)
            }
        }
    }

    private fun showAlarmNotification(
        context: Context,
        medId: Int,
        medName: String,
        dosage: String,
        time: String
    ) {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // Create Channel for Android Oreo and above
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Periodic Alarms to take scheduled Medicine"
                enableVibration(true)
            }
            notificationManager.createNotificationChannel(channel)
        }

        // Action Intents
        val flag = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        } else {
            PendingIntent.FLAG_UPDATE_CURRENT
        }

        val takeIntent = Intent(context, AlarmReceiver::class.java).apply {
            this.action = ACTION_TAKE_MEDICINE
            putExtra(EXTRA_MED_ID, medId)
            putExtra(EXTRA_MED_NAME, medName)
        }
        val takePendingIntent = PendingIntent.getBroadcast(context, medId * 10 + 1, takeIntent, flag)

        val skipIntent = Intent(context, AlarmReceiver::class.java).apply {
            this.action = ACTION_SKIP_MEDICINE
            putExtra(EXTRA_MED_ID, medId)
            putExtra(EXTRA_MED_NAME, medName)
        }
        val skipPendingIntent = PendingIntent.getBroadcast(context, medId * 10 + 2, skipIntent, flag)

        val mainIntent = Intent(context, MainActivity::class.java)
        val mainPendingIntent = PendingIntent.getActivity(context, medId, mainIntent, flag)

        // Build notification
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm) // Fallback icon, can be custom
            .setContentTitle("Time to take your medication!")
            .setContentText("$medName ($dosage) scheduled for $time")
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setContentIntent(mainPendingIntent)
            .setAutoCancel(true)
            .addAction(android.R.drawable.checkbox_on_background, "Taken", takePendingIntent)
            .addAction(android.R.drawable.ic_menu_close_clear_cancel, "Skip", skipPendingIntent)
            .build()

        notificationManager.notify(medId, notification)
    }

    private fun logMedicationStatus(context: Context, medId: Int, medName: String, status: String) {
        val database = AppDatabase.getInstance(context)
        val dao = database.medicalDao()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                dao.insertMedicineLog(
                    MedicineLog(
                        medicationId = medId,
                        medicationName = medName,
                        takenTimestamp = System.currentTimeMillis(),
                        status = status
                    )
                )
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun cancelNotification(context: Context, notificationId: Int) {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.cancel(notificationId)
    }
}
