package com.foodtracker.app.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "food_items")
data class FoodItemEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val imagePath: String? = null,
    val title: String,
    val description: String? = null,
    val calories: Float? = null,
    val proteins: Float? = null,
    val fats: Float? = null,
    val carbs: Float? = null,
    val ingredients: String? = null,
    val shopName: String? = null,
    val price: Float? = null,
    val isFavorite: Boolean = false,
    val isHidden: Boolean = false,
    val dateAdded: Long = System.currentTimeMillis()
)
