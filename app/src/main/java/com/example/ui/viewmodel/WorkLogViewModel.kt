package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.AppLanguage
import com.example.data.model.DayStatus
import com.example.data.model.FinanceCategory
import com.example.data.model.FinanceEntryEntity
import com.example.data.model.WorkLogEntity
import com.example.data.model.WorkerSettings
import com.example.data.repository.BackupImportResult
import com.example.data.repository.WorkLogRepository
import com.example.util.AppStrings
import com.example.util.CalendarUtils
import com.example.util.YearMonthKey
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class MonthlySummary(
    val yearMonth: YearMonthKey,
    val logs: List<WorkLogEntity>,
    val financeEntries: List<FinanceEntryEntity>,
    val workingDays: Int,
    val totalRegularHours: Double,
    val totalOvertimeHours: Double,
    val totalRegularIncome: Double,
    val totalOvertimeIncome: Double,
    val totalIncome: Double,
    val avgDailyIncome: Double,
    val sentHomeTotal: Double,
    val livingKeptTotal: Double
) {
    val totalHours: Double get() = totalRegularHours + totalOvertimeHours
    val netBalance: Double get() = totalIncome - sentHomeTotal - livingKeptTotal
}

data class YearlySummary(
    val year: Int,
    val months: List<MonthlySummary>,
    val totalWorkingDays: Int,
    val totalRegularHours: Double,
    val totalOvertimeHours: Double,
    val totalRegularIncome: Double,
    val totalOvertimeIncome: Double,
    val totalIncome: Double,
    val avgMonthlyIncome: Double,
    val bestMonth: MonthlySummary?,
    val totalSentHome: Double,
    val totalLivingKept: Double
) {
    val totalHours: Double get() = totalRegularHours + totalOvertimeHours
    val netBalance: Double get() = totalIncome - totalSentHome - totalLivingKept
}

