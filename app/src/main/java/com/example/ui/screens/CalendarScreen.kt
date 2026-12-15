package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppLanguage
import com.example.data.model.DayStatus
import com.example.data.model.WorkLogEntity
import com.example.data.model.WorkerSettings
import com.example.ui.theme.MonoFontFamily
import com.example.ui.viewmodel.MonthlySummary
import com.example.util.AppStrings
import com.example.util.CalendarDayCell
import com.example.util.CalendarUtils
import com.example.util.YearMonthKey

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CalendarScreen(
    selectedMonth: YearMonthKey,
    selectedDateKey: String,
    logsByDate: Map<String, WorkLogEntity>,
    latestWorkLog: WorkLogEntity?,
    monthSummary: MonthlySummary,
    settings: WorkerSettings,
    strings: AppStrings,
    onPrevMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onJumpToday: () -> Unit,
    onDateClick: (String) -> Unit,
    onQuickStandardLog: (String) -> Unit,
    onCopyLastLog: (WorkLogEntity, String) -> Unit,
    onToggleLanguage: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenCashflow: () -> Unit
) {
    val todayKey = remember { CalendarUtils.todayKey() }
    val gridCells = remember(selectedMonth) {
        CalendarUtils.buildMonthGrid(selectedMonth.year, selectedMonth.month)
    }
    val selectedLog = logsByDate[selectedDateKey]
    val weekdays = remember(settings.language) { CalendarUtils.weekdayHeaders(settings.language) }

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
            // Top Brand & Rate Quick Bar
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    Brush.linearGradient(
                                        listOf(Color(0xFF072B22), Color(0xFF0D5C43))
                                    )
                                )
                        ) {
                            Text(
                                text = if (settings.language == AppLanguage.BENGALI) "আখ" else "AK",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFFF6C453),
                                letterSpacing = (-0.5).sp
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (settings.workerName.isNotBlank()) {
                                    "${strings.appTitle} • ${settings.workerName}"
                                } else {
                                    strings.appTitle
                                },
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = (-0.3).sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            val rateText = "${settings.currencySymbol}${CalendarUtils.formatHours(settings.defaultRegularHourlyRate)}/hr • OT ${settings.currencySymbol}${CalendarUtils.formatHours(settings.effectiveOvertimeRate)}/hr"
                            val subtitle = if (settings.companyName.isNotBlank()) {
                                "${settings.companyName} • $rateText"
                            } else {
                                rateText
                            }
                            Text(
                                text = subtitle,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.clickable { onOpenSettings() }
                            )
                        }
                    }

                    Spacer(Modifier.width(8.dp))

                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .clickable { onToggleLanguage() }
                            .minimumInteractiveComponentSize()
                            .testTag("language_toggle_chip")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Translate,
                                contentDescription = "Language",
                                modifier = Modifier.size(15.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = if (settings.language == AppLanguage.BENGALI) "EN" else "বাংলা",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Premium Monthly Hero Card
            item {
                MonthlyHeroCard(
                    monthSummary = monthSummary,
                    settings = settings,
                    strings = strings,
                    onOpenCashflow = onOpenCashflow
                )
            }

            // Interactive Calendar Card
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
                    tonalElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        // Month Switcher Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = onPrevMonth,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("prev_month_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                    contentDescription = "Previous month"
                                )
                            }

                            Text(
                                text = "${CalendarUtils.monthName(selectedMonth.month, settings.language)} ${selectedMonth.year}",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable { onJumpToday() }
                                        .testTag("jump_today_button")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.CalendarToday,
                                            contentDescription = null,
                                            modifier = Modifier.size(12.dp),
                                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        Text(
                                            text = strings.today,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = onNextMonth,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("next_month_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                        contentDescription = "Next month"
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(8.dp))

                        // Weekday Header Row
                        Row(modifier = Modifier.fillMaxWidth()) {
                            weekdays.forEachIndexed { idx, dayName ->
                                val isWeekend = idx == 0 || idx == 6
                                Text(
                                    text = dayName,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isWeekend) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        Spacer(Modifier.height(8.dp))

                        // Calendar Grid Rows (Weeks)
                        val weeks = gridCells.chunked(7)
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            weeks.forEach { week ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    week.forEach { cell ->
                                        if (cell == null) {
                                            Spacer(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(58.dp)
                                            )
                                        } else {
                                            CalendarCellItem(
                                                cell = cell,
                                                log = logsByDate[cell.dateKey],
                                                isSelected = cell.dateKey == selectedDateKey,
                                                isToday = cell.dateKey == todayKey,
                                                onClick = { onDateClick(cell.dateKey) },
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.height(12.dp))

                        // Legend strip
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            LegendDot(color = MaterialTheme.colorScheme.primary, label = strings.regularLabel)
                            Spacer(Modifier.width(16.dp))
                            LegendDot(color = MaterialTheme.colorScheme.secondary, label = strings.overtime)
                            Spacer(Modifier.width(16.dp))
                            LegendDot(color = MaterialTheme.colorScheme.outline, label = strings.statusOff)
                        }
                    }
                }
            }

            // Selected Date Detail / Quick Action Card
            item {
                SelectedDateDetailCard(
                    dateKey = selectedDateKey,
                    log = selectedLog,
                    latestWorkLog = latestWorkLog,
                    settings = settings,
                    strings = strings,
                    onEditClick = { onDateClick(selectedDateKey) },
                    onQuickStandardLog = { onQuickStandardLog(selectedDateKey) },
                    onCopyLastLog = { src -> onCopyLastLog(src, selectedDateKey) }
                )
            }

            // Recent Logged Entries in Current Month
            if (monthSummary.logs.isNotEmpty()) {
                item {
                    Text(
                        text = strings.dayByDayLogs,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                items(monthSummary.logs.reversed(), key = { it.dateKey }) { log ->
                    DayLogSummaryRow(
                        log = log,
                        settings = settings,
                        strings = strings,
                        onClick = { onDateClick(log.dateKey) }
                    )
                }
            }

            item { Spacer(Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun MonthlyHeroCard(
    monthSummary: MonthlySummary,
    settings: WorkerSettings,
    strings: AppStrings,
    onOpenCashflow: () -> Unit
) {
    val gradient = Brush.linearGradient(
        colors = listOf(
            Color(0xFF061E18),
            Color(0xFF0B3A2E),
            Color(0xFF0D2230)
        )
    )
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = Color.Transparent,
        border = BorderStroke(1.dp, Color(0xFF34D399).copy(alpha = 0.35f)),
        shadowElevation = 6.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .background(gradient)
                .drawBehind {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color(0xFF2EE59D).copy(alpha = 0.18f),
                                Color.Transparent
                            ),
                            center = Offset(size.width * 0.85f, size.height * 0.15f),
                            radius = size.width * 0.55f
                        )
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color(0xFFF6C453).copy(alpha = 0.14f),
                                Color.Transparent
                            ),
                            center = Offset(size.width * 0.12f, size.height * 0.88f),
                            radius = size.width * 0.45f
                        )
                    )
                }
                .padding(18.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${CalendarUtils.monthName(monthSummary.yearMonth.month, settings.language)} ${monthSummary.yearMonth.year}".uppercase(),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp,
                        color = Color(0xFF9AF5CE)
                    )
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color.White.copy(alpha = 0.10f),
                        border = BorderStroke(0.75.dp, Color.White.copy(alpha = 0.20f))
                    ) {
                        Text(
                            text = "${monthSummary.workingDays} ${strings.workingDays}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                Spacer(Modifier.height(8.dp))

                Text(
                    text = CalendarUtils.formatMoney(monthSummary.totalIncome, settings.currencySymbol),
                    style = MaterialTheme.typography.displaySmall.copy(
                        fontFamily = MonoFontFamily,
                        letterSpacing = (-1).sp
                    ),
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                if (settings.bdtExchangeRate > 0.0 && settings.currencyCode != "BDT") {
                    val bdtAmount = monthSummary.totalIncome * settings.bdtExchangeRate
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "≈ ${CalendarUtils.formatMoney(bdtAmount, "৳")}",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF9AF5CE)
                    )
                }

                if (settings.monthlyTargetIncome > 0.0) {
                    val target = settings.monthlyTargetIncome
                    val ratio = (monthSummary.totalIncome / target).toFloat().coerceIn(0f, 1f)
                    val pct = ((monthSummary.totalIncome / target) * 100).toInt().coerceAtMost(999)
                    val remaining = (target - monthSummary.totalIncome).coerceAtLeast(0.0)
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (remaining <= 0.0) {
                                strings.goalAchievedLabel
                            } else {
                                "${strings.goalRemainingLabel}: ${CalendarUtils.formatCompactMoney(remaining, settings.currencySymbol)}"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = Color(0xFFFDE68A)
                        )
                        Text(
                            text = "$pct%",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                    Spacer(Modifier.height(5.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.14f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(ratio.coerceAtLeast(0.02f))
                                .height(6.dp)
                                .clip(CircleShape)
                                .background(
                                    if (remaining <= 0.0) Color(0xFF34D399) else Color(0xFFF6C453)
                                )
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color.White.copy(alpha = 0.10f),
                        border = BorderStroke(0.5.dp, Color.White.copy(alpha = 0.14f)),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = strings.regularLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = Color(0xFFA7F3D0)
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "${CalendarUtils.formatHours(monthSummary.totalRegularHours)} ${strings.hoursUnit}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = CalendarUtils.formatMoney(monthSummary.totalRegularIncome, settings.currencySymbol),
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFD1FAE5)
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xFFF59E0B).copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, Color(0xFFF6C453).copy(alpha = 0.35f)),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = strings.overtime,
                                style = MaterialTheme.typography.labelMedium,
                                color = Color(0xFFFDE68A)
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "${CalendarUtils.formatHours(monthSummary.totalOvertimeHours)} ${strings.hoursUnit}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFFEF3C7)
                            )
                            Text(
                                text = CalendarUtils.formatMoney(monthSummary.totalOvertimeIncome, settings.currencySymbol),
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFFDE68A)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))

                // Sent Home & Living Quick Pill Strip
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color.Black.copy(alpha = 0.22f),
                    border = BorderStroke(0.5.dp, Color.White.copy(alpha = 0.14f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onOpenCashflow() }
                        .testTag("hero_cashflow_strip")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Send,
                                contentDescription = null,
                                tint = Color(0xFF68B0FF),
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "${strings.sentHomeLabel}: ${CalendarUtils.formatCompactMoney(monthSummary.sentHomeTotal, settings.currencySymbol)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color(0xFFBFDBFE)
                            )
                        }
                        Text(
                            text = "${strings.netBalanceLabel}: ${CalendarUtils.formatCompactMoney(monthSummary.netBalance, settings.currencySymbol)}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF9AF5CE)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CalendarCellItem(
    cell: CalendarDayCell,
    log: WorkLogEntity?,
    isSelected: Boolean,
    isToday: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val hasWork = log != null && log.totalHours > 0.0
    val hasOvertime = log != null && log.overtimeHours > 0.0
    val isOffOrLeave = log != null && (log.status == DayStatus.OFF || log.status == DayStatus.LEAVE || log.status == DayStatus.HOLIDAY) && log.totalHours == 0.0

    val targetBg = when {
        hasOvertime -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f)
        hasWork -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
        isOffOrLeave -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.28f)
    }
    val animatedBg by animateColorAsState(targetValue = targetBg, animationSpec = tween(180), label = "cellBg")

    val borderStroke = when {
        isSelected -> BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
        isToday -> BorderStroke(1.5.dp, MaterialTheme.colorScheme.secondary)
        else -> BorderStroke(0.75.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
    }

    Surface(
        shape = RoundedCornerShape(11.dp),
        color = animatedBg,
        border = borderStroke,
        modifier = modifier
            .height(60.dp)
            .clip(RoundedCornerShape(11.dp))
            .clickable(onClick = onClick)
            .testTag("calendar_day_${cell.dateKey}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(vertical = 5.dp, horizontal = 3.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = cell.dayOfMonth.toString(),
                style = MaterialTheme.typography.labelLarge.copy(fontFamily = MonoFontFamily),
                fontWeight = if (isToday || isSelected) FontWeight.Bold else FontWeight.SemiBold,
                color = if (isToday) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
            )

            if (log != null && log.totalHours > 0.0) {
                val label = if (hasOvertime) {
                    "${CalendarUtils.formatHours(log.regularHours)}+${CalendarUtils.formatHours(log.overtimeHours)}"
                } else {
                    "${CalendarUtils.formatHours(log.regularHours)}h"
                }
                Text(
                    text = label,
                    fontFamily = MonoFontFamily,
                    fontSize = 9.5.sp,
                    lineHeight = 11.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    color = if (hasOvertime) {
                        MaterialTheme.colorScheme.onSecondaryContainer
                    } else {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    }
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(3.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary)
                    )
                    if (hasOvertime) {
                        Box(
                            modifier = Modifier
                                .weight(0.7f)
                                .height(3.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.secondary)
                        )
                    }
                }
            } else if (isOffOrLeave) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.outline)
                )
            } else {
                Spacer(Modifier.height(4.dp))
            }
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(Modifier.width(5.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SelectedDateDetailCard(
    dateKey: String,
    log: WorkLogEntity?,
    latestWorkLog: WorkLogEntity?,
    settings: WorkerSettings,
    strings: AppStrings,
    onEditClick: () -> Unit,
    onQuickStandardLog: () -> Unit,
    onCopyLastLog: (WorkLogEntity) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.selectedDate,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = CalendarUtils.formatReadableDate(dateKey, settings.language),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                Button(
                    onClick = onEditClick,
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("selected_day_action_button")
                ) {
                    Icon(
                        imageVector = if (log == null) Icons.Default.Add else Icons.Default.Edit,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (log == null) strings.addLog else strings.editLog,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            if (log == null) {
                Text(
                    text = strings.noLogForDay,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = strings.tapToAddWork,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(12.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onQuickStandardLog() }
                            .minimumInteractiveComponentSize()
                            .testTag("quick_standard_shift_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Bolt,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = "${strings.quickStandardShift} (${CalendarUtils.formatHours(settings.standardDailyHours)}h)",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }

                    if (latestWorkLog != null) {
                        val copyLabel = if (latestWorkLog.overtimeHours > 0) {
                            "${strings.copyLastDay} (${CalendarUtils.formatHours(latestWorkLog.regularHours)}+${CalendarUtils.formatHours(latestWorkLog.overtimeHours)}h)"
                        } else {
                            "${strings.copyLastDay} (${CalendarUtils.formatHours(latestWorkLog.regularHours)}h)"
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.3f)),
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onCopyLastLog(latestWorkLog) }
                                .minimumInteractiveComponentSize()
                                .testTag("copy_last_shift_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ContentCopy,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    text = copyLabel,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatChipBox(
                        label = strings.regularLabel,
                        mainText = "${CalendarUtils.formatHours(log.regularHours)} ${strings.hoursUnit}",
                        subText = CalendarUtils.formatMoney(log.regularIncome, settings.currencySymbol),
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.weight(1f)
                    )
                    StatChipBox(
                        label = strings.overtime,
                        mainText = "${CalendarUtils.formatHours(log.overtimeHours)} ${strings.hoursUnit}",
                        subText = CalendarUtils.formatMoney(log.overtimeIncome, settings.currencySymbol),
                        containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f),
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.weight(1f)
                    )
                    StatChipBox(
                        label = strings.totalIncome,
                        mainText = CalendarUtils.formatMoney(log.totalIncome, settings.currencySymbol),
                        subText = "${CalendarUtils.formatHours(log.totalHours)} ${strings.hoursUnit}",
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                }

                if (log.startTimeMinutes != null && log.endTimeMinutes != null) {
                    Spacer(Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Schedule,
                            contentDescription = null,
                            modifier = Modifier.size(15.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "${CalendarUtils.formatTime12h(log.startTimeMinutes, settings.language)} – ${CalendarUtils.formatTime12h(log.endTimeMinutes, settings.language)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (log.note.isNotBlank()) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = log.note,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun StatChipBox(
    label: String,
    mainText: String,
    subText: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = containerColor,
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = contentColor.copy(alpha = 0.8f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = mainText,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subText,
                style = MaterialTheme.typography.labelMedium,
                color = contentColor.copy(alpha = 0.9f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun DayLogSummaryRow(
    log: WorkLogEntity,
    settings: WorkerSettings,
    strings: AppStrings,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("log_row_${log.dateKey}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = CalendarUtils.formatReadableDate(log.dateKey, settings.language),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(3.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "${strings.regularLabel}: ${CalendarUtils.formatHours(log.regularHours)}h",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    if (log.overtimeHours > 0) {
                        Text(
                            text = "${strings.overtimeShort}: ${CalendarUtils.formatHours(log.overtimeHours)}h",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
                if (log.note.isNotBlank()) {
                    Text(
                        text = log.note,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = CalendarUtils.formatMoney(log.totalIncome, settings.currencySymbol),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (log.overtimeIncome > 0) {
                    Text(
                        text = "+${CalendarUtils.formatMoney(log.overtimeIncome, settings.currencySymbol)} ${strings.overtimeShort}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }
        }
    }
}
