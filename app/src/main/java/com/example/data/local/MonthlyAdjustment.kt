package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "monthly_adjustments")
data class MonthlyAdjustment(
    @PrimaryKey val monthKey: String,
    val advanceAmount: Double = 0.0,
    val bonusAmount: Double = 0.0,
    val notes: String = ""
)
