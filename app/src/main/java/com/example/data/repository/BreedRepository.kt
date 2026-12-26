package com.example.data.repository

import com.example.data.local.JsonAssetLoader
import com.example.data.model.DogBreed
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

interface BreedRepository {
    suspend fun getAllBreeds(): List<DogBreed>
    suspend fun getBreedById(id: String): DogBreed?
    suspend fun getCategories(): List<String>
}

class LocalBreedRepository(
    private val assetLoader: JsonAssetLoader
) : BreedRepository {

    private val mutex = Mutex()
    private var cachedBreeds: List<DogBreed>? = null

    override suspend fun getAllBreeds(): List<DogBreed> = mutex.withLock {
        cachedBreeds ?: assetLoader.loadBreeds().also { cachedBreeds = it }
    }

    override suspend fun getBreedById(id: String): DogBreed? =
        getAllBreeds().find { it.id == id }

    override suspend fun getCategories(): List<String> {
        val cats = getAllBreeds().map { it.category }.distinct().sorted()
        return listOf("All") + cats
    }
}
