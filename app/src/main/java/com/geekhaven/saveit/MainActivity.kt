package com.geekhaven.saveit

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.geekhaven.saveit.ui.theme.SaveItTheme
import com.phi.nance.data.datastore.ThemeMode
import com.phi.nance.ui.navigation.NavGraph
import com.geekhaven.saveit.ui.screens.settings.SettingsViewModel
import org.koin.androidx.compose.koinViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val settingsViewModel: SettingsViewModel = koinViewModel()
            val uiState by settingsViewModel.uiState.collectAsStateWithLifecycle()
            val isDark = when (uiState.themeMode) {
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
            }
            SaveItTheme(darkTheme = isDark) {
                NavGraph()
            }
        }
    }
}
