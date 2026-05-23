package com.gooberxd.quickmeal.screens.dashboard

class DashboardPresenter(
    private val view: DashboardContract.View,
    private val model: DashboardContract.Model
) : DashboardContract.Presenter {

    private var allAvailableIngredients: List<DashboardContract.IngredientItem> = emptyList()
    private var allRecipes: List<com.gooberxd.quickmeal.app.database.Recipe> = emptyList()
    private val activeFilters = mutableSetOf<String>()
    private var currentSearchQuery = ""

    override fun loadData() {
        model.getAvailableIngredients { ingredients ->
            allAvailableIngredients = ingredients
            view.showIngredients(ingredients)
            
            model.getAllRecipes { recipes ->
                allRecipes = recipes
                applyFiltersAndRecommendations()
            }
        }
    }

    override fun onAddMoreClicked() {
        view.showAddIngredientDialog()
    }

    override fun onAddIngredient(ingredient: String, count: Int) {
        if (ingredient.isNotBlank()) {
            model.addIngredient(ingredient.trim(), count) { success ->
                if (success) {
                    loadData()
                }
            }
        }
    }

    override fun onDeleteIngredient(ingredient: String) {
        model.deleteIngredient(ingredient) { success ->
            if (success) {
                loadData()
            }
        }
    }

    override fun onFilterToggled(mealType: String) {
        if (activeFilters.contains(mealType)) {
            activeFilters.remove(mealType)
        } else {
            activeFilters.add(mealType)
        }
        view.updateFilterStyles(activeFilters)
        applyFiltersAndRecommendations()
    }

    override fun onRecipeClicked(recipeId: Long) {
        view.navigateToRecipeDetails(recipeId)
    }

    override fun onSearchTextChanged(query: String) {
        currentSearchQuery = query
        applyFiltersAndRecommendations()
    }

    private fun applyFiltersAndRecommendations() {
        // filter meal type first
        var filtered = if (activeFilters.isEmpty()) {
            allRecipes
        } else {
            allRecipes.filter { it.mealType in activeFilters }
        }

        // filter by search query 2nd (normalized)
        if (currentSearchQuery.isNotBlank()) {
            val normalizedQuery = currentSearchQuery.replace(" ", "").lowercase()
            filtered = filtered.filter { recipe ->
                val normalizedTitle = recipe.title.replace(" ", "").lowercase()
                val normalizedIngredients = recipe.ingredients.replace(" ", "").lowercase()
                normalizedTitle.contains(normalizedQuery) || normalizedIngredients.contains(normalizedQuery)
            }
        }

        // maps to UI Model and calculate matching ingredients
        val suggestions = filtered.map { recipe ->
            val recipeIngredients = recipe.ingredients.split("\n")
                .map { line -> 
                    if (line.contains("|")) {
                        line.split("|").last().lowercase().trim()
                    } else {
                        line.removePrefix("-").lowercase().trim()
                    }
                }.filter { it.isNotEmpty() }

            val availableMap = allAvailableIngredients.associate { it.name.lowercase().trim() to it.count }
            
            var matchCount = 0
            var totalAvailableWeight = 0
            
            recipeIngredients.forEach { ri ->
                // check if any available ingredient name is contained in the recipe ingredient line und vice-versa
                val match = availableMap.entries.find { (name, _) -> ri.contains(name) || name.contains(ri) }
                if (match != null) {
                    matchCount++
                    totalAvailableWeight += match.value
                }
            }

            // weighted score form = (Matches / Total) * log(TotalWeight + 1)
            // This favors recipes where you have many of the ingredients, 
            // and extra weight for ingredients you have in large counts.
            val matchRatio = if (recipeIngredients.isEmpty()) 0.0 else matchCount.toDouble() / recipeIngredients.size
            val score = matchRatio * Math.log10((totalAvailableWeight + 1).toDouble())

            DashboardContract.Recipe(
                id = recipe.id,
                title = recipe.title,
                ingredientsUsed = if (recipeIngredients.isEmpty()) "0/0" else "$matchCount/${recipeIngredients.size}",
                prepTime = "${recipe.prepTime} mins",
                imageUri = recipe.imageUri,
                mealType = recipe.mealType,
                score = score
            )
        }.filter { it.score > 0 }
        
        // sorting through score descending
        val sortedSuggestions = suggestions.sortedByDescending { it.score }

        view.showSuggestions(sortedSuggestions)
    }
}
