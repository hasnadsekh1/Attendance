package com.example.domain

import com.example.data.local.MonthlyAdjustment
import com.example.data.local.ShiftRecord
import com.example.data.preferences.SalarySettings

data class DaySummary(
    val dateKey: String,
    val shifts: List<ShiftRecord>,
    val paidLeaveRecord: ShiftRecord?,
    val totalWorkedMillis: Long,
    val regularHours: Double,
    val overtimeHours: Double,
    val regularPay: Double,
    val overtimePay: Double,
    val leavePay: Double
) {
    val hasPaidLeave: Boolean get() = paidLeaveRecord != null
    val totalDayEarnings: Double get() = regularPay + overtimePay + leavePay
    val hasActiveShift: Boolean get() = shifts.any { it.isActive }
}

data class MonthlySummary(
    val monthKey: String,
    val days: List<DaySummary>,
    val daysWorked: Int,
    val paidLeaveDays: Int,
    val totalShiftsCount: Int,
    val totalWorkedMillis: Long,
    val totalRegularHours: Double,
    val totalOvertimeHours: Double,
    val regularPay: Double,
    val overtimePay: Double,
    val paidLeavePay: Double,
    val bonusAmount: Double,
    val advanceAmount: Double
) {
    val grossSalary: Double get() = regularPay + overtimePay + paidLeavePay + bonusAmount
    val netPayableSalary: Double get() = grossSalary - advanceAmount
}

object SalaryCalculator {

    fun calculateDay(
        dateKey: String,
        records: List<ShiftRecord>,
        settings: SalarySettings,
        nowMillis: Long = System.currentTimeMillis()
    ): DaySummary {
        val shifts = records.filter { !it.isPaidLeave }.sortedBy { it.clockInMillis }
        val paidLeave = records.firstOrNull { it.isPaidLeave }
        val totalWorkedMillis = shifts.sumOf { it.durationMillis(nowMillis) }
        val totalHours = totalWorkedMillis / 3_600_000.0

        val standardLimit = settings.standardDailyHours.coerceAtLeast(1.0)
        val regularHours = minOf(totalHours, standardLimit)
        val overtimeHours = (totalHours - standardLimit).coerceAtLeast(0.0)

        val regularPay = regularHours * settings.hourlyRate
        val overtimePay = overtimeHours * settings.hourlyRate * settings.overtimeMultiplier
        val leavePay = if (paidLeave != null) standardLimit * settings.hourlyRate else 0.0

        return DaySummary(
            dateKey = dateKey,
            shifts = shifts,
            paidLeaveRecord = paidLeave,
            totalWorkedMillis = totalWorkedMillis,
            regularHours = regularHours,
            overtimeHours = overtimeHours,
            regularPay = regularPay,
            overtimePay = overtimePay,
            leavePay = leavePay
        )
    }

    fun calculateMonth(
        monthKey: String,
        records: List<ShiftRecord>,
        settings: SalarySettings,
        adjustment: MonthlyAdjustment?,
        nowMillis: Long = System.currentTimeMillis()
    ): MonthlySummary {
        val grouped = records.groupBy { it.dateKey }
        val daySummaries = grouped.entries
            .map { (dateKey, dayRecords) ->
                calculateDay(dateKey, dayRecords, settings, nowMillis)
            }
            .sortedByDescending { it.dateKey }

        var daysWorked = 0
        var paidLeaveDays = 0
        var totalShiftsCount = 0
        var totalWorkedMillis = 0L
        var totalRegularHours = 0.0
        var totalOvertimeHours = 0.0
        var regularPay = 0.0
        var overtimePay = 0.0
        var paidLeavePay = 0.0

        for (day in daySummaries) {
            if (day.shifts.isNotEmpty()) daysWorked++
            if (day.hasPaidLeave) paidLeaveDays++
            totalShiftsCount += day.shifts.size
            totalWorkedMillis += day.totalWorkedMillis
            totalRegularHours += day.regularHours
            totalOvertimeHours += day.overtimeHours
            regularPay += day.regularPay
            overtimePay += day.overtimePay
            paidLeavePay += day.leavePay
        }

        return MonthlySummary(
            monthKey = monthKey,
            days = daySummaries,
            daysWorked = daysWorked,
            paidLeaveDays = paidLeaveDays,
            totalShiftsCount = totalShiftsCount,
            totalWorkedMillis = totalWorkedMillis,
            totalRegularHours = totalRegularHours,
            totalOvertimeHours = totalOvertimeHours,
            regularPay = regularPay,
            overtimePay = overtimePay,
            paidLeavePay = paidLeavePay,
            bonusAmount = adjustment?.bonusAmount ?: 0.0,
            advanceAmount = adjustment?.advanceAmount ?: 0.0
        )
    }
}
