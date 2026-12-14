package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material.icons.filled.TableView
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLanguage
import com.example.data.model.ExpatCurrencies
import com.example.data.model.WorkerSettings
import com.example.util.AppStrings
import com.example.util.CalendarUtils

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    settings: WorkerSettings,
    strings: AppStrings,
    onSaveSettings: (WorkerSettings) -> Unit,
    onSetLanguage: (AppLanguage) -> Unit,
    onBackupJson: () -> Unit,
    onRestoreJson: () -> Unit,
    onExportCsv: () -> Unit
) {
    var workerName by remember(settings.workerName) { mutableStateOf(settings.workerName) }
    var companyName by remember(settings.companyName) { mutableStateOf(settings.companyName) }
    var currencyCode by remember(settings.currencyCode) { mutableStateOf(settings.currencyCode) }
    var currencySymbol by remember(settings.currencySymbol) { mutableStateOf(settings.currencySymbol) }
    var regularRateText by remember(settings.defaultRegularHourlyRate) {
        mutableStateOf(formatClean(settings.defaultRegularHourlyRate))
    }
    var standardHoursText by remember(settings.standardDailyHours) {
        mutableStateOf(formatClean(settings.standardDailyHours))
    }
    var useMultiplier by remember(settings.useOvertimeMultiplier) {
        mutableStateOf(settings.useOvertimeMultiplier)
    }
    var multiplierValue by remember(settings.overtimeMultiplier) {
        mutableStateOf(settings.overtimeMultiplier)
    }
    var customOtRateText by remember(settings.defaultOvertimeHourlyRate) {
        mutableStateOf(formatClean(settings.defaultOvertimeHourlyRate))
    }
    var monthlyGoalText by remember(settings.monthlyTargetIncome) {
        mutableStateOf(if (settings.monthlyTargetIncome > 0) formatClean(settings.monthlyTargetIncome) else "")
    }
    var bdtRateText by remember(settings.bdtExchangeRate) {
        mutableStateOf(if (settings.bdtExchangeRate > 0) formatClean(settings.bdtExchangeRate) else "")
    }

    val regRateNum = regularRateText.toDoubleOrNull() ?: 0.0
    val computedOtRate = if (useMultiplier) regRateNum * multiplierValue else (customOtRateText.toDoubleOrNull() ?: 0.0)

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Text(
                    text = strings.settingsTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            // Language Section
            item {
                SectionCard(title = strings.languageSection) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        FilterChip(
                            selected = settings.language == AppLanguage.BENGALI,
                            onClick = { onSetLanguage(AppLanguage.BENGALI) },
                            label = { Text("বাংলা (Bengali)", fontWeight = FontWeight.SemiBold) },
                            modifier = Modifier.weight(1f)
                        )
                        FilterChip(
                            selected = settings.language == AppLanguage.ENGLISH,
                            onClick = { onSetLanguage(AppLanguage.ENGLISH) },
                            label = { Text("English", fontWeight = FontWeight.SemiBold) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Pay Rates & Currency Section
            item {
                SectionCard(title = strings.payRatesSection) {
                    Text(
                        text = strings.currencyLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ExpatCurrencies.presets.forEach { cur ->
                            val isSelected = currencyCode == cur.code
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    currencyCode = cur.code
                                    currencySymbol = cur.symbol
                                },
                                label = {
                                    Text(
                                        text = "${cur.code} (${cur.symbol})",
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer
                                )
                            )
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = regularRateText,
                            onValueChange = { regularRateText = sanitizeNum(it) },
                            label = { Text("${strings.regularRateLabel} ($currencySymbol)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("settings_regular_rate")
                        )
                        OutlinedTextField(
                            value = standardHoursText,
                            onValueChange = { standardHoursText = sanitizeNum(it) },
                            label = { Text(strings.standardDailyHoursLabel) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("settings_standard_hours")
                        )
                    }

                    Spacer(Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.overtimeRateModeLabel,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = strings.useMultiplierLabel,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = useMultiplier,
                            onCheckedChange = { useMultiplier = it }
                        )
                    }

                    Spacer(Modifier.height(10.dp))

                    if (useMultiplier) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(1.0, 1.25, 1.5, 1.75, 2.0).forEach { mult ->
                                FilterChip(
                                    selected = kotlin.math.abs(multiplierValue - mult) < 0.01,
                                    onClick = { multiplierValue = mult },
                                    label = { Text("${formatClean(mult)}x", fontWeight = FontWeight.Bold) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer
                                    )
                                )
                            }
                        }
                    } else {
                        OutlinedTextField(
                            value = customOtRateText,
                            onValueChange = { customOtRateText = sanitizeNum(it) },
                            label = { Text("${strings.customOtRateLabel} ($currencySymbol)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Spacer(Modifier.height(10.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = strings.overtimeHourlyRate,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Text(
                                text = "${CalendarUtils.formatMoney(computedOtRate, currencySymbol)} / ${strings.hoursUnit}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    OutlinedTextField(
                        value = monthlyGoalText,
                        onValueChange = { monthlyGoalText = sanitizeNum(it) },
                        label = { Text("${strings.monthlyGoalLabel} ($currencySymbol)") },
                        placeholder = { Text(strings.monthlyGoalHint) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_monthly_goal")
                    )

                    if (currencyCode != "BDT") {
                        Spacer(Modifier.height(10.dp))
                        OutlinedTextField(
                            value = bdtRateText,
                            onValueChange = { bdtRateText = sanitizeNum(it) },
                            label = { Text(strings.bdtRateLabel) },
                            placeholder = { Text(strings.bdtRateHint) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("settings_bdt_rate")
                        )
                    }
                }
            }

            // Worker & Company Info Section
            item {
                SectionCard(title = strings.profileSection) {
                    OutlinedTextField(
                        value = workerName,
                        onValueChange = { workerName = it },
                        label = { Text(strings.workerNameLabel) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = companyName,
                        onValueChange = { companyName = it },
                        label = { Text(strings.companyNameLabel) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(14.dp))
                    Button(
                        onClick = {
                            onSaveSettings(
                                settings.copy(
                                    currencyCode = currencyCode,
                                    currencySymbol = currencySymbol,
                                    defaultRegularHourlyRate = (regularRateText.toDoubleOrNull() ?: settings.defaultRegularHourlyRate).coerceAtLeast(0.0),
                                    defaultOvertimeHourlyRate = (customOtRateText.toDoubleOrNull() ?: computedOtRate).coerceAtLeast(0.0),
                                    useOvertimeMultiplier = useMultiplier,
                                    overtimeMultiplier = multiplierValue,
                                    standardDailyHours = (standardHoursText.toDoubleOrNull() ?: settings.standardDailyHours).coerceIn(1.0, 24.0),
                                    workerName = workerName.trim(),
                                    companyName = companyName.trim(),
                                    monthlyTargetIncome = (monthlyGoalText.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0),
                                    bdtExchangeRate = if (currencyCode == "BDT") 0.0 else (bdtRateText.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0)
                                )
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("save_settings_button")
                    ) {
                        Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(strings.saveSettings, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Phone Memory & Drive Backup Section
            item {
                SectionCard(title = strings.storageBackupSection) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Default.Smartphone,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = strings.storageInfoBanner,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    BackupActionRow(
                        icon = Icons.Default.CloudUpload,
                        title = strings.backupToDriveOrPhone,
                        subtitle = strings.backupSubtitle,
                        onClick = onBackupJson,
                        testTag = "backup_json_button"
                    )

                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 8.dp),
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                    )

                    BackupActionRow(
                        icon = Icons.Default.CloudDownload,
                        title = strings.restoreFromDriveOrPhone,
                        subtitle = strings.restoreSubtitle,
                        onClick = onRestoreJson,
                        testTag = "restore_json_button"
                    )

                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 8.dp),
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                    )

                    BackupActionRow(
                        icon = Icons.Default.TableView,
                        title = strings.exportCsvFull,
                        subtitle = strings.exportCsvSubtitle,
                        onClick = onExportCsv,
                        testTag = "export_csv_button"
                    )
                }
            }

            item { Spacer(Modifier.height(14.dp)) }
        }
    }
}

@Composable
private fun SectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
private fun BackupActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp, horizontal = 4.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.size(44.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private fun sanitizeNum(input: String): String {
    var hasDot = false
    val sb = StringBuilder()
    for (ch in input) {
        if (ch.isDigit()) sb.append(ch)
        else if (ch == '.' && !hasDot) {
            if (sb.isEmpty()) sb.append('0')
            sb.append('.')
            hasDot = true
        }
    }
    return sb.toString().take(8)
}

private fun formatClean(value: Double): String {
    return if (value % 1.0 == 0.0) value.toInt().toString()
    else "%.2f".format(value).trimEnd('0').trimEnd('.')
}
