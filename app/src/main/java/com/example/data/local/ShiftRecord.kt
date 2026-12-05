package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "shift_records",
    indices = [Index(value = ["dateKey"])]
)
data class ShiftRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val dateKey: String,
    val type: String = TYPE_SHIFT,
    val clockInMillis: Long,
    val clockOutMillis: Long? = null,
    val note: String = ""
) {
    val isPaidLeave: Boolean get() = type == TYPE_PAID_LEAVE
    val isActive: Boolean get() = type == TYPE_SHIFT && clockOutMillis == null

    fun durationMillis(nowMillis: Long = System.currentTimeMillis()): Long {
        if (isPaidLeave) return 0L
        val end = clockOutMillis ?: nowMillis
        return (end - clockInMillis).coerceAtLeast(0L)
    }

    companion object {
        const val TYPE_SHIFT = "SHIFT"
        const val TYPE_PAID_LEAVE = "PAID_LEAVE"
    }
}
