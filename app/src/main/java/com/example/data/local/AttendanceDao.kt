package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface AttendanceDao {

    @Query("SELECT * FROM shift_records WHERE dateKey = :dateKey ORDER BY type DESC, clockInMillis ASC")
    fun observeShiftsForDate(dateKey: String): Flow<List<ShiftRecord>>

    @Query("SELECT * FROM shift_records WHERE dateKey LIKE :monthPrefix || '%' ORDER BY dateKey DESC, clockInMillis ASC")
    fun observeShiftsForMonth(monthPrefix: String): Flow<List<ShiftRecord>>

    @Query("SELECT * FROM shift_records WHERE type = 'SHIFT' AND clockOutMillis IS NULL ORDER BY clockInMillis DESC LIMIT 1")
    fun observeActiveShift(): Flow<ShiftRecord?>

    @Query("SELECT * FROM shift_records WHERE type = 'SHIFT' AND clockOutMillis IS NULL ORDER BY clockInMillis DESC LIMIT 1")
    suspend fun getActiveShiftOnce(): ShiftRecord?

    @Query("SELECT COUNT(*) FROM shift_records WHERE dateKey = :dateKey AND type = 'PAID_LEAVE'")
    suspend fun countPaidLeaveForDate(dateKey: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertShift(record: ShiftRecord): Long

    @Update
    suspend fun updateShift(record: ShiftRecord)

    @Query("DELETE FROM shift_records WHERE id = :id")
    suspend fun deleteShiftById(id: Long)

    @Query("DELETE FROM shift_records WHERE dateKey = :dateKey AND type = 'PAID_LEAVE'")
    suspend fun deletePaidLeaveForDate(dateKey: String)

    @Query("DELETE FROM shift_records WHERE dateKey LIKE :monthPrefix || '%'")
    suspend fun deleteShiftsForMonth(monthPrefix: String)

    @Query("SELECT * FROM monthly_adjustments WHERE monthKey = :monthKey LIMIT 1")
    fun observeAdjustment(monthKey: String): Flow<MonthlyAdjustment?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAdjustment(adjustment: MonthlyAdjustment)

    @Query("DELETE FROM monthly_adjustments WHERE monthKey = :monthKey")
    suspend fun deleteAdjustment(monthKey: String)
}
