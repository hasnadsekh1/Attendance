package com.example.data.repository

import com.example.data.local.AttendanceDao
import com.example.data.local.MonthlyAdjustment
import com.example.data.local.ShiftRecord
import com.example.domain.DateTimeUtils
import kotlinx.coroutines.flow.Flow

class AttendanceRepository(private val dao: AttendanceDao) {

    fun observeShiftsForDate(dateKey: String): Flow<List<ShiftRecord>> =
        dao.observeShiftsForDate(dateKey)

    fun observeShiftsForMonth(monthKey: String): Flow<List<ShiftRecord>> =
        dao.observeShiftsForMonth(monthKey)

    fun observeActiveShift(): Flow<ShiftRecord?> =
        dao.observeActiveShift()

    fun observeAdjustment(monthKey: String): Flow<MonthlyAdjustment?> =
        dao.observeAdjustment(monthKey)

    suspend fun clockIn(nowMillis: Long = System.currentTimeMillis()): Boolean {
        val active = dao.getActiveShiftOnce()
        if (active != null) return false
        val dateKey = DateTimeUtils.toDateKey(nowMillis)
        dao.insertShift(
            ShiftRecord(
                dateKey = dateKey,
                type = ShiftRecord.TYPE_SHIFT,
                clockInMillis = nowMillis,
                clockOutMillis = null
            )
        )
        return true
    }

    suspend fun clockOut(nowMillis: Long = System.currentTimeMillis()): Boolean {
        val active = dao.getActiveShiftOnce() ?: return false
        val safeEnd = maxOf(nowMillis, active.clockInMillis + 1_000L)
        dao.updateShift(active.copy(clockOutMillis = safeEnd))
        return true
    }

    suspend fun addPaidLeave(dateKey: String, note: String = ""): Boolean {
        if (dao.countPaidLeaveForDate(dateKey) > 0) return false
        val dayStart = DateTimeUtils.dateKeyToStartMillis(dateKey)
        dao.insertShift(
            ShiftRecord(
                dateKey = dateKey,
                type = ShiftRecord.TYPE_PAID_LEAVE,
                clockInMillis = dayStart,
                clockOutMillis = dayStart,
                note = note.trim()
            )
        )
        return true
    }

    suspend fun removePaidLeave(dateKey: String) {
        dao.deletePaidLeaveForDate(dateKey)
    }

    suspend fun addManualShift(
        dateKey: String,
        clockInMillis: Long,
        clockOutMillis: Long,
        note: String = ""
    ) {
        val safeOut = maxOf(clockOutMillis, clockInMillis + 60_000L)
        dao.insertShift(
            ShiftRecord(
                dateKey = dateKey,
                type = ShiftRecord.TYPE_SHIFT,
                clockInMillis = clockInMillis,
                clockOutMillis = safeOut,
                note = note.trim()
            )
        )
    }

    suspend fun updateShift(record: ShiftRecord) {
        dao.updateShift(record)
    }

    suspend fun deleteShift(id: Long) {
        dao.deleteShiftById(id)
    }

    suspend fun saveMonthlyAdjustment(
        monthKey: String,
        advanceAmount: Double,
        bonusAmount: Double,
        notes: String = ""
    ) {
        dao.upsertAdjustment(
            MonthlyAdjustment(
                monthKey = monthKey,
                advanceAmount = advanceAmount.coerceAtLeast(0.0),
                bonusAmount = bonusAmount.coerceAtLeast(0.0),
                notes = notes.trim()
            )
        )
    }

    suspend fun clearMonth(monthKey: String) {
        dao.deleteShiftsForMonth(monthKey)
        dao.deleteAdjustment(monthKey)
    }
}
