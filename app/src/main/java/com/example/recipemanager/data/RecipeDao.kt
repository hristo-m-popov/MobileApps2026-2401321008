package com.example.recipemanager.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface RecipeDao {

    // CREATE - Insert a new recipe
    @Insert
    suspend fun insertRecipe(recipe: Recipe)

    // READ - Get all recipes
    @Query("SELECT * FROM recipes ORDER BY id DESC")
    fun getAllRecipes(): Flow<List<Recipe>>

    // READ - Get a recipe by ID
    @Query("SELECT * FROM recipes WHERE id = :recipeId")
    suspend fun getRecipeById(recipeId: Int): Recipe?

    // UPDATE - Update an existing recipe
    @Update
    suspend fun updateRecipe(recipe: Recipe)

    // DELETE - Delete a recipe
    @Delete
    suspend fun deleteRecipe(recipe: Recipe)

    @Query("SELECT * FROM recipes WHERE isFavorite = 1 ORDER BY id DESC")
    fun getFavoriteRecipes(): Flow<List<Recipe>>

    @Query("UPDATE recipes SET isFavorite = :isFavorite WHERE id = :recipeId")
    suspend fun updateFavoriteStatus(
        recipeId: Int,
        isFavorite: Boolean
    )
}
