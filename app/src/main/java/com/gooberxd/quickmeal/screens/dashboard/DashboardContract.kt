package com.gooberxd.quickmeal.screens.dashboard

import java.io.Serializable

interface DashboardContract {
    interface View {
        fun showIngredients(ingredients: List<IngredientItem>)
        fun showSuggestions(suggestions: List<Recipe>)
        fun showAddIngredientDialog()
        fun updateFilterStyles(activeFilters: Set<String>)
        fun navigateToRecipeDetails(recipeId: Long)
    }

    interface Presenter {
        fun loadData()
        fun onAddMoreClicked()
        fun onAddIngredient(ingredient: String, count: Int)
        fun onDeleteIngredient(ingredient: String)
        fun onFilterToggled(mealType: String)
        fun onRecipeClicked(recipeId: Long)
        fun onSearchTextChanged(query: String)
    }

    interface Model {
        fun getAvailableIngredients(callback: (List<IngredientItem>) -> Unit)
        fun addIngredient(ingredient: String, count: Int, callback: (Boolean) -> Unit)
        fun deleteIngredient(ingredient: String, callback: (Boolean) -> Unit)
        fun getAllRecipes(callback: (List<com.gooberxd.quickmeal.app.database.Recipe>) -> Unit)
    }

    data class IngredientItem(
        val name: String,
        val count: Int
    )

    data class Recipe(
        val id: Long,
        val title: String,
        val ingredientsUsed: String,
        val prepTime: String,
        val imageUri: String?,
        val mealType: String?,
        val score: Double = 0.0
    ) : Serializable
}
