package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AppLanguage
import com.example.data.model.WorkerSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "worker_settings")

class SettingsDataStore(private val context: Context) {

    private object Keys {
        val CURRENCY_CODE = stringPreferencesKey("currency_code")
        val CURRENCY_SYMBOL = stringPreferencesKey("currency_symbol")
        val DEFAULT_REGULAR_RATE = doublePreferencesKey("default_regular_rate")
        val DEFAULT_OVERTIME_RATE = doublePreferencesKey("default_overtime_rate")
        val USE_OVERTIME_MULTIPLIER = booleanPreferencesKey("use_overtime_multiplier")
        val OVERTIME_MULTIPLIER = doublePreferencesKey("overtime_multiplier")
        val STANDARD_DAILY_HOURS = doublePreferencesKey("standard_daily_hours")
        val DEFAULT_START_MINUTES = intPreferencesKey("default_start_minutes")
        val DEFAULT_END_MINUTES = intPreferencesKey("default_end_minutes")
        val DEFAULT_BREAK_MINUTES = intPreferencesKey("default_break_minutes")
        val LANGUAGE = stringPreferencesKey("language")
        val WORKER_NAME = stringPreferencesKey("worker_name")
        val COMPANY_NAME = stringPreferencesKey("company_name")
        val MONTHLY_TARGET_INCOME = doublePreferencesKey("monthly_target_income")
        val BDT_EXCHANGE_RATE = doublePreferencesKey("bdt_exchange_rate")
    }

    val settingsFlow: Flow<WorkerSettings> = context.settingsDataStore.data.map { prefs ->
        WorkerSettings(
            currencyCode = prefs[Keys.CURRENCY_CODE] ?: "EUR",
            currencySymbol = prefs[Keys.CURRENCY_SYMBOL] ?: "€",
            defaultRegularHourlyRate = prefs[Keys.DEFAULT_REGULAR_RATE] ?: 8.0,
            defaultOvertimeHourlyRate = prefs[Keys.DEFAULT_OVERTIME_RATE] ?: 12.0,
            useOvertimeMultiplier = prefs[Keys.USE_OVERTIME_MULTIPLIER] ?: true,
            overtimeMultiplier = prefs[Keys.OVERTIME_MULTIPLIER] ?: 1.5,
            standardDailyHours = prefs[Keys.STANDARD_DAILY_HOURS] ?: 8.0,
            defaultStartMinutes = prefs[Keys.DEFAULT_START_MINUTES] ?: (8 * 60),
            defaultEndMinutes = prefs[Keys.DEFAULT_END_MINUTES] ?: (17 * 60),
            defaultBreakMinutes = prefs[Keys.DEFAULT_BREAK_MINUTES] ?: 60,
            language = AppLanguage.fromCode(prefs[Keys.LANGUAGE]),
            workerName = prefs[Keys.WORKER_NAME] ?: "",
            companyName = prefs[Keys.COMPANY_NAME] ?: "",
            monthlyTargetIncome = prefs[Keys.MONTHLY_TARGET_INCOME] ?: 0.0,
            bdtExchangeRate = prefs[Keys.BDT_EXCHANGE_RATE] ?: 0.0
        )
    }

    suspend fun updateSettings(settings: WorkerSettings) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.CURRENCY_CODE] = settings.currencyCode
            prefs[Keys.CURRENCY_SYMBOL] = settings.currencySymbol
            prefs[Keys.DEFAULT_REGULAR_RATE] = settings.defaultRegularHourlyRate
            prefs[Keys.DEFAULT_OVERTIME_RATE] = settings.defaultOvertimeHourlyRate
            prefs[Keys.USE_OVERTIME_MULTIPLIER] = settings.useOvertimeMultiplier
            prefs[Keys.OVERTIME_MULTIPLIER] = settings.overtimeMultiplier
            prefs[Keys.STANDARD_DAILY_HOURS] = settings.standardDailyHours
            prefs[Keys.DEFAULT_START_MINUTES] = settings.defaultStartMinutes
            prefs[Keys.DEFAULT_END_MINUTES] = settings.defaultEndMinutes
            prefs[Keys.DEFAULT_BREAK_MINUTES] = settings.defaultBreakMinutes
            prefs[Keys.LANGUAGE] = settings.language.code
            prefs[Keys.WORKER_NAME] = settings.workerName
            prefs[Keys.COMPANY_NAME] = settings.companyName
            prefs[Keys.MONTHLY_TARGET_INCOME] = settings.monthlyTargetIncome
            prefs[Keys.BDT_EXCHANGE_RATE] = settings.bdtExchangeRate
        }
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.LANGUAGE] = language.code
        }
    }
}
