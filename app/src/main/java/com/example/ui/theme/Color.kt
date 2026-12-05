package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Brand & Editorial Ledger Palette
val Slate950 = Color(0xFF090F1D)
val Slate900 = Color(0xFF0F172A)
val Slate800 = Color(0xFF1E293B)
val Slate700 = Color(0xFF334155)
val Slate600 = Color(0xFF475569)
val Slate500 = Color(0xFF64748B)
val Slate400 = Color(0xFF94A3B8)
val Slate300 = Color(0xFFCBD5E1)
val Slate200 = Color(0xFFE2E8F0)
val Slate100 = Color(0xFFF1F5F9)
val AlabasterBg = Color(0xFFF4F6FA)
val PureWhite = Color(0xFFFFFFFF)

val Cobalt600 = Color(0xFF2563EB)
val Cobalt500 = Color(0xFF3B82F6)
val Cobalt400 = Color(0xFF60A5FA)
val Cobalt100 = Color(0xFFDBEAFE)
val Cobalt900 = Color(0xFF1E3A8A)

val Emerald700 = Color(0xFF047857)
val Emerald600 = Color(0xFF059669)
val Emerald500 = Color(0xFF10B981)
val Emerald400 = Color(0xFF34D399)
val Emerald100 = Color(0xFFD1FAE5)
val Emerald50 = Color(0xFFECFDF5)
val Emerald950 = Color(0xFF064E3B)

val Rose600 = Color(0xFFE11D48)
val Rose500 = Color(0xFFF43F5E)
val Rose400 = Color(0xFFFB7185)
val Rose100 = Color(0xFFFFE4E6)
val Rose50 = Color(0xFFFFF1F2)
val Rose950 = Color(0xFF4C0519)

val Amber700 = Color(0xFFB45309)
val Amber600 = Color(0xFFD97706)
val Amber400 = Color(0xFFFBBF24)
val Amber100 = Color(0xFFFEF3C7)
val Amber50 = Color(0xFFFFFBEB)
val Amber950 = Color(0xFF451A03)

@Immutable
data class AttendanceSemanticColors(
    val emerald: Color,
    val emeraldContainer: Color,
    val onEmeraldContainer: Color,
    val rose: Color,
    val roseContainer: Color,
    val onRoseContainer: Color,
    val amber: Color,
    val amberContainer: Color,
    val onAmberContainer: Color,
    val heroStart: Color,
    val heroEnd: Color,
    val heroTextPrimary: Color,
    val heroTextSecondary: Color,
    val cardBorder: Color
)

val LightAttendanceSemanticColors = AttendanceSemanticColors(
    emerald = Emerald600,
    emeraldContainer = Emerald50,
    onEmeraldContainer = Emerald700,
    rose = Rose600,
    roseContainer = Rose50,
    onRoseContainer = Rose600,
    amber = Amber600,
    amberContainer = Amber100,
    onAmberContainer = Amber700,
    heroStart = Slate900,
    heroEnd = Slate800,
    heroTextPrimary = PureWhite,
    heroTextSecondary = Slate300,
    cardBorder = Slate200
)

val DarkAttendanceSemanticColors = AttendanceSemanticColors(
    emerald = Emerald400,
    emeraldContainer = Emerald950,
    onEmeraldContainer = Emerald100,
    rose = Rose400,
    roseContainer = Rose950,
    onRoseContainer = Rose100,
    amber = Amber400,
    amberContainer = Amber950,
    onAmberContainer = Amber100,
    heroStart = Color(0xFF111C33),
    heroEnd = Color(0xFF1B2B48),
    heroTextPrimary = PureWhite,
    heroTextSecondary = Slate300,
    cardBorder = Color(0xFF26334D)
)

val LocalAttendanceColors = staticCompositionLocalOf { LightAttendanceSemanticColors }
