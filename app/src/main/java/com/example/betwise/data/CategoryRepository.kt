package com.example.betwise.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class CategoryRepository(private val dao: CategorySessionDao) {
    val allCategories: Flow<List<CategoryEntity>> = flow {
        emit(dao.getAllCategories())
    }

    suspend fun addCategory(category: CategoryEntity) = dao.insertCategory(category)

    // FIX: Return the first element or null from the List
    suspend fun getCategoryWithSessions(catId: Int): CategoryWithSessions? {
        val result = dao.getCategoryWithSessions(catId)
        return result.firstOrNull()
    }
}