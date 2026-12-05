package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BeachAccess
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Login
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Schedule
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
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.ShiftRecord
import com.example.domain.DateTimeUtils
import com.example.ui.i18n.AppStrings
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalAttendanceColors
import com.example.ui.viewmodel.AttendanceUiState

@Composable
fun TodayScreen(
    uiState: AttendanceUiState,
    strings: AppStrings,
    onClockIn: () -> Unit,
    onClockOut: () -> Unit,
    onTogglePaidLeave: () -> Unit,
    onAddManualShift: () -> Unit,
    onEditShift: (ShiftRecord) -> Unit,
    onDeleteShift: (Long) -> Unit,
    onOpenMonthly: () -> Unit,
    modifier: Modifier = Modifier
) {
    val semantic = LocalAttendanceColors.current
    val settings = uiState.settings
    val today = uiState.todaySummary
    val isClockedIn = uiState.isClockedIn

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Live Clock-In / Clock-Out Control Card
        item(key = "clock_card") {
            ClockControlCard(
                uiState = uiState,
                strings = strings,
                onClockIn = onClockIn,
                onClockOut = onClockOut,
                onTogglePaidLeave = onTogglePaidLeave
            )
        }

        // 2. Quick This-Month Ledger Strip
        item(key = "month_strip") {
            Surface(
                onClick = onOpenMonthly,
                shape = RoundedCornerShape(18.dp),
                color = Color.Transparent,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("this_month_quick_card")
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            brush = Brush.horizontalGradient(
                                colors = listOf(semantic.heroStart, semantic.heroEnd)
                            ),
                            shape = RoundedCornerShape(18.dp)
                        )
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color.White.copy(alpha = 0.12f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CalendarMonth,
                                    contentDescription = null,
                                    tint = semantic.emerald,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "${strings.thisMonthQuickLink} • ${
                                        DateTimeUtils.formatMonthLabel(
                                            uiState.currentMonthSummary.monthKey,
                                            settings.language
                                        )
                                    }",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = semantic.heroTextSecondary
                                )
                                Text(
                                    text = DateTimeUtils.formatDurationHm(
                                        uiState.currentMonthSummary.totalWorkedMillis,
                                        settings.language
                                    ),
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontFamily = JetBrainsMonoFamily
                                    ),
                                    color = semantic.heroTextPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = DateTimeUtils.formatCurrency(
                                    uiState.currentMonthSummary.netPayableSalary,
                                    settings.currencySymbol
                                ),
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontFamily = JetBrainsMonoFamily
                                ),
                                color = semantic.emerald,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = strings.monthlyTitle,
                                tint = semantic.heroTextSecondary
                            )
                        }
                    }
                }
            }
        }

        // 3. Today's Shifts Card
        item(key = "today_shifts_header") {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, semantic.cardBorder),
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
                                text = strings.todayShiftsTitle,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant
                            ) {
                                Text(
                                    text = DateTimeUtils.formatDateBadge(uiState.todayDateKey, settings.language),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }

                        TextButton(
                            onClick = onAddManualShift,
                            modifier = Modifier.testTag("add_manual_shift_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Add,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = strings.addManualShift.removePrefix("+ "),
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Paid Leave Banner if marked today
                    AnimatedVisibility(
                        visible = today.hasPaidLeave,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically()
                    ) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = semantic.amberContainer,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 10.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.BeachAccess,
                                        contentDescription = null,
                                        tint = semantic.onAmberContainer,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Column {
                                        Text(
                                            text = strings.paidLeaveFull,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = semantic.onAmberContainer,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "+${
                                                DateTimeUtils.formatCurrency(
                                                    today.leavePay,
                                                    settings.currencySymbol
                                                )
                                            }",
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontFamily = JetBrainsMonoFamily
                                            ),
                                            color = semantic.onAmberContainer
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = onTogglePaidLeave,
                                    modifier = Modifier.testTag("remove_today_leave_icon")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.DeleteOutline,
                                        contentDescription = strings.deleteAction,
                                        tint = semantic.onAmberContainer
                                    )
                                }
                            }
                        }
                    }

                    if (today.shifts.isEmpty() && !today.hasPaidLeave) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 22.dp),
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
                                    imageVector = Icons.Filled.Schedule,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                            Text(
                                text = strings.noShiftsTodayTitle,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = strings.noShiftsTodayHint,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            today.shifts.forEachIndexed { index, shift ->
                                ShiftItemRow(
                                    index = index + 1,
                                    shift = shift,
                                    nowMillis = uiState.nowMillis,
                                    strings = strings,
                                    language = settings.language,
                                    onEdit = { onEditShift(shift) },
                                    onDelete = { onDeleteShift(shift.id) }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    HorizontalDivider(color = semantic.cardBorder)
                    Spacer(modifier = Modifier.height(12.dp))

                    // Totals Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = strings.todayTotalLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = DateTimeUtils.formatDurationHm(
                                        today.totalWorkedMillis,
                                        settings.language
                                    ),
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontFamily = JetBrainsMonoFamily
                                    ),
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                                if (today.overtimeHours > 0.01) {
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = semantic.amberContainer
                                    ) {
                                        Text(
                                            text = "OT ${
                                                DateTimeUtils.formatHoursDecimal(
                                                    today.overtimeHours,
                                                    settings.language
                                                )
                                            }",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = JetBrainsMonoFamily
                                            ),
                                            color = semantic.onAmberContainer,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = strings.todayEarnedLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = DateTimeUtils.formatCurrency(
                                    today.totalDayEarnings,
                                    settings.currencySymbol
                                ),
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontFamily = JetBrainsMonoFamily
                                ),
                                color = semantic.emerald,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // Bottom breathing room
        item(key = "bottom_spacer") {
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun ClockControlCard(
    uiState: AttendanceUiState,
    strings: AppStrings,
    onClockIn: () -> Unit,
    onClockOut: () -> Unit,
    onTogglePaidLeave: () -> Unit
) {
    val semantic = LocalAttendanceColors.current
    val isClockedIn = uiState.isClockedIn
    val hasPaidLeave = uiState.todaySummary.hasPaidLeave

    val bannerBg by animateColorAsState(
        targetValue = if (isClockedIn) semantic.emeraldContainer else MaterialTheme.colorScheme.surfaceVariant,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "status_bg"
    )
    val bannerFg by animateColorAsState(
        targetValue = if (isClockedIn) semantic.onEmeraldContainer else MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "status_fg"
    )

    val pulseAlpha = if (isClockedIn) {
        val infinite = rememberInfiniteTransition(label = "live_pulse")
        infinite.animateFloat(
            initialValue = 0.35f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(800),
                repeatMode = RepeatMode.Reverse
            ),
            label = "dot_alpha"
        ).value
    } else 1f

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, semantic.cardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Status Banner + Live Elapsed Timer
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(bannerBg)
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .alpha(pulseAlpha)
                                .clip(CircleShape)
                                .background(if (isClockedIn) semantic.emerald else MaterialTheme.colorScheme.outline)
                        )
                        Text(
                            text = if (isClockedIn) strings.statusOnDuty else strings.statusOffDuty,
                            style = MaterialTheme.typography.titleMedium,
                            color = bannerFg,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    AnimatedVisibility(
                        visible = isClockedIn,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically()
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = DateTimeUtils.formatDurationHms(uiState.activeElapsedMillis),
                                style = MaterialTheme.typography.displaySmall.copy(
                                    fontFamily = JetBrainsMonoFamily,
                                    fontSize = 34.sp
                                ),
                                color = semantic.emerald,
                                fontWeight = FontWeight.Bold
                            )
                            uiState.activeShift?.let { shift ->
                                Text(
                                    text = "${strings.startTimeLabel}: ${DateTimeUtils.formatTime(shift.clockInMillis)}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = bannerFg.copy(alpha = 0.85f)
                                )
                            }
                        }
                    }
                }
            }

            // Clock In / Clock Out Dual Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = onClockIn,
                    enabled = !isClockedIn,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = semantic.emerald,
                        contentColor = Color.White,
                        disabledContainerColor = semantic.emerald.copy(alpha = 0.30f),
                        disabledContentColor = Color.White.copy(alpha = 0.7f)
                    ),
                    contentPadding = PaddingValues(vertical = 15.dp, horizontal = 12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp)
                        .testTag("clock_in_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Login,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = strings.clockIn,
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Button(
                    onClick = onClockOut,
                    enabled = isClockedIn,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = semantic.rose,
                        contentColor = Color.White,
                        disabledContainerColor = semantic.rose.copy(alpha = 0.28f),
                        disabledContentColor = Color.White.copy(alpha = 0.7f)
                    ),
                    contentPadding = PaddingValues(vertical = 15.dp, horizontal = 12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp)
                        .testTag("clock_out_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Logout,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = strings.clockOut,
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Paid Leave Quick Toggle Button
            OutlinedButton(
                onClick = onTogglePaidLeave,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(
                    width = 1.dp,
                    color = semantic.amber.copy(alpha = if (hasPaidLeave) 0.75f else 0.4f)
                ),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = semantic.amberContainer.copy(alpha = if (hasPaidLeave) 0.85f else 0.55f),
                    contentColor = semantic.onAmberContainer
                ),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("paid_leave_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.BeachAccess,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (hasPaidLeave) strings.removePaidLeaveToday else strings.addPaidLeaveToday,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun ShiftItemRow(
    index: Int,
    shift: ShiftRecord,
    nowMillis: Long,
    strings: AppStrings,
    language: com.example.data.preferences.AppLanguage,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val semantic = LocalAttendanceColors.current
    val durationText = DateTimeUtils.formatDurationHm(shift.durationMillis(nowMillis), language)
    val startText = DateTimeUtils.formatTime(shift.clockInMillis)
    val endText = shift.clockOutMillis?.let { DateTimeUtils.formatTime(it) } ?: strings.liveBadge

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (shift.isActive) semantic.emeraldContainer.copy(alpha = 0.55f)
        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
        border = BorderStroke(
            width = 1.dp,
            color = if (shift.isActive) semantic.emerald.copy(alpha = 0.4f) else Color.Transparent
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, top = 8.dp, bottom = 8.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(
                            if (shift.isActive) semantic.emerald
                            else MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "#$index",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                        color = if (shift.isActive) Color.White else MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "$startText → $endText",
                            style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFamily),
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (shift.isActive) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = semantic.emerald
                            ) {
                                Text(
                                    text = strings.liveBadge,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                )
                            }
                        }
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = durationText,
                            style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFamily),
                            color = if (shift.isActive) semantic.emerald else MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                        if (shift.note.isNotBlank()) {
                            Text(
                                text = "• ${shift.note}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                if (!shift.isActive) {
                    IconButton(
                        onClick = onEdit,
                        modifier = Modifier.testTag("edit_shift_${shift.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Edit,
                            contentDescription = strings.editAction,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.testTag("delete_shift_${shift.id}")
                ) {
                    Icon(
                        imageVector = Icons.Filled.DeleteOutline,
                        contentDescription = strings.deleteAction,
                        tint = semantic.rose,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
        }
    }
}
