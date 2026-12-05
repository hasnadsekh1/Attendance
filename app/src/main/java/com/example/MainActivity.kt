package com.example

import android.content.Intent
import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTimeFilled
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.AppDatabase
import com.example.data.local.ShiftRecord
import com.example.data.preferences.SettingsRepository
import com.example.data.repository.AttendanceRepository
import com.example.domain.DateTimeUtils
import com.example.domain.PayslipPdfExporter
import com.example.ui.components.MonthlyAdjustmentsDialog
import com.example.ui.components.ShiftEditorDialog
import com.example.ui.i18n.AppStrings
import com.example.ui.screens.MonthlyScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.TodayScreen
import com.example.ui.theme.AttendanceProTheme
import com.example.ui.theme.LocalAttendanceColors
import com.example.ui.viewmodel.AttendanceViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private enum class AppTab(
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    TODAY(Icons.Filled.AccessTimeFilled, Icons.Outlined.AccessTime, "nav_tab_today"),
    MONTHLY(Icons.Filled.CalendarMonth, Icons.Outlined.CalendarMonth, "nav_tab_monthly"),
    SETTINGS(Icons.Filled.Settings, Icons.Outlined.Settings, "nav_tab_settings")
}

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        )

        val db = AppDatabase.getInstance(applicationContext)
        val attendanceRepository = AttendanceRepository(db.attendanceDao())
        val settingsRepository = SettingsRepository(applicationContext)
        val factory = AttendanceViewModel.Factory(attendanceRepository, settingsRepository)

        setContent {
            val viewModel: AttendanceViewModel = viewModel(factory = factory)
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            AttendanceProTheme(language = uiState.settings.language) {
                AttendanceProApp(
                    viewModel = viewModel
                )
            }
        }
    }
}

