package com.gooberxd.quickmeal.screens.recipes

import android.content.Context
import com.gooberxd.quickmeal.app.AppUtils
import com.gooberxd.quickmeal.app.database.QuickMealDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class RecipesModel(private val context: Context) : RecipesContract.Model {
    private val db = QuickMealDatabase.getInstance(context)

    override fun getRecipes(callback: (List<RecipesContract.Recipe>) -> Unit) {
        val userId = AppUtils.getUserId(context)
        if (userId == -1L) {
            callback(emptyList())
            return
        }

        CoroutineScope(Dispatchers.Main).launch {
            val dbRecipes = withContext(Dispatchers.IO) {
                db.recipeDao().getRecipesByUser(userId)
            }
            
            // Map DB entity to Contract data class
            val recipes = dbRecipes.map { 
                RecipesContract.Recipe(
                    id = it.id,
                    title = it.title,
                    description = it.description,
                    prepTime = it.prepTime,
                    imageUri = it.imageUri,
                    mealType = it.mealType,
                    cuisineStyle = it.cuisineStyle,
                    ingredients = it.ingredients
                )
            }
            callback(recipes)
        }
    }
}
