package com.example.data

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

// ==========================================
// 1. Entities
// ==========================================

@Entity(tableName = "medications")
data class Medication(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val dosage: String,
    val frequency: String, // e.g. "Daily", "Weekly"
    val timeOfDay: String, // e.g. "08:00", "20:00" (comma-separated or single)
    val instructions: String, // e.g. "Before meals", "With water"
    val isCalendarSynced: Boolean = false,
    val calendarEventId: Long? = null,
    val isActive: Boolean = true
)

@Entity(tableName = "medicine_logs")
data class MedicineLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val medicationId: Int,
    val medicationName: String,
    val takenTimestamp: Long,
    val status: String // "Taken", "Skipped"
)

@Entity(tableName = "side_effects")
data class SideEffectLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val timestamp: Long,
    val symptom: String, // e.g. "Nausea", "Headache", "Dizziness"
    val severity: String, // "Mild", "Moderate", "Severe"
    val notes: String
)

@Entity(tableName = "health_vitals")
data class HealthVitalLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val timestamp: Long,
    val systolicBp: Int?, // mmHg
    val diastolicBp: Int?, // mmHg
    val heartRate: Int?, // bpm
    val weightKg: Float?,
    val temperatureCelsius: Float?,
    val notes: String
)

@Entity(tableName = "blood_sugar_logs")
data class BloodSugarLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val timestamp: Long,
    val reading: Float, // mg/dL
    val mealContext: String, // "Fasting", "Before Meal", "After Meal", "Bedtime"
    val notes: String
)

// ==========================================
// 2. Data Access Objects (DAOs)
// ==========================================

@Dao
interface MedicalDao {
    
    // --- Medications ---
    @Query("SELECT * FROM medications ORDER BY name ASC")
    fun getAllMedications(): Flow<List<Medication>>

    @Query("SELECT * FROM medications WHERE id = :id")
    suspend fun getMedicationById(id: Int): Medication?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMedication(medication: Medication): Long

    @Update
    suspend fun updateMedication(medication: Medication)

    @Query("DELETE FROM medications WHERE id = :id")
    suspend fun deleteMedicationById(id: Int)

    // --- Medication Adherence Logs ---
    @Query("SELECT * FROM medicine_logs ORDER BY takenTimestamp DESC")
    fun getAllMedicineLogs(): Flow<List<MedicineLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMedicineLog(log: MedicineLog)

    // --- Side Effects ---
    @Query("SELECT * FROM side_effects ORDER BY timestamp DESC")
    fun getAllSideEffects(): Flow<List<SideEffectLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSideEffect(log: SideEffectLog)

    @Query("DELETE FROM side_effects WHERE id = :id")
    suspend fun deleteSideEffectById(id: Int)

    // --- Health Vitals ---
    @Query("SELECT * FROM health_vitals ORDER BY timestamp DESC")
    fun getAllHealthVitals(): Flow<List<HealthVitalLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHealthVital(log: HealthVitalLog)

    @Query("DELETE FROM health_vitals WHERE id = :id")
    suspend fun deleteHealthVitalById(id: Int)

    // --- Blood Sugar ---
    @Query("SELECT * FROM blood_sugar_logs ORDER BY timestamp DESC")
    fun getAllBloodSugarLogs(): Flow<List<BloodSugarLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBloodSugarLog(log: BloodSugarLog)

    @Query("DELETE FROM blood_sugar_logs WHERE id = :id")
    suspend fun deleteBloodSugarLogById(id: Int)
}

// ==========================================
// 3. Database
// ==========================================

@Database(
    entities = [
        Medication::class,
        MedicineLog::class,
        SideEffectLog::class,
        HealthVitalLog::class,
        BloodSugarLog::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun medicalDao(): MedicalDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "medminder_database"
                )
                    .fallbackToDestructiveMigration(true)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
