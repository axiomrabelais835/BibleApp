package com.example.myapplication.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.preferences.AppThemeSetting
import com.example.myapplication.data.preferences.UserPreferencesRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SettingsUiState(
    val fontSizeLevel: Int = 3,
    val themeSetting: AppThemeSetting = AppThemeSetting.SYSTEM
)

class SettingsViewModel(
    private val preferencesRepository: UserPreferencesRepository
) : ViewModel() {

    val uiState: StateFlow<SettingsUiState> = combine(
        preferencesRepository.fontSizeLevelFlow,
        preferencesRepository.appThemeFlow
    ) { fontSize, theme ->
        SettingsUiState(fontSizeLevel = fontSize, themeSetting = theme)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = SettingsUiState()
    )

    fun setFontSizeLevel(level: Int) {
        viewModelScope.launch {
            preferencesRepository.setFontSizeLevel(level)
        }
    }

    fun setAppTheme(theme: AppThemeSetting) {
        viewModelScope.launch {
            preferencesRepository.setAppTheme(theme)
        }
    }

    class Factory(private val preferencesRepository: UserPreferencesRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return SettingsViewModel(preferencesRepository) as T
        }
    }
}
