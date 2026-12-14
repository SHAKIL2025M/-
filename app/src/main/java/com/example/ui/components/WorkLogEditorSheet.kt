package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.DayStatus
import com.example.data.model.WorkLogEntity
import com.example.data.model.WorkerSettings
import com.example.util.AppStrings
import com.example.util.CalendarUtils
import kotlin.math.round

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun WorkLogEditorSheet(
    dateKey: String,
    existingLog: WorkLogEntity?,
    settings: WorkerSettings,
    strings: AppStrings,
    onDismiss: () -> Unit,
    onSave: (WorkLogEntity) -> Unit,
    onDelete: (String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var dayStatus by remember(dateKey, existingLog) {
        mutableStateOf(existingLog?.status ?: DayStatus.WORK)
    }
    var regularHoursText by remember(dateKey, existingLog) {
        val initial = existingLog?.regularHours ?: settings.standardDailyHours
        mutableStateOf(formatCleanDouble(initial))
    }
    var overtimeHoursText by remember(dateKey, existingLog) {
        val initial = existingLog?.overtimeHours ?: 0.0
        mutableStateOf(formatCleanDouble(initial))
    }
    var regularRateText by remember(dateKey, existingLog) {
        val initial = existingLog?.regularHourlyRate ?: settings.defaultRegularHourlyRate
        mutableStateOf(formatCleanDouble(initial))
    }
    var overtimeRateText by remember(dateKey, existingLog) {
        val initial = existingLog?.overtimeHourlyRate ?: settings.effectiveOvertimeRate
        mutableStateOf(formatCleanDouble(initial))
    }
    var useShiftClock by remember(dateKey, existingLog) {
        mutableStateOf(existingLog?.startTimeMinutes != null && existingLog.endTimeMinutes != null)
    }
    var startMinutes by remember(dateKey, existingLog) {
        mutableStateOf(existingLog?.startTimeMinutes ?: settings.defaultStartMinutes)
    }
    var endMinutes by remember(dateKey, existingLog) {
        mutableStateOf(existingLog?.endTimeMinutes ?: settings.defaultEndMinutes)
    }
    var breakMinutesText by remember(dateKey, existingLog) {
        val initial = existingLog?.breakMinutes ?: settings.defaultBreakMinutes
        mutableStateOf(initial.toString())
    }
    var noteText by remember(dateKey, existingLog) {
        mutableStateOf(existingLog?.note ?: "")
    }

    var showStartTimePicker by remember { mutableStateOf(false) }
    var showEndTimePicker by remember { mutableStateOf(false) }

    fun recalculateFromShift(sMin: Int, eMin: Int, bMin: Int) {
        val netHours = CalendarUtils.calculateHoursFromMinutes(sMin, eMin, bMin)
        val std = settings.standardDailyHours.coerceAtLeast(0.0)
        val reg = minOf(netHours, std)
        val ot = (netHours - std).coerceAtLeast(0.0)
        regularHoursText = formatCleanDouble(roundHalf(reg))
        overtimeHoursText = formatCleanDouble(roundHalf(ot))
    }

    val regHoursVal = (regularHoursText.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0)
    val otHoursVal = (overtimeHoursText.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0)
    val regRateVal = (regularRateText.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0)
    val otRateVal = (overtimeRateText.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0)

    val regIncome = regHoursVal * regRateVal
    val otIncome = otHoursVal * otRateVal
    val totalIncome = regIncome + otIncome

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .imePadding()
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (existingLog == null) strings.addLog else strings.editLog,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = CalendarUtils.formatReadableDate(dateKey, settings.language),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
                if (existingLog != null) {
                    IconButton(
                        onClick = { onDelete(dateKey) },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("delete_log_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = strings.deleteLog,
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // Day Status Chips
            Text(
                text = strings.dayStatusLabel,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val statusOptions = listOf(
                    DayStatus.WORK to strings.statusWork,
                    DayStatus.OFF to strings.statusOff,
                    DayStatus.HOLIDAY to strings.statusHoliday,
                    DayStatus.LEAVE to strings.statusLeave
                )
                statusOptions.forEach { (status, label) ->
                    val selected = dayStatus == status
                    FilterChip(
                        selected = selected,
                        onClick = {
                            dayStatus = status
                            if (status == DayStatus.OFF || status == DayStatus.LEAVE) {
                                regularHoursText = "0"
                                overtimeHoursText = "0"
                                useShiftClock = false
                            } else if (status == DayStatus.WORK && regHoursVal == 0.0) {
                                regularHoursText = formatCleanDouble(settings.standardDailyHours)
                            }
                        },
                        label = { Text(label, style = MaterialTheme.typography.labelMedium) },
                        leadingIcon = if (selected) {
                            {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        } else null,
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            // Shift Clock Optional Card
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Schedule,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = strings.workTimeShift,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = strings.useShiftClock,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Switch(
                            checked = useShiftClock,
                            onCheckedChange = { enabled ->
                                useShiftClock = enabled
                                if (enabled) {
                                    recalculateFromShift(
                                        startMinutes,
                                        endMinutes,
                                        breakMinutesText.toIntOrNull() ?: 0
                                    )
                                }
                            },
                            modifier = Modifier.testTag("shift_clock_switch")
                        )
                    }

                    if (useShiftClock) {
                        Spacer(Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { showStartTimePicker = true }
                                    .minimumInteractiveComponentSize()
                            ) {
                                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                                    Text(
                                        text = strings.startTime,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = CalendarUtils.formatTime12h(startMinutes, settings.language),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { showEndTimePicker = true }
                                    .minimumInteractiveComponentSize()
                            ) {
                                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                                    Text(
                                        text = strings.endTime,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = CalendarUtils.formatTime12h(endMinutes, settings.language),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            OutlinedTextField(
                                value = breakMinutesText,
                                onValueChange = { raw ->
                                    val filtered = raw.filter { it.isDigit() }.take(3)
                                    breakMinutesText = filtered
                                    recalculateFromShift(
                                        startMinutes,
                                        endMinutes,
                                        filtered.toIntOrNull() ?: 0
                                    )
                                },
                                label = { Text(strings.breakMinutes, style = MaterialTheme.typography.labelMedium) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.width(96.dp)
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // Regular Hours Input + Quick Presets
            HoursStepperSection(
                title = strings.regularHours,
                unitLabel = strings.hoursUnit,
                valueText = regularHoursText,
                onValueChange = { regularHoursText = sanitizeDecimal(it) },
                presets = listOf(0.0, 4.0, 8.0, 9.0, 10.0, 12.0),
                accentColor = MaterialTheme.colorScheme.primary,
                testTagPrefix = "regular_hours"
            )

            Spacer(Modifier.height(14.dp))

            // Overtime Hours Input + Quick Presets
            HoursStepperSection(
                title = strings.overtimeHours,
                unitLabel = strings.hoursUnit,
                valueText = overtimeHoursText,
                onValueChange = { overtimeHoursText = sanitizeDecimal(it) },
                presets = listOf(0.0, 1.0, 2.0, 3.0, 4.0, 5.0),
                accentColor = MaterialTheme.colorScheme.secondary,
                testTagPrefix = "overtime_hours"
            )

            Spacer(Modifier.height(16.dp))

            // Hourly Rates Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = regularRateText,
                    onValueChange = { regularRateText = sanitizeDecimal(it) },
                    label = { Text("${strings.hourlyRate} (${settings.currencySymbol})") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("regular_rate_input")
                )
                OutlinedTextField(
                    value = overtimeRateText,
                    onValueChange = { overtimeRateText = sanitizeDecimal(it) },
                    label = { Text("${strings.overtimeHourlyRate} (${settings.currencySymbol})") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("overtime_rate_input")
                )
            }

            Spacer(Modifier.height(14.dp))

            // Note Field
            OutlinedTextField(
                value = noteText,
                onValueChange = { noteText = it },
                label = { Text(strings.noteLabel) },
                placeholder = { Text(strings.noteHint) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("work_note_input")
            )

            Spacer(Modifier.height(16.dp))

            // Live Calculated Pay Summary Card
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = strings.dailyBreakdown,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${strings.regularIncome} (${CalendarUtils.formatHours(regHoursVal)} × ${CalendarUtils.formatHours(regRateVal)})",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            text = CalendarUtils.formatMoney(regIncome, settings.currencySymbol),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${strings.overtimeIncome} (${CalendarUtils.formatHours(otHoursVal)} × ${CalendarUtils.formatHours(otRateVal)})",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Text(
                            text = CalendarUtils.formatMoney(otIncome, settings.currencySymbol),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 10.dp),
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = strings.totalIncome,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = CalendarUtils.formatMoney(totalIncome, settings.currencySymbol),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            Spacer(Modifier.height(18.dp))

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("cancel_log_button")
                ) {
                    Text(strings.cancel)
                }
                Button(
                    onClick = {
                        val log = WorkLogEntity(
                            dateKey = dateKey,
                            regularHours = regHoursVal,
                            overtimeHours = otHoursVal,
                            regularHourlyRate = regRateVal,
                            overtimeHourlyRate = otRateVal,
                            startTimeMinutes = if (useShiftClock) startMinutes else null,
                            endTimeMinutes = if (useShiftClock) endMinutes else null,
                            breakMinutes = if (useShiftClock) (breakMinutesText.toIntOrNull() ?: 0) else 0,
                            dayStatus = dayStatus.code,
                            note = noteText.trim(),
                            updatedAt = System.currentTimeMillis()
                        )
                        onSave(log)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier
                        .weight(1.6f)
                        .height(52.dp)
                        .testTag("save_log_button")
                ) {
                    Text(strings.saveLog, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(Modifier.height(20.dp))
        }
    }

    if (showStartTimePicker) {
        TimePickerDialogWrapper(
            initialMinutes = startMinutes,
            title = strings.startTime,
            confirmText = "OK",
            dismissText = strings.cancel,
            onDismiss = { showStartTimePicker = false },
            onConfirm = { pickedMin ->
                startMinutes = pickedMin
                showStartTimePicker = false
                recalculateFromShift(
                    pickedMin,
                    endMinutes,
                    breakMinutesText.toIntOrNull() ?: 0
                )
            }
        )
    }

    if (showEndTimePicker) {
        TimePickerDialogWrapper(
            initialMinutes = endMinutes,
            title = strings.endTime,
            confirmText = "OK",
            dismissText = strings.cancel,
            onDismiss = { showEndTimePicker = false },
            onConfirm = { pickedMin ->
                endMinutes = pickedMin
                showEndTimePicker = false
                recalculateFromShift(
                    startMinutes,
                    pickedMin,
                    breakMinutesText.toIntOrNull() ?: 0
                )
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HoursStepperSection(
    title: String,
    unitLabel: String,
    valueText: String,
    onValueChange: (String) -> Unit,
    presets: List<Double>,
    accentColor: androidx.compose.ui.graphics.Color,
    testTagPrefix: String
) {
    val currentVal = valueText.toDoubleOrNull() ?: 0.0

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = accentColor
        )
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable {
                        val next = (currentVal - 0.5).coerceAtLeast(0.0)
                        onValueChange(formatCleanDouble(next))
                    }
                    .testTag("${testTagPrefix}_minus")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Remove, contentDescription = "Decrease")
                }
            }

            OutlinedTextField(
                value = valueText,
                onValueChange = onValueChange,
                singleLine = true,
                suffix = { Text(unitLabel, style = MaterialTheme.typography.bodySmall) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier
                    .weight(1f)
                    .testTag("${testTagPrefix}_input")
            )

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = accentColor.copy(alpha = 0.16f),
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable {
                        val next = (currentVal + 0.5).coerceAtMost(24.0)
                        onValueChange(formatCleanDouble(next))
                    }
                    .testTag("${testTagPrefix}_plus")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Add, contentDescription = "Increase", tint = accentColor)
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            presets.forEach { preset ->
                val isSelected = kotlin.math.abs(currentVal - preset) < 0.01
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (isSelected) accentColor else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onValueChange(formatCleanDouble(preset)) }
                ) {
                    Text(
                        text = "${formatCleanDouble(preset)}h",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TimePickerDialogWrapper(
    initialMinutes: Int,
    title: String,
    confirmText: String,
    dismissText: String,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit
) {
    val state = rememberTimePickerState(
        initialHour = (initialMinutes / 60).coerceIn(0, 23),
        initialMinute = (initialMinutes % 60).coerceIn(0, 59),
        is24Hour = false
    )
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.AccessTime, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(title)
            }
        },
        text = { TimePicker(state = state) },
        confirmButton = {
            Button(onClick = { onConfirm(state.hour * 60 + state.minute) }) {
                Text(confirmText)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(dismissText)
            }
        }
    )
}

private fun sanitizeDecimal(input: String): String {
    var hasDot = false
    val sb = StringBuilder()
    for (ch in input) {
        if (ch.isDigit()) {
            sb.append(ch)
        } else if (ch == '.' && !hasDot) {
            if (sb.isEmpty()) sb.append('0')
            sb.append('.')
            hasDot = true
        }
    }
    return sb.toString().take(7)
}

private fun formatCleanDouble(value: Double): String {
    return if (value % 1.0 == 0.0) value.toInt().toString()
    else "%.2f".format(value).trimEnd('0').trimEnd('.')
}

private fun roundHalf(value: Double): Double {
    return round(value * 4.0) / 4.0
}
