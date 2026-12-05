package com.example.domain

import com.example.data.preferences.AppLanguage
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object DateTimeUtils {

    private val bnMonths = arrayOf(
        "জানুয়ারি", "ফেব্রুয়ারি", "মার্চ", "এপ্রিল", "মে", "জুন",
        "জুলাই", "আগস্ট", "সেপ্টেম্বর", "অক্টোবর", "নভেম্বর", "ডিসেম্বর"
    )

    private val enMonths = arrayOf(
        "January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December"
    )

    private val bnShortMonths = arrayOf(
        "জানু", "ফেব", "মার্চ", "এপ্রিল", "মে", "জুন",
        "জুলাই", "আগ", "সেপ্ট", "অক্টো", "নভে", "ডিসে"
    )

    private val enShortMonths = arrayOf(
        "Jan", "Feb", "Mar", "Apr", "May", "Jun",
        "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
    )

    private val bnDays = arrayOf(
        "রবি", "সোম", "মঙ্গল", "বুধ", "বৃহঃ", "শুক্র", "শনি"
    )

    private val enDays = arrayOf(
        "Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"
    )

    fun todayDateKey(): String = toDateKey(System.currentTimeMillis())

    fun currentMonthKey(): String = todayDateKey().substring(0, 7)

    fun toDateKey(millis: Long): String {
        val cal = Calendar.getInstance().apply { timeInMillis = millis }
        val y = cal.get(Calendar.YEAR)
        val m = cal.get(Calendar.MONTH) + 1
        val d = cal.get(Calendar.DAY_OF_MONTH)
        return String.format(Locale.US, "%04d-%02d-%02d", y, m, d)
    }

    fun toMonthKey(dateKey: String): String =
        if (dateKey.length >= 7) dateKey.substring(0, 7) else currentMonthKey()

    fun dateKeyToStartMillis(dateKey: String): Long {
        val parts = dateKey.split("-")
        val y = parts.getOrNull(0)?.toIntOrNull() ?: Calendar.getInstance().get(Calendar.YEAR)
        val m = (parts.getOrNull(1)?.toIntOrNull() ?: 1) - 1
        val d = parts.getOrNull(2)?.toIntOrNull() ?: 1
        return Calendar.getInstance().apply {
            set(Calendar.YEAR, y)
            set(Calendar.MONTH, m)
            set(Calendar.DAY_OF_MONTH, d)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    fun combineDateAndTime(dateKey: String, hourOfDay: Int, minute: Int): Long {
        val parts = dateKey.split("-")
        val y = parts.getOrNull(0)?.toIntOrNull() ?: Calendar.getInstance().get(Calendar.YEAR)
        val m = (parts.getOrNull(1)?.toIntOrNull() ?: 1) - 1
        val d = parts.getOrNull(2)?.toIntOrNull() ?: 1
        return Calendar.getInstance().apply {
            set(Calendar.YEAR, y)
            set(Calendar.MONTH, m)
            set(Calendar.DAY_OF_MONTH, d)
            set(Calendar.HOUR_OF_DAY, hourOfDay.coerceIn(0, 23))
            set(Calendar.MINUTE, minute.coerceIn(0, 59))
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    fun extractHourMinute(millis: Long): Pair<Int, Int> {
        val cal = Calendar.getInstance().apply { timeInMillis = millis }
        return cal.get(Calendar.HOUR_OF_DAY) to cal.get(Calendar.MINUTE)
    }

    fun shiftMonth(monthKey: String, deltaMonths: Int): String {
        val parts = monthKey.split("-")
        val y = parts.getOrNull(0)?.toIntOrNull() ?: Calendar.getInstance().get(Calendar.YEAR)
        val m = (parts.getOrNull(1)?.toIntOrNull() ?: 1) - 1
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, y)
            set(Calendar.MONTH, m)
            set(Calendar.DAY_OF_MONTH, 1)
            add(Calendar.MONTH, deltaMonths)
        }
        return String.format(
            Locale.US,
            "%04d-%02d",
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1
        )
    }

    fun daysInMonth(monthKey: String): List<String> {
        val parts = monthKey.split("-")
        val y = parts.getOrNull(0)?.toIntOrNull() ?: Calendar.getInstance().get(Calendar.YEAR)
        val m = (parts.getOrNull(1)?.toIntOrNull() ?: 1) - 1
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, y)
            set(Calendar.MONTH, m)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        val maxDay = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
        return (1..maxDay).map { day ->
            String.format(Locale.US, "%04d-%02d-%02d", y, m + 1, day)
        }
    }

    fun formatMonthLabel(monthKey: String, language: AppLanguage): String {
        val parts = monthKey.split("-")
        val y = parts.getOrNull(0)?.toIntOrNull() ?: return monthKey
        val mIndex = ((parts.getOrNull(1)?.toIntOrNull() ?: 1) - 1).coerceIn(0, 11)
        return when (language) {
            AppLanguage.BN -> "${bnMonths[mIndex]} ${toBengaliDigits(y.toString())}"
            AppLanguage.EN -> "${enMonths[mIndex]} $y"
        }
    }

    fun formatDateBadge(dateKey: String, language: AppLanguage): String {
        val parts = dateKey.split("-")
        val y = parts.getOrNull(0)?.toIntOrNull() ?: return dateKey
        val mIndex = ((parts.getOrNull(1)?.toIntOrNull() ?: 1) - 1).coerceIn(0, 11)
        val d = parts.getOrNull(2)?.toIntOrNull() ?: 1
        val dayStr = String.format(Locale.US, "%02d", d)
        return when (language) {
            AppLanguage.BN -> "${toBengaliDigits(dayStr)} ${bnMonths[mIndex]}, ${toBengaliDigits(y.toString())}"
            AppLanguage.EN -> "$dayStr ${enShortMonths[mIndex]} $y"
        }
    }

    fun formatShortDayDate(dateKey: String, language: AppLanguage): String {
        val startMillis = dateKeyToStartMillis(dateKey)
        val cal = Calendar.getInstance().apply { timeInMillis = startMillis }
        val dowIndex = (cal.get(Calendar.DAY_OF_WEEK) - 1).coerceIn(0, 6)
        val mIndex = cal.get(Calendar.MONTH).coerceIn(0, 11)
        val d = String.format(Locale.US, "%02d", cal.get(Calendar.DAY_OF_MONTH))
        return when (language) {
            AppLanguage.BN -> "${bnDays[dowIndex]}, ${toBengaliDigits(d)} ${bnShortMonths[mIndex]}"
            AppLanguage.EN -> "${enDays[dowIndex]}, $d ${enShortMonths[mIndex]}"
        }
    }

    fun formatTime(millis: Long): String {
        val sdf = SimpleDateFormat("hh:mm a", Locale.US)
        return sdf.format(Date(millis))
    }

    fun formatDurationHm(durationMillis: Long, language: AppLanguage): String {
        val totalMinutes = (durationMillis.coerceAtLeast(0L) / 60_000L)
        val hours = totalMinutes / 60
        val minutes = totalMinutes % 60
        return when (language) {
            AppLanguage.BN -> "${hours}ঘ ${minutes}মি"
            AppLanguage.EN -> "${hours}h ${minutes}m"
        }
    }

    fun formatHoursDecimal(hours: Double, language: AppLanguage): String {
        val totalMinutes = Math.round(hours.coerceAtLeast(0.0) * 60.0)
        val h = totalMinutes / 60
        val m = totalMinutes % 60
        return when (language) {
            AppLanguage.BN -> "${h}ঘ ${m}মি"
            AppLanguage.EN -> "${h}h ${m}m"
        }
    }

    fun formatDurationHms(durationMillis: Long): String {
        val totalSeconds = (durationMillis.coerceAtLeast(0L) / 1000L)
        val hours = totalSeconds / 3600
        val minutes = (totalSeconds % 3600) / 60
        val seconds = totalSeconds % 60
        return String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, seconds)
    }

    fun formatCurrency(amount: Double, symbol: String): String {
        val isNegative = amount < -0.005
        val absVal = kotlin.math.abs(amount)
        val df = DecimalFormat("#,##0.##", DecimalFormatSymbols(Locale.US))
        val formatted = df.format(absVal)
        return if (isNegative) "-$symbol$formatted" else "$symbol$formatted"
    }

    fun toBengaliDigits(input: String): String {
        val bnDigits = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')
        val sb = StringBuilder(input.length)
        for (ch in input) {
            if (ch in '0'..'9') {
                sb.append(bnDigits[ch - '0'])
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }
}
