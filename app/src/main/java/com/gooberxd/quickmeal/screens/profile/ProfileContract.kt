package com.gooberxd.quickmeal.screens.profile

interface ProfileContract {
    interface View {
        fun showProfileInfo(name: String, bio: String, recipesCreated: Int, favoriteCuisine: String, profileImageUri: String?)
        fun showActivityFeed(activities: List<ActivityItem>)
        fun navigateToLogin()
        fun openImagePicker()
        fun navigateToRecipeDetails(recipeId: Long)
        fun showEditProfileDialog(name: String, bio: String, favoriteCuisine: String)
        fun showProfileUpdateSuccess()
        fun showProfileUpdateError(message: String)
    }

    interface Presenter {
        fun loadProfile()
        fun onLogoutClicked()
        fun onHomeClicked()
        fun onRecipesClicked()
        fun onProfileImageClicked()
        fun onProfileImageSelected(uri: String)
        fun onActivityItemClicked(recipeId: Long)
        fun onEditProfileClicked()
        fun onSaveProfileClicked(name: String, bio: String, favoriteCuisine: String)
    }

    interface Model {
        fun getUserProfile(callback: (UserProfile) -> Unit)
        fun getActivityFeed(callback: (List<ActivityItem>) -> Unit)
        fun updateProfileImage(uri: String, callback: (Boolean) -> Unit)
        fun updateProfile(name: String, bio: String, favoriteCuisine: String, callback: (Boolean) -> Unit)
    }

    data class UserProfile(
        val name: String,
        val bio: String,
        val recipesCreated: Int,
        val favoriteCuisine: String,
        val profileImageUri: String?
    )

    data class ActivityItem(
        val userName: String,
        val action: String,
        val userProfileImageUri: String?,
        val recipeId: Long,
        val recipeImageUri: String?
    )
}
