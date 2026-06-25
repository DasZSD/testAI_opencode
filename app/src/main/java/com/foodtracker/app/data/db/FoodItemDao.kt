package com.foodtracker.app.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface FoodItemDao {

    @Query("SELECT * FROM food_items WHERE isHidden = 0 ORDER BY dateAdded DESC")
    fun getAllVisible(): Flow<List<FoodItemEntity>>

    @Query("SELECT * FROM food_items ORDER BY dateAdded DESC")
    fun getAll(): Flow<List<FoodItemEntity>>

    @Query("SELECT * FROM food_items WHERE id = :id")
    suspend fun getById(id: Int): FoodItemEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: FoodItemEntity): Long

    @Update
    suspend fun update(item: FoodItemEntity)

    @Delete
    suspend fun delete(item: FoodItemEntity)

    @Query("UPDATE food_items SET isHidden = 1 WHERE id = :id")
    suspend fun hide(id: Int)

    @Query("UPDATE food_items SET isFavorite = NOT isFavorite WHERE id = :id")
    suspend fun toggleFavorite(id: Int)

    @Query("SELECT COUNT(*) FROM food_items")
    suspend fun getCount(): Int

    @Query("DELETE FROM food_items")
    suspend fun deleteAll()
}
