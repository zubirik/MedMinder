package com.example.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.room.Room
import com.example.data.AppDatabase
import com.example.scheduler.AlarmScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            val database = AppDatabase.getInstance(context)
            val dao = database.medicalDao()
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    // Fetch first emission of Flow to get raw medication list
                    val medsList = dao.getAllMedications().first()
                    for (med in medsList) {
                        if (med.isActive) {
                            AlarmScheduler.scheduleAlarm(context, med)
                        }
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }
}
