package com.example.data.repository

import com.example.data.local.JsonAssetLoader
import com.example.data.local.PawfectPreferencesDataStore
import com.example.data.model.LifestyleAnswers
import com.example.data.model.LifestyleQuestion
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

interface QuestionnaireRepository {
    suspend fun getQuestions(): List<LifestyleQuestion>
    val answersFlow: Flow<LifestyleAnswers>
    suspend fun saveAnswer(questionId: String, selectedOptionIds: Set<String>, currentIndex: Int)
    suspend fun saveStepIndex(index: Int)
    suspend fun markCompleted(answers: Map<String, Set<String>>, finalIndex: Int)
    suspend fun clearAnswers()
}

class LocalQuestionnaireRepository(
    private val assetLoader: JsonAssetLoader,
    private val dataStore: PawfectPreferencesDataStore
) : QuestionnaireRepository {

    private val mutex = Mutex()
    private var cachedQuestions: List<LifestyleQuestion>? = null

    override suspend fun getQuestions(): List<LifestyleQuestion> = mutex.withLock {
        cachedQuestions ?: assetLoader.loadQuestions().also { cachedQuestions = it }
    }

    override val answersFlow: Flow<LifestyleAnswers> = dataStore.lifestyleAnswersFlow

    override suspend fun saveAnswer(
        questionId: String,
        selectedOptionIds: Set<String>,
        currentIndex: Int
    ) {
        // Callers pass the full map through saveAllAnswers to avoid races; kept for contract clarity
        dataStore.saveCurrentQuestionIndex(currentIndex)
    }

    suspend fun saveAllAnswers(
        answers: Map<String, Set<String>>,
        currentIndex: Int,
        isCompleted: Boolean
    ) {
        dataStore.saveAnswers(answers, currentIndex, isCompleted)
    }

    override suspend fun saveStepIndex(index: Int) {
        dataStore.saveCurrentQuestionIndex(index)
    }

    override suspend fun markCompleted(answers: Map<String, Set<String>>, finalIndex: Int) {
        dataStore.saveAnswers(answers, finalIndex, isCompleted = true)
    }

    override suspend fun clearAnswers() {
        dataStore.clearAnswers()
    }
}
