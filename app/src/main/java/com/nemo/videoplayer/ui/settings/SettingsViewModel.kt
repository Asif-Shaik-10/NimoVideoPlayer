package com.nemo.videoplayer.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nemo.videoplayer.domain.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    val isDarkMode: StateFlow<Boolean> = settingsRepository.isDarkMode
        .stateIn(viewModelScope, SharingStarted.Eagerly, true)

    val isOnboardingCompleted: Flow<Boolean> = settingsRepository.isOnboardingCompleted

    val gesturesEnabled: StateFlow<Boolean> = settingsRepository.gesturesEnabled
        .stateIn(viewModelScope, SharingStarted.Lazily, true)

    val autoRotate: StateFlow<Boolean> = settingsRepository.autoRotate
        .stateIn(viewModelScope, SharingStarted.Lazily, true)

    val backgroundPlayback: StateFlow<Boolean> = settingsRepository.backgroundPlayback
        .stateIn(viewModelScope, SharingStarted.Lazily, false)

    val resumePlayback: StateFlow<Boolean> = settingsRepository.resumePlayback
        .stateIn(viewModelScope, SharingStarted.Lazily, true)

    val defaultSpeed: StateFlow<Float> = settingsRepository.defaultPlaybackSpeed
        .stateIn(viewModelScope, SharingStarted.Lazily, 1.0f)

    fun completeOnboarding() {
        viewModelScope.launch {
            settingsRepository.setOnboardingCompleted(true)
        }
    }

    fun toggleDarkMode() {
        viewModelScope.launch {
            settingsRepository.setDarkMode(!isDarkMode.value)
        }
    }

    fun toggleGestures() {
        viewModelScope.launch {
            settingsRepository.setGesturesEnabled(!gesturesEnabled.value)
        }
    }

    fun toggleAutoRotate() {
        viewModelScope.launch {
            settingsRepository.setAutoRotate(!autoRotate.value)
        }
    }

    fun toggleBackgroundPlayback() {
        viewModelScope.launch {
            settingsRepository.setBackgroundPlayback(!backgroundPlayback.value)
        }
    }

    fun toggleResumePlayback() {
        viewModelScope.launch {
            settingsRepository.setResumePlayback(!resumePlayback.value)
        }
    }

    fun setDefaultSpeed(speed: Float) {
        viewModelScope.launch {
            settingsRepository.setDefaultPlaybackSpeed(speed)
        }
    }
}
