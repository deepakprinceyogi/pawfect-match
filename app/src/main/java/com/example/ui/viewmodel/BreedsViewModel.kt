package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.BreedSizeFilter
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

data class BreedsUiState(
    val isLoading: Boolean = true,
    val allBreeds: List<DogBreed> = emptyList(),
    val filteredBreeds: List<DogBreed> = emptyList(),
    val categories: List<String> = listOf("All"),
    val searchQuery: String = "",
    val selectedCategory: String = "All",
    val selectedSize: BreedSizeFilter = BreedSizeFilter.ALL,
    val favoriteIds: Set<String> = emptySet(),
    val useImperial: Boolean = false
)

class BreedsViewModel(
    private val breedRepository: BreedRepository,
    private val favoritesRepository: FavoritesRepository,
    preferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val _allBreeds = MutableStateFlow<List<DogBreed>>(emptyList())
    private val _categories = MutableStateFlow<List<String>>(listOf("All"))
    private val _isLoading = MutableStateFlow(true)
    private val _searchQuery = MutableStateFlow("")
    private val _selectedCategory = MutableStateFlow("All")
    private val _selectedSize = MutableStateFlow(BreedSizeFilter.ALL)

    val uiState: StateFlow<BreedsUiState> = combine(
        combine(_isLoading, _allBreeds, _categories) { loading, breeds, cats ->
            Triple(loading, breeds, cats)
        },
        combine(_searchQuery, _selectedCategory, _selectedSize) { query, cat, size ->
            Triple(query, cat, size)
        },
        favoritesRepository.favoriteIdsFlow,
        preferencesRepository.preferencesFlow
    ) { (loading, breeds, cats), (query, cat, size), favIds, prefs ->
        val trimmed = query.trim().lowercase()
        val filtered = breeds.filter { breed ->
            val matchesCategory = when (cat) {
                "All" -> true
                "Mixed" -> breed.isMixedBreed || breed.category.equals("Mixed", ignoreCase = true)
                "Regional" -> breed.isRegionalVariety || breed.category.equals("Regional", ignoreCase = true)
                else -> breed.category.equals(cat, ignoreCase = true)
            }
            val matchesSize = when (size) {
                BreedSizeFilter.ALL -> true
                BreedSizeFilter.SMALL -> breed.size.equals("Small", ignoreCase = true)
                BreedSizeFilter.MEDIUM -> breed.size.equals("Medium", ignoreCase = true)
                BreedSizeFilter.LARGE -> breed.size.equals("Large", ignoreCase = true)
                BreedSizeFilter.GIANT -> breed.size.equals("Giant", ignoreCase = true)
            }
            val matchesQuery = trimmed.isEmpty() ||
                breed.name.lowercase().contains(trimmed) ||
                breed.otherNames.any { it.lowercase().contains(trimmed) } ||
                breed.regionOfOrigin.lowercase().contains(trimmed) ||
                breed.category.lowercase().contains(trimmed) ||
                breed.temperamentTraits.any { it.lowercase().contains(trimmed) }
            matchesCategory && matchesSize && matchesQuery
        }
        BreedsUiState(
            isLoading = loading,
            allBreeds = breeds,
            filteredBreeds = filtered,
            categories = cats,
            searchQuery = query,
            selectedCategory = cat,
            selectedSize = size,
            favoriteIds = favIds,
            useImperial = prefs.unitSystem == UnitSystem.IMPERIAL
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = BreedsUiState()
    )

    init {
        viewModelScope.launch {
            val breeds = breedRepository.getAllBreeds()
            val cats = buildList {
                add("All")
                val preferredOrder = listOf(
                    "Sporting", "Companion", "Herding", "Hound",
                    "Terrier", "Working", "Non-Sporting", "Mixed", "Regional"
                )
                preferredOrder.forEach { cat ->
                    if (breeds.any {
                            it.category.equals(cat, ignoreCase = true) ||
                                (cat == "Mixed" && it.isMixedBreed) ||
                                (cat == "Regional" && it.isRegionalVariety)
                        }
                    ) {
                        add(cat)
                    }
                }
            }
            _allBreeds.value = breeds
            _categories.value = cats
            _isLoading.value = false
        }
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun onCategorySelected(category: String) {
        _selectedCategory.value = category
    }

    fun onSizeSelected(size: BreedSizeFilter) {
        _selectedSize.value = size
    }

    fun clearFilters() {
        _searchQuery.value = ""
        _selectedCategory.value = "All"
        _selectedSize.value = BreedSizeFilter.ALL
    }

    fun toggleFavorite(breedId: String) {
        viewModelScope.launch {
            favoritesRepository.toggleFavorite(breedId)
        }
    }

    fun setFavorite(breedId: String, favorite: Boolean) {
        viewModelScope.launch {
            favoritesRepository.setFavorite(breedId, favorite)
        }
    }
}
