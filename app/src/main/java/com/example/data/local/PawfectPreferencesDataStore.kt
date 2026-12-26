package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.LifestyleAnswers
import com.example.data.model.ThemeMode
import com.example.data.model.UnitSystem
import com.example.data.model.UserPreferences
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.pawfectDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "pawfect_match_preferences"
)

class PawfectPreferencesDataStore(private val context: Context) {

    private val moshi = Moshi.Builder().build()
    private val mapType = Types.newParameterizedType(
        Map::class.java,
        String::class.java,
        Types.newParameterizedType(List::class.java, String::class.java)
    )
    private val answersAdapter = moshi.adapter<Map<String, List<String>>>(mapType)

    private object Keys {
        val FAVORITE_IDS = stringSetPreferencesKey("favorite_breed_ids")
        val ANSWERS_JSON = stringPreferencesKey("questionnaire_answers_json")
        val LAST_QUESTION_INDEX = intPreferencesKey("last_question_index")
        val ASSESSMENT_COMPLETED = booleanPreferencesKey("assessment_completed")
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val DISPLAY_NAME = stringPreferencesKey("display_name")
        val REGION = stringPreferencesKey("region")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val UNIT_SYSTEM = stringPreferencesKey("unit_system")
    }

    val favoriteBreedIdsFlow: Flow<Set<String>> = context.pawfectDataStore.data.map { prefs ->
        prefs[Keys.FAVORITE_IDS].orEmpty()
    }

    val lifestyleAnswersFlow: Flow<LifestyleAnswers> = context.pawfectDataStore.data.map { prefs ->
        val decoded = prefs[Keys.ANSWERS_JSON]?.let { raw ->
            runCatching { answersAdapter.fromJson(raw) }.getOrNull()
        }.orEmpty()
            .mapValues { (_, list) -> list.toSet() }
        LifestyleAnswers(
            answersByQuestionId = decoded,
            lastQuestionIndex = prefs[Keys.LAST_QUESTION_INDEX] ?: 0,
            isAssessmentCompleted = prefs[Keys.ASSESSMENT_COMPLETED] ?: false
        )
    }

    val userPreferencesFlow: Flow<UserPreferences> = context.pawfectDataStore.data.map { prefs ->
        UserPreferences(
            displayName = prefs[Keys.DISPLAY_NAME].orEmpty(),
            region = prefs[Keys.REGION].orEmpty(),
            themeMode = ThemeMode.fromId(prefs[Keys.THEME_MODE]),
            unitSystem = UnitSystem.fromId(prefs[Keys.UNIT_SYSTEM]),
            hasCompletedOnboarding = prefs[Keys.ONBOARDING_COMPLETED] ?: false
        )
    }

    suspend fun setFavorite(breedId: String, favorite: Boolean) {
        context.pawfectDataStore.edit { prefs ->
            val current = prefs[Keys.FAVORITE_IDS].orEmpty().toMutableSet()
            if (favorite) current.add(breedId) else current.remove(breedId)
            prefs[Keys.FAVORITE_IDS] = current
        }
    }

    suspend fun toggleFavorite(breedId: String): Boolean {
        var isNowFavorite = false
        context.pawfectDataStore.edit { prefs ->
            val current = prefs[Keys.FAVORITE_IDS].orEmpty().toMutableSet()
            isNowFavorite = if (current.contains(breedId)) {
                current.remove(breedId)
                false
            } else {
                current.add(breedId)
                true
            }
            prefs[Keys.FAVORITE_IDS] = current
        }
        return isNowFavorite
    }

    suspend fun saveAnswers(
        answers: Map<String, Set<String>>,
        lastQuestionIndex: Int,
        isCompleted: Boolean
    ) {
        val serializable = answers.mapValues { (_, set) -> set.toList() }
        val json = answersAdapter.toJson(serializable)
        context.pawfectDataStore.edit { prefs ->
            prefs[Keys.ANSWERS_JSON] = json
            prefs[Keys.LAST_QUESTION_INDEX] = lastQuestionIndex
            prefs[Keys.ASSESSMENT_COMPLETED] = isCompleted
        }
    }

    suspend fun saveCurrentQuestionIndex(index: Int) {
        context.pawfectDataStore.edit { prefs ->
            prefs[Keys.LAST_QUESTION_INDEX] = index
        }
    }

    suspend fun clearAnswers() {
        context.pawfectDataStore.edit { prefs ->
            prefs.remove(Keys.ANSWERS_JSON)
            prefs[Keys.LAST_QUESTION_INDEX] = 0
            prefs[Keys.ASSESSMENT_COMPLETED] = false
        }
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.pawfectDataStore.edit { prefs ->
            prefs[Keys.ONBOARDING_COMPLETED] = completed
        }
    }

    suspend fun updateProfile(displayName: String, region: String) {
        context.pawfectDataStore.edit { prefs ->
            prefs[Keys.DISPLAY_NAME] = displayName.trim()
            prefs[Keys.REGION] = region.trim()
        }
    }

    suspend fun updateThemeMode(themeMode: ThemeMode) {
        context.pawfectDataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = themeMode.id
        }
    }

    suspend fun updateUnitSystem(unitSystem: UnitSystem) {
        context.pawfectDataStore.edit { prefs ->
            prefs[Keys.UNIT_SYSTEM] = unitSystem.id
        }
    }
}
