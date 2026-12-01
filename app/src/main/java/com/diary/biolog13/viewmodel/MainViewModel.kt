package com.diary.biolog13.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.diary.biolog13.data.local.AppDatabase
import com.diary.biolog13.data.local.MeasurementEntity
import com.diary.biolog13.data.local.MedicationEntity
import com.diary.biolog13.data.preferences.UserPreferences
import com.diary.biolog13.data.preferences.UserProfile
import com.diary.biolog13.utils.NotificationHelper
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = AppDatabase.getDatabase(application).healthDao()
    private val userPreferences = UserPreferences(application)

    val userProfile: StateFlow<UserProfile> = userPreferences.userProfileFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = UserProfile("Пользователь", "")
        )

    val allMeasurements: StateFlow<List<MeasurementEntity>> = dao.getAllMeasurements()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val allMedications: StateFlow<List<MedicationEntity>> = dao.getAllMedications()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun saveUserProfile(nickname: String, age: String) {
        viewModelScope.launch {
            userPreferences.saveUserProfile(nickname, age)
        }
    }

    fun validateAndSaveMeasurement(
        systolicStr: String,
        diastolicStr: String,
        pulseStr: String,
        moodIndex: Int,
        tags: List<String>,
        existingMeasurement: MeasurementEntity? = null
    ): String? {
        val sys = systolicStr.toIntOrNull()
        val dia = diastolicStr.toIntOrNull()
        val pulse = pulseStr.toIntOrNull()

        if (sys == null || dia == null || pulse == null) {
            return "Заполните все числовые поля"
        }
        if (sys !in 50..260) {
            return "Верхнее давление должно быть от 50 до 260"
        }
        if (dia !in 30..160) {
            return "Нижнее давление должно быть от 30 до 160"
        }
        if (sys <= dia) {
            return "Верхнее давление должно быть больше нижнего"
        }
        if (pulse !in 30..220) {
            return "Пульс должен быть от 30 до 220"
        }

        viewModelScope.launch {
            if (existingMeasurement != null) {
                val updated = existingMeasurement.copy(
                    systolic = sys,
                    diastolic = dia,
                    pulse = pulse,
                    moodIndex = moodIndex,
                    tags = tags.joinToString(", ")
                )
                dao.updateMeasurement(updated)
            } else {
                val entity = MeasurementEntity(
                    systolic = sys,
                    diastolic = dia,
                    pulse = pulse,
                    moodIndex = moodIndex,
                    tags = tags.joinToString(", "),
                    timestamp = System.currentTimeMillis()
                )
                dao.insertMeasurement(entity)
            }
        }
        return null
    }

    fun deleteMeasurement(measurement: MeasurementEntity) {
        viewModelScope.launch {
            dao.deleteMeasurement(measurement)
        }
    }

    fun addMedication(name: String, dosage: String, hour: Int, minute: Int): String? {
        val cleanName = name.trim()
        val cleanDosage = dosage.trim()

        if (cleanName.isEmpty()) {
            return "Введите название лекарства"
        }
        if (cleanDosage.isEmpty()) {
            return "Укажите дозировку"
        }

        viewModelScope.launch {
            val med = MedicationEntity(
                name = cleanName,
                dosage = cleanDosage,
                hour = hour,
                minute = minute,
                lastTakenDate = null
            )
            val insertedId = dao.insertMedication(med).toInt()
            NotificationHelper.scheduleMedicationAlarm(
                getApplication(),
                insertedId,
                cleanName,
                cleanDosage,
                hour,
                minute
            )
        }
        return null
    }

    fun markMedicationAsTaken(medication: MedicationEntity) {
        viewModelScope.launch {
            val today = LocalDate.now().toString()
            dao.markMedicationAsTaken(medication.id, today)
        }
    }

    fun deleteMedication(medication: MedicationEntity) {
        viewModelScope.launch {
            dao.deleteMedication(medication)
            NotificationHelper.cancelMedicationAlarm(getApplication(), medication.id)
        }
    }
}
