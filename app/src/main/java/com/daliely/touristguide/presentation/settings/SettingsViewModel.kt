package com.daliely.touristguide.presentation.settings

import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.daliely.touristguide.data.remote.geoapify.GeoapifyApiConfig
import com.daliely.touristguide.domain.model.AppLanguage
import com.daliely.touristguide.domain.model.ThemeMode
import com.daliely.touristguide.domain.repository.PlacesLocalRepository
import com.daliely.touristguide.domain.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsUiState(
    val language: AppLanguage = AppLanguage.AR,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val apiKeyConfigured: Boolean = GeoapifyApiConfig.hasApiKey(),
    val cacheClearedMessage: Boolean = false
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val placesLocalRepository: PlacesLocalRepository
) : ViewModel() {

    private val _cacheCleared = kotlinx.coroutines.flow.MutableStateFlow(false)

    val uiState: StateFlow<SettingsUiState> = combine(
        settingsRepository.language,
        settingsRepository.themeMode,
        _cacheCleared
    ) { lang, theme, cleared ->
        SettingsUiState(
            language = lang,
            themeMode = theme,
            apiKeyConfigured = GeoapifyApiConfig.hasApiKey(),
            cacheClearedMessage = cleared
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SettingsUiState())

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch {
            settingsRepository.setLanguage(language)
            val locales = LocaleListCompat.forLanguageTags(language.tag)
            AppCompatDelegate.setApplicationLocales(locales)
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { settingsRepository.setThemeMode(mode) }
    }

    fun clearCache() {
        viewModelScope.launch {
            placesLocalRepository.clearCache()
            placesLocalRepository.clearRecentPlaces()
            _cacheCleared.value = true
        }
    }

    fun consumeCacheClearedMessage() { _cacheCleared.value = false }
}
