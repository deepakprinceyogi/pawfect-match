package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.LifestyleAnswers
import com.example.data.model.LifestyleQuestion
import com.example.data.model.SelectionType
import com.example.data.repository.LocalQuestionnaireRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class QuestionnaireUiState(
    val isLoading: Boolean = true,
    val questions: List<LifestyleQuestion> = emptyList(),
    val currentIndex: Int = 0,
    val answers: Map<String, Set<String>> = emptyMap(),
    val isCompleted: Boolean = false,
    val showingSummary: Boolean = false,
    val validationError: String? = null,
    val navigatingForward: Boolean = true
) {
    val currentQuestion: LifestyleQuestion?
        get() = questions.getOrNull(currentIndex)

    val totalQuestions: Int
        get() = questions.size

    val answeredCount: Int
        get() = questions.count { !answers[it.id].isNullOrEmpty() }

    val progressFraction: Float
        get() = if (totalQuestions == 0) 0f else (currentIndex + 1).toFloat() / totalQuestions.toFloat()

    val completionFraction: Float
        get() = if (totalQuestions == 0) 0f else answeredCount.toFloat() / totalQuestions.toFloat()

    fun selectedOptions(questionId: String): Set<String> = answers[questionId].orEmpty()
}

class QuestionnaireViewModel(
    private val questionnaireRepository: LocalQuestionnaireRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(QuestionnaireUiState())
    val uiState: StateFlow<QuestionnaireUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val questions = questionnaireRepository.getQuestions()
            val saved: LifestyleAnswers = questionnaireRepository.answersFlow.first()
            val safeIndex = if (questions.isEmpty()) 0 else saved.lastQuestionIndex.coerceIn(0, questions.lastIndex)
            _uiState.value = QuestionnaireUiState(
                isLoading = false,
                questions = questions,
                currentIndex = safeIndex,
                answers = saved.answersByQuestionId,
                isCompleted = saved.isAssessmentCompleted,
                showingSummary = saved.isAssessmentCompleted
            )
        }
    }

    fun selectOption(question: LifestyleQuestion, optionId: String) {
        val currentMap = _uiState.value.answers.toMutableMap()
        val updatedSelection = when (question.type) {
            SelectionType.SINGLE_SELECT -> setOf(optionId)
            SelectionType.MULTI_SELECT -> {
                val existing = currentMap[question.id].orEmpty().toMutableSet()
                if (optionId in existing) existing.remove(optionId) else existing.add(optionId)
                existing
            }
        }
        if (updatedSelection.isEmpty()) {
            currentMap.remove(question.id)
        } else {
            currentMap[question.id] = updatedSelection
        }
        val currentIndex = _uiState.value.currentIndex
        val stillCompleted = _uiState.value.isCompleted &&
            _uiState.value.questions.all { !currentMap[it.id].isNullOrEmpty() }

        _uiState.update {
            it.copy(
                answers = currentMap,
                validationError = null,
                isCompleted = stillCompleted
            )
        }

        viewModelScope.launch {
            questionnaireRepository.saveAllAnswers(currentMap, currentIndex, stillCompleted)
        }
    }

    fun continueToNext() {
        val state = _uiState.value
        val question = state.currentQuestion ?: return
        val selected = state.selectedOptions(question.id)

        if (question.required && selected.isEmpty()) {
            _uiState.update {
                it.copy(validationError = "Please choose at least one option to continue.")
            }
            return
        }

        if (state.currentIndex >= state.questions.lastIndex) {
            _uiState.update {
                it.copy(
                    isCompleted = true,
                    showingSummary = true,
                    validationError = null
                )
            }
            viewModelScope.launch {
                questionnaireRepository.markCompleted(state.answers, state.currentIndex)
            }
        } else {
            val nextIndex = state.currentIndex + 1
            _uiState.update {
                it.copy(
                    currentIndex = nextIndex,
                    validationError = null,
                    navigatingForward = true,
                    showingSummary = false
                )
            }
            viewModelScope.launch {
                questionnaireRepository.saveStepIndex(nextIndex)
            }
        }
    }

    fun goBack(): Boolean {
        val state = _uiState.value
        if (state.showingSummary) {
            _uiState.update { it.copy(showingSummary = false, navigatingForward = false) }
            return true
        }
        if (state.currentIndex > 0) {
            val prevIndex = state.currentIndex - 1
            _uiState.update {
                it.copy(
                    currentIndex = prevIndex,
                    validationError = null,
                    navigatingForward = false
                )
            }
            viewModelScope.launch {
                questionnaireRepository.saveStepIndex(prevIndex)
            }
            return true
        }
        return false
    }

    fun jumpToQuestion(index: Int) {
        val state = _uiState.value
        if (index !in state.questions.indices) return
        val movingForward = index >= state.currentIndex
        _uiState.update {
            it.copy(
                currentIndex = index,
                showingSummary = false,
                validationError = null,
                navigatingForward = movingForward
            )
        }
        viewModelScope.launch {
            questionnaireRepository.saveStepIndex(index)
        }
    }

    fun openSummary() {
        _uiState.update { it.copy(showingSummary = true, validationError = null) }
    }

    fun restartAssessment() {
        _uiState.update {
            it.copy(
                currentIndex = 0,
                answers = emptyMap(),
                isCompleted = false,
                showingSummary = false,
                validationError = null,
                navigatingForward = false
            )
        }
        viewModelScope.launch {
            questionnaireRepository.clearAnswers()
        }
    }
}
