package com.example.data.model

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class BreedCatalogPayload(
    val schemaVersion: Int,
    val phaseNote: String,
    val breeds: List<DogBreed>
)

@JsonClass(generateAdapter = true)
data class DogBreed(
    val id: String,
    val name: String,
    val otherNames: List<String> = emptyList(),
    val regionOfOrigin: String,
    val category: String,
    val isMixedBreed: Boolean = false,
    val isRegionalVariety: Boolean = false,
    val size: String,
    val energyLevel: Int,
    val coatType: String,
    val sheddingLevel: Int,
    val groomingMinutesPerWeek: Int,
    val barkTendency: Int,
    val trainability: Int,
    val apartmentFriendly: Int,
    val goodWithKids: Int,
    val goodWithPets: Int,
    val climateTolerance: List<String>,
    val monthlyCostUsdMin: Int,
    val monthlyCostUsdMax: Int,
    val lifespanMinYears: Int,
    val lifespanMaxYears: Int,
    val weightMinKg: Int,
    val weightMaxKg: Int,
    val heightMinCm: Int,
    val heightMaxCm: Int,
    val exerciseMinutesPerDay: Int,
    val temperamentTraits: List<String>,
    val summary: String,
    val history: String,
    val careNotes: String,
    val healthNotes: String,
    val welfareNotes: String,
    val idealOwnerProfile: String,
    val imageResName: String? = null,
    val imageUrl: String? = null,
    val coatHexPrimary: String = "#C59B6D",
    val coatHexSecondary: String = "#E8D5B7"
) {
    fun formattedWeight(useImperial: Boolean): String {
        return if (useImperial) {
            val minLb = (weightMinKg * 2.20462).toInt()
            val maxLb = (weightMaxKg * 2.20462).toInt()
            "$minLb–$maxLb lb"
        } else {
            "$weightMinKg–$weightMaxKg kg"
        }
    }

    fun formattedHeight(useImperial: Boolean): String {
        return if (useImperial) {
            val minIn = (heightMinCm / 2.54).toInt()
            val maxIn = (heightMaxCm / 2.54).toInt()
            "$minIn–$maxIn in"
        } else {
            "$heightMinCm–$heightMaxCm cm"
        }
    }

    fun formattedLifespan(): String = "$lifespanMinYears–$lifespanMaxYears yrs"

    fun formattedMonthlyCost(): String = "$$monthlyCostUsdMin–$$monthlyCostUsdMax/mo"

    fun energyLabel(): String = when (energyLevel) {
        1 -> "Calm"
        2 -> "Relaxed"
        3 -> "Moderate"
        4 -> "Active"
        else -> "Very High"
    }

    fun sheddingLabel(): String = when (sheddingLevel) {
        1 -> "Minimal"
        2 -> "Low"
        3 -> "Moderate"
        4 -> "Heavy"
        else -> "Very Heavy"
    }

    fun noiseLabel(): String = when (barkTendency) {
        1 -> "Quiet"
        2 -> "Low"
        3 -> "Moderate"
        4 -> "Vocal"
        else -> "Very Vocal"
    }
}

enum class BreedSizeFilter(val label: String) {
    ALL("All Sizes"),
    SMALL("Small"),
    MEDIUM("Medium"),
    LARGE("Large"),
    GIANT("Giant")
}
