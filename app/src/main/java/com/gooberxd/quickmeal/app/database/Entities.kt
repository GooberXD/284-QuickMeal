package com.gooberxd.quickmeal.app.database

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.io.Serializable

@Entity(tableName = "users")
data class User(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val username: String,
    val email: String,
    val password: String,
    val profileImageUri: String? = null,
    val favoriteCuisine: String? = null,
    val description: String? = null,
    val availableIngredients: String? = null
) : Serializable

@Entity(
    tableName = "recipes",
    foreignKeys = [
        ForeignKey(
            entity = User::class,
            parentColumns = ["id"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["userId"])]
)
data class Recipe(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val title: String,
    val mealType: String,
    val cuisineStyle: String?,
    val description: String,
    val ingredients: String,
    val prepTime: String,
    val imageUri: String
) : Serializable
