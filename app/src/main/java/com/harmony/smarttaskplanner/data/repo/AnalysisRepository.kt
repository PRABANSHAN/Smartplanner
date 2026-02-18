package com.harmony.smarttaskplanner.data.repo

import com.harmony.smarttaskplanner.data.db.dao.EventDao
import com.harmony.smarttaskplanner.data.db.dao.ExpenseDao
import com.harmony.smarttaskplanner.data.db.entity.EventEntity
import com.harmony.smarttaskplanner.data.db.entity.ExpenseEntity
import com.harmony.smarttaskplanner.data.prefs.BudgetPrefs
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

data class MonthlySummary(
    val budget: Double,
    val totalExpenses: Double,
    val categoryTotals: Map<String, Double>,
    val eventExpenses: List<EventExpenseRow>,
)

data class EventExpenseRow(
    val event: EventEntity,
    val expense: ExpenseEntity?,
    val total: Double,
)

class AnalysisRepository(
    private val eventDao: EventDao,
    private val expenseDao: ExpenseDao,
    private val budgetPrefs: BudgetPrefs,
) {
    val monthlyBudget: Flow<Double> = budgetPrefs.monthlyBudget

    suspend fun setMonthlyBudget(value: Double) = budgetPrefs.setMonthlyBudget(value)

    suspend fun buildMonthlySummary(monthStartMillis: Long, monthEndMillis: Long): MonthlySummary {
        val budget = budgetPrefs.monthlyBudget.first()
        val events = eventDao.getEventsForMonth(monthStartMillis, monthEndMillis)
        val expenses = expenseDao.getExpensesForMonth(monthStartMillis, monthEndMillis).associateBy { it.eventId }

        var food = 0.0
        var travel = 0.0
        var accommodation = 0.0
        var shopping = 0.0
        var others = 0.0

        val eventRows = events.map { ev ->
            val ex = expenses[ev.id]
            val total = ex?.let { it.food + it.travel + it.accommodation + it.shopping + it.others } ?: 0.0
            if (ex != null) {
                food += ex.food
                travel += ex.travel
                accommodation += ex.accommodation
                shopping += ex.shopping
                others += ex.others
            }
            EventExpenseRow(ev, ex, total)
        }

        val totalExpenses = food + travel + accommodation + shopping + others

        return MonthlySummary(
            budget = budget,
            totalExpenses = totalExpenses,
            categoryTotals = linkedMapOf(
                "Food" to food,
                "Travel" to travel,
                "Accommodation" to accommodation,
                "Shopping" to shopping,
                "Others" to others,
            ),
            eventExpenses = eventRows,
        )
    }
}
