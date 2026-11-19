package com.example.recipemanager.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.recipemanager.data.Recipe
import com.example.recipemanager.repository.RecipeRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class RecipeViewModel(
    private val repository: RecipeRepository
) : ViewModel() {

    val allRecipes: Flow<List<Recipe>> =
        repository.getAllRecipes()

    val favoriteRecipes: Flow<List<Recipe>> =
        repository.getFavoriteRecipes()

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

    suspend fun getRecipeById(id: Int): Recipe? {
        return repository.getRecipeById(id)
    }
}
