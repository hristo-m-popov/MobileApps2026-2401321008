package com.example.recipemanager

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.example.recipemanager.data.RecipeDatabase
import com.example.recipemanager.repository.RecipeRepository
import com.example.recipemanager.viewmodel.RecipeViewModel
import com.example.recipemanager.viewmodel.RecipeViewModelFactory
import kotlinx.coroutines.launch

class RecipeDetailsActivity : AppCompatActivity() {

    private var isFavorite = false
    private lateinit var btnFavorite: Button
    private var recipeId = -1
    private lateinit var viewModel: RecipeViewModel

    private fun updateFavoriteButton() {
        btnFavorite.text = if (isFavorite) {
            "Remove from favorites ❤️"
        } else {
            "Add to favorites ❤️"
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_recipe_details)

        recipeId = intent.getIntExtra("RECIPE_ID", -1)

        if (recipeId == -1) {
            finish()
            return
        }

        val database = RecipeDatabase.getDatabase(applicationContext)
        val repository = RecipeRepository(database.recipeDao())
        val factory = RecipeViewModelFactory(repository)
        viewModel = ViewModelProvider(this, factory)[RecipeViewModel::class.java]

        btnFavorite = findViewById(R.id.btnFavorite)

        findViewById<Button>(R.id.btnEditRecipe).setOnClickListener {
            val intent = Intent(this, AddRecipeActivity::class.java)
            intent.putExtra("RECIPE_ID", recipeId)
            startActivity(intent)
        }

        findViewById<Button>(R.id.btnDeleteRecipe).setOnClickListener {
            val builder = androidx.appcompat.app.AlertDialog.Builder(this)

            builder.setTitle("Delete recipe")
            builder.setMessage("Are you sure you want to delete this recipe?")

            builder.setNegativeButton("Cancel", null)

            builder.setPositiveButton("Delete") { _, _ ->
                lifecycleScope.launch {
                    val recipe = viewModel.getRecipeById(recipeId)

                    if (recipe != null) {
                        viewModel.deleteRecipe(recipe)

                        Toast.makeText(
                            this@RecipeDetailsActivity,
                            "Recipe deleted!",
                            Toast.LENGTH_SHORT
                        ).show()

                        finish()
                    }
                }
            }

            builder.show()
        }

        btnFavorite.setOnClickListener {
            isFavorite = !isFavorite

            viewModel.updateFavoriteStatus(
                recipeId,
                isFavorite
            )

            updateFavoriteButton()

            Toast.makeText(
                this@RecipeDetailsActivity,
                if (isFavorite) "Added to favorites!" else "Removed from favorites!",
                Toast.LENGTH_SHORT
            ).show()
        }

        findViewById<Button>(R.id.btnShareRecipe).setOnClickListener {
            lifecycleScope.launch {
                val recipe = viewModel.getRecipeById(recipeId)

                if (recipe != null) {
                    val shareText = """
                        ${recipe.name}

                        Category: ${recipe.category}
                        Preparation time: ${recipe.preparationTime} minutes

                        Ingredients:
                        ${recipe.ingredients}

                        Instructions:
                        ${recipe.instructions}
                    """.trimIndent()

                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        action = Intent.ACTION_SEND
                        type = "text/plain"
                        putExtra(Intent.EXTRA_SUBJECT, recipe.name)
                        putExtra(Intent.EXTRA_TEXT, shareText)
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }

                    val chooser = Intent.createChooser(shareIntent, "Share recipe")

                    startActivity(chooser)
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        loadRecipe()
    }

    private fun loadRecipe() {
        lifecycleScope.launch {
            val recipe = viewModel.getRecipeById(recipeId)

            if (recipe == null) {
                Toast.makeText(
                    this@RecipeDetailsActivity,
                    "Recipe not found",
                    Toast.LENGTH_SHORT
                ).show()

                finish()
                return@launch
            }

            findViewById<TextView>(R.id.tvRecipeName).text = recipe.name
            findViewById<TextView>(R.id.tvRecipeCategory).text = recipe.category
            findViewById<TextView>(R.id.tvPreparationTime).text =
                "${recipe.preparationTime} minutes"
            findViewById<TextView>(R.id.tvIngredients).text = recipe.ingredients
            findViewById<TextView>(R.id.tvInstructions).text = recipe.instructions

            isFavorite = recipe.isFavorite
            updateFavoriteButton()
        }
    }
}
