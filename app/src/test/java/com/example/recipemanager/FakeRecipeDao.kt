package com.example.recipemanager

import com.example.recipemanager.data.Recipe
import com.example.recipemanager.data.RecipeDao
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map

class FakeRecipeDao : RecipeDao {

    private val recipes = MutableStateFlow<List<Recipe>>(emptyList())

    override suspend fun insertRecipe(recipe: Recipe) {
        val newRecipe = recipe.copy(id = nextId())
        recipes.value = recipes.value + newRecipe
    }

    override fun getAllRecipes(): Flow<List<Recipe>> {
        return recipes.asStateFlow()
    }

    override suspend fun getRecipeById(recipeId: Int): Recipe? {
        return recipes.value.find { it.id == recipeId }
    }

    override suspend fun updateRecipe(recipe: Recipe) {
        recipes.value = recipes.value.map {
            if (it.id == recipe.id) recipe else it
        }
    }

    override suspend fun deleteRecipe(recipe: Recipe) {
        recipes.value = recipes.value.filterNot {
            it.id == recipe.id
        }
    }

    override fun getFavoriteRecipes(): Flow<List<Recipe>> {
        return recipes.map { list ->
            list.filter { it.isFavorite }
        }
    }

    override suspend fun updateFavoriteStatus(
        recipeId: Int,
        isFavorite: Boolean
    ) {
        recipes.value = recipes.value.map {
            if (it.id == recipeId) it.copy(isFavorite = isFavorite) else it
        }
    }

    private fun nextId(): Int {
        return (recipes.value.maxOfOrNull { it.id } ?: 0) + 1
    }
}