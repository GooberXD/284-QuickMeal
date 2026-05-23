package com.gooberxd.quickmeal.screens.profile

import android.content.Context
import com.gooberxd.quickmeal.app.AppUtils
import com.gooberxd.quickmeal.app.database.QuickMealDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ProfileModel(private val context: Context) : ProfileContract.Model {
    private val db = QuickMealDatabase.getInstance(context)

    override fun getUserProfile(callback: (ProfileContract.UserProfile) -> Unit) {
        val userId = AppUtils.getUserId(context)
        if (userId == -1L) return

        CoroutineScope(Dispatchers.Main).launch {
            val user = withContext(Dispatchers.IO) {
                db.userDao().getUserById(userId)
            }
            val recipes = withContext(Dispatchers.IO) {
                db.recipeDao().getRecipesByUser(userId)
            }

            if (user != null) {
                callback(
                    ProfileContract.UserProfile(
                        name = user.username,
                        bio = user.description ?: "Chef at QuickMeal",
                        recipesCreated = recipes.size,
                        favoriteCuisine = user.favoriteCuisine ?: (recipes.firstOrNull()?.cuisineStyle ?: "None"),
                        profileImageUri = user.profileImageUri
                    )
                )
            }
        }
    }

    override fun getActivityFeed(callback: (List<ProfileContract.ActivityItem>) -> Unit) {
        val userId = AppUtils.getUserId(context)
        if (userId == -1L) return

        CoroutineScope(Dispatchers.Main).launch {
            val user = withContext(Dispatchers.IO) {
                db.userDao().getUserById(userId)
            }
            val recipes = withContext(Dispatchers.IO) {
                db.recipeDao().getRecipesByUser(userId)
            }
            
            val activities = recipes.take(5).map {
                ProfileContract.ActivityItem(
                    userName = "You",
                    action = "shared recipe: ${it.title}",
                    userProfileImageUri = user?.profileImageUri,
                    recipeId = it.id,
                    recipeImageUri = it.imageUri
                )
            }
            callback(activities)
        }
    }

    override fun updateProfileImage(uri: String, callback: (Boolean) -> Unit) {
        val userId = AppUtils.getUserId(context)
        if (userId == -1L) {
            callback(false)
            return
        }

        CoroutineScope(Dispatchers.Main).launch {
            val user = withContext(Dispatchers.IO) {
                db.userDao().getUserById(userId)
            }
            if (user != null) {
                val updatedUser = user.copy(profileImageUri = uri)
                withContext(Dispatchers.IO) {
                    db.userDao().updateUser(updatedUser)
                }
                callback(true)
            } else {
                callback(false)
            }
        }
    }

    override fun updateProfile(name: String, bio: String, favoriteCuisine: String, callback: (Boolean) -> Unit) {
        val userId = AppUtils.getUserId(context)
        if (userId == -1L) {
            callback(false)
            return
        }

        CoroutineScope(Dispatchers.Main).launch {
            val user = withContext(Dispatchers.IO) {
                db.userDao().getUserById(userId)
            }
            if (user != null) {
                val updatedUser = user.copy(
                    username = name,
                    description = bio,
                    favoriteCuisine = favoriteCuisine
                )
                withContext(Dispatchers.IO) {
                    db.userDao().updateUser(updatedUser)
                }
                callback(true)
            } else {
                callback(false)
            }
        }
    }
}
