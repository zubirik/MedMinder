package com.example.data.repository

import com.example.data.*
import kotlinx.coroutines.flow.Flow

class MedicalRepository(private val medicalDao: MedicalDao) {

    val medications: Flow<List<Medication>> = medicalDao.getAllMedications()
    val medicineLogs: Flow<List<MedicineLog>> = medicalDao.getAllMedicineLogs()
    val sideEffects: Flow<List<SideEffectLog>> = medicalDao.getAllSideEffects()
    val healthVitals: Flow<List<HealthVitalLog>> = medicalDao.getAllHealthVitals()
    val bloodSugarLogs: Flow<List<BloodSugarLog>> = medicalDao.getAllBloodSugarLogs()

    suspend fun getMedicationById(id: Int): Medication? {
        return medicalDao.getMedicationById(id)
    }

    suspend fun insertMedication(medication: Medication): Long {
        return medicalDao.insertMedication(medication)
    }

    suspend fun updateMedication(medication: Medication) {
        medicalDao.updateMedication(medication)
    }

    suspend fun deleteMedicationById(id: Int) {
        medicalDao.deleteMedicationById(id)
    }

    suspend fun insertMedicineLog(log: MedicineLog) {
        medicalDao.insertMedicineLog(log)
    }

    suspend fun insertSideEffect(log: SideEffectLog) {
        medicalDao.insertSideEffect(log)
    }

    suspend fun deleteSideEffectById(id: Int) {
        medicalDao.deleteSideEffectById(id)
    }

    suspend fun insertHealthVital(log: HealthVitalLog) {
        medicalDao.insertHealthVital(log)
    }

    suspend fun deleteHealthVitalById(id: Int) {
        medicalDao.deleteHealthVitalById(id)
    }

    suspend fun insertBloodSugarLog(log: BloodSugarLog) {
        medicalDao.insertBloodSugarLog(log)
    }

    suspend fun deleteBloodSugarLogById(id: Int) {
        medicalDao.deleteBloodSugarLogById(id)
    }
}
