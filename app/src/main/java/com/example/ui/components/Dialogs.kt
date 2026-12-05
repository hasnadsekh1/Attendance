package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.BeachAccess
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.ShiftRecord
import com.example.data.preferences.AppLanguage
import com.example.domain.DateTimeUtils
import com.example.ui.i18n.AppStrings
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalAttendanceColors
import java.util.Calendar
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShiftEditorDialog(
    strings: AppStrings,
    language: AppLanguage,
    initialDateKey: String,
    editingShift: ShiftRecord?,
    onDismiss: () -> Unit,
    onSaveShift: (dateKey: String, startH: Int, startM: Int, endH: Int, endM: Int, note: String) -> Boolean,
    onAddPaidLeave: ((dateKey: String, note: String) -> Unit)? = null
) {
    val semantic = LocalAttendanceColors.current
    val initialStart = remember(editingShift) {
        if (editingShift != null) DateTimeUtils.extractHourMinute(editingShift.clockInMillis)
        else 9 to 0
    }
    val initialEnd = remember(editingShift) {
        if (editingShift?.clockOutMillis != null) DateTimeUtils.extractHourMinute(editingShift.clockOutMillis)
        else 17 to 0
    }

    var dateKey by remember(initialDateKey, editingShift) {
        mutableStateOf(editingShift?.dateKey ?: initialDateKey)
    }
    var startHour by remember(initialStart) { mutableIntStateOf(initialStart.first) }
    var startMinute by remember(initialStart) { mutableIntStateOf(initialStart.second) }
    var endHour by remember(initialEnd) { mutableIntStateOf(initialEnd.first) }
    var endMinute by remember(initialEnd) { mutableIntStateOf(initialEnd.second) }
    var note by remember(editingShift) { mutableStateOf(editingShift?.note ?: "") }
    var pickingStart by remember { mutableStateOf(false) }
    var pickingEnd by remember { mutableStateOf(false) }

    fun shiftDate(deltaDays: Int) {
        val cal = Calendar.getInstance().apply {
            timeInMillis = DateTimeUtils.dateKeyToStartMillis(dateKey)
            add(Calendar.DAY_OF_MONTH, deltaDays)
        }
        dateKey = DateTimeUtils.toDateKey(cal.timeInMillis)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (editingShift == null) strings.dialogAddShiftTitle else strings.dialogEditShiftTitle,
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Date Selector Row (editable when adding new entry)
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        if (editingShift == null) {
                            IconButton(
                                onClick = { shiftDate(-1) },
                                modifier = Modifier.testTag("dialog_prev_date_button")
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                    contentDescription = strings.dateLabel
                                )
                            }
                        } else {
                            Spacer(modifier = Modifier.width(8.dp))
                        }
                        Text(
                            text = DateTimeUtils.formatDateBadge(dateKey, language),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        if (editingShift == null) {
                            IconButton(
                                onClick = { shiftDate(1) },
                                modifier = Modifier.testTag("dialog_next_date_button")
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = strings.dateLabel
                                )
                            }
                        } else {
                            Spacer(modifier = Modifier.width(8.dp))
                        }
                    }
                }

                // Time Selectors Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TimeBoxButton(
                        label = strings.startTimeLabel,
                        timeText = formatHourMinute12h(startHour, startMinute),
                        onClick = { pickingStart = true },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("start_time_picker_button")
                    )
                    TimeBoxButton(
                        label = strings.endTimeLabel,
                        timeText = formatHourMinute12h(endHour, endMinute),
                        onClick = { pickingEnd = true },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("end_time_picker_button")
                    )
                }

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text(strings.noteOptionalLabel) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("shift_note_input")
                )

                if (editingShift == null && onAddPaidLeave != null) {
                    OutlinedButton(
                        onClick = {
                            onAddPaidLeave(dateKey, note)
                            onDismiss()
                        },
                        border = BorderStroke(1.dp, semantic.amber.copy(alpha = 0.5f)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = semantic.amberContainer.copy(alpha = 0.45f),
                            contentColor = semantic.onAmberContainer
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("dialog_paid_leave_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.BeachAccess,
                            contentDescription = null
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = strings.markPaidLeaveDate,
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val saved = onSaveShift(dateKey, startHour, startMinute, endHour, endMinute, note)
                    if (saved) onDismiss()
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.testTag("dialog_save_shift_button")
            ) {
                Text(strings.saveAction)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("dialog_cancel_shift_button")
            ) {
                Text(strings.cancelAction)
            }
        }
    )

    if (pickingStart) {
        val state = rememberTimePickerState(initialHour = startHour, initialMinute = startMinute, is24Hour = false)
        AlertDialog(
            onDismissRequest = { pickingStart = false },
            title = { Text(strings.startTimeLabel) },
            text = { TimePicker(state = state) },
            confirmButton = {
                FilledTonalButton(onClick = {
                    startHour = state.hour
                    startMinute = state.minute
                    pickingStart = false
                }) { Text(strings.confirmAction) }
            },
            dismissButton = {
                TextButton(onClick = { pickingStart = false }) { Text(strings.cancelAction) }
            }
        )
    }

    if (pickingEnd) {
        val state = rememberTimePickerState(initialHour = endHour, initialMinute = endMinute, is24Hour = false)
        AlertDialog(
            onDismissRequest = { pickingEnd = false },
            title = { Text(strings.endTimeLabel) },
            text = { TimePicker(state = state) },
            confirmButton = {
                FilledTonalButton(onClick = {
                    endHour = state.hour
                    endMinute = state.minute
                    pickingEnd = false
                }) { Text(strings.confirmAction) }
            },
            dismissButton = {
                TextButton(onClick = { pickingEnd = false }) { Text(strings.cancelAction) }
            }
        )
    }
}

