package com.example.recipemanager

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.example.recipemanager.data.Recipe
import com.example.recipemanager.data.RecipeDatabase
import com.example.recipemanager.repository.RecipeRepository
import com.example.recipemanager.viewmodel.RecipeViewModel
import com.example.recipemanager.viewmodel.RecipeViewModelFactory
import kotlinx.coroutines.launch

class AddRecipeActivity : AppCompatActivity() {

    private var recipeId: Int = -1
    private lateinit var viewModel: RecipeViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_recipe)

        val database = RecipeDatabase.getDatabase(applicationContext)
        val repository = RecipeRepository(database.recipeDao())
        val factory = RecipeViewModelFactory(repository)
        viewModel = ViewModelProvider(this, factory)[RecipeViewModel::class.java]

        val etRecipeName = findViewById<EditText>(R.id.etRecipeName)
        val spCategory = findViewById<Spinner>(R.id.spCategory)
        val etPreparationTime = findViewById<EditText>(R.id.etPreparationTime)
        val etIngredients = findViewById<EditText>(R.id.etIngredients)
        val etInstructions = findViewById<EditText>(R.id.etInstructions)

        val btnSaveRecipe = findViewById<Button>(R.id.btnSaveRecipe)
        val btnCancel = findViewById<Button>(R.id.btnCancel)

        val categories = listOf(
            "Main dishes",
            "Desserts",
            "Salads",
            "Soups",
            "Breakfast",
            "Other"
        )

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            categories
        )

        adapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        spCategory.adapter = adapter

        // Check whether we are editing an existing recipe
        recipeId = intent.getIntExtra("RECIPE_ID", -1)

        if (recipeId != -1) {
            btnSaveRecipe.text = "Update recipe"

            lifecycleScope.launch {
                val recipe = viewModel.getRecipeById(recipeId)

                if (recipe != null) {
                    etRecipeName.setText(recipe.name)
                    etPreparationTime.setText(recipe.preparationTime.toString())
                    etIngredients.setText(recipe.ingredients)
                    etInstructions.setText(recipe.instructions)

                    val categoryPosition = categories.indexOf(recipe.category)

                    if (categoryPosition >= 0) {
                        spCategory.setSelection(categoryPosition)
                    }
                } else {
                    Toast.makeText(
                        this@AddRecipeActivity,
                        "Recipe not found",
                        Toast.LENGTH_SHORT
                    ).show()

                    finish()
                }
            }
        }

        btnCancel.setOnClickListener {
            finish()
        }

        btnSaveRecipe.setOnClickListener {

            val name = etRecipeName.text.toString().trim()
            val category = spCategory.selectedItem.toString()
            val time = etPreparationTime.text.toString().toIntOrNull()
            val ingredients = etIngredients.text.toString().trim()
            val instructions = etInstructions.text.toString().trim()

            if (
                name.isEmpty() ||
                ingredients.isEmpty() ||
                instructions.isEmpty() ||
                time == null ||
                time <= 0
            ) {
                Toast.makeText(
                    this,
                    "Please fill in all fields correctly.",
                    Toast.LENGTH_SHORT
                ).show()

                return@setOnClickListener
            }

            lifecycleScope.launch {

                if (recipeId == -1) {
                    // Create a new recipe
                    val recipe = Recipe(
                        name = name,
                        category = category,
                        preparationTime = time,
                        ingredients = ingredients,
                        instructions = instructions
                    )

                    viewModel.insertRecipe(recipe)

                } else {
                    // Update an existing recipe
                    val existingRecipe = viewModel.getRecipeById(recipeId)

                    if (existingRecipe != null) {
                        val updatedRecipe = existingRecipe.copy(
                            name = name,
                            category = category,
                            preparationTime = time,
                            ingredients = ingredients,
                            instructions = instructions
                        )

                        viewModel.updateRecipe(updatedRecipe)
                    }
                }

                Toast.makeText(
                    this@AddRecipeActivity,
                    if (recipeId == -1) "Recipe saved!" else "Recipe updated!",
                    Toast.LENGTH_SHORT
                ).show()

                finish()
            }
        }
    }
}
