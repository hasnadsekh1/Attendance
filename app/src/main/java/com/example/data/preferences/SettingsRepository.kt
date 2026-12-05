package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

enum class AppLanguage(val code: String) {
    BN("bn"),
    EN("en");

    fun toggled(): AppLanguage = if (this == BN) EN else BN

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code == code } ?: BN
    }
}

data class SalarySettings(
    val language: AppLanguage = AppLanguage.BN,
    val hourlyRate: Double = 100.0,
    val standardDailyHours: Double = 8.0,
    val overtimeMultiplier: Double = 1.5,
    val currencySymbol: String = "₹",
    val employeeName: String = "",
    val workplaceName: String = ""
)

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "attendance_pro_settings"
)

class SettingsRepository(private val context: Context) {

    private object Keys {
        val LANGUAGE = stringPreferencesKey("language")
        val HOURLY_RATE = doublePreferencesKey("hourly_rate")
        val STANDARD_DAILY_HOURS = doublePreferencesKey("standard_daily_hours")
        val OVERTIME_MULTIPLIER = doublePreferencesKey("overtime_multiplier")
        val CURRENCY_SYMBOL = stringPreferencesKey("currency_symbol")
        val EMPLOYEE_NAME = stringPreferencesKey("employee_name")
        val WORKPLACE_NAME = stringPreferencesKey("workplace_name")
    }

    val settingsFlow: Flow<SalarySettings> = context.settingsDataStore.data.map { prefs ->
        SalarySettings(
            language = AppLanguage.fromCode(prefs[Keys.LANGUAGE]),
            hourlyRate = prefs[Keys.HOURLY_RATE] ?: 100.0,
            standardDailyHours = prefs[Keys.STANDARD_DAILY_HOURS] ?: 8.0,
            overtimeMultiplier = prefs[Keys.OVERTIME_MULTIPLIER] ?: 1.5,
            currencySymbol = prefs[Keys.CURRENCY_SYMBOL] ?: "₹",
            employeeName = prefs[Keys.EMPLOYEE_NAME] ?: "",
            workplaceName = prefs[Keys.WORKPLACE_NAME] ?: ""
        )
    }

    suspend fun toggleLanguage() {
        context.settingsDataStore.edit { prefs ->
            val current = AppLanguage.fromCode(prefs[Keys.LANGUAGE])
            prefs[Keys.LANGUAGE] = current.toggled().code
        }
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.LANGUAGE] = language.code
        }
    }

    suspend fun updateHourlyRate(rate: Double) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.HOURLY_RATE] = rate.coerceAtLeast(0.0)
        }
    }

    suspend fun updateStandardDailyHours(hours: Double) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.STANDARD_DAILY_HOURS] = hours.coerceIn(1.0, 24.0)
        }
    }

    suspend fun updateOvertimeMultiplier(multiplier: Double) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.OVERTIME_MULTIPLIER] = multiplier.coerceIn(1.0, 5.0)
        }
    }

    suspend fun updateCurrencySymbol(symbol: String) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.CURRENCY_SYMBOL] = symbol
        }
    }

    suspend fun updateProfile(employeeName: String, workplaceName: String) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.EMPLOYEE_NAME] = employeeName.trim()
            prefs[Keys.WORKPLACE_NAME] = workplaceName.trim()
        }
    }
}
