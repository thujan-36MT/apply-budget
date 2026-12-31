package com.example.applybudget.domain

import com.example.applybudget.model.ApplicationBudget
import com.example.applybudget.model.ApplicationExpense
import com.example.applybudget.model.BudgetResult
import com.example.applybudget.model.BudgetStatus
import com.example.applybudget.model.BudgetSummary
import com.example.applybudget.model.CategorySummary
import java.util.Locale

class BudgetManager {

    /**
     * Applies a target budget (and optionally adds a new expense) to a public service
     * application, returning the updated budget, category breakdown, and alerts.
     */
    fun applyBudget(
        current: ApplicationBudget,
        targetBudget: Double,
        newExpense: ApplicationExpense? = null,
        warningThresholdPercent: Double = DEFAULT_WARNING_THRESHOLD
    ): BudgetResult {
        if (!targetBudget.isFinite() || targetBudget <= 0.0) {
            return BudgetResult.Error("Budget limit must be a positive amount.")
        }
        if (warningThresholdPercent !in 1.0..100.0) {
            return BudgetResult.Error("Warning threshold must be between 1% and 100%.")
        }
        if (newExpense != null) {
            if (newExpense.title.isBlank()) {
                return BudgetResult.Error("Expense title cannot be empty.")
            }
            if (!newExpense.plannedAmount.isFinite() || newExpense.plannedAmount < 0.0 ||
                !newExpense.actualAmount.isFinite() || newExpense.actualAmount < 0.0
            ) {
                return BudgetResult.Error("Expense amounts cannot be negative.")
            }
        }

        val updatedExpenses = if (newExpense != null) {
            current.expenses + newExpense
        } else {
            current.expenses
        }

        val updatedBudget = current.copy(
            targetBudget = targetBudget,
            expenses = updatedExpenses
        )

        return BudgetResult.Success(
            updatedBudget = updatedBudget,
            summary = summarize(updatedBudget, warningThresholdPercent)
        )
    }

    /**
     * Computes a [BudgetSummary] for an existing [ApplicationBudget].
     */
    fun summarize(
        budget: ApplicationBudget,
        warningThresholdPercent: Double = DEFAULT_WARNING_THRESHOLD
    ): BudgetSummary {
        val totalPlanned = budget.expenses.sumOf { it.plannedAmount }
        val totalSpent = budget.expenses.sumOf { it.actualAmount }
        val remainingBudget = (budget.targetBudget - totalSpent).coerceAtLeast(0.0)
        val overBudgetAmount = (totalSpent - budget.targetBudget).coerceAtLeast(0.0)
        val utilizationPercent = if (budget.targetBudget > 0.0) {
            (totalSpent / budget.targetBudget) * 100.0
        } else {
            0.0
        }

        val status = when {
            totalSpent > budget.targetBudget -> BudgetStatus.OVER_BUDGET
            utilizationPercent >= warningThresholdPercent -> BudgetStatus.APPROACHING_LIMIT
            else -> BudgetStatus.ON_TRACK
        }

        val categoryBreakdown = budget.expenses
            .groupBy { it.category }
            .mapValues { (_, items) ->
                CategorySummary(
                    planned = items.sumOf { it.plannedAmount },
                    spent = items.sumOf { it.actualAmount }
                )
            }

        val alerts = buildList {
            when (status) {
                BudgetStatus.OVER_BUDGET -> add("Over budget by ${formatAmount(overBudgetAmount)}.")
                BudgetStatus.APPROACHING_LIMIT -> add(
                    "Approaching limit (${String.format(Locale.US, "%.1f", utilizationPercent)}% used)."
                )
                BudgetStatus.ON_TRACK -> Unit
            }
            if (totalPlanned > budget.targetBudget) {
                add(
                    "Planned expenses exceed target by ${formatAmount(totalPlanned - budget.targetBudget)}."
                )
            }
        }

        return BudgetSummary(
            targetBudget = budget.targetBudget,
            totalPlanned = totalPlanned,
            totalSpent = totalSpent,
            remainingBudget = remainingBudget,
            overBudgetAmount = overBudgetAmount,
            utilizationPercent = utilizationPercent,
            status = status,
            categoryBreakdown = categoryBreakdown,
            alerts = alerts
        )
    }

    private fun formatAmount(value: Double): String =
        String.format(Locale.US, "%.2f", value)

    companion object {
        const val DEFAULT_WARNING_THRESHOLD = 80.0
    }
}
