package com.example.data.repository

import com.example.data.local.PawfectPreferencesDataStore
import com.example.data.model.ThemeMode
import com.example.data.model.UnitSystem
import com.example.data.model.UserPreferences
import kotlinx.coroutines.flow.Flow

interface UserPreferencesRepository {
    val preferencesFlow: Flow<UserPreferences>
    suspend fun setOnboardingCompleted(completed: Boolean)
    suspend fun updateProfile(displayName: String, region: String)
    suspend fun updateThemeMode(themeMode: ThemeMode)
    suspend fun updateUnitSystem(unitSystem: UnitSystem)
}

class DataStoreUserPreferencesRepository(
    private val dataStore: PawfectPreferencesDataStore
) : UserPreferencesRepository {

    override val preferencesFlow: Flow<UserPreferences> = dataStore.userPreferencesFlow

    override suspend fun setOnboardingCompleted(completed: Boolean) =
        dataStore.setOnboardingCompleted(completed)

    override suspend fun updateProfile(displayName: String, region: String) =
        dataStore.updateProfile(displayName, region)

    override suspend fun updateThemeMode(themeMode: ThemeMode) =
        dataStore.updateThemeMode(themeMode)

    override suspend fun updateUnitSystem(unitSystem: UnitSystem) =
        dataStore.updateUnitSystem(unitSystem)
}
