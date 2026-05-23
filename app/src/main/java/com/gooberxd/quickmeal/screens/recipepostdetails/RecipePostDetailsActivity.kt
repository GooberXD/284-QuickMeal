package com.gooberxd.quickmeal.screens.recipepostdetails

import android.app.AlertDialog
import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.gooberxd.quickmeal.R
import com.gooberxd.quickmeal.app.AppUtils
import com.gooberxd.quickmeal.app.database.QuickMealDatabase
import com.gooberxd.quickmeal.screens.postrecipe.PostRecipeActivity
import com.gooberxd.quickmeal.utils.toast
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

class RecipePostDetailsActivity : AppCompatActivity() {

    private var recipeId: Long = -1L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_recipe_post_details)

        recipeId = intent.getLongExtra("EXTRA_RECIPE_ID", -1L)

        val ivRecipeImage = findViewById<ImageView>(R.id.ivRecipeImage)
        val tvRecipeTitle = findViewById<TextView>(R.id.tvRecipeTitle)
        val tvMealType = findViewById<TextView>(R.id.tvMealType)
        val tvCuisineStyle = findViewById<TextView>(R.id.tvCuisineStyle)
        val tvIngredients = findViewById<TextView>(R.id.tvIngredients)
        val tvDescription = findViewById<TextView>(R.id.tvDescription)
        val tvPrepTime = findViewById<TextView>(R.id.tvPrepTime)
        val tvChefName = findViewById<TextView>(R.id.tvChefName)
        val ivChefProfile = findViewById<ImageView>(R.id.ivChefProfile)
        val btnEdit = findViewById<View>(R.id.btnEdit)
        val btnDelete = findViewById<View>(R.id.btnDelete)

        if (recipeId != -1L) {
            loadRecipeDetails(ivRecipeImage, tvRecipeTitle, tvMealType, tvCuisineStyle, tvIngredients, tvDescription, tvPrepTime, tvChefName, ivChefProfile, btnEdit, btnDelete)
        }

        findViewById<View>(R.id.btnBack).setOnClickListener {
            finish()
        }

        btnEdit.setOnClickListener {
            val intent = Intent(this, PostRecipeActivity::class.java)
            intent.putExtra("EXTRA_EDIT_RECIPE_ID", recipeId)
            startActivity(intent)
            overridePendingTransition(R.anim.nav_enter, R.anim.nav_exit)
            finish()
        }

        btnDelete.setOnClickListener {
            showDeleteConfirmation()
        }
    }

    private fun loadRecipeDetails(
        ivRecipeImage: ImageView,
        tvRecipeTitle: TextView,
        tvMealType: TextView,
        tvCuisineStyle: TextView,
        tvIngredients: TextView,
        tvDescription: TextView,
        tvPrepTime: TextView,
        tvChefName: TextView,
        ivChefProfile: ImageView,
        btnEdit: View,
        btnDelete: View
    ) {
        lifecycleScope.launch {
            val database = QuickMealDatabase.getInstance(this@RecipePostDetailsActivity)
            val recipe = withContext(Dispatchers.IO) {
                database.recipeDao().getRecipeById(recipeId)
            }

            recipe?.let { r ->
                val currentUserId = AppUtils.getUserId(this@RecipePostDetailsActivity)
                if (r.userId == currentUserId) {
                    btnEdit.visibility = View.VISIBLE
                    btnDelete.visibility = View.VISIBLE
                }


                val user = withContext(Dispatchers.IO) {
                    database.userDao().getUserById(r.userId)
                }
                
                user?.let { u ->
                    tvChefName.text = u.username
                    if (!u.profileImageUri.isNullOrEmpty()) {
                        ivChefProfile.setImageURI(Uri.parse(u.profileImageUri))
                    }
                }

                // Loads recipe image
                val imgFile = File(r.imageUri)
                if (imgFile.exists()) {
                    val myBitmap = BitmapFactory.decodeFile(imgFile.absolutePath)
                    ivRecipeImage.setImageBitmap(myBitmap)
                } else {
                    ivRecipeImage.setImageResource(R.drawable.quickmeal_logo)
                }

                tvRecipeTitle.text = r.title
                tvMealType.text = r.mealType
                
                val mealTypeBg = when (r.mealType) {
                    getString(R.string.meal_type_breakfast) -> R.drawable.bg_chip_green
                    getString(R.string.meal_type_lunch) -> R.drawable.bg_chip_orange
                    getString(R.string.meal_type_dinner) -> R.drawable.bg_chip_blue
                    else -> R.drawable.bg_chip_blue
                }
                tvMealType.setBackgroundResource(mealTypeBg)

                tvPrepTime.text = getString(R.string.prep_time_format, r.prepTime)
                
                if (!r.cuisineStyle.isNullOrEmpty()) {
                    tvCuisineStyle.visibility = View.VISIBLE
                    tvCuisineStyle.text = r.cuisineStyle
                    tvCuisineStyle.setBackgroundResource(R.drawable.bg_chip_gold)
                    tvCuisineStyle.setTextColor(getColor(R.color.black))
                } else {
                    tvCuisineStyle.visibility = View.GONE
                }

                // ingredient formatting
                val formattedIngredients = r.ingredients.split("\n").joinToString("\n") { line ->
                    val trimmed = line.trim()
                    if (trimmed.isEmpty()) ""
                    else {
                        val parts = trimmed.split("|")
                        if (parts.size == 3) {
                            "✓ ${parts[0]} ${parts[1]} ${parts[2]}".trim()
                        } else if (trimmed.startsWith("-")) {
                            "✓ " + trimmed.substring(1).trim()
                        } else if (trimmed.startsWith("✓")) {
                            trimmed
                        } else {
                            "✓ $trimmed"
                        }
                    }
                }
                tvIngredients.text = formattedIngredients
                
                tvDescription.text = r.description
            }
        }
    }

    private fun showDeleteConfirmation() {
        AlertDialog.Builder(this)
            .setTitle("Delete Recipe")
            .setMessage("Are you sure you want to delete this recipe?")
            .setPositiveButton("Delete") { _, _ ->
                deleteRecipe()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun deleteRecipe() {
        lifecycleScope.launch {
            val database = QuickMealDatabase.getInstance(this@RecipePostDetailsActivity)
            withContext(Dispatchers.IO) {
                database.recipeDao().deleteRecipeById(recipeId)
            }
            toast("Recipe deleted")
            finish()
        }
    }
}
