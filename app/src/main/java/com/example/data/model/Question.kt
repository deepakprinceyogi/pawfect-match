package com.example.data.model

import com.squareup.moshi.JsonClass

enum class QuestionCategory(
    val id: String,
    val displayTitle: String,
    val shortTitle: String,
    val order: Int
) {
    LIVING_SITUATION("living_situation", "Living Situation", "Living", 1),
    HOME_ENVIRONMENT("home_environment", "Home Environment", "Home", 2),
    DAILY_ROUTINE("daily_routine", "Daily Routine", "Routine", 3),
    WORK_SCHEDULE("work_schedule", "Work Schedule", "Work", 4),
    EXERCISE_ACTIVITY("exercise_activity", "Exercise & Activity", "Exercise", 5),
    PERSONALITY_LIFESTYLE("personality_lifestyle", "Personality & Lifestyle", "Personality", 6),
    FAMILY_CHILDREN("family_children", "Family & Children", "Family", 7),
    EXISTING_PETS("existing_pets", "Existing Pets", "Pets", 8),
    DOG_SIZE("dog_size", "Dog Size Preference", "Size", 9),
    COAT_SHEDDING("coat_shedding", "Coat & Shedding", "Coat", 10),
    GROOMING_COMMITMENT("grooming_commitment", "Grooming Commitment", "Grooming", 11),
    NOISE_TOLERANCE("noise_tolerance", "Noise Tolerance", "Noise", 12),
    TRAINING_EXPERIENCE("training_experience", "Training Experience", "Training", 13),
    PUPPY_OR_ADULT("puppy_or_adult", "Puppy vs. Adult", "Age Stage", 14),
    BUDGET_FINANCE("budget_finance", "Budget & Finances", "Budget", 15),
    CLIMATE_LOCATION("climate_location", "Climate & Location", "Climate", 16),
    TRAVEL_FREQUENCY("travel_frequency", "Travel Frequency", "Travel", 17),
    VET_HEALTH("vet_health", "Vet Care & Health", "Health", 18),
    SPECIAL_NEEDS_ADOPTION("special_needs_adoption", "Special Needs & Adoption", "Adoption", 19),
    LONG_TERM_COMMITMENT("long_term_commitment", "Long-Term Commitment", "Commitment", 20);

    companion object {
        fun fromId(id: String): QuestionCategory =
            entries.find { it.id == id } ?: LIVING_SITUATION
    }
}

enum class SelectionType {
    SINGLE_SELECT,
    MULTI_SELECT
}

@JsonClass(generateAdapter = true)
data class QuestionBankPayload(
    val schemaVersion: Int,
    val phaseNote: String,
    val questions: List<LifestyleQuestion>
)

@JsonClass(generateAdapter = true)
data class LifestyleQuestion(
    val id: String,
    val categoryId: String,
    val stepOrder: Int,
    val title: String,
    val description: String,
    val helpTip: String,
    val selectionType: String,
    val required: Boolean = true,
    val options: List<QuestionOption>,
    val weightDomain: String,
    val phaseTag: String = "phase_1_core"
) {
    val category: QuestionCategory
        get() = QuestionCategory.fromId(categoryId)

    val type: SelectionType
        get() = if (selectionType == "MULTI_SELECT") {
            SelectionType.MULTI_SELECT
        } else {
            SelectionType.SINGLE_SELECT
        }
}

@JsonClass(generateAdapter = true)
data class QuestionOption(
    val id: String,
    val label: String,
    val subtitle: String,
    val tag: String
)

data class LifestyleAnswers(
    val answersByQuestionId: Map<String, Set<String>> = emptyMap(),
    val lastQuestionIndex: Int = 0,
    val isAssessmentCompleted: Boolean = false
) {
    fun answeredCount(questions: List<LifestyleQuestion>): Int =
        questions.count { !answersByQuestionId[it.id].isNullOrEmpty() }

    fun selectedOptionsFor(questionId: String): Set<String> =
        answersByQuestionId[questionId].orEmpty()
}
