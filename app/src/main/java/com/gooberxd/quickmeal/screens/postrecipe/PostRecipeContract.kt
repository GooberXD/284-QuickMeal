package com.gooberxd.quickmeal.screens.postrecipe

import com.gooberxd.quickmeal.app.database.Recipe

interface PostRecipeContract {
    interface View {
        fun addIngredientRow(index: Int, qty: String = "", unit: String = "", name: String = "")
        fun showToast(message: String)
        fun finishActivity()
        fun setRecipeData(title: String, description: String, prepTime: String, cuisine: String?, mealType: String, imageUri: String?)
    }

    interface Presenter {
        fun onPublishClicked(
            title: String,
            description: String,
            prepTime: String,
            cuisine: String,
            mealType: String,
            ingredients: List<Ingredient>,
            imageUri: String?,
            recipeId: Long = -1L
        )
        fun onAddIngredientClicked()
        fun onBackClicked()
        fun loadRecipeForEdit(recipeId: Long)
    }

    interface Model {
        fun saveRecipe(
            title: String,
            description: String,
            prepTime: String,
            cuisine: String,
            mealType: String,
            ingredients: List<Ingredient>,
            imageUri: String,
            recipeId: Long = -1L,
            callback: (Boolean) -> Unit
        )
        fun getRecipe(recipeId: Long, callback: (Recipe?) -> Unit)
    }

    data class Ingredient(
        val quantity: String,
        val unit: String,
        val name: String
    )
}
