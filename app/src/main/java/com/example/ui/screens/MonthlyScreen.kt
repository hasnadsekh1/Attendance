package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BeachAccess
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.ShiftRecord
import com.example.domain.DateTimeUtils
import com.example.domain.DaySummary
import com.example.ui.i18n.AppStrings
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalAttendanceColors
import com.example.ui.viewmodel.AttendanceUiState

@Composable
fun MonthlyScreen(
    uiState: AttendanceUiState,
    strings: AppStrings,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onResetCurrentMonth: () -> Unit,
    onOpenAdjustments: () -> Unit,
    onSavePdf: () -> Unit,
    onSharePdf: () -> Unit,
    onAddMonthEntry: () -> Unit,
    onEditShift: (ShiftRecord) -> Unit,
    onDeleteShift: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val semantic = LocalAttendanceColors.current
    val settings = uiState.settings
    val summary = uiState.selectedMonthSummary
    val monthLabel = DateTimeUtils.formatMonthLabel(summary.monthKey, settings.language)

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Month Picker Header Bar
        item(key = "month_picker") {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, semantic.cardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(
                        onClick = onPreviousMonth,
                        modifier = Modifier.testTag("prev_month_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            contentDescription = "Previous month"
                        )
                    }

                    TextButton(
                        onClick = onResetCurrentMonth,
                        modifier = Modifier.testTag("month_label_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CalendarMonth,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = monthLabel,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    IconButton(
                        onClick = onNextMonth,
                        modifier = Modifier.testTag("next_month_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = "Next month"
                        )
                    }
                }
            }
        }

        // 2. Hero Net Payable Salary Card with PDF Export Actions
        item(key = "hero_salary_card") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(semantic.heroStart, semantic.heroEnd)
                        )
                    )
                    .drawBehind {
                        // Subtle geometric ledger lines
                        val lineColor = Color.White.copy(alpha = 0.04f)
                        drawCircle(
                            color = Color(0xFF10B981).copy(alpha = 0.14f),
                            radius = size.minDimension * 0.55f,
                            center = Offset(size.width * 0.92f, size.height * 0.12f)
                        )
                        drawLine(
                            color = lineColor,
                            start = Offset(0f, size.height * 0.62f),
                            end = Offset(size.width, size.height * 0.62f),
                            strokeWidth = 1.dp.toPx()
                        )
                    }
                    .padding(18.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = strings.netPayable,
                                style = MaterialTheme.typography.labelLarge,
                                color = semantic.heroTextSecondary
                            )
                            Text(
                                text = DateTimeUtils.formatCurrency(
                                    summary.netPayableSalary,
                                    settings.currencySymbol
                                ),
                                style = MaterialTheme.typography.displaySmall.copy(
                                    fontFamily = JetBrainsMonoFamily,
                                    fontSize = 34.sp
                                ),
                                color = semantic.heroTextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Surface(
                            onClick = onOpenAdjustments,
                            shape = RoundedCornerShape(12.dp),
                            color = Color.White.copy(alpha = 0.12f),
                            modifier = Modifier.testTag("edit_adjustments_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Tune,
                                    contentDescription = strings.editAdjustments,
                                    tint = semantic.heroTextPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = strings.editAdjustments,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = semantic.heroTextPrimary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }

                    // Rate & Gross micro-summary
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${strings.grossSalary}: ${
                                DateTimeUtils.formatCurrency(summary.grossSalary, settings.currencySymbol)
                            }",
                            style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFamily),
                            color = semantic.emerald
                        )
                        if (summary.advanceAmount > 0.0) {
                            Text(
                                text = "${strings.advanceDeduction}: -${
                                    DateTimeUtils.formatCurrency(summary.advanceAmount, settings.currencySymbol)
                                }",
                                style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFamily),
                                color = semantic.rose
                            )
                        }
                    }

                    // PDF Export Buttons Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onSavePdf,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = semantic.emerald,
                                contentColor = Color.White
                            ),
                            contentPadding = PaddingValues(vertical = 12.dp, horizontal = 12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("save_pdf_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PictureAsPdf,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = strings.savePdf,
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        OutlinedButton(
                            onClick = onSharePdf,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f)),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = Color.White.copy(alpha = 0.08f),
                                contentColor = Color.White
                            ),
                            contentPadding = PaddingValues(vertical = 12.dp, horizontal = 12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("share_pdf_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Share,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = strings.sharePdf,
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // 3. 2x2 Key Metrics Grid
        item(key = "metrics_grid") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricTile(
                        icon = Icons.Filled.Schedule,
                        accent = MaterialTheme.colorScheme.primary,
                        label = strings.totalWorkedHours,
                        value = DateTimeUtils.formatDurationHm(summary.totalWorkedMillis, settings.language),
                        subValue = "${strings.regularHoursLabel}: ${
                            DateTimeUtils.formatHoursDecimal(summary.totalRegularHours, settings.language)
                        }",
                        modifier = Modifier.weight(1f)
                    )
                    MetricTile(
                        icon = Icons.Filled.EventAvailable,
                        accent = semantic.emerald,
                        label = strings.daysWorked,
                        value = "${summary.daysWorked}",
                        subValue = "${summary.totalShiftsCount} ${strings.shiftNumberPrefix}",
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricTile(
                        icon = Icons.Filled.TrendingUp,
                        accent = semantic.amber,
                        label = strings.overtimePay,
                        value = DateTimeUtils.formatCurrency(summary.overtimePay, settings.currencySymbol),
                        subValue = DateTimeUtils.formatHoursDecimal(summary.totalOvertimeHours, settings.language),
                        modifier = Modifier.weight(1f)
                    )
                    MetricTile(
                        icon = Icons.Filled.BeachAccess,
                        accent = semantic.amber,
                        label = strings.paidLeaveDays,
                        value = "${summary.paidLeaveDays}",
                        subValue = DateTimeUtils.formatCurrency(summary.paidLeavePay, settings.currencySymbol),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // 4. Detailed Salary Ledger Breakdown Card
        item(key = "salary_breakdown") {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, semantic.cardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    LedgerRow(
                        label = strings.regularPay,
                        amount = DateTimeUtils.formatCurrency(summary.regularPay, settings.currencySymbol)
                    )
                    LedgerRow(
                        label = strings.overtimePay,
                        amount = DateTimeUtils.formatCurrency(summary.overtimePay, settings.currencySymbol),
                        amountColor = if (summary.overtimePay > 0) semantic.amber else MaterialTheme.colorScheme.onSurface
                    )
                    LedgerRow(
                        label = strings.paidLeavePay,
                        amount = DateTimeUtils.formatCurrency(summary.paidLeavePay, settings.currencySymbol)
                    )
                    if (summary.bonusAmount > 0.0) {
                        LedgerRow(
                            label = strings.bonusAllowance,
                            amount = "+${DateTimeUtils.formatCurrency(summary.bonusAmount, settings.currencySymbol)}",
                            amountColor = semantic.emerald
                        )
                    }
                    if (summary.advanceAmount > 0.0) {
                        LedgerRow(
                            label = strings.advanceDeduction,
                            amount = "-${DateTimeUtils.formatCurrency(summary.advanceAmount, settings.currencySymbol)}",
                            amountColor = semantic.rose
                        )
                    }
                    HorizontalDivider(color = semantic.cardBorder)
                    LedgerRow(
                        label = strings.netPayable,
                        amount = DateTimeUtils.formatCurrency(summary.netPayableSalary, settings.currencySymbol),
                        amountColor = semantic.emerald,
                        bold = true
                    )
                }
            }
        }

        // 5. Daily Attendance Log Header
        item(key = "log_header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = strings.dailyAttendanceLog,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                TextButton(
                    onClick = onAddMonthEntry,
                    modifier = Modifier.testTag("add_month_entry_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = strings.addShiftForMonth.removePrefix("+ "),
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }

        // 6. Daily History Cards or Empty State
        if (summary.days.isEmpty()) {
            item(key = "empty_month") {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, semantic.cardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 28.dp, horizontal = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceVariant),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CalendarMonth,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Text(
                            text = strings.noRecordsMonth,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = strings.noRecordsMonthHint,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(items = summary.days, key = { it.dateKey }) { day ->
                MonthlyDayCard(
                    day = day,
                    nowMillis = uiState.nowMillis,
                    currencySymbol = settings.currencySymbol,
                    language = settings.language,
                    strings = strings,
                    onEditShift = onEditShift,
                    onDeleteShift = onDeleteShift
                )
            }
        }

        item(key = "bottom_space") {
            Spacer(modifier = Modifier.height(14.dp))
        }
    }
}

@Composable
private fun MetricTile(
    icon: ImageVector,
    accent: Color,
    label: String,
    value: String,
    subValue: String,
    modifier: Modifier = Modifier
) {
    val semantic = LocalAttendanceColors.current
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, semantic.cardBorder),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(accent.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(fontFamily = JetBrainsMonoFamily),
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subValue,
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun LedgerRow(
    label: String,
    amount: String,
    amountColor: Color = MaterialTheme.colorScheme.onSurface,
    bold: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = if (bold) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
            color = if (bold) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = amount,
            style = (if (bold) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium).copy(
                fontFamily = JetBrainsMonoFamily
            ),
            fontWeight = if (bold) FontWeight.Bold else FontWeight.SemiBold,
            color = amountColor
        )
    }
}

