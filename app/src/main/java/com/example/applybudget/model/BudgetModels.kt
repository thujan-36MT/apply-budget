package com.example.applybudget.model

enum class ExpenseCategory(val label: String) {
    APPLICATION_FEE("Application Fee"),
    DOCUMENTATION("Documents & Photocopies"),
    NOTARY_LEGAL("Notary & Verification"),
    TRAVEL("Travel & Transport"),
    COURIER_POSTAGE("Courier & Postage"),
    MISCELLANEOUS("Miscellaneous")
}

enum class BudgetStatus(val label: String) {
    ON_TRACK("On Track"),
    APPROACHING_LIMIT("Approaching Limit"),
    OVER_BUDGET("Over Budget")
}

data class ApplicationExpense(
    val id: String,
    val title: String,
    val category: ExpenseCategory,
    val plannedAmount: Double,
    val actualAmount: Double = 0.0,
    val dateLabel: String = "",
    val isPaid: Boolean = false,
    val notes: String = ""
)

data class ApplicationMilestone(
    val id: String,
    val title: String,
    val dueDateLabel: String,
    val description: String = "",
    val isCompleted: Boolean = false
)

data class ChecklistItem(
    val id: String,
    val label: String,
    val notes: String = "",
    val isChecked: Boolean = false
)

data class ApplicationBudget(
    val id: String,
    val serviceName: String,
    val targetBudget: Double,
    val department: String = "",
    val deadlineLabel: String = "",
    val expenses: List<ApplicationExpense> = emptyList(),
    val milestones: List<ApplicationMilestone> = emptyList(),
    val checklist: List<ChecklistItem> = emptyList()
)

data class CategorySummary(
    val planned: Double,
    val spent: Double
)

data class BudgetSummary(
    val targetBudget: Double,
    val totalPlanned: Double,
    val totalSpent: Double,
    val remainingBudget: Double,
    val overBudgetAmount: Double,
    val utilizationPercent: Double,
    val status: BudgetStatus,
    val categoryBreakdown: Map<ExpenseCategory, CategorySummary>,
    val alerts: List<String>
)

sealed interface BudgetResult {
    data class Success(
        val updatedBudget: ApplicationBudget,
        val summary: BudgetSummary
    ) : BudgetResult

    data class Error(val message: String) : BudgetResult
}

sealed interface TimelineEntry {
    val key: String
    val sortOrder: Long

    data class TaskItem(
        val application: ApplicationBudget,
        val milestone: ApplicationMilestone,
        override val sortOrder: Long
    ) : TimelineEntry {
        override val key: String get() = "task-${application.id}-${milestone.id}"
    }

    data class DeadlineItem(
        val application: ApplicationBudget,
        val deadlineLabel: String,
        override val sortOrder: Long
    ) : TimelineEntry {
        override val key: String get() = "deadline-${application.id}"
    }
}
