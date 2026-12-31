package com.example.applybudget.ui.state

import androidx.lifecycle.ViewModel
import com.example.applybudget.domain.BudgetManager
import com.example.applybudget.model.ApplicationBudget
import com.example.applybudget.model.ApplicationExpense
import com.example.applybudget.model.BudgetResult
import com.example.applybudget.model.BudgetSummary
import com.example.applybudget.model.ExpenseCategory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.UUID

data class ApplyBudgetUiState(
    val applications: List<ApplicationBudget> = emptyList(),
    val summaries: Map<String, BudgetSummary> = emptyMap(),
    val errorMessage: String? = null
) {
    val totalBudget: Double get() = applications.sumOf { it.targetBudget }
    val totalPlanned: Double get() = summaries.values.sumOf { it.totalPlanned }
    val totalSpent: Double get() = summaries.values.sumOf { it.totalSpent }
    val totalRemaining: Double get() = (totalBudget - totalSpent).coerceAtLeast(0.0)
    val recentExpenses: List<Pair<ApplicationBudget, ApplicationExpense>>
        get() = applications.flatMap { app -> app.expenses.map { app to it } }.take(6)

    fun applicationById(id: String): ApplicationBudget? =
        applications.find { it.id == id }

    fun summaryFor(id: String): BudgetSummary? = summaries[id]
}

class ApplyBudgetViewModel(
    private val budgetManager: BudgetManager = BudgetManager()
) : ViewModel() {

    private val _uiState = MutableStateFlow(createInitialState())
    val uiState: StateFlow<ApplyBudgetUiState> = _uiState.asStateFlow()

    fun addApplication(
        serviceName: String,
        targetBudget: Double,
        deadlineLabel: String = ""
    ): String? {
        val trimmedName = serviceName.trim()
        if (trimmedName.isEmpty()) {
            setError("Service name cannot be empty.")
            return null
        }

        val draft = ApplicationBudget(
            id = UUID.randomUUID().toString(),
            serviceName = trimmedName,
            targetBudget = targetBudget,
            deadlineLabel = deadlineLabel.trim()
        )

        return when (val result = budgetManager.applyBudget(draft, targetBudget)) {
            is BudgetResult.Success -> {
                _uiState.update { state ->
                    state.copy(
                        applications = state.applications + result.updatedBudget,
                        summaries = state.summaries + (result.updatedBudget.id to result.summary),
                        errorMessage = null
                    )
                }
                result.updatedBudget.id
            }
            is BudgetResult.Error -> {
                setError(result.message)
                null
            }
        }
    }

    fun updateBudgetLimit(applicationId: String, newTargetBudget: Double): Boolean {
        val current = _uiState.value.applicationById(applicationId) ?: run {
            setError("Application not found.")
            return false
        }

        return when (val result = budgetManager.applyBudget(current, newTargetBudget)) {
            is BudgetResult.Success -> {
                replaceApplication(result.updatedBudget, result.summary)
                true
            }
            is BudgetResult.Error -> {
                setError(result.message)
                false
            }
        }
    }

    fun addExpense(
        applicationId: String,
        title: String,
        category: ExpenseCategory,
        plannedAmount: Double,
        actualAmount: Double,
        isPaid: Boolean,
        notes: String = ""
    ): Boolean {
        val current = _uiState.value.applicationById(applicationId) ?: run {
            setError("Please select a valid application.")
            return false
        }

        val expense = ApplicationExpense(
            id = UUID.randomUUID().toString(),
            title = title.trim(),
            category = category,
            plannedAmount = plannedAmount,
            actualAmount = actualAmount,
            isPaid = isPaid,
            notes = notes.trim()
        )

        val result = budgetManager.applyBudget(
            current = current,
            targetBudget = current.targetBudget,
            newExpense = expense
        )

        return when (result) {
            is BudgetResult.Success -> {
                replaceApplication(result.updatedBudget, result.summary)
                true
            }
            is BudgetResult.Error -> {
                setError(result.message)
                false
            }
        }
    }

    fun toggleExpensePaid(applicationId: String, expenseId: String) {
        val current = _uiState.value.applicationById(applicationId) ?: return
        val updatedExpenses = current.expenses.map { expense ->
            if (expense.id == expenseId) expense.copy(isPaid = !expense.isPaid) else expense
        }
        val updated = current.copy(expenses = updatedExpenses)
        replaceApplication(updated, budgetManager.summarize(updated))
    }

    fun deleteExpense(applicationId: String, expenseId: String) {
        val current = _uiState.value.applicationById(applicationId) ?: return
        val updated = current.copy(expenses = current.expenses.filterNot { it.id == expenseId })
        replaceApplication(updated, budgetManager.summarize(updated))
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    private fun replaceApplication(updated: ApplicationBudget, summary: BudgetSummary) {
        _uiState.update { state ->
            state.copy(
                applications = state.applications.map { if (it.id == updated.id) updated else it },
                summaries = state.summaries + (updated.id to summary),
                errorMessage = null
            )
        }
    }

    private fun setError(message: String) {
        _uiState.update { it.copy(errorMessage = message) }
    }

    private fun createInitialState(): ApplyBudgetUiState {
        val samples = listOf(
            ApplicationBudget(
                id = "passport-renewal",
                serviceName = "Passport Renewal",
                targetBudget = 2500.0,
                deadlineLabel = "Due 20 Jan",
                expenses = listOf(
                    ApplicationExpense(
                        id = "exp-1",
                        title = "Online Application Fee",
                        category = ExpenseCategory.APPLICATION_FEE,
                        plannedAmount = 1500.0,
                        actualAmount = 1500.0,
                        isPaid = true
                    ),
                    ApplicationExpense(
                        id = "exp-2",
                        title = "Document Photocopies",
                        category = ExpenseCategory.DOCUMENTATION,
                        plannedAmount = 200.0,
                        actualAmount = 150.0,
                        isPaid = true
                    ),
                    ApplicationExpense(
                        id = "exp-3",
                        title = "Travel to Passport Office",
                        category = ExpenseCategory.TRAVEL,
                        plannedAmount = 500.0,
                        actualAmount = 420.0,
                        isPaid = true
                    )
                )
            ),
            ApplicationBudget(
                id = "driving-license",
                serviceName = "Driving License",
                targetBudget = 1500.0,
                deadlineLabel = "Due 12 Feb",
                expenses = listOf(
                    ApplicationExpense(
                        id = "exp-4",
                        title = "Learner & Test Fee",
                        category = ExpenseCategory.APPLICATION_FEE,
                        plannedAmount = 800.0,
                        actualAmount = 800.0,
                        isPaid = true
                    ),
                    ApplicationExpense(
                        id = "exp-5",
                        title = "Medical Certificate",
                        category = ExpenseCategory.NOTARY_LEGAL,
                        plannedAmount = 300.0,
                        actualAmount = 0.0,
                        isPaid = false
                    )
                )
            )
        )

        return ApplyBudgetUiState(
            applications = samples,
            summaries = samples.associate { it.id to budgetManager.summarize(it) }
        )
    }
}
