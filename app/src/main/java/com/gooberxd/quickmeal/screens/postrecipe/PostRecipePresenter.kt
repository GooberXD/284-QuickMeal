package com.gooberxd.quickmeal.screens.postrecipe

class PostRecipePresenter(
    private val view: PostRecipeContract.View,
    private val model: PostRecipeContract.Model
) : PostRecipeContract.Presenter {

    private var ingredientCount = 0

    override fun onPublishClicked(
        title: String,
        description: String,
        prepTime: String,
        cuisine: String,
        mealType: String,
        ingredients: List<PostRecipeContract.Ingredient>,
        imageUri: String?,
        recipeId: Long
    ) {
        if (title.isBlank() || description.isBlank() || prepTime.isBlank() || mealType.isBlank() || ingredients.isEmpty()) {
            view.showToast("Please fill all required fields and add at least one ingredient.")
            return
        }

        if (imageUri == null) {
            view.showToast("Please add a recipe photo.")
            return
        }

        model.saveRecipe(title, description, prepTime, cuisine, mealType, ingredients, imageUri, recipeId) { success ->
            if (success) {
                view.showToast(if (recipeId == -1L) "Recipe published!" else "Recipe updated!")
                view.finishActivity()
            } else {
                view.showToast("Failed to save recipe.")
            }
        }
    }

    override fun onAddIngredientClicked() {
        ingredientCount++
        view.addIngredientRow(ingredientCount)
    }

    override fun onBackClicked() {
        view.finishActivity()
    }

    override fun loadRecipeForEdit(recipeId: Long) {
        model.getRecipe(recipeId) { recipe ->
            recipe?.let { r ->
                view.setRecipeData(r.title, r.description, r.prepTime, r.cuisineStyle, r.mealType, r.imageUri)
                
                // ing parsing
                val lines = r.ingredients.split("\n")
                if (lines.isNotEmpty()) {
                    lines.forEachIndexed { index, line ->
                        val parts = line.split("|")
                        if (parts.size == 3) {
                            view.addIngredientRow(index + 1, parts[0], parts[1], parts[2])
                        } else {
                            // failsafe for old format or manual entry
                            view.addIngredientRow(index + 1, "", "", line.removePrefix("- ").trim())
                        }
                    }
                    ingredientCount = lines.size
                } else {
                    onAddIngredientClicked()
                }
            }
        }
    }
}
