package com.example.ui.screens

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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.FinanceCategory
import com.example.data.model.FinanceEntryEntity
import com.example.data.model.WorkerSettings
import com.example.ui.theme.CoralLivingLight
import com.example.ui.theme.MonoFontFamily
import com.example.ui.viewmodel.MonthlySummary
import com.example.util.AppStrings
import com.example.util.CalendarUtils

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CashflowScreen(
    monthSummary: MonthlySummary,
    settings: WorkerSettings,
    strings: AppStrings,
    onPrevMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onAddEntry: (FinanceEntryEntity) -> Unit,
    onDeleteEntry: (Long) -> Unit
) {
    var sheetCategory by remember { mutableStateOf<FinanceCategory?>(null) }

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
                        text = strings.cashflowTitle,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = strings.cashflowMonthlySubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Month Switcher
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onPrevMonth,
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Previous month")
                        }
                        Text(
                            text = "${CalendarUtils.monthName(monthSummary.yearMonth.month, settings.language)} ${monthSummary.yearMonth.year}",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        IconButton(
                            onClick = onNextMonth,
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Next month")
                        }
                    }
                }
            }

            // Premium Cashflow Hero Balance Card
            item {
                CashflowHeroCard(
                    summary = monthSummary,
                    settings = settings,
                    strings = strings
                )
            }

            // Quick Action Buttons: Add Sent Home vs Add Living Expense
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { sheetCategory = FinanceCategory.SENT_HOME },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.tertiary
                        ),
                        shape = RoundedCornerShape(16.dp),
                        contentPadding = PaddingValues(vertical = 14.dp, horizontal = 10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("add_sent_home_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = strings.addSentHome,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Button(
                        onClick = { sheetCategory = FinanceCategory.LIVING_SELF },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CoralLivingLight
                        ),
                        shape = RoundedCornerShape(16.dp),
                        contentPadding = PaddingValues(vertical = 14.dp, horizontal = 10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("add_living_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Restaurant,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = strings.addLivingExpense,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            if (monthSummary.financeEntries.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.AccountBalanceWallet,
                                contentDescription = null,
                                modifier = Modifier.size(42.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = strings.noCashflowYet,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                items(monthSummary.financeEntries, key = { it.id }) { entry ->
                    FinanceEntryRow(
                        entry = entry,
                        settings = settings,
                        strings = strings,
                        onDelete = { onDeleteEntry(entry.id) }
                    )
                }
            }

            item { Spacer(Modifier.height(12.dp)) }
        }
    }

    val activeCat = sheetCategory
    if (activeCat != null) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        var amountText by remember(activeCat) { mutableStateOf("") }
        var noteText by remember(activeCat) { mutableStateOf("") }

        val ym = monthSummary.yearMonth
        val today = CalendarUtils.todayKey()
        val defaultDate = if (today.startsWith(ym.prefix())) today else "%04d-%02d-01".format(ym.year, ym.month)

        ModalBottomSheet(
            onDismissRequest = { sheetCategory = null },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .navigationBarsPadding()
                    .imePadding()
            ) {
                Text(
                    text = if (activeCat == FinanceCategory.SENT_HOME) strings.sentHomeLabel else strings.livingKeptLabel,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (activeCat == FinanceCategory.SENT_HOME) MaterialTheme.colorScheme.tertiary else CoralLivingLight
                )
                Text(
                    text = "${CalendarUtils.monthName(ym.month, settings.language)} ${ym.year}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(Modifier.height(14.dp))

                // Quick Euro Amount Presets
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val presets = if (activeCat == FinanceCategory.SENT_HOME) {
                        listOf(100, 200, 300, 500, 800, 1000)
                    } else {
                        listOf(50, 100, 150, 250, 350, 500)
                    }
                    presets.forEach { preset ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { amountText = preset.toString() }
                        ) {
                            Text(
                                text = "${settings.currencySymbol}$preset",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))

                OutlinedTextField(
                    value = amountText,
                    onValueChange = { raw ->
                        var dot = false
                        amountText = raw.filter { c ->
                            if (c.isDigit()) true
                            else if (c == '.' && !dot) {
                                dot = true; true
                            } else false
                        }.take(9)
                    },
                    label = { Text("${strings.amountLabel} (${settings.currencySymbol})") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("finance_amount_input")
                )

                Spacer(Modifier.height(10.dp))

                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    label = { Text(strings.noteLabel) },
                    placeholder = {
                        Text(
                            if (activeCat == FinanceCategory.SENT_HOME) strings.financeNoteHintSent
                            else strings.financeNoteHintLiving
                        )
                    },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("finance_note_input")
                )

                Spacer(Modifier.height(18.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { sheetCategory = null },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                    ) {
                        Text(strings.cancel)
                    }
                    Button(
                        enabled = (amountText.toDoubleOrNull() ?: 0.0) > 0.0,
                        onClick = {
                            val amt = amountText.toDoubleOrNull() ?: 0.0
                            if (amt > 0.0) {
                                onAddEntry(
                                    FinanceEntryEntity(
                                        yearMonthKey = "%04d-%02d".format(ym.year, ym.month),
                                        dateKey = defaultDate,
                                        category = activeCat.code,
                                        amount = amt,
                                        note = noteText.trim()
                                    )
                                )
                                sheetCategory = null
                            }
                        },
                        modifier = Modifier
                            .weight(1.5f)
                            .height(50.dp)
                            .testTag("save_finance_button")
                    ) {
                        Text(strings.saveEntry, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(Modifier.height(20.dp))
            }
        }
    }
}

@Composable
private fun CashflowHeroCard(
    summary: MonthlySummary,
    settings: WorkerSettings,
    strings: AppStrings
) {
    val gradient = Brush.linearGradient(
        colors = listOf(
            Color(0xFF0A1F33),
            Color(0xFF0E3446),
            Color(0xFF0B3F34)
        )
    )
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = Color.Transparent,
        border = BorderStroke(1.dp, Color(0xFF60A5FA).copy(alpha = 0.35f)),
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
                                Color(0xFF60A5FA).copy(alpha = 0.18f),
                                Color.Transparent
                            ),
                            center = Offset(size.width * 0.85f, size.height * 0.18f),
                            radius = size.width * 0.52f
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
                        text = strings.netBalanceLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = Color(0xFF9AF5CE)
                    )
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color.White.copy(alpha = 0.12f)
                    ) {
                        Text(
                            text = "${strings.earnedLabel}: ${CalendarUtils.formatMoney(summary.totalIncome, settings.currencySymbol)}",
                            style = MaterialTheme.typography.labelMedium.copy(fontFamily = MonoFontFamily),
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                Spacer(Modifier.height(6.dp))

                Text(
                    text = CalendarUtils.formatMoney(summary.netBalance, settings.currencySymbol),
                    style = MaterialTheme.typography.displaySmall.copy(
                        fontFamily = MonoFontFamily,
                        letterSpacing = (-1).sp
                    ),
                    fontWeight = FontWeight.Bold,
                    color = if (summary.netBalance >= 0) Color.White else Color(0xFFFCA5A5)
                )

                if (settings.bdtExchangeRate > 0.0 && settings.currencyCode != "BDT") {
                    Text(
                        text = "≈ ${CalendarUtils.formatMoney(summary.netBalance * settings.bdtExchangeRate, "৳")}",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color(0xFF9AF5CE)
                    )
                }

                // Proportion Allocation Bar
                val totalBasis = maxOf(summary.totalIncome, summary.sentHomeTotal + summary.livingKeptTotal, 1.0)
                val sentRatio = (summary.sentHomeTotal / totalBasis).toFloat().coerceIn(0f, 1f)
                val livingRatio = (summary.livingKeptTotal / totalBasis).toFloat().coerceIn(0f, 1f - sentRatio)
                val netRatio = (1f - sentRatio - livingRatio).coerceAtLeast(0f)

                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.12f)),
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    if (sentRatio > 0.01f) {
                        Box(
                            modifier = Modifier
                                .weight(sentRatio)
                                .height(8.dp)
                                .background(Color(0xFF60A5FA))
                        )
                    }
                    if (livingRatio > 0.01f) {
                        Box(
                            modifier = Modifier
                                .weight(livingRatio)
                                .height(8.dp)
                                .background(Color(0xFFFB923C))
                        )
                    }
                    if (netRatio > 0.01f) {
                        Box(
                            modifier = Modifier
                                .weight(netRatio)
                                .height(8.dp)
                                .background(Color(0xFF34D399))
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFF3B82F6).copy(alpha = 0.18f),
                        border = BorderStroke(1.dp, Color(0xFF60A5FA).copy(alpha = 0.35f)),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = strings.sentHomeLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = Color(0xFFBFDBFE)
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = CalendarUtils.formatMoney(summary.sentHomeTotal, settings.currencySymbol),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            if (settings.bdtExchangeRate > 0.0 && settings.currencyCode != "BDT") {
                                Text(
                                    text = "≈ ${CalendarUtils.formatCompactMoney(summary.sentHomeTotal * settings.bdtExchangeRate, "৳")}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFBFDBFE)
                                )
                            }
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFFF97316).copy(alpha = 0.18f),
                        border = BorderStroke(1.dp, Color(0xFFFB923C).copy(alpha = 0.35f)),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = strings.livingKeptLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = Color(0xFFFED7AA)
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = CalendarUtils.formatMoney(summary.livingKeptTotal, settings.currencySymbol),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FinanceEntryRow(
    entry: FinanceEntryEntity,
    settings: WorkerSettings,
    strings: AppStrings,
    onDelete: () -> Unit
) {
    val isSent = entry.financeCategory == FinanceCategory.SENT_HOME
    val accentColor = if (isSent) MaterialTheme.colorScheme.tertiary else CoralLivingLight

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = accentColor.copy(alpha = 0.14f),
                modifier = Modifier.size(42.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (isSent) Icons.Default.Home else Icons.Default.Restaurant,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isSent) strings.sentHomeLabel else strings.livingKeptLabel,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                val sub = buildString {
                    append(CalendarUtils.formatReadableDate(entry.dateKey, settings.language))
                    if (entry.note.isNotBlank()) {
                        append(" • ")
                        append(entry.note)
                    }
                }
                Text(
                    text = sub,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Text(
                text = CalendarUtils.formatMoney(entry.amount, settings.currencySymbol),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = accentColor
            )

            IconButton(
                onClick = onDelete,
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Icon(
                    imageVector = Icons.Default.DeleteOutline,
                    contentDescription = strings.deleteLog,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
