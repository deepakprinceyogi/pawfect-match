package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.DogBreed
import com.example.data.model.UnitSystem
import com.example.data.repository.BreedRepository
import com.example.data.repository.FavoritesRepository
import com.example.data.repository.UserPreferencesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class FavoriteSort(val label: String) {
    NAME("Name"),
    SIZE("Size"),
    ENERGY("Energy")
}

data class FavoritesUiState(
    val isLoading: Boolean = true,
    val favoriteBreeds: List<DogBreed> = emptyList(),
    val sort: FavoriteSort = FavoriteSort.NAME,
    val useImperial: Boolean = false
)

class FavoritesViewModel(
    private val breedRepository: BreedRepository,
    private val favoritesRepository: FavoritesRepository,
    preferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val _allBreeds = MutableStateFlow<List<DogBreed>>(emptyList())
    private val _isLoading = MutableStateFlow(true)
    private val _sort = MutableStateFlow(FavoriteSort.NAME)

    val uiState: StateFlow<FavoritesUiState> = combine(
        _isLoading,
        _allBreeds,
        favoritesRepository.favoriteIdsFlow,
        _sort,
        preferencesRepository.preferencesFlow
    ) { loading, breeds, favIds, sort, prefs ->
        val saved = breeds.filter { it.id in favIds }
        val sorted = when (sort) {
            FavoriteSort.NAME -> saved.sortedBy { it.name }
            FavoriteSort.SIZE -> saved.sortedBy { sizeRank(it.size) }
            FavoriteSort.ENERGY -> saved.sortedBy { it.energyLevel }
        }
        FavoritesUiState(
            isLoading = loading,
            favoriteBreeds = sorted,
            sort = sort,
            useImperial = prefs.unitSystem == UnitSystem.IMPERIAL
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = FavoritesUiState()
    )

    init {
        viewModelScope.launch {
            _allBreeds.value = breedRepository.getAllBreeds()
            _isLoading.value = false
        }
    }

    fun setSort(sort: FavoriteSort) {
        _sort.value = sort
    }

    fun removeFavorite(breedId: String) {
        viewModelScope.launch {
            favoritesRepository.setFavorite(breedId, false)
        }
    }

    fun restoreFavorite(breedId: String) {
        viewModelScope.launch {
            favoritesRepository.setFavorite(breedId, true)
        }
    }

    private fun sizeRank(size: String): Int = when (size.lowercase()) {
        "small" -> 1
        "medium" -> 2
        "large" -> 3
        "giant" -> 4
        else -> 5
    }
}
