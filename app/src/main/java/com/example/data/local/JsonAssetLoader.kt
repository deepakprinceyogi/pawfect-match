package com.example.data.local

import android.content.Context
import com.example.data.model.BreedCatalogPayload
import com.example.data.model.DogBreed
import com.example.data.model.LifestyleQuestion
import com.example.data.model.QuestionBankPayload
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class JsonAssetLoader(private val context: Context) {

    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val breedAdapter = moshi.adapter(BreedCatalogPayload::class.java)
    private val questionAdapter = moshi.adapter(QuestionBankPayload::class.java)

    suspend fun loadBreeds(assetName: String = "breeds.json"): List<DogBreed> =
        withContext(Dispatchers.IO) {
            runCatching {
                val json = context.assets.open(assetName).bufferedReader().use { it.readText() }
                breedAdapter.fromJson(json)?.breeds.orEmpty()
            }.getOrDefault(emptyList())
        }

    suspend fun loadQuestions(assetName: String = "questions.json"): List<LifestyleQuestion> =
        withContext(Dispatchers.IO) {
            runCatching {
                val json = context.assets.open(assetName).bufferedReader().use { it.readText() }
                questionAdapter.fromJson(json)?.questions.orEmpty()
                    .sortedBy { it.stepOrder }
            }.getOrDefault(emptyList())
        }
}
