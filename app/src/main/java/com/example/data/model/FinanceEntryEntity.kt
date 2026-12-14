package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class FinanceCategory(val code: String) {
    SENT_HOME("SENT_HOME"),
    LIVING_SELF("LIVING_SELF");

    companion object {
        fun fromCode(code: String?): FinanceCategory =
            entries.firstOrNull { it.code == code } ?: SENT_HOME
    }
}

@Entity(tableName = "finance_entries")
data class FinanceEntryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val yearMonthKey: String, // Format: YYYY-MM (e.g., 2026-12)
    val dateKey: String,      // Format: YYYY-MM-DD (e.g., 2026-12-14)
    val category: String,     // SENT_HOME or LIVING_SELF
    val amount: Double,
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis()
) {
    val financeCategory: FinanceCategory
        get() = FinanceCategory.fromCode(category)
}
