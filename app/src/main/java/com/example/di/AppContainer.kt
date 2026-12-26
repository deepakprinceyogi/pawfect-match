package com.example.di

import android.content.Context
import com.example.data.local.JsonAssetLoader
import com.example.data.local.PawfectPreferencesDataStore
import com.example.data.repository.BreedRepository
import com.example.data.repository.DataStoreFavoritesRepository
import com.example.data.repository.DataStoreUserPreferencesRepository
import com.example.data.repository.FavoritesRepository
import com.example.data.repository.LocalBreedRepository
import com.example.data.repository.LocalQuestionnaireRepository
import com.example.data.repository.UserPreferencesRepository
import com.example.domain.matching.LifestyleMatchingEngine
import com.example.domain.matching.Phase1DeferredMatchingEngine

class AppContainer(context: Context) {
    private val appContext = context.applicationContext
    private val jsonAssetLoader = JsonAssetLoader(appContext)
    private val preferencesDataStore = PawfectPreferencesDataStore(appContext)

    val breedRepository: BreedRepository = LocalBreedRepository(jsonAssetLoader)
    val questionnaireRepository = LocalQuestionnaireRepository(jsonAssetLoader, preferencesDataStore)
    val favoritesRepository: FavoritesRepository = DataStoreFavoritesRepository(preferencesDataStore)
    val userPreferencesRepository: UserPreferencesRepository =
        DataStoreUserPreferencesRepository(preferencesDataStore)
    val matchingEngine: LifestyleMatchingEngine = Phase1DeferredMatchingEngine()
}
