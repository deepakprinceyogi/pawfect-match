package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.di.AppContainer

class PawfectViewModelFactory(
    private val container: AppContainer
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(MainViewModel::class.java) ->
                MainViewModel(
                    preferencesRepository = container.userPreferencesRepository
                ) as T

            modelClass.isAssignableFrom(BreedsViewModel::class.java) ->
                BreedsViewModel(
                    breedRepository = container.breedRepository,
                    favoritesRepository = container.favoritesRepository,
                    preferencesRepository = container.userPreferencesRepository
                ) as T

            modelClass.isAssignableFrom(QuestionnaireViewModel::class.java) ->
                QuestionnaireViewModel(
                    questionnaireRepository = container.questionnaireRepository
                ) as T

            modelClass.isAssignableFrom(FavoritesViewModel::class.java) ->
                FavoritesViewModel(
                    breedRepository = container.breedRepository,
                    favoritesRepository = container.favoritesRepository,
                    preferencesRepository = container.userPreferencesRepository
                ) as T

            modelClass.isAssignableFrom(ProfileViewModel::class.java) ->
                ProfileViewModel(
                    preferencesRepository = container.userPreferencesRepository,
                    questionnaireRepository = container.questionnaireRepository
                ) as T

            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
