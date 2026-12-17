package com.example.fintrack.data.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface BudgetDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertBudget(budget: BudgetEntity)

    @Query("""
        SELECT * FROM budgets
        WHERE monthKey = :monthKey
        ORDER BY category ASC
    """)
    fun getBudgetsForMonth(monthKey: String): List<BudgetEntity>

    @Query("DELETE FROM budgets WHERE id = :budgetId")
    fun deleteBudget(budgetId: Int)
}
