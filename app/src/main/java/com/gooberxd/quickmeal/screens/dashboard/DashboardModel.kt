package com.gooberxd.quickmeal.screens.dashboard

import android.content.Context
import com.gooberxd.quickmeal.app.AppUtils
import com.gooberxd.quickmeal.app.database.QuickMealDatabase
import com.gooberxd.quickmeal.app.database.Recipe
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class DashboardModel(private val context: Context) : DashboardContract.Model {
    private val db = QuickMealDatabase.getInstance(context)

    override fun getAvailableIngredients(callback: (List<DashboardContract.IngredientItem>) -> Unit) {
        val userId = AppUtils.getUserId(context)
        if (userId == -1L) {
            callback(emptyList())
            return
        }

        CoroutineScope(Dispatchers.Main).launch {
            val user = withContext(Dispatchers.IO) {
                db.userDao().getUserById(userId)
            }
            val ingredients = user?.availableIngredients?.split("|")
                ?.filter { it.isNotBlank() }
                ?.mapNotNull {
                    val parts = it.split(":")
                    if (parts.size == 2) {
                        DashboardContract.IngredientItem(parts[0], parts[1].toIntOrNull() ?: 1)
                    } else if (parts.size == 1) {
                        DashboardContract.IngredientItem(parts[0], 1)
                    } else null
                } ?: emptyList()
            callback(ingredients)
        }
    }

    override fun addIngredient(ingredient: String, count: Int, callback: (Boolean) -> Unit) {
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
                val currentIngredientsMap = user.availableIngredients?.split("|")
                    ?.filter { it.isNotBlank() }
                    ?.map { it.split(":") }
                    ?.filter { it.size >= 1 }
                    ?.associate { it[0] to (it.getOrNull(1)?.toIntOrNull() ?: 1) }
                    ?.toMutableMap() ?: mutableMapOf()

                currentIngredientsMap[ingredient] = (currentIngredientsMap[ingredient] ?: 0) + count
                
                val updatedIngredients = currentIngredientsMap.map { "${it.key}:${it.value}" }.joinToString("|")
                val updatedUser = user.copy(availableIngredients = updatedIngredients)
                
                withContext(Dispatchers.IO) {
                    db.userDao().updateUser(updatedUser)
                }
                callback(true)
            } else {
                callback(false)
            }
        }
    }

    override fun deleteIngredient(ingredient: String, callback: (Boolean) -> Unit) {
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
                val currentIngredientsMap = user.availableIngredients?.split("|")
                    ?.filter { it.isNotBlank() }
                    ?.map { it.split(":") }
                    ?.filter { it.size >= 1 }
                    ?.associate { it[0] to (it.getOrNull(1)?.toIntOrNull() ?: 1) }
                    ?.toMutableMap() ?: mutableMapOf()

                if (currentIngredientsMap.containsKey(ingredient)) {
                    currentIngredientsMap.remove(ingredient)
                    val updatedIngredients = currentIngredientsMap.map { "${it.key}:${it.value}" }.joinToString("|")
                    val updatedUser = user.copy(availableIngredients = updatedIngredients)
                    withContext(Dispatchers.IO) {
                        db.userDao().updateUser(updatedUser)
                    }
                    callback(true)
                } else {
                    callback(false)
                }
            } else {
                callback(false)
            }
        }
    }

    override fun getAllRecipes(callback: (List<Recipe>) -> Unit) {
        CoroutineScope(Dispatchers.Main).launch {
            val allRecipes = withContext(Dispatchers.IO) {

                db.recipeDao().getAllRecipes()
            }
            callback(allRecipes)
        }
    }
}
