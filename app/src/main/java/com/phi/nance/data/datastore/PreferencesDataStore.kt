package com.phi.nance.data.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "phinance_prefs")

class PreferencesDataStore(private val context: Context) {

    private object Keys {
        val CURRENCY           = stringPreferencesKey("currency")
        val THEME_MODE         = stringPreferencesKey("theme_mode")
        val ACCENT_COLOR       = stringPreferencesKey("accent_color")
        val NAV_HIDDEN         = booleanPreferencesKey("nav_hidden_mode")
        val DAILY_CAP          = doublePreferencesKey("daily_cap")
        val YEARLY_CAP         = doublePreferencesKey("yearly_cap")
        val MONTHLY_CAP        = doublePreferencesKey("monthly_cap")
        val ONBOARDING_COMPLETE = booleanPreferencesKey("onboarding_complete")
    }

    val userPreferences: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        UserPreferences(
            currency     = prefs[Keys.CURRENCY] ?: "USD",
            themeMode    = prefs[Keys.THEME_MODE]?.let {
                runCatching { ThemeMode.valueOf(it) }.getOrNull()
            } ?: ThemeMode.SYSTEM,
            accentColor  = prefs[Keys.ACCENT_COLOR]?.let {
                runCatching { AccentColor.valueOf(it) }.getOrNull()
            } ?: AccentColor.VIOLET,
            navHiddenMode       = prefs[Keys.NAV_HIDDEN] ?: false,
            dailyCap            = prefs[Keys.DAILY_CAP]   ?: 0.0,
            yearlyCap           = prefs[Keys.YEARLY_CAP]  ?: 0.0,
            monthlyCap          = prefs[Keys.MONTHLY_CAP] ?: 0.0,
            onboardingComplete  = prefs[Keys.ONBOARDING_COMPLETE] ?: false
        )
    }

    suspend fun updateCurrency(currency: String) =
        context.dataStore.edit { it[Keys.CURRENCY] = currency }

    suspend fun updateThemeMode(mode: ThemeMode) =
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }

    suspend fun updateAccentColor(color: AccentColor) =
        context.dataStore.edit { it[Keys.ACCENT_COLOR] = color.name }

    suspend fun updateNavHiddenMode(hidden: Boolean) =
        context.dataStore.edit { it[Keys.NAV_HIDDEN] = hidden }

    suspend fun updateDailyCap(cap: Double) =
        context.dataStore.edit { it[Keys.DAILY_CAP] = cap }

    suspend fun updateYearlyCap(cap: Double) =
        context.dataStore.edit { it[Keys.YEARLY_CAP] = cap }

    suspend fun updateMonthlyCap(cap: Double) =
        context.dataStore.edit { it[Keys.MONTHLY_CAP] = cap }

    suspend fun setOnboardingComplete(complete: Boolean) =
        context.dataStore.edit { it[Keys.ONBOARDING_COMPLETE] = complete }
}
