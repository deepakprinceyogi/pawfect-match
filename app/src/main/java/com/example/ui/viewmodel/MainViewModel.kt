package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.UserPreferences
import com.example.data.repository.UserPreferencesRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AppRootState(
    val isReady: Boolean = false,
    val preferences: UserPreferences = UserPreferences()
)

class MainViewModel(
    private val preferencesRepository: UserPreferencesRepository
) : ViewModel() {

    val rootState: StateFlow<AppRootState> = preferencesRepository.preferencesFlow
        .map { prefs -> AppRootState(isReady = true, preferences = prefs) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = AppRootState(isReady = false)
        )

    fun completeOnboarding() {
        viewModelScope.launch {
            preferencesRepository.setOnboardingCompleted(true)
        }
    }
}