class WorkLogViewModel(
    private val repository: WorkLogRepository
) : ViewModel() {

    val settings: StateFlow<WorkerSettings> = repository.settings
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = WorkerSettings()
        )

    val allLogs: StateFlow<List<WorkLogEntity>> = repository.allLogs
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val allFinanceEntries: StateFlow<List<FinanceEntryEntity>> = repository.allFinanceEntries
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val logsByDate: StateFlow<Map<String, WorkLogEntity>> = allLogs
        .map { logs -> logs.associateBy { it.dateKey } }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyMap()
        )

    val latestWorkLog: StateFlow<WorkLogEntity?> = allLogs
        .map { logs ->
            logs.filter { it.status == DayStatus.WORK && it.totalHours > 0.0 }
                .maxByOrNull { it.dateKey }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    private val _selectedMonth = MutableStateFlow(CalendarUtils.currentYearMonth())
    val selectedMonth: StateFlow<YearMonthKey> = _selectedMonth.asStateFlow()

    private val _selectedDateKey = MutableStateFlow(CalendarUtils.todayKey())
    val selectedDateKey: StateFlow<String> = _selectedDateKey.asStateFlow()

    private val _selectedReportYear = MutableStateFlow(CalendarUtils.currentYearMonth().year)
    val selectedReportYear: StateFlow<Int> = _selectedReportYear.asStateFlow()

    private val _editorDateKey = MutableStateFlow<String?>(null)
    val editorDateKey: StateFlow<String?> = _editorDateKey.asStateFlow()

    private val _uiEvents = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val uiEvents: SharedFlow<String> = _uiEvents.asSharedFlow()

    val currentMonthSummary: StateFlow<MonthlySummary> = combine(
        allLogs,
        allFinanceEntries,
        _selectedMonth
    ) { logs, finance, ym ->
        computeMonthlySummary(ym, logs, finance)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = computeMonthlySummary(CalendarUtils.currentYearMonth(), emptyList(), emptyList())
    )

    val currentYearSummary: StateFlow<YearlySummary> = combine(
        allLogs,
        allFinanceEntries,
        _selectedReportYear
    ) { logs, finance, year ->
        computeYearlySummary(year, logs, finance)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = computeYearlySummary(CalendarUtils.currentYearMonth().year, emptyList(), emptyList())
    )

    fun selectMonth(yearMonth: YearMonthKey) {
        _selectedMonth.value = yearMonth
    }

    fun prevMonth() {
        _selectedMonth.value = _selectedMonth.value.prevMonth()
    }

    fun nextMonth() {
        _selectedMonth.value = _selectedMonth.value.nextMonth()
    }

    fun jumpToToday() {
        val today = CalendarUtils.todayKey()
        val ym = CalendarUtils.currentYearMonth()
        _selectedMonth.value = ym
        _selectedDateKey.value = today
    }

    fun selectDateAndOpenEditor(dateKey: String) {
        _selectedDateKey.value = dateKey
        _editorDateKey.value = dateKey
    }

    fun openEditor(dateKey: String) {
        _selectedDateKey.value = dateKey
        _editorDateKey.value = dateKey
    }

    fun closeEditor() {
        _editorDateKey.value = null
    }

    fun selectReportYear(year: Int) {
        _selectedReportYear.value = year
    }

    fun jumpToMonthFromReport(yearMonth: YearMonthKey) {
        _selectedMonth.value = yearMonth
    }

    fun saveLog(log: WorkLogEntity, feedbackMessage: String) {
        viewModelScope.launch {
            repository.saveLog(log)
            _editorDateKey.value = null
            _uiEvents.tryEmit(feedbackMessage)
        }
    }

    fun deleteLog(dateKey: String, feedbackMessage: String) {
        viewModelScope.launch {
            repository.deleteLog(dateKey)
            _editorDateKey.value = null
            _uiEvents.tryEmit(feedbackMessage)
        }
    }

    fun quickLogStandardDay(dateKey: String, feedbackMessage: String) {
        viewModelScope.launch {
            val s = settings.value
            val log = WorkLogEntity(
                dateKey = dateKey,
                regularHours = s.standardDailyHours,
                overtimeHours = 0.0,
                regularHourlyRate = s.defaultRegularHourlyRate,
                overtimeHourlyRate = s.effectiveOvertimeRate,
                startTimeMinutes = s.defaultStartMinutes,
                endTimeMinutes = s.defaultEndMinutes,
                breakMinutes = s.defaultBreakMinutes,
                dayStatus = DayStatus.WORK.code,
                note = ""
            )
            repository.saveLog(log)
            _uiEvents.tryEmit(feedbackMessage)
        }
    }

    fun copyLogToDate(sourceLog: WorkLogEntity, targetDateKey: String, feedbackMessage: String) {
        viewModelScope.launch {
            val copied = sourceLog.copy(
                dateKey = targetDateKey,
                updatedAt = System.currentTimeMillis()
            )
            repository.saveLog(copied)
            _uiEvents.tryEmit(feedbackMessage)
        }
    }

    fun buildShareableMonthlySummary(
        summary: MonthlySummary,
        currentSettings: WorkerSettings,
        strings: AppStrings
    ): String {
        val ymLabel = "${CalendarUtils.monthName(summary.yearMonth.month, currentSettings.language)} ${summary.yearMonth.year}"
        val sym = currentSettings.currencySymbol
        return buildString {
            appendLine("${strings.appTitle} — $ymLabel")
            if (currentSettings.workerName.isNotBlank()) {
                appendLine(currentSettings.workerName)
            }
            appendLine("--------------------")
            appendLine("${strings.workingDays}: ${summary.workingDays}")
            appendLine("${strings.regularLabel}: ${CalendarUtils.formatHours(summary.totalRegularHours)} ${strings.hoursUnit} (${CalendarUtils.formatMoney(summary.totalRegularIncome, sym)})")
            appendLine("${strings.overtime}: ${CalendarUtils.formatHours(summary.totalOvertimeHours)} ${strings.hoursUnit} (${CalendarUtils.formatMoney(summary.totalOvertimeIncome, sym)})")
            appendLine("${strings.totalIncome}: ${CalendarUtils.formatMoney(summary.totalIncome, sym)}")
            if (currentSettings.bdtExchangeRate > 0 && currentSettings.currencyCode != "BDT") {
                val bdtTotal = summary.totalIncome * currentSettings.bdtExchangeRate
                appendLine("≈ ${CalendarUtils.formatMoney(bdtTotal, "৳")}")
            }
            if (summary.sentHomeTotal > 0 || summary.livingKeptTotal > 0) {
                appendLine("${strings.sentHomeLabel}: ${CalendarUtils.formatMoney(summary.sentHomeTotal, sym)}")
                appendLine("${strings.livingKeptLabel}: ${CalendarUtils.formatMoney(summary.livingKeptTotal, sym)}")
                appendLine("${strings.netBalanceLabel}: ${CalendarUtils.formatMoney(summary.netBalance, sym)}")
            }
        }.trim()
    }

    fun saveFinanceEntry(entry: FinanceEntryEntity, feedbackMessage: String) {
        viewModelScope.launch {
            repository.saveFinanceEntry(entry)
            _uiEvents.tryEmit(feedbackMessage)
        }
    }

    fun deleteFinanceEntry(id: Long, feedbackMessage: String) {
        viewModelScope.launch {
            repository.deleteFinanceEntry(id)
            _uiEvents.tryEmit(feedbackMessage)
        }
    }

    fun updateSettings(newSettings: WorkerSettings, feedbackMessage: String) {
        viewModelScope.launch {
            repository.updateSettings(newSettings)
            _uiEvents.tryEmit(feedbackMessage)
        }
    }

    fun toggleLanguage() {
        viewModelScope.launch {
            val next = if (settings.value.language == AppLanguage.BENGALI) {
                AppLanguage.ENGLISH
            } else {
                AppLanguage.BENGALI
            }
            repository.setLanguage(next)
        }
    }

    suspend fun createJsonBackup(): String = repository.exportJsonBackup()

    suspend fun restoreJsonBackup(jsonText: String): Result<BackupImportResult> =
        repository.importJsonBackup(jsonText)

    suspend fun createCsvReport(year: Int? = null, month: Int? = null): String =
        repository.exportCsvReport(year, month)

    fun emitMessage(msg: String) {
        _uiEvents.tryEmit(msg)
    }

    private fun computeMonthlySummary(
        ym: YearMonthKey,
        allLogs: List<WorkLogEntity>,
        allFinance: List<FinanceEntryEntity>
    ): MonthlySummary {
        val prefix = ym.prefix()
        val ymKey = "%04d-%02d".format(ym.year, ym.month)
        val monthLogs = allLogs.filter { it.dateKey.startsWith(prefix) }.sortedBy { it.dateKey }
        val monthFinance = allFinance.filter { it.yearMonthKey == ymKey }

        val workingDays = monthLogs.count { it.totalHours > 0.0 }
        val regHours = monthLogs.sumOf { it.regularHours }
        val otHours = monthLogs.sumOf { it.overtimeHours }
        val regPay = monthLogs.sumOf { it.regularIncome }
        val otPay = monthLogs.sumOf { it.overtimeIncome }
        val totalPay = regPay + otPay
        val avgDaily = if (workingDays > 0) totalPay / workingDays else 0.0

        val sentHome = monthFinance
            .filter { it.financeCategory == FinanceCategory.SENT_HOME }
            .sumOf { it.amount }
        val livingKept = monthFinance
            .filter { it.financeCategory == FinanceCategory.LIVING_SELF }
            .sumOf { it.amount }

        return MonthlySummary(
            yearMonth = ym,
            logs = monthLogs,
            financeEntries = monthFinance,
            workingDays = workingDays,
            totalRegularHours = regHours,
            totalOvertimeHours = otHours,
            totalRegularIncome = regPay,
            totalOvertimeIncome = otPay,
            totalIncome = totalPay,
            avgDailyIncome = avgDaily,
            sentHomeTotal = sentHome,
            livingKeptTotal = livingKept
        )
    }

    private fun computeYearlySummary(
        year: Int,
        allLogs: List<WorkLogEntity>,
        allFinance: List<FinanceEntryEntity>
    ): YearlySummary {
        val months = (1..12).map { month ->
            computeMonthlySummary(YearMonthKey(year, month), allLogs, allFinance)
        }
        val activeMonths = months.filter { it.totalIncome > 0.0 || it.totalHours > 0.0 }
        val totalDays = months.sumOf { it.workingDays }
        val regHours = months.sumOf { it.totalRegularHours }
        val otHours = months.sumOf { it.totalOvertimeHours }
        val regPay = months.sumOf { it.totalRegularIncome }
        val otPay = months.sumOf { it.totalOvertimeIncome }
        val totalPay = regPay + otPay
        val avgMonthly = if (activeMonths.isNotEmpty()) totalPay / activeMonths.size else 0.0
        val bestMonth = months.filter { it.totalIncome > 0.0 }.maxByOrNull { it.totalIncome }
        val totalSentHome = months.sumOf { it.sentHomeTotal }
        val totalLivingKept = months.sumOf { it.livingKeptTotal }

        return YearlySummary(
            year = year,
            months = months,
            totalWorkingDays = totalDays,
            totalRegularHours = regHours,
            totalOvertimeHours = otHours,
            totalRegularIncome = regPay,
            totalOvertimeIncome = otPay,
            totalIncome = totalPay,
            avgMonthlyIncome = avgMonthly,
            bestMonth = bestMonth,
            totalSentHome = totalSentHome,
            totalLivingKept = totalLivingKept
        )
    }

    class Factory(private val repository: WorkLogRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return WorkLogViewModel(repository) as T
        }
    }
}