@Composable
private fun AttendanceProApp(
    viewModel: AttendanceViewModel
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val strings = remember(uiState.settings.language) {
        AppStrings.forLanguage(uiState.settings.language)
    }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var currentTab by rememberSaveable { mutableStateOf(AppTab.TODAY) }
    var showShiftDialog by remember { mutableStateOf(false) }
    var dialogInitialDateKey by remember { mutableStateOf(uiState.todayDateKey) }
    var editingShift by remember { mutableStateOf<ShiftRecord?>(null) }
    var showAdjustmentsDialog by remember { mutableStateOf(false) }

    // Return to Today tab when pressing Back on secondary tabs
    BackHandler(enabled = currentTab != AppTab.TODAY) {
        currentTab = AppTab.TODAY
    }

    LaunchedEffect(viewModel) {
        viewModel.messages.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    // Zero-permission SAF PDF Save launcher
    val createPdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri ->
        if (uri != null) {
            val summary = uiState.selectedMonthSummary
            val settings = uiState.settings
            scope.launch {
                val success = withContext(Dispatchers.IO) {
                    runCatching {
                        context.contentResolver.openOutputStream(uri)?.use { out ->
                            PayslipPdfExporter.writePayslipPdf(context, summary, settings, out)
                        } ?: error("Cannot open output stream")
                    }.isSuccess
                }
                viewModel.emitMessage(if (success) strings.msgPdfSaved else strings.msgPdfError)
            }
        }
    }

    fun triggerSavePdf() {
        val filename = "SalarySlip_${uiState.selectedMonthSummary.monthKey}.pdf"
        createPdfLauncher.launch(filename)
    }

    fun triggerSharePdf() {
        val summary = uiState.selectedMonthSummary
        val settings = uiState.settings
        scope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    PayslipPdfExporter.exportToShareableCacheUri(context, summary, settings)
                }
            }
            result.onSuccess { uri ->
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "application/pdf"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    putExtra(
                        Intent.EXTRA_SUBJECT,
                        "${strings.pdfTitle} - ${DateTimeUtils.formatMonthLabel(summary.monthKey, settings.language)}"
                    )
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                context.startActivity(Intent.createChooser(shareIntent, strings.sharePdf))
            }.onFailure {
                viewModel.emitMessage(strings.msgPdfError)
            }
        }
    }

    fun tabLabel(tab: AppTab): String = when (tab) {
        AppTab.TODAY -> strings.navToday
        AppTab.MONTHLY -> strings.navMonthly
        AppTab.SETTINGS -> strings.navSettings
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWideScreen = maxWidth >= 600.dp

        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                AppHeaderBar(
                    title = strings.appTitle,
                    subtitle = strings.appSubtitle,
                    langButtonLabel = strings.langToggleButton,
                    onToggleLanguage = viewModel::toggleLanguage
                )
            },
            bottomBar = {
                if (!isWideScreen) {
                    NavigationBar(
                        windowInsets = WindowInsets.navigationBars,
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        AppTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tabLabel(tab)
                                    )
                                },
                                label = { Text(tabLabel(tab)) },
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (isWideScreen) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        AppTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tabLabel(tab)
                                    )
                                },
                                label = { Text(tabLabel(tab)) },
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    val contentModifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 680.dp)

                    when (currentTab) {
                        AppTab.TODAY -> TodayScreen(
                            uiState = uiState,
                            strings = strings,
                            onClockIn = viewModel::clockIn,
                            onClockOut = viewModel::clockOut,
                            onTogglePaidLeave = viewModel::toggleTodayPaidLeave,
                            onAddManualShift = {
                                editingShift = null
                                dialogInitialDateKey = uiState.todayDateKey
                                showShiftDialog = true
                            },
                            onEditShift = { shift ->
                                editingShift = shift
                                dialogInitialDateKey = shift.dateKey
                                showShiftDialog = true
                            },
                            onDeleteShift = viewModel::deleteShift,
                            onOpenMonthly = { currentTab = AppTab.MONTHLY },
                            modifier = contentModifier
                        )

                        AppTab.MONTHLY -> MonthlyScreen(
                            uiState = uiState,
                            strings = strings,
                            onPreviousMonth = viewModel::selectPreviousMonth,
                            onNextMonth = viewModel::selectNextMonth,
                            onResetCurrentMonth = viewModel::selectCurrentMonth,
                            onOpenAdjustments = { showAdjustmentsDialog = true },
                            onSavePdf = ::triggerSavePdf,
                            onSharePdf = ::triggerSharePdf,
                            onAddMonthEntry = {
                                editingShift = null
                                dialogInitialDateKey = if (uiState.selectedMonthKey == DateTimeUtils.currentMonthKey()) {
                                    uiState.todayDateKey
                                } else {
                                    "${uiState.selectedMonthKey}-01"
                                }
                                showShiftDialog = true
                            },
                            onEditShift = { shift ->
                                editingShift = shift
                                dialogInitialDateKey = shift.dateKey
                                showShiftDialog = true
                            },
                            onDeleteShift = viewModel::deleteShift,
                            modifier = contentModifier
                        )

                        AppTab.SETTINGS -> SettingsScreen(
                            uiState = uiState,
                            strings = strings,
                            onUpdateHourlyRate = viewModel::updateHourlyRate,
                            onUpdateStandardHours = viewModel::updateStandardDailyHours,
                            onUpdateOvertimeMultiplier = viewModel::updateOvertimeMultiplier,
                            onUpdateCurrency = viewModel::updateCurrencySymbol,
                            onUpdateProfile = viewModel::updateProfile,
                            onSelectLanguage = viewModel::setLanguage,
                            onClearSelectedMonth = viewModel::clearSelectedMonth,
                            modifier = contentModifier
                        )
                    }
                }
            }
        }
    }

    if (showShiftDialog) {
        ShiftEditorDialog(
            strings = strings,
            language = uiState.settings.language,
            initialDateKey = dialogInitialDateKey,
            editingShift = editingShift,
            onDismiss = {
                showShiftDialog = false
                editingShift = null
            },
            onSaveShift = { dateKey, startH, startM, endH, endM, note ->
                val currentEditing = editingShift
                if (currentEditing == null) {
                    viewModel.addManualShift(dateKey, startH, startM, endH, endM, note)
                } else {
                    viewModel.updateShiftTimes(currentEditing, startH, startM, endH, endM, note)
                }
            },
            onAddPaidLeave = if (editingShift == null) {
                { dateKey, note -> viewModel.addPaidLeaveForDate(dateKey, note) }
            } else null
        )
    }

    if (showAdjustmentsDialog) {
        MonthlyAdjustmentsDialog(
            strings = strings,
            currencySymbol = uiState.settings.currencySymbol,
            initialAdvance = uiState.selectedMonthAdjustment.advanceAmount,
            initialBonus = uiState.selectedMonthAdjustment.bonusAmount,
            onDismiss = { showAdjustmentsDialog = false },
            onSave = { advance, bonus ->
                viewModel.saveMonthlyAdjustments(advance, bonus)
            }
        )
    }
}

@Composable
private fun AppHeaderBar(
    title: String,
    subtitle: String,
    langButtonLabel: String,
    onToggleLanguage: () -> Unit
) {
    val semantic = LocalAttendanceColors.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                brush = Brush.horizontalGradient(
                    colors = listOf(semantic.heroStart, semantic.heroEnd)
                )
            )
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 12.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = semantic.heroTextPrimary,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = semantic.heroTextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Button(
                onClick = onToggleLanguage,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = Color.White
                ),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                modifier = Modifier.testTag("language_toggle_button")
            ) {
                Text(
                    text = langButtonLabel,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
