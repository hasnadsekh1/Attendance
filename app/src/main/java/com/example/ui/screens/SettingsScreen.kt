package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.preferences.AppLanguage
import com.example.domain.DateTimeUtils
import com.example.ui.components.formatEditableNumber
import com.example.ui.i18n.AppStrings
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalAttendanceColors
import com.example.ui.viewmodel.AttendanceUiState
import kotlin.math.abs

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    uiState: AttendanceUiState,
    strings: AppStrings,
    onUpdateHourlyRate: (Double) -> Unit,
    onUpdateStandardHours: (Double) -> Unit,
    onUpdateOvertimeMultiplier: (Double) -> Unit,
    onUpdateCurrency: (String) -> Unit,
    onUpdateProfile: (String, String) -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onClearSelectedMonth: () -> Unit,
    modifier: Modifier = Modifier
) {
    val semantic = LocalAttendanceColors.current
    val settings = uiState.settings

    var rateText by remember { mutableStateOf(formatEditableNumber(settings.hourlyRate)) }
    var hoursText by remember { mutableStateOf(formatEditableNumber(settings.standardDailyHours)) }
    var empName by remember { mutableStateOf(settings.employeeName) }
    var workName by remember { mutableStateOf(settings.workplaceName) }
    var showClearConfirm by remember { mutableStateOf(false) }

    LaunchedEffect(settings.hourlyRate) {
        val parsed = rateText.toDoubleOrNull()
        if (parsed == null || abs(parsed - settings.hourlyRate) > 0.001) {
            rateText = formatEditableNumber(settings.hourlyRate)
        }
    }
    LaunchedEffect(settings.standardDailyHours) {
        val parsed = hoursText.toDoubleOrNull()
        if (parsed == null || abs(parsed - settings.standardDailyHours) > 0.001) {
            hoursText = formatEditableNumber(settings.standardDailyHours)
        }
    }
    LaunchedEffect(settings.employeeName, settings.workplaceName) {
        if (empName != settings.employeeName) empName = settings.employeeName
        if (workName != settings.workplaceName) workName = settings.workplaceName
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Pay Rate & Overtime Rules
        item(key = "pay_rates") {
            SettingsCard(
                icon = Icons.Filled.Payments,
                title = strings.salaryRateSection
            ) {
                // Hourly Rate
                OutlinedTextField(
                    value = rateText,
                    onValueChange = { input ->
                        if (input.matches(Regex("^\\d*\\.?\\d*$"))) {
                            rateText = input
                            input.toDoubleOrNull()?.let { onUpdateHourlyRate(it) }
                        }
                    },
                    label = { Text("${strings.hourlyRate} (${settings.currencySymbol})") },
                    prefix = {
                        Text(
                            text = settings.currencySymbol,
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("hourly_rate_input")
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf(50.0, 100.0, 150.0, 200.0, 300.0).forEach { preset ->
                        val selected = abs(settings.hourlyRate - preset) < 0.01
                        FilterChip(
                            selected = selected,
                            onClick = {
                                rateText = formatEditableNumber(preset)
                                onUpdateHourlyRate(preset)
                            },
                            label = {
                                Text(
                                    text = "${settings.currencySymbol}${preset.toInt()}",
                                    fontFamily = JetBrainsMonoFamily
                                )
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Standard Daily Hours
                OutlinedTextField(
                    value = hoursText,
                    onValueChange = { input ->
                        if (input.matches(Regex("^\\d*\\.?\\d*$"))) {
                            hoursText = input
                            input.toDoubleOrNull()?.let {
                                if (it in 1.0..24.0) onUpdateStandardHours(it)
                            }
                        }
                    },
                    label = { Text(strings.standardDailyHours) },
                    suffix = { Text("h", fontFamily = JetBrainsMonoFamily) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("standard_hours_input")
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf(6.0, 8.0, 9.0, 10.0, 12.0).forEach { hrs ->
                        val selected = abs(settings.standardDailyHours - hrs) < 0.01
                        FilterChip(
                            selected = selected,
                            onClick = {
                                hoursText = formatEditableNumber(hrs)
                                onUpdateStandardHours(hrs)
                            },
                            label = { Text("${hrs.toInt()}h", fontFamily = JetBrainsMonoFamily) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Overtime Multiplier
                Text(
                    text = strings.overtimeMultiplier,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.testTag("ot_multiplier_chips")
                ) {
                    listOf(1.0, 1.25, 1.5, 2.0).forEach { mult ->
                        val selected = abs(settings.overtimeMultiplier - mult) < 0.01
                        FilterChip(
                            selected = selected,
                            onClick = { onUpdateOvertimeMultiplier(mult) },
                            leadingIcon = if (selected) {
                                { Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                            } else null,
                            label = {
                                Text(
                                    text = "${formatEditableNumber(mult)}x",
                                    fontFamily = JetBrainsMonoFamily
                                )
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Currency Symbol
                Text(
                    text = strings.currencyLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("₹" to "₹ INR", "৳" to "৳ BDT", "$" to "$ USD").forEach { (sym, label) ->
                        val selected = settings.currencySymbol == sym
                        FilterChip(
                            selected = selected,
                            onClick = { onUpdateCurrency(sym) },
                            leadingIcon = if (selected) {
                                { Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                            } else null,
                            label = { Text(label) }
                        )
                    }
                }
            }
        }

        // 2. Payslip Profile Card
        item(key = "profile") {
            SettingsCard(
                icon = Icons.Filled.Badge,
                title = strings.profileSection
            ) {
                OutlinedTextField(
                    value = empName,
                    onValueChange = { empName = it },
                    label = { Text(strings.employeeName) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("employee_name_input")
                )
                OutlinedTextField(
                    value = workName,
                    onValueChange = { workName = it },
                    label = { Text(strings.workplaceName) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("workplace_name_input")
                )
                Button(
                    onClick = { onUpdateProfile(empName, workName) },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("save_profile_button")
                ) {
                    Text(strings.saveAction)
                }
            }
        }

        // 3. Language Card
        item(key = "language") {
            SettingsCard(
                icon = Icons.Filled.Language,
                title = strings.languageSection
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    LanguageChoiceChip(
                        title = "বাংলা",
                        subtitle = "Bengali",
                        selected = settings.language == AppLanguage.BN,
                        onClick = { onSelectLanguage(AppLanguage.BN) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("lang_bn_choice")
                    )
                    LanguageChoiceChip(
                        title = "English",
                        subtitle = "ইংরেজি",
                        selected = settings.language == AppLanguage.EN,
                        onClick = { onSelectLanguage(AppLanguage.EN) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("lang_en_choice")
                    )
                }
            }
        }

        // 4. Data Management Card
        item(key = "data_management") {
            SettingsCard(
                icon = Icons.Filled.DeleteForever,
                title = strings.monthlyDataSection,
                iconTint = semantic.rose
            ) {
                val monthLabel = DateTimeUtils.formatMonthLabel(uiState.selectedMonthKey, settings.language)
                OutlinedButton(
                    onClick = { showClearConfirm = true },
                    border = BorderStroke(1.dp, semantic.rose.copy(alpha = 0.55f)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = semantic.rose
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("clear_month_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.DeleteForever,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("${strings.clearMonthData} ($monthLabel)")
                }
            }
        }

        item(key = "settings_bottom_spacer") {
            Spacer(modifier = Modifier.height(14.dp))
        }
    }

    if (showClearConfirm) {
        AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            title = { Text(strings.clearMonthConfirmTitle) },
            text = { Text(strings.clearMonthConfirmBody) },
            confirmButton = {
                Button(
                    onClick = {
                        showClearConfirm = false
                        onClearSelectedMonth()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = semantic.rose,
                        contentColor = Color.White
                    )
                ) {
                    Text(strings.deleteAction)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirm = false }) {
                    Text(strings.cancelAction)
                }
            }
        )
    }
}

@Composable
private fun SettingsCard(
    icon: ImageVector,
    title: String,
    iconTint: Color = MaterialTheme.colorScheme.primary,
    content: @Composable () -> Unit
) {
    val semantic = LocalAttendanceColors.current
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, semantic.cardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            content()
        }
    }
}

@Composable
private fun LanguageChoiceChip(
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer
        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer
                else MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
