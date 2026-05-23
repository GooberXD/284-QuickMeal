package com.gooberxd.quickmeal.screens.postrecipe

import android.content.Context
import com.gooberxd.quickmeal.app.AppUtils
import com.gooberxd.quickmeal.app.database.QuickMealDatabase
import com.gooberxd.quickmeal.app.database.Recipe
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class PostRecipeModel(private val context: Context) : PostRecipeContract.Model {
    private val db = QuickMealDatabase.getInstance(context)

    override fun saveRecipe(
        title: String,
        description: String,
        prepTime: String,
        cuisine: String,
        mealType: String,
        ingredients: List<PostRecipeContract.Ingredient>,
        imageUri: String,
        recipeId: Long,
        callback: (Boolean) -> Unit
    ) {
        val userId = AppUtils.getUserId(context)
        if (userId == -1L) {
            callback(false)
            return
        }

        val ingredientsString = ingredients.joinToString("\n") {
            "${it.quantity}|${it.unit}|${it.name}".trim() 
        }

        val recipe = Recipe(
            id = if (recipeId != -1L) recipeId else 0,
            userId = userId,
            title = title,
            mealType = mealType,
            cuisineStyle = cuisine.ifBlank { null },
            description = description,
            ingredients = ingredientsString,
            prepTime = prepTime,
            imageUri = imageUri
        )

        CoroutineScope(Dispatchers.Main).launch {
            val resultId = withContext(Dispatchers.IO) {
                db.recipeDao().insertRecipe(recipe)
            }
            callback(resultId > 0)
        }
    }

    override fun getRecipe(recipeId: Long, callback: (Recipe?) -> Unit) {
        CoroutineScope(Dispatchers.Main).launch {
            val recipe = withContext(Dispatchers.IO) {
                db.recipeDao().getRecipeById(recipeId)
            }
            callback(recipe)
        }
    }
}
