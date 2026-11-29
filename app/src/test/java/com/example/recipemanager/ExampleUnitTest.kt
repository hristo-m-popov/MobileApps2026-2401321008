package com.example.recipemanager

import com.example.recipemanager.data.Recipe
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun recipeDataIsCreatedCorrectly() {

        val recipe = Recipe(
            name = "Pasta",
            category = "Main Course",
            preparationTime = 30,
            ingredients = "Pasta, tomato sauce",
            instructions = "Cook the pasta",
            isFavorite = true
        )

        assertEquals("Pasta", recipe.name)
        assertEquals("Main Course", recipe.category)
        assertEquals(30, recipe.preparationTime)
        assertTrue(recipe.isFavorite)
        assertFalse(recipe.id < 0)
    }
}