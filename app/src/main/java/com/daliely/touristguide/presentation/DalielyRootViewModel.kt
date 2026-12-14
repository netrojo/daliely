package com.daliely.touristguide.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.daliely.touristguide.domain.repository.SettingsRepository
import com.daliely.touristguide.util.LocaleUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DalielyRootViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository
) : ViewModel() {
    init {
        viewModelScope.launch {
            val lang = settingsRepository.language.first()
            LocaleUtils.applyLanguage(lang)
        }
    }
}
