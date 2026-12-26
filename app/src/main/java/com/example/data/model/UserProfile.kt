package com.example.data.model

enum class ThemeMode(val id: String, val label: String) {
    SYSTEM("system", "System"),
    LIGHT("light", "Warm Light"),
    DARK("dark", "Woodland Dark");

    companion object {
        fun fromId(id: String?): ThemeMode =
            entries.find { it.id == id } ?: SYSTEM
    }
}

enum class UnitSystem(val id: String, val label: String) {
    METRIC("metric", "Metric (kg, cm)"),
    IMPERIAL("imperial", "Imperial (lb, in)");

    companion object {
        fun fromId(id: String?): UnitSystem =
            entries.find { it.id == id } ?: METRIC
    }
}

data class UserPreferences(
    val displayName: String = "",
    val region: String = "",
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val unitSystem: UnitSystem = UnitSystem.METRIC,
    val hasCompletedOnboarding: Boolean = false
)
