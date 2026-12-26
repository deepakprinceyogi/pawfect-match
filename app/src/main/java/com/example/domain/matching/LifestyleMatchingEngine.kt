package com.example.domain.matching

import com.example.data.model.DogBreed
import com.example.data.model.LifestyleAnswers
import com.example.data.model.LifestyleQuestion
import com.example.data.model.QuestionCategory

/**
 * Transparent compatibility scoring contract prepared for Phase 4.
 *
 * Phase 1 intentionally does NOT generate fake scores or random rankings.
 * When Phase 2 (40+ adaptive questions) and Phase 3 (100+ worldwide breeds)
 * are complete, a deterministic, explainable weighted scoring implementation
 * will plug directly into this interface.
 */
interface LifestyleMatchingEngine {
    val engineVersion: String

    fun evaluate(
        breed: DogBreed,
        questions: List<LifestyleQuestion>,
        answers: LifestyleAnswers
    ): CompatibilityReport

    fun rankBreeds(
        breeds: List<DogBreed>,
        questions: List<LifestyleQuestion>,
        answers: LifestyleAnswers
    ): List<CompatibilityReport>
}

data class CompatibilityReport(
    val breedId: String,
    val overallScorePercent: Int?,
    val factorBreakdowns: List<CompatibilityFactor>,
    val welfareWarnings: List<WelfareWarning>,
    val summaryExplanation: String,
    val status: EvaluationStatus
)

enum class EvaluationStatus {
    READY_FOR_PHASE_4,
    INSUFFICIENT_ANSWERS,
    COMPUTED
}

data class CompatibilityFactor(
    val category: QuestionCategory,
    val weight: Double,
    val normalizedScore: Double,
    val explanation: String
)

data class WelfareWarning(
    val severity: WarningSeverity,
    val title: String,
    val guidance: String
)

enum class WarningSeverity {
    INFO,
    CAUTION,
    CRITICAL
}

/**
 * Phase 1 architectural implementation that honors transparency:
 * it never invents synthetic match percentages and explicitly marks
 * evaluations as awaiting Phase 4 weighted scoring calibration.
 */
class Phase1DeferredMatchingEngine : LifestyleMatchingEngine {
    override val engineVersion: String = "phase1-architecture-contract"

    override fun evaluate(
        breed: DogBreed,
        questions: List<LifestyleQuestion>,
        answers: LifestyleAnswers
    ): CompatibilityReport {
        val answered = answers.answeredCount(questions)
        return CompatibilityReport(
            breedId = breed.id,
            overallScorePercent = null,
            factorBreakdowns = emptyList(),
            welfareWarnings = emptyList(),
            summaryExplanation = if (answered == 0) {
                "Complete your lifestyle assessment so future compatibility scoring can evaluate ${breed.name}."
            } else {
                "$answered lifestyle categories saved locally. Transparent weighted scoring for ${breed.name} arrives in Phase 4."
            },
            status = if (answered == 0) {
                EvaluationStatus.INSUFFICIENT_ANSWERS
            } else {
                EvaluationStatus.READY_FOR_PHASE_4
            }
        )
    }

    override fun rankBreeds(
        breeds: List<DogBreed>,
        questions: List<LifestyleQuestion>,
        answers: LifestyleAnswers
    ): List<CompatibilityReport> = breeds.map { evaluate(it, questions, answers) }
}
