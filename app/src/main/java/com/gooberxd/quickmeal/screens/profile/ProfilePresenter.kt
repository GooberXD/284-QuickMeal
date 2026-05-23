package com.gooberxd.quickmeal.screens.profile

class ProfilePresenter(
    private val view: ProfileContract.View,
    private val model: ProfileContract.Model
) : ProfileContract.Presenter {

    override fun loadProfile() {
        model.getUserProfile { profile ->
            view.showProfileInfo(
                profile.name,
                profile.bio,
                profile.recipesCreated,
                profile.favoriteCuisine,
                profile.profileImageUri
            )
        }
        model.getActivityFeed { activities ->
            view.showActivityFeed(activities)
        }
    }

    override fun onLogoutClicked() {
        view.navigateToLogin()
    }

    override fun onHomeClicked() {
        // Handled by Activity navigation
    }

    override fun onRecipesClicked() {
        // Handled by Activity navigation
    }

    override fun onProfileImageClicked() {
        view.openImagePicker()
    }

    override fun onProfileImageSelected(uri: String) {
        model.updateProfileImage(uri) { success ->
            if (success) {
                loadProfile()
            }
        }
    }

    override fun onActivityItemClicked(recipeId: Long) {
        view.navigateToRecipeDetails(recipeId)
    }

    override fun onEditProfileClicked() {
        model.getUserProfile { profile ->
            view.showEditProfileDialog(profile.name, profile.bio, profile.favoriteCuisine)
        }
    }

    override fun onSaveProfileClicked(name: String, bio: String, favoriteCuisine: String) {
        if (name.isBlank()) {
            view.showProfileUpdateError("Name cannot be empty")
            return
        }
        model.updateProfile(name, bio, favoriteCuisine) { success ->
            if (success) {
                view.showProfileUpdateSuccess()
                loadProfile()
            } else {
                view.showProfileUpdateError("Failed to update profile")
            }
        }
    }
}
