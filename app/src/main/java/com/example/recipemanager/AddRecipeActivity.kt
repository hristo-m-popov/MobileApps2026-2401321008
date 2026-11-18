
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

    private lateinit var viewModel: RecipeViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_recipe)

        // Initialize database, repository and ViewModel
        val database = RecipeDatabase.getDatabase(applicationContext)
        val repository = RecipeRepository(database.recipeDao())
        val factory = RecipeViewModelFactory(repository)

        viewModel = ViewModelProvider(this, factory)
            .get(RecipeViewModel::class.java)

        // Find form fields
        val etRecipeName = findViewById<EditText>(R.id.etRecipeName)
        val spCategory = findViewById<Spinner>(R.id.spCategory)
        val etPreparationTime = findViewById<EditText>(R.id.etPreparationTime)
        val etIngredients = findViewById<EditText>(R.id.etIngredients)
        val etInstructions = findViewById<EditText>(R.id.etInstructions)

        // Populate category spinner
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

        // Cancel button
        findViewById<Button>(R.id.btnCancel).setOnClickListener {
            finish()
        }

        // Save button
        findViewById<Button>(R.id.btnSaveRecipe).setOnClickListener {

            val name = etRecipeName.text.toString().trim()
            val category = spCategory.selectedItem.toString()
            val time = etPreparationTime.text.toString().toIntOrNull()
            val ingredients = etIngredients.text.toString().trim()
            val instructions = etInstructions.text.toString().trim()

            if (name.isEmpty() || ingredients.isEmpty() ||
                instructions.isEmpty() || time == null || time <= 0
            ) {
                Toast.makeText(
                    this,
                    "Please fill in all fields correctly.",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            val recipe = Recipe(
                name = name,
                category = category,
                preparationTime = time,
                ingredients = ingredients,
                instructions = instructions
            )

            lifecycleScope.launch {
                viewModel.insertRecipe(recipe)

                Toast.makeText(
                    this@AddRecipeActivity,
                    "Recipe saved!",
                    Toast.LENGTH_SHORT
                ).show()

                finish()
            }
        }
    }
}
