package com.foodtracker.app.data.repository

import com.foodtracker.app.data.db.FoodItemDao
import com.foodtracker.app.data.db.FoodItemEntity
import kotlinx.coroutines.flow.Flow

class FoodRepository(private val dao: FoodItemDao) {

    fun getAllVisible(): Flow<List<FoodItemEntity>> = dao.getAllVisible()

    fun getAll(): Flow<List<FoodItemEntity>> = dao.getAll()

    suspend fun getById(id: Int): FoodItemEntity? = dao.getById(id)

    suspend fun insert(item: FoodItemEntity): Long = dao.insert(item)

    suspend fun update(item: FoodItemEntity) = dao.update(item)

    suspend fun delete(item: FoodItemEntity) = dao.delete(item)

    suspend fun hide(id: Int) = dao.hide(id)

    suspend fun toggleFavorite(id: Int) = dao.toggleFavorite(id)

    suspend fun getCount(): Int = dao.getCount()

    suspend fun deleteAll() = dao.deleteAll()
}
