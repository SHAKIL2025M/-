package com.example.data.repository

import com.example.data.local.FinanceEntryDao
import com.example.data.local.SettingsDataStore
import com.example.data.local.WorkLogDao
import com.example.data.model.AppLanguage
import com.example.data.model.DayStatus
import com.example.data.model.FinanceCategory
import com.example.data.model.FinanceEntryEntity
import com.example.data.model.WorkLogEntity
import com.example.data.model.WorkerSettings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

data class BackupImportResult(
    val importedLogsCount: Int,
    val importedFinanceCount: Int,
    val settingsRestored: Boolean
)

class WorkLogRepository(
    private val dao: WorkLogDao,
    private val financeDao: FinanceEntryDao,
    private val settingsDataStore: SettingsDataStore
) {
    val allLogs: Flow<List<WorkLogEntity>> = dao.observeAllLogs()
    val allFinanceEntries: Flow<List<FinanceEntryEntity>> = financeDao.observeAllEntries()
    val settings: Flow<WorkerSettings> = settingsDataStore.settingsFlow

    suspend fun saveLog(log: WorkLogEntity) {
        dao.upsertLog(log.copy(updatedAt = System.currentTimeMillis()))
    }

    suspend fun deleteLog(dateKey: String) {
        dao.deleteByDate(dateKey)
    }

    suspend fun saveFinanceEntry(entry: FinanceEntryEntity) {
        financeDao.insertEntry(entry)
    }

    suspend fun deleteFinanceEntry(id: Long) {
        financeDao.deleteById(id)
    }

    suspend fun updateSettings(settings: WorkerSettings) {
        settingsDataStore.updateSettings(settings)
    }

    suspend fun setLanguage(language: AppLanguage) {
        settingsDataStore.setLanguage(language)
    }

    suspend fun exportJsonBackup(): String = withContext(Dispatchers.IO) {
        val currentSettings = settingsDataStore.settingsFlow.first()
        val logs = dao.getAllLogsOnce()
        val financeEntries = financeDao.getAllEntriesOnce()

        val root = JSONObject().apply {
            put("app", "KormoKhata")
            put("version", 3)
            put("exportedAt", System.currentTimeMillis())

            put("settings", JSONObject().apply {
                put("currencyCode", currentSettings.currencyCode)
                put("currencySymbol", currentSettings.currencySymbol)
                put("defaultRegularHourlyRate", currentSettings.defaultRegularHourlyRate)
                put("defaultOvertimeHourlyRate", currentSettings.defaultOvertimeHourlyRate)
                put("useOvertimeMultiplier", currentSettings.useOvertimeMultiplier)
                put("overtimeMultiplier", currentSettings.overtimeMultiplier)
                put("standardDailyHours", currentSettings.standardDailyHours)
                put("defaultStartMinutes", currentSettings.defaultStartMinutes)
                put("defaultEndMinutes", currentSettings.defaultEndMinutes)
                put("defaultBreakMinutes", currentSettings.defaultBreakMinutes)
                put("language", currentSettings.language.code)
                put("workerName", currentSettings.workerName)
                put("companyName", currentSettings.companyName)
                put("monthlyTargetIncome", currentSettings.monthlyTargetIncome)
                put("bdtExchangeRate", currentSettings.bdtExchangeRate)
            })

            val logsArray = JSONArray()
            logs.forEach { log ->
                logsArray.put(JSONObject().apply {
                    put("dateKey", log.dateKey)
                    put("regularHours", log.regularHours)
                    put("overtimeHours", log.overtimeHours)
                    put("regularHourlyRate", log.regularHourlyRate)
                    put("overtimeHourlyRate", log.overtimeHourlyRate)
                    if (log.startTimeMinutes != null) put("startTimeMinutes", log.startTimeMinutes)
                    if (log.endTimeMinutes != null) put("endTimeMinutes", log.endTimeMinutes)
                    put("breakMinutes", log.breakMinutes)
                    put("dayStatus", log.dayStatus)
                    put("note", log.note)
                    put("updatedAt", log.updatedAt)
                })
            }
            put("logs", logsArray)

            val financeArray = JSONArray()
            financeEntries.forEach { entry ->
                financeArray.put(JSONObject().apply {
                    put("yearMonthKey", entry.yearMonthKey)
                    put("dateKey", entry.dateKey)
                    put("category", entry.category)
                    put("amount", entry.amount)
                    put("note", entry.note)
                    put("createdAt", entry.createdAt)
                })
            }
            put("financeEntries", financeArray)
        }
        root.toString(2)
    }

    suspend fun importJsonBackup(jsonText: String): Result<BackupImportResult> = withContext(Dispatchers.IO) {
        runCatching {
            val root = JSONObject(jsonText)
            val logsArray = root.optJSONArray("logs")
                ?: throw IllegalArgumentException("Invalid backup file: missing logs")

            val parsedLogs = mutableListOf<WorkLogEntity>()
            for (i in 0 until logsArray.length()) {
                val obj = logsArray.getJSONObject(i)
                val dateKey = obj.getString("dateKey")
                if (!Regex("^\\d{4}-\\d{2}-\\d{2}$").matches(dateKey)) continue
                parsedLogs.add(
                    WorkLogEntity(
                        dateKey = dateKey,
                        regularHours = obj.optDouble("regularHours", 0.0).coerceAtLeast(0.0),
                        overtimeHours = obj.optDouble("overtimeHours", 0.0).coerceAtLeast(0.0),
                        regularHourlyRate = obj.optDouble("regularHourlyRate", 0.0).coerceAtLeast(0.0),
                        overtimeHourlyRate = obj.optDouble("overtimeHourlyRate", 0.0).coerceAtLeast(0.0),
                        startTimeMinutes = if (obj.has("startTimeMinutes") && !obj.isNull("startTimeMinutes")) obj.getInt("startTimeMinutes") else null,
                        endTimeMinutes = if (obj.has("endTimeMinutes") && !obj.isNull("endTimeMinutes")) obj.getInt("endTimeMinutes") else null,
                        breakMinutes = obj.optInt("breakMinutes", 0).coerceAtLeast(0),
                        dayStatus = DayStatus.fromCode(obj.optString("dayStatus", "WORK")).code,
                        note = obj.optString("note", ""),
                        updatedAt = obj.optLong("updatedAt", System.currentTimeMillis())
                    )
                )
            }

            if (parsedLogs.isNotEmpty()) {
                dao.upsertLogs(parsedLogs)
            }

            val parsedFinance = mutableListOf<FinanceEntryEntity>()
            val financeArray = root.optJSONArray("financeEntries")
            if (financeArray != null) {
                for (i in 0 until financeArray.length()) {
                    val obj = financeArray.getJSONObject(i)
                    val dateKey = obj.optString("dateKey", "")
                    val ymKey = obj.optString("yearMonthKey", dateKey.take(7))
                    if (ymKey.length != 7) continue
                    parsedFinance.add(
                        FinanceEntryEntity(
                            yearMonthKey = ymKey,
                            dateKey = dateKey.ifBlank { "$ymKey-01" },
                            category = FinanceCategory.fromCode(obj.optString("category", "SENT_HOME")).code,
                            amount = obj.optDouble("amount", 0.0).coerceAtLeast(0.0),
                            note = obj.optString("note", ""),
                            createdAt = obj.optLong("createdAt", System.currentTimeMillis())
                        )
                    )
                }
                if (parsedFinance.isNotEmpty()) {
                    financeDao.insertEntries(parsedFinance)
                }
            }

            var settingsRestored = false
            val settingsObj = root.optJSONObject("settings")
            if (settingsObj != null) {
                val restored = WorkerSettings(
                    currencyCode = settingsObj.optString("currencyCode", "EUR"),
                    currencySymbol = settingsObj.optString("currencySymbol", "€"),
                    defaultRegularHourlyRate = settingsObj.optDouble("defaultRegularHourlyRate", 8.0).coerceAtLeast(0.0),
                    defaultOvertimeHourlyRate = settingsObj.optDouble("defaultOvertimeHourlyRate", 12.0).coerceAtLeast(0.0),
                    useOvertimeMultiplier = settingsObj.optBoolean("useOvertimeMultiplier", true),
                    overtimeMultiplier = settingsObj.optDouble("overtimeMultiplier", 1.5).coerceAtLeast(1.0),
                    standardDailyHours = settingsObj.optDouble("standardDailyHours", 8.0).coerceAtLeast(1.0),
                    defaultStartMinutes = settingsObj.optInt("defaultStartMinutes", 8 * 60),
                    defaultEndMinutes = settingsObj.optInt("defaultEndMinutes", 17 * 60),
                    defaultBreakMinutes = settingsObj.optInt("defaultBreakMinutes", 60),
                    language = AppLanguage.fromCode(settingsObj.optString("language", "bn")),
                    workerName = settingsObj.optString("workerName", ""),
                    companyName = settingsObj.optString("companyName", ""),
                    monthlyTargetIncome = settingsObj.optDouble("monthlyTargetIncome", 0.0).coerceAtLeast(0.0),
                    bdtExchangeRate = settingsObj.optDouble("bdtExchangeRate", 0.0).coerceAtLeast(0.0)
                )
                settingsDataStore.updateSettings(restored)
                settingsRestored = true
            }

            BackupImportResult(
                importedLogsCount = parsedLogs.size,
                importedFinanceCount = parsedFinance.size,
                settingsRestored = settingsRestored
            )
        }
    }

    suspend fun exportCsvReport(yearFilter: Int? = null, monthFilter: Int? = null): String = withContext(Dispatchers.IO) {
        val currentSettings = settingsDataStore.settingsFlow.first()
        val all = dao.getAllLogsOnce()
        val allFinance = financeDao.getAllEntriesOnce()

        val filteredLogs = all.filter { log ->
            when {
                yearFilter != null && monthFilter != null ->
                    log.dateKey.startsWith("%04d-%02d-".format(yearFilter, monthFilter))
                yearFilter != null ->
                    log.dateKey.startsWith("%04d-".format(yearFilter))
                else -> true
            }
        }

        val filteredFinance = allFinance.filter { entry ->
            when {
                yearFilter != null && monthFilter != null ->
                    entry.yearMonthKey == "%04d-%02d".format(yearFilter, monthFilter)
                yearFilter != null ->
                    entry.yearMonthKey.startsWith("%04d-".format(yearFilter))
                else -> true
            }
        }

        val sb = StringBuilder()
        sb.append('\uFEFF')
        sb.appendLine("WORK LOGS")
        sb.appendLine("Date,Status,Regular Hours,Regular Rate (${currentSettings.currencySymbol}),Regular Pay,Overtime Hours,Overtime Rate (${currentSettings.currencySymbol}),Overtime Pay,Total Pay (${currentSettings.currencySymbol}),Start Time,End Time,Note")
        filteredLogs.forEach { log ->
            val startStr = log.startTimeMinutes?.let { formatMinutes24(it) } ?: ""
            val endStr = log.endTimeMinutes?.let { formatMinutes24(it) } ?: ""
            val safeNote = "\"" + log.note.replace("\"", "\"\"") + "\""
            sb.appendLine(
                listOf(
                    log.dateKey,
                    log.dayStatus,
                    "%.2f".format(log.regularHours),
                    "%.2f".format(log.regularHourlyRate),
                    "%.2f".format(log.regularIncome),
                    "%.2f".format(log.overtimeHours),
                    "%.2f".format(log.overtimeHourlyRate),
                    "%.2f".format(log.overtimeIncome),
                    "%.2f".format(log.totalIncome),
                    startStr,
                    endStr,
                    safeNote
                ).joinToString(",")
            )
        }

        if (filteredFinance.isNotEmpty()) {
            sb.appendLine()
            sb.appendLine("REMITTANCE & LIVING EXPENSES")
            sb.appendLine("Month,Date,Category,Amount (${currentSettings.currencySymbol}),Note")
            filteredFinance.forEach { entry ->
                val safeNote = "\"" + entry.note.replace("\"", "\"\"") + "\""
                sb.appendLine(
                    listOf(
                        entry.yearMonthKey,
                        entry.dateKey,
                        entry.category,
                        "%.2f".format(entry.amount),
                        safeNote
                    ).joinToString(",")
                )
            }
        }
        sb.toString()
    }

    private fun formatMinutes24(minutes: Int): String {
        val normalized = ((minutes % 1440) + 1440) % 1440
        return "%02d:%02d".format(normalized / 60, normalized % 60)
    }
}
