package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.MonthlyAdjustment
import com.example.data.local.ShiftRecord
import com.example.data.preferences.AppLanguage
import com.example.data.preferences.SalarySettings
import com.example.data.preferences.SettingsRepository
import com.example.data.repository.AttendanceRepository
import com.example.domain.DateTimeUtils
import com.example.domain.DaySummary
import com.example.domain.MonthlySummary
import com.example.domain.SalaryCalculator
import com.example.ui.i18n.AppStrings
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AttendanceUiState(
    val settings: SalarySettings = SalarySettings(),
    val todayDateKey: String = DateTimeUtils.todayDateKey(),
    val selectedMonthKey: String = DateTimeUtils.currentMonthKey(),
    val activeShift: ShiftRecord? = null,
    val nowMillis: Long = System.currentTimeMillis(),
    val todaySummary: DaySummary = SalaryCalculator.calculateDay(
        dateKey = DateTimeUtils.todayDateKey(),
        records = emptyList(),
        settings = SalarySettings()
    ),
    val selectedMonthSummary: MonthlySummary = SalaryCalculator.calculateMonth(
        monthKey = DateTimeUtils.currentMonthKey(),
        records = emptyList(),
        settings = SalarySettings(),
        adjustment = null
    ),
    val currentMonthSummary: MonthlySummary = SalaryCalculator.calculateMonth(
        monthKey = DateTimeUtils.currentMonthKey(),
        records = emptyList(),
        settings = SalarySettings(),
        adjustment = null
    ),
    val selectedMonthAdjustment: MonthlyAdjustment = MonthlyAdjustment(DateTimeUtils.currentMonthKey())
) {
    val isClockedIn: Boolean get() = activeShift != null
    val activeElapsedMillis: Long
        get() = activeShift?.let { (nowMillis - it.clockInMillis).coerceAtLeast(0L) } ?: 0L
}

