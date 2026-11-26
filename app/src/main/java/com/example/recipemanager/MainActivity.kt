
package com.example.recipemanager

import android.content.Intent
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.addTextChangedListener
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.example.recipemanager.data.RecipeDatabase
import com.example.recipemanager.repository.RecipeRepository
import com.example.recipemanager.viewmodel.RecipeViewModel
import com.example.recipemanager.viewmodel.RecipeViewModelFactory
import kotlinx.coroutines.launch
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.View
import android.util.TypedValue
import com.google.android.material.R as MaterialR

class MainActivity : AppCompatActivity() {

    private lateinit var viewModel: RecipeViewModel
    private lateinit var recipesContainer: LinearLayout

    private var selectedCategory = "All"
    private var allRecipesList = emptyList<com.example.recipemanager.data.Recipe>()

    private var searchQuery = ""
    private lateinit var etSearch: EditText

    private fun getThemeColor(attribute: Int): Int {
        val typedValue = TypedValue()

        theme.resolveAttribute(attribute, typedValue, true)

        return typedValue.data
    }

    private fun displayRecipes() {
        recipesContainer.removeAllViews()

        val filteredRecipes = allRecipesList.filter { recipe ->

            val matchesCategory = when (selectedCategory) {
                "Favorites" -> recipe.isFavorite
                "All" -> true
                else -> recipe.category == selectedCategory
            }

            val matchesSearch = recipe.name.contains(
                searchQuery,
                ignoreCase = true
            )

            matchesCategory && matchesSearch
        }

        if (filteredRecipes.isEmpty()) {
            val emptyText = TextView(this).apply {
                text = if (selectedCategory == "Favorites") {
                    "No favorite recipes yet. ❤️"
                } else {
                    "No recipes found."
                }
                textSize = 16f
                setTextColor(getThemeColor(MaterialR.attr.colorOnSurface))
                gravity = android.view.Gravity.CENTER
                setPadding(16, 32, 16, 32)
            }

            recipesContainer.addView(emptyText)
            return
        }

        filteredRecipes.forEach { recipe ->

            // Main card container
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(20, 16, 20, 16)

                background = GradientDrawable().apply {
                    setColor(getThemeColor(MaterialR.attr.colorSurface))
                    cornerRadius = 20f
                    setStroke(
                        1,
                        getThemeColor(MaterialR.attr.colorOutlineVariant)
                    )
                }

                elevation = 4f
                isClickable = true
                isFocusable = true
            }

            // Recipe name and favorite icon
            val header = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = android.view.Gravity.CENTER_VERTICAL
            }

            val name = TextView(this).apply {
                text = recipe.name
                textSize = 20f
                setTextColor(getThemeColor(MaterialR.attr.colorPrimary))
                setTypeface(null, Typeface.BOLD)
                layoutParams = LinearLayout.LayoutParams(
                    0,
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    1f
                )
            }

            val favorite = TextView(this).apply {
                text = if (recipe.isFavorite) "❤️" else "♡"
                textSize = 24f
            }

            header.addView(name)
            header.addView(favorite)

            // Category
            val category = TextView(this).apply {
                text = recipe.category
                textSize = 14f
                setTextColor(getThemeColor(MaterialR.attr.colorOnSurfaceVariant))
                setPadding(0, 12, 0, 4)
            }

            // Preparation time
            val time = TextView(this).apply {
                text = "⏱ ${recipe.preparationTime} minutes"
                textSize = 14f
                setTextColor(getThemeColor(MaterialR.attr.colorOnSurfaceVariant))
            }

            card.addView(header)
            card.addView(category)
            card.addView(time)

            val cardParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                setMargins(0, 0, 0, 16)
            }

            card.layoutParams = cardParams

            card.setOnClickListener {
                val intent = Intent(
                    this@MainActivity,
                    RecipeDetailsActivity::class.java
                )

                intent.putExtra("RECIPE_ID", recipe.id)
                startActivity(intent)
            }

            recipesContainer.addView(card)
        }
    }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val database = RecipeDatabase.getDatabase(applicationContext)
        val repository = RecipeRepository(database.recipeDao())
        val factory = RecipeViewModelFactory(repository)

        viewModel = ViewModelProvider(this, factory)
            .get(RecipeViewModel::class.java)

        recipesContainer = findViewById(R.id.llRecipes)

        etSearch = findViewById(R.id.etSearch)

        etSearch.addTextChangedListener {
            searchQuery = it.toString()
            displayRecipes()
        }

        val btnAll = findViewById<Button>(R.id.btnAll)
        val btnMain = findViewById<Button>(R.id.btnMain)
        val btnDesserts = findViewById<Button>(R.id.btnDesserts)
        val btnSalads = findViewById<Button>(R.id.btnSalads)
        val btnFavorites = findViewById<Button>(R.id.btnFavorites)

        btnAll.setOnClickListener {
            selectedCategory = "All"
            displayRecipes()
        }

        btnMain.setOnClickListener {
            selectedCategory = "Main dishes"
            displayRecipes()
        }

        btnDesserts.setOnClickListener {
            selectedCategory = "Desserts"
            displayRecipes()
        }

        btnSalads.setOnClickListener {
            selectedCategory = "Salads"
            displayRecipes()
        }

        btnFavorites.setOnClickListener {
            selectedCategory = "Favorites"
            displayRecipes()
        }

        findViewById<Button>(R.id.btnAddRecipe).setOnClickListener {
            startActivity(Intent(this, AddRecipeActivity::class.java))
        }

        lifecycleScope.launch {
            viewModel.allRecipes.collect { recipes ->
                allRecipesList = recipes
                displayRecipes()
            }
        }
    }
}