package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class DayStatus(val code: String) {
    WORK("WORK"),
    OFF("OFF"),
    HOLIDAY("HOLIDAY"),
    LEAVE("LEAVE");

    companion object {
        fun fromCode(code: String): DayStatus =
            entries.firstOrNull { it.code == code } ?: WORK
    }
}

@Entity(tableName = "work_logs")
data class WorkLogEntity(
    @PrimaryKey
    val dateKey: String, // Format: YYYY-MM-DD (e.g., 2026-12-14)
    val regularHours: Double = 0.0,
    val overtimeHours: Double = 0.0,
    val regularHourlyRate: Double = 0.0,
    val overtimeHourlyRate: Double = 0.0,
    val startTimeMinutes: Int? = null,
    val endTimeMinutes: Int? = null,
    val breakMinutes: Int = 0,
    val dayStatus: String = DayStatus.WORK.code,
    val note: String = "",
    val updatedAt: Long = System.currentTimeMillis()
) {
    val status: DayStatus
        get() = DayStatus.fromCode(dayStatus)

    val regularIncome: Double
        get() = (regularHours.coerceAtLeast(0.0)) * (regularHourlyRate.coerceAtLeast(0.0))

    val overtimeIncome: Double
        get() = (overtimeHours.coerceAtLeast(0.0)) * (overtimeHourlyRate.coerceAtLeast(0.0))

    val totalIncome: Double
        get() = regularIncome + overtimeIncome

    val totalHours: Double
        get() = regularHours + overtimeHours
}
