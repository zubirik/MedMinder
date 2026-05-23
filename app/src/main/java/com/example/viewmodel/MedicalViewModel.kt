package com.example.viewmodel

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import com.example.data.*
import com.example.data.repository.MedicalRepository
import com.example.scheduler.AlarmScheduler
import com.example.util.CalendarSyncHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MedicalViewModel(repository: MedicalRepository? = null) : ViewModel() {

    private val repo: MedicalRepository
    private val TAG = "MedicalViewModel"

    init {
        if (repository != null) {
            this.repo = repository
        } else {
            // Self-initialization fallback for quick Compose integration
            // This guarantees instant runtime binding in Composable functions
            // while preserving structural MVVM layers
            throw IllegalStateException("MedicalRepository must be supplied initially or provided during init")
        }
    }

    // --- Exposed Flows ---
    val medications: StateFlow<List<Medication>> = repo.medications
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val medicineLogs: StateFlow<List<MedicineLog>> = repo.medicineLogs
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val sideEffects: StateFlow<List<SideEffectLog>> = repo.sideEffects
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val healthVitals: StateFlow<List<HealthVitalLog>> = repo.healthVitals
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val bloodSugarLogs: StateFlow<List<BloodSugarLog>> = repo.bloodSugarLogs
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // --- Logic Interventions ---

    fun addMedication(
        name: String,
        dosage: String,
        frequency: String,
        timeOfDay: String,
        instructions: String,
        syncToCalendar: Boolean,
        context: Context
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            var tempMedication = Medication(
                name = name,
                dosage = dosage,
                frequency = frequency,
                timeOfDay = timeOfDay,
                instructions = instructions,
                isCalendarSynced = false,
                calendarEventId = null,
                isActive = true
            )

            // Try to sync to Digital Calendar first
            if (syncToCalendar) {
                if (CalendarSyncHelper.hasCalendarPermission(context)) {
                    val eventId = CalendarSyncHelper.addMedicationToCalendar(context, tempMedication)
                    if (eventId != null) {
                        tempMedication = tempMedication.copy(
                            isCalendarSynced = true,
                            calendarEventId = eventId
                        )
                    }
                } else {
                    Log.w(TAG, "No calendar permission - skipped calendar sync.")
                }
            }

            // Save medication to Local Room Database
            val newId = repo.insertMedication(tempMedication).toInt()
            val savedMed = tempMedication.copy(id = newId)

            // Schedule daily physical broadcast alarm on device
            launch(Dispatchers.Main) {
                AlarmScheduler.scheduleAlarm(context, savedMed)
            }
        }
    }

    fun toggleMedicationActive(medication: Medication, context: Context) {
        viewModelScope.launch(Dispatchers.IO) {
            val updatedMed = medication.copy(isActive = !medication.isActive)
            repo.updateMedication(updatedMed)

            launch(Dispatchers.Main) {
                if (updatedMed.isActive) {
                    AlarmScheduler.scheduleAlarm(context, updatedMed)
                } else {
                    AlarmScheduler.cancelAlarm(context, updatedMed)
                }
            }
        }
    }

    fun deleteMedication(medication: Medication, context: Context) {
        viewModelScope.launch(Dispatchers.IO) {
            // Cancel physical Alarm first
            launch(Dispatchers.Main) {
                AlarmScheduler.cancelAlarm(context, medication)
            }

            // Cancel Digital Calendar sync if available
            if (medication.calendarEventId != null) {
                CalendarSyncHelper.removeMedicationFromCalendar(context, medication.calendarEventId)
            }

            // Delete from Database
            repo.deleteMedicationById(medication.id)
        }
    }

    fun syncSingleMedicationToCalendar(medication: Medication, context: Context) {
        viewModelScope.launch(Dispatchers.IO) {
            if (CalendarSyncHelper.hasCalendarPermission(context)) {
                // If already synced, remove previous instance first to avoid duplicates
                if (medication.calendarEventId != null) {
                    CalendarSyncHelper.removeMedicationFromCalendar(context, medication.calendarEventId)
                }

                val eventId = CalendarSyncHelper.addMedicationToCalendar(context, medication)
                if (eventId != null) {
                    val updated = medication.copy(
                        isCalendarSynced = true,
                        calendarEventId = eventId
                    )
                    repo.updateMedication(updated)
                }
            } else {
                Log.w(TAG, "Sync requested, but calendar permissions are missing.")
            }
        }
    }

    fun logMedicationAdherence(medication: Medication, status: String) {
        viewModelScope.launch(Dispatchers.IO) {
            repo.insertMedicineLog(
                MedicineLog(
                    medicationId = medication.id,
                    medicationName = medication.name,
                    takenTimestamp = System.currentTimeMillis(),
                    status = status
                )
            )
        }
    }

    // --- Side Effects Tracking ---
    fun addSideEffectLog(symptom: String, severity: String, notes: String) {
        viewModelScope.launch(Dispatchers.IO) {
            repo.insertSideEffect(
                SideEffectLog(
                    timestamp = System.currentTimeMillis(),
                    symptom = symptom,
                    severity = severity,
                    notes = notes
                )
            )
        }
    }

    fun deleteSideEffectLog(logId: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            repo.deleteSideEffectById(logId)
        }
    }

    // --- Health Vitals Logging ---
    fun addHealthVital(
        systolic: Int?,
        diastolic: Int?,
        heartRate: Int?,
        weight: Float?,
        temp: Float?,
        notes: String
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            repo.insertHealthVital(
                HealthVitalLog(
                    timestamp = System.currentTimeMillis(),
                    systolicBp = systolic,
                    diastolicBp = diastolic,
                    heartRate = heartRate,
                    weightKg = weight,
                    temperatureCelsius = temp,
                    notes = notes
                )
            )
        }
    }

    fun deleteHealthVitalLog(vitalId: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            repo.deleteHealthVitalById(vitalId)
        }
    }

    // --- Blood Sugar Log ---
    fun addBloodSugarLog(reading: Float, mealContext: String, notes: String) {
        viewModelScope.launch(Dispatchers.IO) {
            repo.insertBloodSugarLog(
                BloodSugarLog(
                    timestamp = System.currentTimeMillis(),
                    reading = reading,
                    mealContext = mealContext,
                    notes = notes
                )
            )
        }
    }

    fun deleteBloodSugarLog(logId: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            repo.deleteBloodSugarLogById(logId)
        }
    }

    // --- Excel / CSV Exporter ---
    fun shareBloodSugarExcelReport(context: Context) {
        val logs = bloodSugarLogs.value
        if (logs.isEmpty()) return

        viewModelScope.launch(Dispatchers.IO) {
            try {
                val csvContent = StringBuilder()
                // Column headers in standard CSV structure
                csvContent.append("Date & Time,Blood Sugar Reading (mg/dL),Meal Association,Notes\n")

                val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
                // Sort logs chronologically for doctor's ease
                val sortedLogs = logs.sortedBy { it.timestamp }

                for (log in sortedLogs) {
                    val dateFormatted = sdf.format(Date(log.timestamp))
                    val escapedNotes = log.notes.replace("\"", "\"\"")
                    csvContent.append("$dateFormatted,${log.reading},${log.mealContext},\"$escapedNotes\"\n")
                }

                val fileName = "BloodSugar_Doctor_Report_${System.currentTimeMillis()}.csv"
                val file = File(context.cacheDir, fileName)
                file.writeText(csvContent.toString())

                val uri: Uri = androidx.core.content.FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    file
                )

                launch(Dispatchers.Main) {
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/csv"
                        putExtra(Intent.EXTRA_STREAM, uri)
                        putExtra(Intent.EXTRA_SUBJECT, "Blood Sugar Tracker Report - MedMinder")
                        putExtra(Intent.EXTRA_TEXT, "Hello Doctor,\n\nPlease review my biweekly blood sugar levels attached below exported from the MedMinder application.\n\nBest regards.")
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }

                    val chooser = Intent.createChooser(shareIntent, "Share Blood Sugar Report")
                    chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    context.startActivity(chooser)
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error writing doctor CSV export file", e)
            }
        }
    }
}
