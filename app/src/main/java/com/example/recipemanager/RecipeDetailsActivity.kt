
package com.example.recipemanager

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.recipemanager.data.RecipeDatabase
import kotlinx.coroutines.launch
import android.content.Intent

class RecipeDetailsActivity : AppCompatActivity() {

    private var isFavorite = false
    private lateinit var btnFavorite: Button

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

        val recipeId = intent.getIntExtra("RECIPE_ID", -1)

        if (recipeId == -1) {
            finish()
            return
        }

        val database = RecipeDatabase.getDatabase(applicationContext)

        val tvRecipeName = findViewById<TextView>(R.id.tvRecipeName)
        val tvRecipeCategory = findViewById<TextView>(R.id.tvRecipeCategory)
        val tvPreparationTime = findViewById<TextView>(R.id.tvPreparationTime)
        val tvIngredients = findViewById<TextView>(R.id.tvIngredients)
        val tvInstructions = findViewById<TextView>(R.id.tvInstructions)
        btnFavorite = findViewById(R.id.btnFavorite)

        lifecycleScope.launch {
            val recipe = database.recipeDao().getRecipeById(recipeId)

            if (recipe == null) {
                Toast.makeText(
                    this@RecipeDetailsActivity,
                    "Recipe not found",
                    Toast.LENGTH_SHORT
                ).show()
                finish()
                return@launch
            }

            tvRecipeName.text = recipe.name
            tvRecipeCategory.text = recipe.category
            tvPreparationTime.text = "${recipe.preparationTime} minutes"
            tvIngredients.text = recipe.ingredients
            tvInstructions.text = recipe.instructions
            isFavorite = recipe.isFavorite
            updateFavoriteButton()
        }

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
                    val database = RecipeDatabase.getDatabase(applicationContext)
                    val recipe = database.recipeDao().getRecipeById(recipeId)

                    if (recipe != null) {
                        database.recipeDao().deleteRecipe(recipe)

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
            lifecycleScope.launch {
                isFavorite = !isFavorite

                val database = RecipeDatabase.getDatabase(applicationContext)

                database.recipeDao().updateFavoriteStatus(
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
        }


        findViewById<Button>(R.id.btnShareRecipe).setOnClickListener {

            lifecycleScope.launch {
                val database = RecipeDatabase.getDatabase(applicationContext)
                val recipe = database.recipeDao().getRecipeById(recipeId)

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
                        type = "text/plain"
                        putExtra(Intent.EXTRA_SUBJECT, recipe.name)
                        putExtra(Intent.EXTRA_TEXT, shareText)
                    }

                    startActivity(
                        Intent.createChooser(shareIntent, "Share recipe")
                    )
                }
            }
        }

    }
}
