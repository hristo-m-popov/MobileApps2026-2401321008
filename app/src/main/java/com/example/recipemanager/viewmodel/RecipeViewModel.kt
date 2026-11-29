package com.example.recipemanager.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.recipemanager.data.Recipe
import com.example.recipemanager.repository.RecipeRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class RecipeViewModel(
    private val repository: RecipeRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    val allRecipes: Flow<List<Recipe>> = repository.getAllRecipes()
    val favoriteRecipes: Flow<List<Recipe>> = repository.getFavoriteRecipes()

    val filteredRecipes: StateFlow<List<Recipe>> = combine(
        repository.getAllRecipes(),
        _searchQuery,
        _selectedCategory
    ) { recipes, query, category ->
        recipes.filter { recipe ->
            val matchesCategory = when (category) {
                "Favorites" -> recipe.isFavorite
                "All" -> true
                else -> recipe.category == category
            }

            val matchesSearch = recipe.name.contains(
                query,
                ignoreCase = true
            )

            matchesCategory && matchesSearch
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setSelectedCategory(category: String) {
        _selectedCategory.value = category
    }

    suspend fun insertRecipe(recipe: Recipe) {
        repository.insertRecipe(recipe)
    }

    fun updateRecipe(recipe: Recipe) {
        viewModelScope.launch {
            repository.updateRecipe(recipe)
        }
    }

    fun deleteRecipe(recipe: Recipe) {
        viewModelScope.launch {
            repository.deleteRecipe(recipe)
        }
    }

    fun updateFavoriteStatus(recipeId: Int, isFavorite: Boolean) {
        viewModelScope.launch {
            repository.updateFavoriteStatus(recipeId, isFavorite)
        }
    }

    suspend fun getRecipeById(id: Int): Recipe? {
        return repository.getRecipeById(id)
    }
}
