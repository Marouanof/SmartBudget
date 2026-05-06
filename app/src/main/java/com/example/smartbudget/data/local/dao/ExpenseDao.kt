package com.example.smartbudget.data.local.dao

import androidx.room.*
import com.example.smartbudget.data.local.entity.ExpenseEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ExpenseDao {

    @Query("SELECT * FROM expenses WHERE date LIKE :yearMonth || '%' ORDER BY date DESC")
    fun getExpensesByMonth(yearMonth: String): Flow<List<ExpenseEntity>>

    @Query("SELECT * FROM expenses WHERE id = :id")
    suspend fun getExpenseById(id: Long): ExpenseEntity?

    @Query("SELECT SUM(amount) FROM expenses WHERE date LIKE :yearMonth || '%'")
    fun getTotalByMonth(yearMonth: String): Flow<Double?>

    @Query("""
        SELECT categoryId, SUM(amount) as total 
        FROM expenses 
        WHERE date LIKE :yearMonth || '%' 
        GROUP BY categoryId 
        ORDER BY total DESC
    """)
    fun getTotalByCategoryForMonth(yearMonth: String): Flow<List<CategoryTotal>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(expense: ExpenseEntity): Long

    @Update
    suspend fun update(expense: ExpenseEntity)

    @Delete
    suspend fun delete(expense: ExpenseEntity)

    @Query("SELECT COUNT(*) FROM expenses WHERE categoryId = :categoryId")
    suspend fun countExpensesByCategory(categoryId: Long): Int
}

data class CategoryTotal(
    val categoryId: Long,
    val total: Double
)