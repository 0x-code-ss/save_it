package com.phi.nance.ui.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.phi.nance.data.datastore.AccentColor
import com.phi.nance.data.datastore.PreferencesDataStore
import com.phi.nance.data.datastore.ThemeMode
import com.phi.nance.data.datastore.UserPreferences
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SettingsUiState(
    val preferences: UserPreferences = UserPreferences(),
    val themeMode: ThemeMode         = ThemeMode.SYSTEM
)

class SettingsViewModel(
    private val preferencesDataStore: PreferencesDataStore
) : ViewModel() {

    val uiState: StateFlow<SettingsUiState> = preferencesDataStore.userPreferences
        .map { SettingsUiState(preferences = it, themeMode = it.themeMode) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SettingsUiState())

    fun updateCurrency(currency: String)  = viewModelScope.launch { preferencesDataStore.updateCurrency(currency) }
    fun updateThemeMode(mode: ThemeMode)  = viewModelScope.launch { preferencesDataStore.updateThemeMode(mode) }
    fun updateAccentColor(c: AccentColor) = viewModelScope.launch { preferencesDataStore.updateAccentColor(c) }
    fun updateNavHiddenMode(v: Boolean)   = viewModelScope.launch { preferencesDataStore.updateNavHiddenMode(v) }
    fun updateDailyCap(v: Double)         = viewModelScope.launch { preferencesDataStore.updateDailyCap(v) }
    fun updateYearlyCap(v: Double)        = viewModelScope.launch { preferencesDataStore.updateYearlyCap(v) }
    fun updateMonthlyCap(v: Double)       = viewModelScope.launch { preferencesDataStore.updateMonthlyCap(v) }
}
