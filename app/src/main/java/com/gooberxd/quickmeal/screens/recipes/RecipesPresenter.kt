package com.gooberxd.quickmeal.screens.recipes

class RecipesPresenter(
    private val view: RecipesContract.View,
    private val model: RecipesContract.Model
) : RecipesContract.Presenter {

    private var allRecipes: List<RecipesContract.Recipe> = emptyList()
    private val activeFilters = mutableSetOf<String>()
    private var currentSearchQuery = ""

    override fun loadRecipes() {
        model.getRecipes { recipes ->
            allRecipes = recipes
            applyFiltersAndSearch()
        }
    }

    override fun onPostRecipeClicked() {
        view.navigateToPostRecipe()
    }

    override fun onFilterToggled(mealType: String) {
        if (activeFilters.contains(mealType)) {
            activeFilters.remove(mealType)
        } else {
            activeFilters.add(mealType)
        }
        view.updateFilterStyles(activeFilters)
        applyFiltersAndSearch()
    }

    override fun onSearchTextChanged(query: String) {
        currentSearchQuery = query
        applyFiltersAndSearch()
    }

    private fun applyFiltersAndSearch() {
        var filteredRecipes = if (activeFilters.isEmpty()) {
            allRecipes
        } else {
            allRecipes.filter { it.mealType in activeFilters }
        }

        if (currentSearchQuery.isNotEmpty()) {
            val normalizedQuery = currentSearchQuery.replace(" ", "").lowercase()
            filteredRecipes = filteredRecipes.filter { recipe ->
                val normalizedTitle = recipe.title.replace(" ", "").lowercase()
                val normalizedIngredients = recipe.ingredients?.replace(" ", "")?.lowercase() ?: ""
                normalizedTitle.contains(normalizedQuery) || normalizedIngredients.contains(normalizedQuery)
            }
        }

        view.showRecipes(filteredRecipes)
        view.showRecipeCount(filteredRecipes.size)
    }
}
