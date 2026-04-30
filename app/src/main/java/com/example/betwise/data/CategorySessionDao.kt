package com.example.betwise.data

import androidx.room.*

@Dao
interface CategorySessionDao {
    @Insert
    suspend fun insertCategory(category: CategoryEntity)

    @Query("SELECT * FROM categories")
    suspend fun getAllCategories(): List<CategoryEntity>

    @Insert
    suspend fun insertSession(session: SessionEntity)

    @Query("SELECT * FROM sessions WHERE categoryId = :catId")
    suspend fun getSessionsByCategory(catId: Int): List<SessionEntity>

    @Transaction
    @Query("SELECT * FROM categories WHERE id = :catid")
    suspend fun getCategoryWithSessions(catid: Int): List<CategoryWithSessions>

}

data class CategoryWithSessions(
    @Embedded val category: CategoryEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "categoryId"
    )
    val sessions: List<SessionEntity>
    )