@Composable
private fun MonthlyDayCard(
    day: DaySummary,
    nowMillis: Long,
    currencySymbol: String,
    language: com.example.data.preferences.AppLanguage,
    strings: AppStrings,
    onEditShift: (ShiftRecord) -> Unit,
    onDeleteShift: (Long) -> Unit
) {
    val semantic = LocalAttendanceColors.current
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, semantic.cardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = DateTimeUtils.formatShortDayDate(day.dateKey, language),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    if (day.overtimeHours > 0.01) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = semantic.amberContainer
                        ) {
                            Text(
                                text = "OT",
                                style = MaterialTheme.typography.labelSmall,
                                color = semantic.onAmberContainer,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    if (day.hasPaidLeave) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = semantic.amberContainer
                        ) {
                            Text(
                                text = strings.paidLeaveShort,
                                style = MaterialTheme.typography.labelSmall,
                                color = semantic.onAmberContainer,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = DateTimeUtils.formatCurrency(day.totalDayEarnings, currencySymbol),
                        style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFamily),
                        color = semantic.emerald,
                        fontWeight = FontWeight.Bold
                    )
                    if (day.totalWorkedMillis > 0L) {
                        Text(
                            text = DateTimeUtils.formatDurationHm(day.totalWorkedMillis, language),
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Paid leave row if present
            day.paidLeaveRecord?.let { leave ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(semantic.amberContainer.copy(alpha = 0.45f))
                        .padding(start = 10.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = buildString {
                            append(strings.paidLeaveFull)
                            if (leave.note.isNotBlank()) append(" • ${leave.note}")
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = semantic.onAmberContainer,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = { onDeleteShift(leave.id) }) {
                        Icon(
                            imageVector = Icons.Filled.DeleteOutline,
                            contentDescription = strings.deleteAction,
                            tint = semantic.onAmberContainer,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // Shifts list for this day
            day.shifts.forEach { shift ->
                val startStr = DateTimeUtils.formatTime(shift.clockInMillis)
                val endStr = shift.clockOutMillis?.let { DateTimeUtils.formatTime(it) } ?: strings.liveBadge
                val durStr = DateTimeUtils.formatDurationHm(shift.durationMillis(nowMillis), language)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                        .padding(start = 10.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "$startStr → $endStr  ($durStr)",
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFamily),
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (shift.note.isNotBlank()) {
                            Text(
                                text = shift.note,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (!shift.isActive) {
                            IconButton(onClick = { onEditShift(shift) }) {
                                Icon(
                                    imageVector = Icons.Filled.Edit,
                                    contentDescription = strings.editAction,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                        }
                        IconButton(onClick = { onDeleteShift(shift.id) }) {
                            Icon(
                                imageVector = Icons.Filled.DeleteOutline,
                                contentDescription = strings.deleteAction,
                                tint = semantic.rose,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
