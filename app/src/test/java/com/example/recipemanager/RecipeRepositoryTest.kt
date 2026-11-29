package com.example.recipemanager

import com.example.recipemanager.data.Recipe
import com.example.recipemanager.repository.RecipeRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test

class RecipeRepositoryTest {

    private val fakeDao = FakeRecipeDao()
    private val repository = RecipeRepository(fakeDao)

    private fun createRecipe(
        name: String = "Pasta",
        isFavorite: Boolean = false
    ): Recipe {
        return Recipe(
            name = name,
            category = "Main Course",
            preparationTime = 30,
            ingredients = "Pasta, tomato sauce",
            instructions = "Cook the pasta",
            isFavorite = isFavorite
        )
    }

    @Test
    fun insertRecipe_recipeIsSaved() = runTest {
        val recipe = createRecipe()

        repository.insertRecipe(recipe)

        val recipes = repository.getAllRecipes().first()

        assertEquals(1, recipes.size)
        assertEquals("Pasta", recipes[0].name)
    }

    @Test
    fun getRecipeById_returnsCorrectRecipe() = runTest {
        repository.insertRecipe(createRecipe())

        val recipe = repository.getRecipeById(1)

        assertNotNull(recipe)
        assertEquals("Pasta", recipe?.name)
    }

    @Test
    fun updateRecipe_changesRecipeData() = runTest {
        repository.insertRecipe(createRecipe())

        val original = repository.getRecipeById(1)!!
        val updated = original.copy(name = "Updated Pasta")

        repository.updateRecipe(updated)

        val result = repository.getRecipeById(1)

        assertEquals("Updated Pasta", result?.name)
    }

    @Test
    fun deleteRecipe_removesRecipe() = runTest {
        repository.insertRecipe(createRecipe())

        val recipe = repository.getRecipeById(1)!!

        repository.deleteRecipe(recipe)

        val recipes = repository.getAllRecipes().first()

        assertTrue(recipes.isEmpty())
    }

    @Test
    fun getFavoriteRecipes_returnsOnlyFavorites() = runTest {
        repository.insertRecipe(createRecipe("Pasta", true))
        repository.insertRecipe(createRecipe("Pizza", false))
        repository.insertRecipe(createRecipe("Salad", true))

        val favorites = repository.getFavoriteRecipes().first()

        assertEquals(2, favorites.size)
        assertTrue(favorites.all { it.isFavorite })
    }
}