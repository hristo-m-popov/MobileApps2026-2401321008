package com.example.recipemanager.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "recipes")
data class Recipe(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val name: String,

    val category: String,

    val preparationTime: Int,

    val ingredients: String,

    val instructions: String,

    val isFavorite: Boolean = false
)
