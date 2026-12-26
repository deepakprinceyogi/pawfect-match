package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.ThemeMode
import com.example.data.model.UnitSystem
import com.example.data.model.UserPreferences
import com.example.data.repository.LocalQuestionnaireRepository
import com.example.data.repository.UserPreferencesRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ProfileUiState(
    val preferences: UserPreferences = UserPreferences(),
    val answeredCategoriesCount: Int = 0,
    val assessmentCompleted: Boolean = false
)

class ProfileViewModel(
    private val preferencesRepository: UserPreferencesRepository,
    private val questionnaireRepository: LocalQuestionnaireRepository
) : ViewModel() {

    val uiState: StateFlow<ProfileUiState> = combine(
        preferencesRepository.preferencesFlow,
        questionnaireRepository.answersFlow
    ) { prefs, answers ->
        ProfileUiState(
            preferences = prefs,
            answeredCategoriesCount = answers.answersByQuestionId.count { it.value.isNotEmpty() },
            assessmentCompleted = answers.isAssessmentCompleted
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ProfileUiState()
    )

    fun updateProfile(displayName: String, region: String) {
        viewModelScope.launch {
            preferencesRepository.updateProfile(displayName, region)
        }
    }

    fun updateThemeMode(themeMode: ThemeMode) {
        viewModelScope.launch {
            preferencesRepository.updateThemeMode(themeMode)
        }
    }

    fun updateUnitSystem(unitSystem: UnitSystem) {
        viewModelScope.launch {
            preferencesRepository.updateUnitSystem(unitSystem)
        }
    }

    fun clearAssessmentAnswers() {
        viewModelScope.launch {
            questionnaireRepository.clearAnswers()
        }
    }

    fun replayOnboarding() {
        viewModelScope.launch {
            preferencesRepository.setOnboardingCompleted(false)
        }
    }
}
