package com.diary.biolog13

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BioLogUnitTests {

    private fun validateMeasurement(sysStr: String, diaStr: String, pulseStr: String): String? {
        val sys = sysStr.toIntOrNull()
        val dia = diaStr.toIntOrNull()
        val pulse = pulseStr.toIntOrNull()

        if (sys == null || dia == null || pulse == null) return "заполните все числовые поля"
        if (sys !in 50..260) return "верхнее давление должно быть от 50 до 260"
        if (dia !in 30..160) return "нижнее давление должно быть от 30 до 160"
        if (sys <= dia) return "верхнее давление должно быть больше нижнего"
        if (pulse !in 30..220) return "пульс должен быть от 30 до 220"
        return null
    }

    private fun validateMedication(name: String, dosage: String): String? {
        if (name.trim().isEmpty()) return "введите название лекарства"
        if (dosage.trim().isEmpty()) return "укажите дозировку"
        return null
    }

    private fun isHighPressure(systolic: Int, diastolic: Int): Boolean {
        return systolic >= 140 || diastolic >= 90
    }

    @Test
    fun validMeasurementReturnsNoError() {
        val result = validateMeasurement("120", "80", "70")
        assertNull(result)
    }

    @Test
    fun systolicLowerThanDiastolicReturnsError() {
        val result = validateMeasurement("80", "120", "75")
        assertEquals("верхнее давление должно быть больше нижнего", result)
    }

    @Test
    fun outOfRangePulseReturnsError() {
        val result = validateMeasurement("120", "80", "250")
        assertEquals("пульс должен быть от 30 до 220", result)
    }

    @Test
    fun emptyMedicationNameReturnsError() {
        val result = validateMedication("   ", "10 мг")
        assertEquals("введите название лекарства", result)
    }

    @Test
    fun highPressureThresholdDetected() {
        assertTrue(isHighPressure(145, 95))
        assertFalse(isHighPressure(120, 80))
    }
}
