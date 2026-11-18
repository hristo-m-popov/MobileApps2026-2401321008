
package com.example.recipemanager

import android.content.Intent
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.example.recipemanager.data.RecipeDatabase
import com.example.recipemanager.repository.RecipeRepository
import com.example.recipemanager.viewmodel.RecipeViewModel
import com.example.recipemanager.viewmodel.RecipeViewModelFactory
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var viewModel: RecipeViewModel
    private lateinit var recipesContainer: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val database = RecipeDatabase.getDatabase(applicationContext)
        val repository = RecipeRepository(database.recipeDao())
        val factory = RecipeViewModelFactory(repository)

        viewModel = ViewModelProvider(this, factory)
            .get(RecipeViewModel::class.java)

        recipesContainer = findViewById(R.id.llRecipes)

        findViewById<Button>(R.id.btnAddRecipe).setOnClickListener {
            startActivity(Intent(this, AddRecipeActivity::class.java))
        }

        lifecycleScope.launch {
            viewModel.allRecipes.collect { recipes ->
                recipesContainer.removeAllViews()

                if (recipes.isEmpty()) {
                    val emptyText = TextView(this@MainActivity).apply {
                        text = "No recipes yet.\nAdd your first recipe!"
                        textSize = 16f
                        gravity = Gravity.CENTER
                        setPadding(16, 32, 16, 32)
                    }

                    recipesContainer.addView(emptyText)
                } else {
                    recipes.forEach { recipe ->
                        val recipeView = TextView(this@MainActivity).apply {
                            text = "${recipe.name}\n${recipe.category} • ${recipe.preparationTime} min"
                            textSize = 18f
                            setPadding(20, 20, 20, 20)

                            setOnClickListener {
                                val intent = Intent(
                                    this@MainActivity,
                                    RecipeDetailsActivity::class.java
                                )

                                intent.putExtra("RECIPE_ID", recipe.id)
                                startActivity(intent)
                            }
                        }

                        recipesContainer.addView(recipeView)
                    }
                }
            }
        }
    }
}