@OptIn(ExperimentalCoroutinesApi::class)
class AttendanceViewModel(
    private val attendanceRepository: AttendanceRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val selectedMonthKeyFlow = MutableStateFlow(DateTimeUtils.currentMonthKey())
    private val todayDateKeyFlow = MutableStateFlow(DateTimeUtils.todayDateKey())

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    private val activeShiftFlow = attendanceRepository.observeActiveShift()

    // Ticks every second ONLY while clocked in (or once per minute off-duty to handle midnight rollover)
    private val clockTickerFlow = activeShiftFlow.flatMapLatest { active ->
        flow {
            while (true) {
                val now = System.currentTimeMillis()
                val newToday = DateTimeUtils.toDateKey(now)
                if (todayDateKeyFlow.value != newToday) {
                    todayDateKeyFlow.value = newToday
                }
                emit(now)
                delay(if (active != null) 1_000L else 30_000L)
            }
        }
    }

    private val todayRecordsFlow = todayDateKeyFlow.flatMapLatest { dateKey ->
        attendanceRepository.observeShiftsForDate(dateKey)
    }

    private val selectedMonthRecordsFlow = selectedMonthKeyFlow.flatMapLatest { monthKey ->
        attendanceRepository.observeShiftsForMonth(monthKey)
    }

    private val selectedMonthAdjustmentFlow = selectedMonthKeyFlow.flatMapLatest { monthKey ->
        attendanceRepository.observeAdjustment(monthKey)
    }

    private val currentMonthKeyFlow = todayDateKeyFlow.flatMapLatest { todayKey ->
        flow { emit(DateTimeUtils.toMonthKey(todayKey)) }
    }

    private val currentMonthRecordsFlow = currentMonthKeyFlow.flatMapLatest { monthKey ->
        attendanceRepository.observeShiftsForMonth(monthKey)
    }

    private val currentMonthAdjustmentFlow = currentMonthKeyFlow.flatMapLatest { monthKey ->
        attendanceRepository.observeAdjustment(monthKey)
    }

    private val baseDataFlow = combine(
        settingsRepository.settingsFlow,
        todayDateKeyFlow,
        selectedMonthKeyFlow,
        activeShiftFlow,
        clockTickerFlow
    ) { settings, todayKey, selectedMonthKey, activeShift, nowMillis ->
        BaseSnapshot(settings, todayKey, selectedMonthKey, activeShift, nowMillis)
    }

    private val recordsBundleFlow = combine(
        todayRecordsFlow,
        selectedMonthRecordsFlow,
        selectedMonthAdjustmentFlow,
        currentMonthRecordsFlow,
        currentMonthAdjustmentFlow
    ) { todayRecs, selMonthRecs, selMonthAdj, curMonthRecs, curMonthAdj ->
        RecordsBundle(todayRecs, selMonthRecs, selMonthAdj, curMonthRecs, curMonthAdj)
    }

    val uiState: StateFlow<AttendanceUiState> = combine(
        baseDataFlow,
        recordsBundleFlow
    ) { base, records ->
        val todaySummary = SalaryCalculator.calculateDay(
            dateKey = base.todayDateKey,
            records = records.todayRecords,
            settings = base.settings,
            nowMillis = base.nowMillis
        )
        val selectedMonthSummary = SalaryCalculator.calculateMonth(
            monthKey = base.selectedMonthKey,
            records = records.selectedMonthRecords,
            settings = base.settings,
            adjustment = records.selectedMonthAdjustment,
            nowMillis = base.nowMillis
        )
        val currentMonthKey = DateTimeUtils.toMonthKey(base.todayDateKey)
        val currentMonthSummary = SalaryCalculator.calculateMonth(
            monthKey = currentMonthKey,
            records = records.currentMonthRecords,
            settings = base.settings,
            adjustment = records.currentMonthAdjustment,
            nowMillis = base.nowMillis
        )
        AttendanceUiState(
            settings = base.settings,
            todayDateKey = base.todayDateKey,
            selectedMonthKey = base.selectedMonthKey,
            activeShift = base.activeShift,
            nowMillis = base.nowMillis,
            todaySummary = todaySummary,
            selectedMonthSummary = selectedMonthSummary,
            currentMonthSummary = currentMonthSummary,
            selectedMonthAdjustment = records.selectedMonthAdjustment
                ?: MonthlyAdjustment(base.selectedMonthKey)
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = AttendanceUiState()
    )

    private fun strings(): AppStrings = AppStrings.forLanguage(uiState.value.settings.language)

    fun toggleLanguage() {
        viewModelScope.launch {
            settingsRepository.toggleLanguage()
        }
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch {
            settingsRepository.setLanguage(language)
        }
    }

    fun clockIn() {
        viewModelScope.launch {
            val started = attendanceRepository.clockIn()
            if (started) {
                _messages.tryEmit(strings().msgClockedIn)
            }
        }
    }

    fun clockOut() {
        viewModelScope.launch {
            val stopped = attendanceRepository.clockOut()
            if (stopped) {
                _messages.tryEmit(strings().msgClockedOut)
            }
        }
    }

    fun toggleTodayPaidLeave() {
        viewModelScope.launch {
            val today = uiState.value.todayDateKey
            if (uiState.value.todaySummary.hasPaidLeave) {
                attendanceRepository.removePaidLeave(today)
                _messages.tryEmit(strings().msgPaidLeaveRemoved)
            } else {
                val added = attendanceRepository.addPaidLeave(today)
                if (added) _messages.tryEmit(strings().msgPaidLeaveAdded)
            }
        }
    }

    fun addPaidLeaveForDate(dateKey: String, note: String = "") {
        viewModelScope.launch {
            val added = attendanceRepository.addPaidLeave(dateKey, note)
            if (added) {
                _messages.tryEmit(strings().msgPaidLeaveAdded)
            }
        }
    }

    fun addManualShift(
        dateKey: String,
        startHour: Int,
        startMinute: Int,
        endHour: Int,
        endMinute: Int,
        note: String
    ): Boolean {
        val startMillis = DateTimeUtils.combineDateAndTime(dateKey, startHour, startMinute)
        val endMillis = DateTimeUtils.combineDateAndTime(dateKey, endHour, endMinute)
        if (endMillis <= startMillis) {
            _messages.tryEmit(strings().msgInvalidTimeRange)
            return false
        }
        viewModelScope.launch {
            attendanceRepository.addManualShift(dateKey, startMillis, endMillis, note)
            _messages.tryEmit(strings().msgShiftSaved)
        }
        return true
    }

    fun updateShiftTimes(
        existing: ShiftRecord,
        startHour: Int,
        startMinute: Int,
        endHour: Int,
        endMinute: Int,
        note: String
    ): Boolean {
        val startMillis = DateTimeUtils.combineDateAndTime(existing.dateKey, startHour, startMinute)
        val endMillis = DateTimeUtils.combineDateAndTime(existing.dateKey, endHour, endMinute)
        if (endMillis <= startMillis) {
            _messages.tryEmit(strings().msgInvalidTimeRange)
            return false
        }
        viewModelScope.launch {
            attendanceRepository.updateShift(
                existing.copy(
                    clockInMillis = startMillis,
                    clockOutMillis = endMillis,
                    note = note.trim()
                )
            )
            _messages.tryEmit(strings().msgShiftSaved)
        }
        return true
    }

    fun deleteShift(id: Long) {
        viewModelScope.launch {
            attendanceRepository.deleteShift(id)
            _messages.tryEmit(strings().msgShiftDeleted)
        }
    }

    fun selectPreviousMonth() {
        selectedMonthKeyFlow.value = DateTimeUtils.shiftMonth(selectedMonthKeyFlow.value, -1)
    }

    fun selectNextMonth() {
        selectedMonthKeyFlow.value = DateTimeUtils.shiftMonth(selectedMonthKeyFlow.value, 1)
    }

    fun selectCurrentMonth() {
        selectedMonthKeyFlow.value = DateTimeUtils.currentMonthKey()
    }

    fun updateHourlyRate(rate: Double) {
        viewModelScope.launch { settingsRepository.updateHourlyRate(rate) }
    }

    fun updateStandardDailyHours(hours: Double) {
        viewModelScope.launch { settingsRepository.updateStandardDailyHours(hours) }
    }

    fun updateOvertimeMultiplier(multiplier: Double) {
        viewModelScope.launch { settingsRepository.updateOvertimeMultiplier(multiplier) }
    }

    fun updateCurrencySymbol(symbol: String) {
        viewModelScope.launch { settingsRepository.updateCurrencySymbol(symbol) }
    }

    fun updateProfile(employeeName: String, workplaceName: String) {
        viewModelScope.launch {
            settingsRepository.updateProfile(employeeName, workplaceName)
            _messages.tryEmit(strings().msgSettingsSaved)
        }
    }

    fun saveMonthlyAdjustments(advance: Double, bonus: Double, notes: String = "") {
        viewModelScope.launch {
            attendanceRepository.saveMonthlyAdjustment(
                monthKey = selectedMonthKeyFlow.value,
                advanceAmount = advance,
                bonusAmount = bonus,
                notes = notes
            )
            _messages.tryEmit(strings().msgSettingsSaved)
        }
    }

    fun clearSelectedMonth() {
        viewModelScope.launch {
            attendanceRepository.clearMonth(selectedMonthKeyFlow.value)
            _messages.tryEmit(strings().msgMonthCleared)
        }
    }

    fun emitMessage(text: String) {
        _messages.tryEmit(text)
    }

    private data class BaseSnapshot(
        val settings: SalarySettings,
        val todayDateKey: String,
        val selectedMonthKey: String,
        val activeShift: ShiftRecord?,
        val nowMillis: Long
    )

    private data class RecordsBundle(
        val todayRecords: List<ShiftRecord>,
        val selectedMonthRecords: List<ShiftRecord>,
        val selectedMonthAdjustment: MonthlyAdjustment?,
        val currentMonthRecords: List<ShiftRecord>,
        val currentMonthAdjustment: MonthlyAdjustment?
    )

    class Factory(
        private val attendanceRepository: AttendanceRepository,
        private val settingsRepository: SettingsRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return AttendanceViewModel(attendanceRepository, settingsRepository) as T
        }
    }
}
