package com.example.applybudget

import com.example.applybudget.domain.BudgetManager
import com.example.applybudget.model.ApplicationBudget
import com.example.applybudget.model.ApplicationExpense
import com.example.applybudget.model.BudgetResult
import com.example.applybudget.model.BudgetStatus
import com.example.applybudget.model.ExpenseCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BudgetManagerTest {

    private val manager = BudgetManager()

    @Test
    fun applyBudget_rejectsZeroNegativeAndNonFiniteTargets() {
        val base = ApplicationBudget("id-1", "Passport", 1000.0)
        assertTrue(manager.applyBudget(base, 0.0) is BudgetResult.Error)
        assertTrue(manager.applyBudget(base, -100.0) is BudgetResult.Error)
        assertTrue(manager.applyBudget(base, Double.NaN) is BudgetResult.Error)
        assertTrue(manager.applyBudget(base, Double.POSITIVE_INFINITY) is BudgetResult.Error)
    }

    @Test
    fun applyBudget_rejectsInvalidExpenseFields() {
        val base = ApplicationBudget("id-1", "Passport", 1000.0)
        val blankTitle = ApplicationExpense("e1", "  ", ExpenseCategory.APPLICATION_FEE, 100.0)
        val negativePlanned = ApplicationExpense("e2", "Fee", ExpenseCategory.APPLICATION_FEE, -10.0)
        val negativeActual = ApplicationExpense("e3", "Fee", ExpenseCategory.APPLICATION_FEE, 10.0, -5.0)

        assertTrue(manager.applyBudget(base, 1000.0, blankTitle) is BudgetResult.Error)
        assertTrue(manager.applyBudget(base, 1000.0, negativePlanned) is BudgetResult.Error)
        assertTrue(manager.applyBudget(base, 1000.0, negativeActual) is BudgetResult.Error)
    }

    @Test
    fun applyBudget_computesCategoryBreakdownAndApproachingAlert() {
        val base = ApplicationBudget(
            id = "dl-1",
            serviceName = "Driving License",
            targetBudget = 1000.0,
            expenses = listOf(
                ApplicationExpense("e1", "RTO Fee", ExpenseCategory.APPLICATION_FEE, 600.0, 600.0, isPaid = true)
            )
        )
        val result = manager.applyBudget(
            current = base,
            targetBudget = 1000.0,
            newExpense = ApplicationExpense("e2", "Travel", ExpenseCategory.TRAVEL, 250.0, 250.0, isPaid = true)
        ) as BudgetResult.Success

        assertEquals(BudgetStatus.APPROACHING_LIMIT, result.summary.status)
        assertEquals(85.0, result.summary.utilizationPercent, 0.001)
        assertEquals(150.0, result.summary.remainingBudget, 0.001)
        assertEquals(600.0, result.summary.categoryBreakdown[ExpenseCategory.APPLICATION_FEE]!!.spent, 0.001)
        assertEquals(250.0, result.summary.categoryBreakdown[ExpenseCategory.TRAVEL]!!.spent, 0.001)
        assertTrue(result.summary.alerts.any { it.contains("Approaching limit") })
    }

    @Test
    fun summarize_handlesPlannedExceedingBudgetEvenBeforeSpending() {
        val app = ApplicationBudget(
            id = "visa-1",
            serviceName = "Visa",
            targetBudget = 500.0,
            expenses = listOf(
                ApplicationExpense("e1", "Visa Fee", ExpenseCategory.APPLICATION_FEE, 700.0, 0.0, isPaid = false)
            )
        )
        val summary = manager.summarize(app)
        assertEquals(BudgetStatus.ON_TRACK, summary.status)
        assertTrue(summary.alerts.any { it.contains("Planned expenses exceed target") })
    }
}
