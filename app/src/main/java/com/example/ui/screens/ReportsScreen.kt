package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.WorkerSettings
import com.example.ui.theme.CoralLivingLight
import com.example.ui.theme.MonoFontFamily
import com.example.ui.viewmodel.MonthlySummary
import com.example.ui.viewmodel.YearlySummary
import com.example.util.AppStrings
import com.example.util.CalendarUtils
import com.example.util.YearMonthKey

@Composable
fun ReportsScreen(
    monthSummary: MonthlySummary,
    yearSummary: YearlySummary,
    settings: WorkerSettings,
    strings: AppStrings,
    onPrevMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onPrevYear: () -> Unit,
    onNextYear: () -> Unit,
    onSelectMonthFromYear: (YearMonthKey) -> Unit,
    onEditDate: (String) -> Unit,
    onExportMonthCsv: () -> Unit,
    onExportYearCsv: () -> Unit,
    onShareMonthSummary: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Monthly, 1 = Yearly
    var overtimeOnlyFilter by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = strings.navReports,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(10.dp))
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        SegmentedButton(
                            selected = selectedTab == 0,
                            onClick = { selectedTab = 0 },
                            shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                            modifier = Modifier.testTag("tab_monthly_report")
                        ) {
                            Text(strings.monthlyTab, fontWeight = FontWeight.SemiBold)
                        }
                        SegmentedButton(
                            selected = selectedTab == 1,
                            onClick = { selectedTab = 1 },
                            shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                            modifier = Modifier.testTag("tab_yearly_report")
                        ) {
                            Text(strings.yearlyTab, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            if (selectedTab == 0) {
                // MONTHLY REPORT
                item {
                    PeriodSelectorRow(
                        title = "${CalendarUtils.monthName(monthSummary.yearMonth.month, settings.language)} ${monthSummary.yearMonth.year}",
                        onPrev = onPrevMonth,
                        onNext = onNextMonth,
                        exportLabel = strings.exportCsv,
                        onExport = onExportMonthCsv
                    )
                }

                item {
                    MonthlyReportHeroCard(
                        summary = monthSummary,
                        settings = settings,
                        strings = strings,
                        onShareSummary = onShareMonthSummary
                    )
                }

                if (monthSummary.logs.isNotEmpty()) {
                    item {
                        MonthlyHoursChartCard(
                            summary = monthSummary,
                            strings = strings
                        )
                    }

                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = strings.dayByDayLogs,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                FilterChip(
                                    selected = !overtimeOnlyFilter,
                                    onClick = { overtimeOnlyFilter = false },
                                    label = { Text(strings.allDaysFilter, style = MaterialTheme.typography.labelMedium) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer
                                    )
                                )
                                FilterChip(
                                    selected = overtimeOnlyFilter,
                                    onClick = { overtimeOnlyFilter = true },
                                    label = { Text(strings.overtimeOnlyFilter, style = MaterialTheme.typography.labelMedium) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer
                                    )
                                )
                            }
                        }
                    }

                    val filteredLogs = if (overtimeOnlyFilter) {
                        monthSummary.logs.filter { it.overtimeHours > 0.0 }
                    } else {
                        monthSummary.logs
                    }

                    items(filteredLogs.reversed(), key = { it.dateKey }) { log ->
                        DayLogSummaryRow(
                            log = log,
                            settings = settings,
                            strings = strings,
                            onClick = { onEditDate(log.dateKey) }
                        )
                    }
                } else {
                    item {
                        EmptyReportCard(message = strings.noLogsThisMonth)
                    }
                }
            } else {
                // YEARLY COMBINED REPORT (Income + Overtime + Sent Home + Living + Net Balance)
                item {
                    PeriodSelectorRow(
                        title = "${yearSummary.year}",
                        onPrev = onPrevYear,
                        onNext = onNextYear,
                        exportLabel = strings.exportCsv,
                        onExport = onExportYearCsv
                    )
                }

                item {
                    YearlyReportHeroCard(
                        summary = yearSummary,
                        settings = settings,
                        strings = strings
                    )
                }

                item {
                    YearlyCombinedCashflowCard(
                        summary = yearSummary,
                        settings = settings,
                        strings = strings
                    )
                }

                if (yearSummary.totalWorkingDays > 0) {
                    item {
                        YearlyEarningsChartCard(
                            summary = yearSummary,
                            settings = settings,
                            strings = strings
                        )
                    }
                } else {
                    item {
                        EmptyReportCard(message = strings.noLogsThisYear)
                    }
                }

                item {
                    Text(
                        text = strings.monthByMonth,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                items(yearSummary.months, key = { it.yearMonth.month }) { mSummary ->
                    MonthBreakdownRow(
                        summary = mSummary,
                        settings = settings,
                        strings = strings,
                        onClick = {
                            onSelectMonthFromYear(mSummary.yearMonth)
                            selectedTab = 0
                        }
                    )
                }
            }

            item { Spacer(Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun PeriodSelectorRow(
    title: String,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    exportLabel: String,
    onExport: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onPrev,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Previous")
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                IconButton(
                    onClick = onNext,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Next")
                }
            }

            OutlinedButton(
                onClick = onExport,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(exportLabel, style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun MonthlyReportHeroCard(
    summary: MonthlySummary,
    settings: WorkerSettings,
    strings: AppStrings,
    onShareSummary: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.totalIncome,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = CalendarUtils.formatMoney(summary.totalIncome, settings.currencySymbol),
                        style = MaterialTheme.typography.displaySmall.copy(
                            fontFamily = MonoFontFamily,
                            letterSpacing = (-1).sp
                        ),
                        fontWeight = FontWeight.Bold
                    )
                    if (settings.bdtExchangeRate > 0.0 && settings.currencyCode != "BDT") {
                        Text(
                            text = "≈ ${CalendarUtils.formatMoney(summary.totalIncome * settings.bdtExchangeRate, "৳")}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                OutlinedButton(
                    onClick = onShareSummary,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("share_month_summary_button")
                ) {
                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(strings.shareSummary, style = MaterialTheme.typography.labelLarge)
                }
            }

            Spacer(Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricBox(
                    title = strings.regularIncome,
                    value = CalendarUtils.formatMoney(summary.totalRegularIncome, settings.currencySymbol),
                    sub = "${CalendarUtils.formatHours(summary.totalRegularHours)} ${strings.hoursUnit}",
                    accent = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                MetricBox(
                    title = strings.overtimeIncome,
                    value = CalendarUtils.formatMoney(summary.totalOvertimeIncome, settings.currencySymbol),
                    sub = "${CalendarUtils.formatHours(summary.totalOvertimeHours)} ${strings.hoursUnit}",
                    accent = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricBox(
                    title = strings.workingDays,
                    value = "${summary.workingDays}",
                    sub = "${CalendarUtils.formatHours(summary.totalHours)} ${strings.hoursUnit}",
                    accent = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                MetricBox(
                    title = strings.avgDailyIncome,
                    value = CalendarUtils.formatMoney(summary.avgDailyIncome, settings.currencySymbol),
                    sub = strings.totalWork,
                    accent = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.weight(1f)
                )
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 12.dp),
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MetricBox(
                    title = strings.sentHomeLabel,
                    value = CalendarUtils.formatMoney(summary.sentHomeTotal, settings.currencySymbol),
                    sub = strings.cashflowTitle,
                    accent = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.weight(1f)
                )
                MetricBox(
                    title = strings.livingKeptLabel,
                    value = CalendarUtils.formatMoney(summary.livingKeptTotal, settings.currencySymbol),
                    sub = strings.netBalanceLabel + ": " + CalendarUtils.formatCompactMoney(summary.netBalance, settings.currencySymbol),
                    accent = CoralLivingLight,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun YearlyReportHeroCard(
    summary: YearlySummary,
    settings: WorkerSettings,
    strings: AppStrings
) {
    val gradient = Brush.linearGradient(
        colors = listOf(
            Color(0xFF072B22),
            Color(0xFF0C4838),
            Color(0xFF0E2938)
        )
    )
    Surface(
        shape = RoundedCornerShape(26.dp),
        color = Color.Transparent,
        border = BorderStroke(1.dp, Color(0xFF2FA883).copy(alpha = 0.45f)),
        shadowElevation = 4.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .background(gradient)
                .padding(18.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${summary.year} • ${strings.annualOverview}",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color(0xFF9AF5CE)
                    )
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color.White.copy(alpha = 0.14f)
                    ) {
                        Text(
                            text = "${summary.totalWorkingDays} ${strings.workingDays}",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                Spacer(Modifier.height(6.dp))
                Text(
                    text = CalendarUtils.formatMoney(summary.totalIncome, settings.currencySymbol),
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                Spacer(Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color.White.copy(alpha = 0.10f),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(strings.regularIncome, style = MaterialTheme.typography.labelMedium, color = Color(0xFFA7F3D0))
                            Spacer(Modifier.height(2.dp))
                            Text(
                                CalendarUtils.formatMoney(summary.totalRegularIncome, settings.currencySymbol),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                "${CalendarUtils.formatHours(summary.totalRegularHours)} ${strings.hoursUnit}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFD1FAE5)
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFFF59E0B).copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, Color(0xFFF6C453).copy(alpha = 0.35f)),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(strings.overtimeIncome, style = MaterialTheme.typography.labelMedium, color = Color(0xFFFDE68A))
                            Spacer(Modifier.height(2.dp))
                            Text(
                                CalendarUtils.formatMoney(summary.totalOvertimeIncome, settings.currencySymbol),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFFEF3C7)
                            )
                            Text(
                                "${CalendarUtils.formatHours(summary.totalOvertimeHours)} ${strings.hoursUnit}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFFDE68A)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color.White.copy(alpha = 0.08f),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(strings.avgMonthlyIncome, style = MaterialTheme.typography.labelMedium, color = Color(0xFFD1FAE5))
                            Spacer(Modifier.height(2.dp))
                            Text(
                                CalendarUtils.formatMoney(summary.avgMonthlyIncome, settings.currencySymbol),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }

                    val best = summary.bestMonth
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color.White.copy(alpha = 0.08f),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.EmojiEvents,
                                    contentDescription = null,
                                    modifier = Modifier.size(14.dp),
                                    tint = Color(0xFFF6C453)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(strings.bestMonth, style = MaterialTheme.typography.labelMedium, color = Color(0xFFFDE68A))
                            }
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = if (best != null) {
                                    "${CalendarUtils.shortMonthName(best.yearMonth.month, settings.language)} • ${CalendarUtils.formatCompactMoney(best.totalIncome, settings.currencySymbol)}"
                                } else "-",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun YearlyCombinedCashflowCard(
    summary: YearlySummary,
    settings: WorkerSettings,
    strings: AppStrings
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                text = strings.yearEndCombinedTitle,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(Modifier.height(12.dp))

            val totalBasis = maxOf(summary.totalIncome, summary.totalSentHome + summary.totalLivingKept, 1.0)
            val sentRatio = (summary.totalSentHome / totalBasis).toFloat().coerceIn(0f, 1f)
            val livingRatio = (summary.totalLivingKept / totalBasis).toFloat().coerceIn(0f, 1f - sentRatio)
            val netRatio = (1f - sentRatio - livingRatio).coerceAtLeast(0f)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                if (sentRatio > 0.01f) {
                    Box(
                        modifier = Modifier
                            .weight(sentRatio)
                            .height(10.dp)
                            .background(MaterialTheme.colorScheme.tertiary)
                    )
                }
                if (livingRatio > 0.01f) {
                    Box(
                        modifier = Modifier
                            .weight(livingRatio)
                            .height(10.dp)
                            .background(CoralLivingLight)
                    )
                }
                if (netRatio > 0.01f) {
                    Box(
                        modifier = Modifier
                            .weight(netRatio)
                            .height(10.dp)
                            .background(MaterialTheme.colorScheme.primary)
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MetricBox(
                    title = strings.totalSentHomeYear,
                    value = CalendarUtils.formatMoney(summary.totalSentHome, settings.currencySymbol),
                    sub = "${(sentRatio * 100).toInt()}%",
                    accent = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.weight(1f)
                )
                MetricBox(
                    title = strings.totalLivingYear,
                    value = CalendarUtils.formatMoney(summary.totalLivingKept, settings.currencySymbol),
                    sub = "${(livingRatio * 100).toInt()}%",
                    accent = CoralLivingLight,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(10.dp))

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.yearNetSavings,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = CalendarUtils.formatMoney(summary.netBalance, settings.currencySymbol),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (summary.netBalance >= 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

@Composable
private fun MonthlyHoursChartCard(
    summary: MonthlySummary,
    strings: AppStrings
) {
    val totalDays = remember(summary.yearMonth) {
        CalendarUtils.daysInMonth(summary.yearMonth.year, summary.yearMonth.month)
    }
    val logsMap = remember(summary.logs) {
        summary.logs.associateBy { CalendarUtils.parseDateKey(it.dateKey)?.third ?: 0 }
    }
    val maxHours = remember(summary.logs) {
        (summary.logs.maxOfOrNull { it.totalHours } ?: 10.0).coerceAtLeast(8.0)
    }
    val primaryColor = MaterialTheme.colorScheme.primary
    val overtimeColor = MaterialTheme.colorScheme.secondary
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val gridLineColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = strings.monthlyChartTitle,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${CalendarUtils.formatHours(summary.totalHours)} ${strings.hoursUnit}",
                    style = MaterialTheme.typography.labelLarge,
                    color = primaryColor
                )
            }

            Spacer(Modifier.height(14.dp))

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
            ) {
                // Reference horizontal lines
                listOf(0.25f, 0.5f, 0.75f).forEach { frac ->
                    val y = size.height * frac
                    drawLine(
                        color = gridLineColor,
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 1f
                    )
                }

                val slotWidth = size.width / totalDays
                val barWidth = (slotWidth * 0.62f).coerceAtLeast(3f)
                val xOffset = (slotWidth - barWidth) / 2f

                for (day in 1..totalDays) {
                    val left = (day - 1) * slotWidth + xOffset
                    drawRoundRect(
                        color = trackColor.copy(alpha = 0.45f),
                        topLeft = Offset(left, 0f),
                        size = Size(barWidth, size.height),
                        cornerRadius = CornerRadius(4f, 4f)
                    )

                    val log = logsMap[day]
                    if (log != null && log.totalHours > 0.0) {
                        val regHeight = ((log.regularHours / maxHours).toFloat() * size.height).coerceIn(0f, size.height)
                        val otHeight = ((log.overtimeHours / maxHours).toFloat() * size.height).coerceIn(0f, size.height - regHeight)

                        if (regHeight > 0f) {
                            drawRoundRect(
                                color = primaryColor,
                                topLeft = Offset(left, size.height - regHeight),
                                size = Size(barWidth, regHeight),
                                cornerRadius = CornerRadius(4f, 4f)
                            )
                        }
                        if (otHeight > 0f) {
                            drawRoundRect(
                                color = overtimeColor,
                                topLeft = Offset(left, size.height - regHeight - otHeight),
                                size = Size(barWidth, otHeight),
                                cornerRadius = CornerRadius(4f, 4f)
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("1", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("15", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("$totalDays", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun YearlyEarningsChartCard(
    summary: YearlySummary,
    settings: WorkerSettings,
    strings: AppStrings
) {
    val maxPay = remember(summary) {
        (summary.months.maxOfOrNull { it.totalIncome } ?: 1000.0).coerceAtLeast(100.0)
    }
    val primaryColor = MaterialTheme.colorScheme.primary
    val overtimeColor = MaterialTheme.colorScheme.secondary
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val gridLineColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = strings.yearlyChartTitle,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = CalendarUtils.formatCompactMoney(summary.totalIncome, settings.currencySymbol),
                    style = MaterialTheme.typography.labelLarge,
                    color = primaryColor
                )
            }

            Spacer(Modifier.height(14.dp))

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
            ) {
                listOf(0.25f, 0.5f, 0.75f).forEach { frac ->
                    val y = size.height * frac
                    drawLine(
                        color = gridLineColor,
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 1f
                    )
                }

                val slotWidth = size.width / 12f
                val barWidth = (slotWidth * 0.56f).coerceAtLeast(8f)
                val xOffset = (slotWidth - barWidth) / 2f

                summary.months.forEachIndexed { idx, m ->
                    val left = idx * slotWidth + xOffset
                    drawRoundRect(
                        color = trackColor.copy(alpha = 0.45f),
                        topLeft = Offset(left, 0f),
                        size = Size(barWidth, size.height),
                        cornerRadius = CornerRadius(6f, 6f)
                    )
                    if (m.totalIncome > 0.0) {
                        val regH = ((m.totalRegularIncome / maxPay).toFloat() * size.height).coerceIn(0f, size.height)
                        val otH = ((m.totalOvertimeIncome / maxPay).toFloat() * size.height).coerceIn(0f, size.height - regH)
                        if (regH > 0f) {
                            drawRoundRect(
                                color = primaryColor,
                                topLeft = Offset(left, size.height - regH),
                                size = Size(barWidth, regH),
                                cornerRadius = CornerRadius(6f, 6f)
                            )
                        }
                        if (otH > 0f) {
                            drawRoundRect(
                                color = overtimeColor,
                                topLeft = Offset(left, size.height - regH - otH),
                                size = Size(barWidth, otH),
                                cornerRadius = CornerRadius(6f, 6f)
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(6.dp))
            Row(modifier = Modifier.fillMaxWidth()) {
                for (m in 1..12) {
                    Text(
                        text = CalendarUtils.shortMonthName(m, settings.language).take(3),
                        fontSize = 9.sp,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun MonthBreakdownRow(
    summary: MonthlySummary,
    settings: WorkerSettings,
    strings: AppStrings,
    onClick: () -> Unit
) {
    val hasData = summary.totalHours > 0.0 || summary.totalIncome > 0.0 || summary.sentHomeTotal > 0.0 || summary.livingKeptTotal > 0.0
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            1.dp,
            if (hasData) MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
            else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = CalendarUtils.monthName(summary.yearMonth.month, settings.language),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (summary.workingDays > 0) {
                            "${summary.workingDays} ${strings.workingDays} • ${CalendarUtils.formatHours(summary.totalRegularHours)}h + ${CalendarUtils.formatHours(summary.totalOvertimeHours)}h ${strings.overtimeShort}"
                        } else {
                            "—"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = CalendarUtils.formatMoney(summary.totalIncome, settings.currencySymbol),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (hasData) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (summary.totalOvertimeIncome > 0.0) {
                        Text(
                            text = "${strings.overtimeShort}: ${CalendarUtils.formatMoney(summary.totalOvertimeIncome, settings.currencySymbol)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
            }

            if (summary.sentHomeTotal > 0.0 || summary.livingKeptTotal > 0.0) {
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "${strings.sentHomeLabel}: ${CalendarUtils.formatCompactMoney(summary.sentHomeTotal, settings.currencySymbol)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.tertiary
                    )
                    Text(
                        text = "${strings.livingKeptLabel}: ${CalendarUtils.formatCompactMoney(summary.livingKeptTotal, settings.currencySymbol)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = CoralLivingLight
                    )
                }
            }
        }
    }
}

@Composable
private fun MetricBox(
    title: String,
    value: String,
    sub: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = accent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = sub,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun EmptyReportCard(message: String) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.BarChart,
                contentDescription = null,
                modifier = Modifier.size(44.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}
