package com.example.data.repository

import com.example.data.local.PawfectPreferencesDataStore
import kotlinx.coroutines.flow.Flow

interface FavoritesRepository {
    val favoriteIdsFlow: Flow<Set<String>>
    suspend fun toggleFavorite(breedId: String): Boolean
    suspend fun setFavorite(breedId: String, favorite: Boolean)
}

class DataStoreFavoritesRepository(
    private val dataStore: PawfectPreferencesDataStore
) : FavoritesRepository {

    override val favoriteIdsFlow: Flow<Set<String>> = dataStore.favoriteBreedIdsFlow

    override suspend fun toggleFavorite(breedId: String): Boolean =
        dataStore.toggleFavorite(breedId)

    override suspend fun setFavorite(breedId: String, favorite: Boolean) =
        dataStore.setFavorite(breedId, favorite)
}
