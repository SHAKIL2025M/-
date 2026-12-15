package com.example

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.local.AppDatabase
import com.example.data.local.SettingsDataStore
import com.example.data.repository.WorkLogRepository
import com.example.ui.components.WorkLogEditorSheet
import com.example.ui.screens.CalendarScreen
import com.example.ui.screens.CashflowScreen
import com.example.ui.screens.ReportsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.ProbashiHisabTheme
import com.example.ui.viewmodel.WorkLogViewModel
import com.example.util.CalendarUtils
import com.example.util.stringsFor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

object AppRoutes {
    const val CALENDAR = "calendar"
    const val CASHFLOW = "cashflow"
    const val REPORTS = "reports"
    const val SETTINGS = "settings"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val db = AppDatabase.getInstance(applicationContext)
        val settingsStore = SettingsDataStore(applicationContext)
        val repository = WorkLogRepository(db.workLogDao(), db.financeEntryDao(), settingsStore)

        setContent {
            ProbashiHisabTheme {
                ProbashiHisabApp(repository = repository)
            }
        }
    }
}

@Composable
fun ProbashiHisabApp(
    repository: WorkLogRepository
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val viewModel: WorkLogViewModel = viewModel(
        factory = WorkLogViewModel.Factory(repository)
    )

    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val logsByDate by viewModel.logsByDate.collectAsStateWithLifecycle()
    val latestWorkLog by viewModel.latestWorkLog.collectAsStateWithLifecycle()
    val selectedMonth by viewModel.selectedMonth.collectAsStateWithLifecycle()
    val selectedDateKey by viewModel.selectedDateKey.collectAsStateWithLifecycle()
    val monthSummary by viewModel.currentMonthSummary.collectAsStateWithLifecycle()
    val yearSummary by viewModel.currentYearSummary.collectAsStateWithLifecycle()
    val selectedReportYear by viewModel.selectedReportYear.collectAsStateWithLifecycle()
    val editorDateKey by viewModel.editorDateKey.collectAsStateWithLifecycle()

    val strings = remember(settings.language) { stringsFor(settings.language) }
    val snackbarHostState = remember { SnackbarHostState() }
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: AppRoutes.CALENDAR

    var pendingCsvScope by remember { mutableStateOf<Pair<Int?, Int?>>(null to null) }

    LaunchedEffect(Unit) {
        viewModel.uiEvents.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    val backupJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                runCatching {
                    val json = viewModel.createJsonBackup()
                    withContext(Dispatchers.IO) {
                        context.contentResolver.openOutputStream(uri)?.use { out ->
                            out.write(json.toByteArray(Charsets.UTF_8))
                        } ?: error("Cannot open output stream")
                    }
                }.onSuccess {
                    viewModel.emitMessage(strings.backupSavedMsg)
                }.onFailure { err ->
                    viewModel.emitMessage(err.localizedMessage ?: strings.invalidBackupMsg)
                }
            }
        }
    }

    val restoreJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val readResult = withContext(Dispatchers.IO) {
                    runCatching {
                        context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use {
                            it.readText()
                        } ?: error("Cannot read file")
                    }
                }
                readResult.onSuccess { text ->
                    viewModel.restoreJsonBackup(text).onSuccess { res ->
                        viewModel.emitMessage(strings.restoreSuccessMsg.format(res.importedLogsCount))
                    }.onFailure {
                        viewModel.emitMessage(strings.invalidBackupMsg)
                    }
                }.onFailure {
                    viewModel.emitMessage(strings.invalidBackupMsg)
                }
            }
        }
    }

    val exportCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri: Uri? ->
        if (uri != null) {
            val (yr, mo) = pendingCsvScope
            scope.launch {
                runCatching {
                    val csv = viewModel.createCsvReport(yr, mo)
                    withContext(Dispatchers.IO) {
                        context.contentResolver.openOutputStream(uri)?.use { out ->
                            out.write(csv.toByteArray(Charsets.UTF_8))
                        } ?: error("Cannot open output stream")
                    }
                }.onSuccess {
                    viewModel.emitMessage(strings.csvSavedMsg)
                }.onFailure { err ->
                    viewModel.emitMessage(err.localizedMessage ?: "Export failed")
                }
            }
        }
    }

    fun navigateTopLevel(route: String) {
        navController.navigate(route) {
            popUpTo(AppRoutes.CALENDAR) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            Column {
                HorizontalDivider(
                    thickness = 1.dp,
                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                )
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 0.dp
                ) {
                NavigationBarItem(
                    selected = currentRoute == AppRoutes.CALENDAR,
                    onClick = { navigateTopLevel(AppRoutes.CALENDAR) },
                    icon = {
                        Icon(
                            imageVector = if (currentRoute == AppRoutes.CALENDAR) Icons.Filled.CalendarMonth else Icons.Outlined.CalendarMonth,
                            contentDescription = strings.navCalendar
                        )
                    },
                    label = { Text(strings.navCalendar, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer
                    ),
                    modifier = Modifier.testTag("nav_calendar")
                )

                NavigationBarItem(
                    selected = currentRoute == AppRoutes.CASHFLOW,
                    onClick = { navigateTopLevel(AppRoutes.CASHFLOW) },
                    icon = {
                        Icon(
                            imageVector = if (currentRoute == AppRoutes.CASHFLOW) Icons.Filled.AccountBalanceWallet else Icons.Outlined.AccountBalanceWallet,
                            contentDescription = strings.navCashflow
                        )
                    },
                    label = { Text(strings.navCashflow, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer
                    ),
                    modifier = Modifier.testTag("nav_cashflow")
                )

                NavigationBarItem(
                    selected = currentRoute == AppRoutes.REPORTS,
                    onClick = { navigateTopLevel(AppRoutes.REPORTS) },
                    icon = {
                        Icon(
                            imageVector = if (currentRoute == AppRoutes.REPORTS) Icons.Filled.BarChart else Icons.Outlined.BarChart,
                            contentDescription = strings.navReports
                        )
                    },
                    label = { Text(strings.navReports, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer
                    ),
                    modifier = Modifier.testTag("nav_reports")
                )

                NavigationBarItem(
                    selected = currentRoute == AppRoutes.SETTINGS,
                    onClick = { navigateTopLevel(AppRoutes.SETTINGS) },
                    icon = {
                        Icon(
                            imageVector = if (currentRoute == AppRoutes.SETTINGS) Icons.Filled.Tune else Icons.Outlined.Tune,
                            contentDescription = strings.navSettings
                        )
                    },
                    label = { Text(strings.navSettings, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer
                    ),
                    modifier = Modifier.testTag("nav_settings")
                )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            NavHost(
                navController = navController,
                startDestination = AppRoutes.CALENDAR
            ) {
                composable(AppRoutes.CALENDAR) {
                    CalendarScreen(
                        selectedMonth = selectedMonth,
                        selectedDateKey = selectedDateKey,
                        logsByDate = logsByDate,
                        latestWorkLog = latestWorkLog,
                        monthSummary = monthSummary,
                        settings = settings,
                        strings = strings,
                        onPrevMonth = { viewModel.prevMonth() },
                        onNextMonth = { viewModel.nextMonth() },
                        onJumpToday = { viewModel.jumpToToday() },
                        onDateClick = { dateKey -> viewModel.selectDateAndOpenEditor(dateKey) },
                        onQuickStandardLog = { dateKey -> viewModel.quickLogStandardDay(dateKey, strings.savedSuccess) },
                        onCopyLastLog = { src, targetKey -> viewModel.copyLogToDate(src, targetKey, strings.savedSuccess) },
                        onToggleLanguage = { viewModel.toggleLanguage() },
                        onOpenSettings = { navigateTopLevel(AppRoutes.SETTINGS) },
                        onOpenCashflow = { navigateTopLevel(AppRoutes.CASHFLOW) }
                    )
                }

                composable(AppRoutes.CASHFLOW) {
                    CashflowScreen(
                        monthSummary = monthSummary,
                        settings = settings,
                        strings = strings,
                        onPrevMonth = { viewModel.prevMonth() },
                        onNextMonth = { viewModel.nextMonth() },
                        onAddEntry = { entry -> viewModel.saveFinanceEntry(entry, strings.cashflowSavedMsg) },
                        onDeleteEntry = { id -> viewModel.deleteFinanceEntry(id, strings.cashflowDeletedMsg) }
                    )
                }

                composable(AppRoutes.REPORTS) {
                    ReportsScreen(
                        monthSummary = monthSummary,
                        yearSummary = yearSummary,
                        settings = settings,
                        strings = strings,
                        onPrevMonth = { viewModel.prevMonth() },
                        onNextMonth = { viewModel.nextMonth() },
                        onPrevYear = { viewModel.selectReportYear(selectedReportYear - 1) },
                        onNextYear = { viewModel.selectReportYear(selectedReportYear + 1) },
                        onSelectMonthFromYear = { ym -> viewModel.jumpToMonthFromReport(ym) },
                        onEditDate = { dateKey -> viewModel.openEditor(dateKey) },
                        onExportMonthCsv = {
                            pendingCsvScope = selectedMonth.year to selectedMonth.month
                            val fileName = "apon_khata_${selectedMonth.year}_${"%02d".format(selectedMonth.month)}.csv"
                            exportCsvLauncher.launch(fileName)
                        },
                        onExportYearCsv = {
                            pendingCsvScope = selectedReportYear to null
                            val fileName = "apon_khata_${selectedReportYear}.csv"
                            exportCsvLauncher.launch(fileName)
                        },
                        onShareMonthSummary = {
                            val summaryText = viewModel.buildShareableMonthlySummary(monthSummary, settings, strings)
                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, summaryText)
                            }
                            context.startActivity(Intent.createChooser(sendIntent, strings.shareSummary))
                        }
                    )
                }

                composable(AppRoutes.SETTINGS) {
                    SettingsScreen(
                        settings = settings,
                        strings = strings,
                        onSaveSettings = { updated ->
                            viewModel.updateSettings(updated, strings.settingsSaved)
                        },
                        onSetLanguage = { lang ->
                            viewModel.updateSettings(settings.copy(language = lang), strings.settingsSaved)
                        },
                        onBackupJson = {
                            val today = CalendarUtils.todayKey()
                            backupJsonLauncher.launch("apon_khata_backup_$today.json")
                        },
                        onRestoreJson = {
                            restoreJsonLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                        },
                        onExportCsv = {
                            pendingCsvScope = null to null
                            val today = CalendarUtils.todayKey()
                            exportCsvLauncher.launch("apon_khata_all_$today.csv")
                        }
                    )
                }
            }
        }
    }

    val activeEditorDate = editorDateKey
    if (activeEditorDate != null) {
        WorkLogEditorSheet(
            dateKey = activeEditorDate,
            existingLog = logsByDate[activeEditorDate],
            settings = settings,
            strings = strings,
            onDismiss = { viewModel.closeEditor() },
            onSave = { log -> viewModel.saveLog(log, strings.savedSuccess) },
            onDelete = { dateKey -> viewModel.deleteLog(dateKey, strings.deletedSuccess) }
        )
    }
}
