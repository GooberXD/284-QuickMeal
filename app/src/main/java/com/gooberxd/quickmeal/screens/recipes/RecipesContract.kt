package com.gooberxd.quickmeal.screens.recipes

import java.io.Serializable

interface RecipesContract {
    interface View {
        fun showRecipes(recipes: List<Recipe>)
        fun showRecipeCount(count: Int)
        fun navigateToPostRecipe()
        fun updateFilterStyles(activeFilters: Set<String>)
    }

    interface Presenter {
        fun loadRecipes()
        fun onPostRecipeClicked()
        fun onFilterToggled(mealType: String)
        fun onSearchTextChanged(query: String)
    }

    interface Model {
        fun getRecipes(callback: (List<Recipe>) -> Unit)
    }

    data class Recipe(
        val id: Long = 0,
        val title: String,
        val description: String,
        val prepTime: String,
        val imageUri: String? = null,
        val mealType: String? = null,
        val cuisineStyle: String? = null,
        val ingredients: String? = null
    ) : Serializable
}
