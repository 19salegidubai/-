package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.model.AppLanguage
import com.example.domain.model.CurrencyUnit
import com.example.domain.model.ThemeMode
import com.example.domain.model.UserSettings
import com.example.util.SecurityUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.sabadchiDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "sabadchi_preferences"
)

class UserPreferencesDataStore(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val APP_LANGUAGE = stringPreferencesKey("app_language")
        val CURRENCY_UNIT = stringPreferencesKey("currency_unit")
        val MONTHLY_BUDGET_TOMAN = longPreferencesKey("monthly_budget_toman")
        val ONBOARDING_DISMISSED = booleanPreferencesKey("onboarding_dismissed")
        val BUDGET_ALERT_ENABLED = booleanPreferencesKey("budget_alert_enabled")
        val SHOPPING_REMINDER_ENABLED = booleanPreferencesKey("shopping_reminder_enabled")
        val BUDGET_WARNING_PERCENT = intPreferencesKey("budget_warning_percent")
        val PIN_LOCK_ENABLED = booleanPreferencesKey("pin_lock_enabled")
        val PIN_HASH = stringPreferencesKey("pin_hash")
        val PIN_SALT = stringPreferencesKey("pin_salt")
        val IS_PREMIUM = booleanPreferencesKey("is_premium")
        val LAST_BACKUP_MILLIS = longPreferencesKey("last_backup_millis")
    }

    val settingsFlow: Flow<UserSettings> = context.sabadchiDataStore.data.map { prefs ->
        UserSettings(
            themeMode = prefs[Keys.THEME_MODE]?.let { name ->
                runCatching { ThemeMode.valueOf(name) }.getOrNull()
            } ?: ThemeMode.LIGHT,
            language = prefs[Keys.APP_LANGUAGE]?.let { name ->
                runCatching { AppLanguage.valueOf(name) }.getOrNull()
            } ?: AppLanguage.FA,
            currencyUnit = prefs[Keys.CURRENCY_UNIT]?.let { name ->
                runCatching { CurrencyUnit.valueOf(name) }.getOrNull()
            } ?: CurrencyUnit.TOMAN,
            monthlyBudgetToman = prefs[Keys.MONTHLY_BUDGET_TOMAN] ?: 0L,
            onboardingDismissed = prefs[Keys.ONBOARDING_DISMISSED] ?: false,
            budgetAlertEnabled = prefs[Keys.BUDGET_ALERT_ENABLED] ?: true,
            shoppingReminderEnabled = prefs[Keys.SHOPPING_REMINDER_ENABLED] ?: true,
            budgetWarningPercent = (prefs[Keys.BUDGET_WARNING_PERCENT] ?: 80).coerceIn(50, 95),
            pinLockEnabled = prefs[Keys.PIN_LOCK_ENABLED] ?: false,
            pinHash = prefs[Keys.PIN_HASH] ?: "",
            pinSalt = prefs[Keys.PIN_SALT] ?: "",
            isPremium = prefs[Keys.IS_PREMIUM] ?: false,
            lastBackupMillis = prefs[Keys.LAST_BACKUP_MILLIS] ?: 0L
        )
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.sabadchiDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.sabadchiDataStore.edit { it[Keys.APP_LANGUAGE] = language.name }
    }

    suspend fun setCurrencyUnit(unit: CurrencyUnit) {
        context.sabadchiDataStore.edit { it[Keys.CURRENCY_UNIT] = unit.name }
    }

    suspend fun setMonthlyBudgetToman(amountToman: Long) {
        context.sabadchiDataStore.edit { it[Keys.MONTHLY_BUDGET_TOMAN] = amountToman.coerceAtLeast(0L) }
    }

    suspend fun setOnboardingDismissed(dismissed: Boolean) {
        context.sabadchiDataStore.edit { it[Keys.ONBOARDING_DISMISSED] = dismissed }
    }

    suspend fun setBudgetAlertEnabled(enabled: Boolean) {
        context.sabadchiDataStore.edit { it[Keys.BUDGET_ALERT_ENABLED] = enabled }
    }

    suspend fun setShoppingReminderEnabled(enabled: Boolean) {
        context.sabadchiDataStore.edit { it[Keys.SHOPPING_REMINDER_ENABLED] = enabled }
    }

    suspend fun setBudgetWarningPercent(percent: Int) {
        context.sabadchiDataStore.edit { it[Keys.BUDGET_WARNING_PERCENT] = percent.coerceIn(50, 95) }
    }

    suspend fun setPin(pin: String) {
        val salt = SecurityUtils.generateSalt()
        val hash = SecurityUtils.hashPin(pin, salt)
        context.sabadchiDataStore.edit {
            it[Keys.PIN_SALT] = salt
            it[Keys.PIN_HASH] = hash
            it[Keys.PIN_LOCK_ENABLED] = true
        }
    }

    suspend fun disablePin() {
        context.sabadchiDataStore.edit {
            it[Keys.PIN_LOCK_ENABLED] = false
            it[Keys.PIN_HASH] = ""
            it[Keys.PIN_SALT] = ""
        }
    }

    suspend fun setPremium(isPremium: Boolean) {
        context.sabadchiDataStore.edit { it[Keys.IS_PREMIUM] = isPremium }
    }

    suspend fun setLastBackupMillis(millis: Long) {
        context.sabadchiDataStore.edit { it[Keys.LAST_BACKUP_MILLIS] = millis }
    }
}