@Composable
private fun TimeBoxButton(
    label: String,
    timeText: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        color = MaterialTheme.colorScheme.surface,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.AccessTime,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.height(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = timeText,
                    style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFamily),
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun MonthlyAdjustmentsDialog(
    strings: AppStrings,
    currencySymbol: String,
    initialAdvance: Double,
    initialBonus: Double,
    onDismiss: () -> Unit,
    onSave: (advance: Double, bonus: Double) -> Unit
) {
    var advanceText by remember(initialAdvance) {
        mutableStateOf(if (initialAdvance == 0.0) "" else formatEditableNumber(initialAdvance))
    }
    var bonusText by remember(initialBonus) {
        mutableStateOf(if (initialBonus == 0.0) "" else formatEditableNumber(initialBonus))
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.adjustmentsDialogTitle, style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = advanceText,
                    onValueChange = { if (it.matches(Regex("^\\d*\\.?\\d*$"))) advanceText = it },
                    label = { Text("${strings.advanceInputLabel} ($currencySymbol)") },
                    prefix = { Text(currencySymbol) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("advance_amount_input")
                )
                OutlinedTextField(
                    value = bonusText,
                    onValueChange = { if (it.matches(Regex("^\\d*\\.?\\d*$"))) bonusText = it },
                    label = { Text("${strings.bonusInputLabel} ($currencySymbol)") },
                    prefix = { Text(currencySymbol) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("bonus_amount_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val adv = advanceText.toDoubleOrNull() ?: 0.0
                    val bon = bonusText.toDoubleOrNull() ?: 0.0
                    onSave(adv, bon)
                    onDismiss()
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.testTag("save_adjustments_button")
            ) {
                Text(strings.saveAction)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.cancelAction)
            }
        }
    )
}

private fun formatHourMinute12h(hour24: Int, minute: Int): String {
    val amPm = if (hour24 < 12) "AM" else "PM"
    val h12 = when (val mod = hour24 % 12) {
        0 -> 12
        else -> mod
    }
    return String.format(Locale.US, "%02d:%02d %s", h12, minute, amPm)
}

fun formatEditableNumber(value: Double): String {
    return if (value == value.toLong().toDouble()) value.toLong().toString()
    else String.format(Locale.US, "%.2f", value)
}
