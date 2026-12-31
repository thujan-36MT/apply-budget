package com.example.applybudget.ui.state

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.applybudget.data.BudgetStorage
import com.example.applybudget.domain.BudgetManager
import com.example.applybudget.domain.DateSortHelper
import com.example.applybudget.domain.MilestoneDraft
import com.example.applybudget.domain.PlannedExpenseDraft
import com.example.applybudget.model.ApplicationBudget
import com.example.applybudget.model.ApplicationExpense
import com.example.applybudget.model.ApplicationMilestone
import com.example.applybudget.model.BudgetResult
import com.example.applybudget.model.BudgetSummary
import com.example.applybudget.model.ChecklistItem
import com.example.applybudget.model.ExpenseCategory
import com.example.applybudget.model.TimelineEntry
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
    val totalExpensesCount: Int get() = applications.sumOf { it.expenses.size }
    val completedExpensesCount: Int get() = applications.sumOf { app -> app.expenses.count { it.isPaid } }
    val totalMilestonesCount: Int get() = applications.sumOf { it.milestones.size }
    val completedMilestonesCount: Int get() = applications.sumOf { app -> app.milestones.count { it.isCompleted } }
    val totalTasksCount: Int get() = totalExpensesCount + totalMilestonesCount
    val completedTasksCount: Int get() = completedExpensesCount + completedMilestonesCount
    val upcomingMilestones: List<Pair<ApplicationBudget, ApplicationMilestone>>
        get() = applications.flatMap { app ->
            app.milestones.filterNot { it.isCompleted }.map { app to it }
        }.sortedBy { (_, milestone) -> DateSortHelper.parseSortKey(milestone.dueDateLabel) }
    val upcomingTimeline: List<TimelineEntry>
        get() = buildList {
            applications.forEach { app ->
                app.milestones.filterNot { it.isCompleted }.forEach { milestone ->
                    add(
                        TimelineEntry.TaskItem(
                            application = app,
                            milestone = milestone,
                            sortOrder = DateSortHelper.parseSortKey(milestone.dueDateLabel)
                        )
                    )
                }
                if (app.deadlineLabel.isNotBlank()) {
                    add(
                        TimelineEntry.DeadlineItem(
                            application = app,
                            deadlineLabel = app.deadlineLabel,
                            sortOrder = DateSortHelper.parseSortKey(app.deadlineLabel)
                        )
                    )
                }
            }
        }.sortedBy { it.sortOrder }
    val recentExpenses: List<Pair<ApplicationBudget, ApplicationExpense>>
        get() = applications.flatMap { app -> app.expenses.map { app to it } }.take(6)

    fun applicationById(id: String): ApplicationBudget? =
        applications.find { it.id == id }

    fun summaryFor(id: String): BudgetSummary? = summaries[id]
}

class ApplyBudgetViewModel(
    private val budgetManager: BudgetManager = BudgetManager(),
    private val storage: BudgetStorage? = null
) : ViewModel() {

    private val _uiState = MutableStateFlow(createInitialState())
    val uiState: StateFlow<ApplyBudgetUiState> = _uiState.asStateFlow()

    fun addApplication(
        serviceName: String,
        targetBudget: Double,
        department: String = "",
        deadlineLabel: String = ""
    ): String? = createPlannedApplication(
        serviceName = serviceName,
        targetBudget = targetBudget,
        department = department,
        deadlineLabel = deadlineLabel,
        plannedExpenses = emptyList(),
        milestones = emptyList()
    )

    fun createPlannedApplication(
        serviceName: String,
        targetBudget: Double,
        department: String = "",
        deadlineLabel: String = "",
        plannedExpenses: List<PlannedExpenseDraft> = emptyList(),
        milestones: List<MilestoneDraft> = emptyList(),
        checklistLabels: List<String> = emptyList()
    ): String? {
        val trimmedName = serviceName.trim()
        if (trimmedName.isEmpty()) {
            setError("Application name cannot be empty.")
            return null
        }

        val initialExpenses = plannedExpenses.map { draft ->
            ApplicationExpense(
                id = UUID.randomUUID().toString(),
                title = draft.title.trim(),
                category = draft.category,
                plannedAmount = draft.plannedAmount,
                actualAmount = 0.0,
                isPaid = false
            )
        }
        val initialMilestones = milestones.map { draft ->
            ApplicationMilestone(
                id = UUID.randomUUID().toString(),
                title = draft.title.trim(),
                dueDateLabel = draft.dueDateLabel.trim(),
                isCompleted = false
            )
        }
        val initialChecklist = checklistLabels
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .map { label ->
                ChecklistItem(
                    id = UUID.randomUUID().toString(),
                    label = label,
                    isChecked = false
                )
            }

        val appDraft = ApplicationBudget(
            id = UUID.randomUUID().toString(),
            serviceName = trimmedName,
            targetBudget = targetBudget,
            department = department.trim(),
            deadlineLabel = deadlineLabel.trim(),
            expenses = initialExpenses,
            milestones = initialMilestones,
            checklist = initialChecklist
        )

        return when (val result = budgetManager.applyBudget(appDraft, targetBudget)) {
            is BudgetResult.Success -> {
                _uiState.update { state ->
                    state.copy(
                        applications = state.applications + result.updatedBudget,
                        summaries = state.summaries + (result.updatedBudget.id to result.summary),
                        errorMessage = null
                    )
                }
                persistCurrentState()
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

    fun updateApplicationDetails(
        applicationId: String,
        serviceName: String,
        department: String,
        targetBudget: Double,
        deadlineLabel: String
    ): Boolean {
        val trimmedName = serviceName.trim()
        if (trimmedName.isEmpty()) {
            setError("Application name cannot be empty.")
            return false
        }
        val current = _uiState.value.applicationById(applicationId) ?: run {
            setError("Application not found.")
            return false
        }
        val draft = current.copy(
            serviceName = trimmedName,
            department = department.trim(),
            deadlineLabel = deadlineLabel.trim()
        )
        return when (val result = budgetManager.applyBudget(draft, targetBudget)) {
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

    fun deleteApplication(applicationId: String) {
        _uiState.update { state ->
            state.copy(
                applications = state.applications.filterNot { it.id == applicationId },
                summaries = state.summaries - applicationId,
                errorMessage = null
            )
        }
        persistCurrentState()
    }

    fun addExpense(
        applicationId: String,
        title: String,
        category: ExpenseCategory,
        plannedAmount: Double,
        actualAmount: Double,
        dateLabel: String = "",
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
            dateLabel = dateLabel.trim(),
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
            if (expense.id == expenseId) {
                val nowPaid = !expense.isPaid
                val adjustedActual = if (nowPaid && expense.actualAmount == 0.0 && expense.plannedAmount > 0.0) {
                    expense.plannedAmount
                } else {
                    expense.actualAmount
                }
                expense.copy(isPaid = nowPaid, actualAmount = adjustedActual)
            } else {
                expense
            }
        }
        val updated = current.copy(expenses = updatedExpenses)
        replaceApplication(updated, budgetManager.summarize(updated))
    }

    fun toggleMilestoneCompleted(applicationId: String, milestoneId: String) {
        val current = _uiState.value.applicationById(applicationId) ?: return
        val updatedMilestones = current.milestones.map { milestone ->
            if (milestone.id == milestoneId) milestone.copy(isCompleted = !milestone.isCompleted) else milestone
        }
        val updated = current.copy(milestones = updatedMilestones)
        replaceApplication(updated, budgetManager.summarize(updated))
    }

    fun addMilestone(
        applicationId: String,
        title: String,
        dueDateLabel: String = "",
        description: String = "",
        isCompleted: Boolean = false
    ): Boolean {
        val trimmedTitle = title.trim()
        if (trimmedTitle.isEmpty()) {
            setError("Task title cannot be empty.")
            return false
        }
        val current = _uiState.value.applicationById(applicationId) ?: run {
            setError("Application not found.")
            return false
        }
        val newMilestone = ApplicationMilestone(
            id = UUID.randomUUID().toString(),
            title = trimmedTitle,
            dueDateLabel = dueDateLabel.trim().ifBlank { "TBD" },
            description = description.trim(),
            isCompleted = isCompleted
        )
        val updated = current.copy(milestones = current.milestones + newMilestone)
        replaceApplication(updated, budgetManager.summarize(updated))
        return true
    }

    fun deleteMilestone(applicationId: String, milestoneId: String) {
        val current = _uiState.value.applicationById(applicationId) ?: return
        val updated = current.copy(milestones = current.milestones.filterNot { it.id == milestoneId })
        replaceApplication(updated, budgetManager.summarize(updated))
    }

    fun updateMilestone(
        applicationId: String,
        milestoneId: String,
        title: String,
        dueDateLabel: String,
        description: String,
        isCompleted: Boolean
    ): Boolean {
        val trimmedTitle = title.trim()
        if (trimmedTitle.isEmpty()) {
            setError("Task title cannot be empty.")
            return false
        }
        val current = _uiState.value.applicationById(applicationId) ?: run {
            setError("Application not found.")
            return false
        }
        val updatedMilestones = current.milestones.map { milestone ->
            if (milestone.id == milestoneId) {
                milestone.copy(
                    title = trimmedTitle,
                    dueDateLabel = dueDateLabel.trim().ifBlank { "TBD" },
                    description = description.trim(),
                    isCompleted = isCompleted
                )
            } else {
                milestone
            }
        }
        val updated = current.copy(milestones = updatedMilestones)
        replaceApplication(updated, budgetManager.summarize(updated))
        return true
    }

    fun toggleChecklistItem(applicationId: String, itemId: String) {
        val current = _uiState.value.applicationById(applicationId) ?: return
        val updatedChecklist = current.checklist.map { item ->
            if (item.id == itemId) item.copy(isChecked = !item.isChecked) else item
        }
        val updated = current.copy(checklist = updatedChecklist)
        replaceApplication(updated, budgetManager.summarize(updated))
    }

    fun addChecklistItem(applicationId: String, label: String, notes: String = ""): Boolean {
        val trimmedLabel = label.trim()
        if (trimmedLabel.isEmpty()) {
            setError("Checklist item cannot be empty.")
            return false
        }
        val current = _uiState.value.applicationById(applicationId) ?: run {
            setError("Application not found.")
            return false
        }
        val newItem = ChecklistItem(
            id = UUID.randomUUID().toString(),
            label = trimmedLabel,
            notes = notes.trim(),
            isChecked = false
        )
        val updated = current.copy(checklist = current.checklist + newItem)
        replaceApplication(updated, budgetManager.summarize(updated))
        return true
    }

    fun updateChecklistItem(
        applicationId: String,
        itemId: String,
        label: String,
        notes: String
    ): Boolean {
        val trimmedLabel = label.trim()
        if (trimmedLabel.isEmpty()) {
            setError("Checklist item cannot be empty.")
            return false
        }
        val current = _uiState.value.applicationById(applicationId) ?: run {
            setError("Application not found.")
            return false
        }
        val updatedChecklist = current.checklist.map { item ->
            if (item.id == itemId) item.copy(label = trimmedLabel, notes = notes.trim()) else item
        }
        val updated = current.copy(checklist = updatedChecklist)
        replaceApplication(updated, budgetManager.summarize(updated))
        return true
    }

    fun deleteChecklistItem(applicationId: String, itemId: String) {
        val current = _uiState.value.applicationById(applicationId) ?: return
        val updated = current.copy(checklist = current.checklist.filterNot { it.id == itemId })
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
        persistCurrentState()
    }

    private fun persistCurrentState() {
        storage?.save(_uiState.value.applications)
    }

    private fun setError(message: String) {
        _uiState.update { it.copy(errorMessage = message) }
    }

    private fun createInitialState(): ApplyBudgetUiState {
        val persisted = storage?.load()
        if (persisted != null) {
            return ApplyBudgetUiState(
                applications = persisted,
                summaries = persisted.associate { it.id to budgetManager.summarize(it) }
            )
        }

        val samples = listOf(
            ApplicationBudget(
                id = "passport-renewal",
                serviceName = "Passport Renewal",
                targetBudget = 2500.0,
                department = "Ministry of External Affairs",
                deadlineLabel = "Due 20 Jan",
                expenses = listOf(
                    ApplicationExpense(
                        id = "exp-1",
                        title = "Online Application Fee",
                        category = ExpenseCategory.APPLICATION_FEE,
                        plannedAmount = 1500.0,
                        actualAmount = 1500.0,
                        dateLabel = "05 Jan 2027",
                        isPaid = true,
                        notes = "Paid via official portal"
                    ),
                    ApplicationExpense(
                        id = "exp-2",
                        title = "Document Photocopies",
                        category = ExpenseCategory.DOCUMENTATION,
                        plannedAmount = 200.0,
                        actualAmount = 150.0,
                        dateLabel = "08 Jan 2027",
                        isPaid = true,
                        notes = "ID & address proofs"
                    ),
                    ApplicationExpense(
                        id = "exp-3",
                        title = "Travel to Passport Office",
                        category = ExpenseCategory.TRAVEL,
                        plannedAmount = 500.0,
                        actualAmount = 420.0,
                        dateLabel = "12 Jan 2027",
                        isPaid = true,
                        notes = "Round-trip metro + auto"
                    )
                ),
                milestones = listOf(
                    ApplicationMilestone(
                        id = "ms-1",
                        title = "Submit Online Form",
                        dueDateLabel = "10 Jan 2027",
                        description = "Uploaded photo & address proof on portal",
                        isCompleted = true
                    ),
                    ApplicationMilestone(
                        id = "ms-2",
                        title = "Document Verification Appointment",
                        dueDateLabel = "15 Jan 2027",
                        description = "Bring original ID, birth cert & two copies",
                        isCompleted = false
                    ),
                    ApplicationMilestone(
                        id = "ms-3",
                        title = "Police Verification & Dispatch",
                        dueDateLabel = "20 Jan 2027",
                        description = "Keep phone reachable for officer callback",
                        isCompleted = false
                    )
                ),
                checklist = listOf(
                    ChecklistItem("chk-1", "Original Passport & Photocopy", "Front and back pages", true),
                    ChecklistItem("chk-2", "Address Proof", "Latest utility bill or bank statement", true),
                    ChecklistItem("chk-3", "Appointment Confirmation Slip", "Printed PDF from portal", false)
                )
            ),
            ApplicationBudget(
                id = "driving-license",
                serviceName = "Driving License",
                targetBudget = 1500.0,
                department = "Regional Transport Office (RTO)",
                deadlineLabel = "Due 12 Feb",
                expenses = listOf(
                    ApplicationExpense(
                        id = "exp-4",
                        title = "Learner & Test Fee",
                        category = ExpenseCategory.APPLICATION_FEE,
                        plannedAmount = 800.0,
                        actualAmount = 800.0,
                        dateLabel = "20 Jan 2027",
                        isPaid = true,
                        notes = "RTO receipt #4082"
                    ),
                    ApplicationExpense(
                        id = "exp-5",
                        title = "Medical Certificate",
                        category = ExpenseCategory.NOTARY_LEGAL,
                        plannedAmount = 300.0,
                        actualAmount = 0.0,
                        dateLabel = "02 Feb 2027",
                        isPaid = false,
                        notes = "Clinic visit pending"
                    )
                ),
                milestones = listOf(
                    ApplicationMilestone(
                        id = "ms-4",
                        title = "Book Learner Test Slot",
                        dueDateLabel = "25 Jan 2027",
                        description = "Confirmed morning slot at RTO",
                        isCompleted = true
                    ),
                    ApplicationMilestone(
                        id = "ms-5",
                        title = "Complete Medical Certificate",
                        dueDateLabel = "02 Feb 2027",
                        description = "Get Form 1A signed by registered doctor",
                        isCompleted = false
                    ),
                    ApplicationMilestone(
                        id = "ms-6",
                        title = "Driving Skill Test",
                        dueDateLabel = "12 Feb 2027",
                        description = "Carry learner license & vehicle RC",
                        isCompleted = false
                    )
                ),
                checklist = listOf(
                    ChecklistItem("chk-4", "Age & Address Proof Copies", "Self-attested", true),
                    ChecklistItem("chk-5", "Signed Medical Form 1A", "Required before skill test", false),
                    ChecklistItem("chk-6", "Vehicle RC & Insurance", "For test-day inspection", false)
                )
            )
        )

        storage?.save(samples)
        return ApplyBudgetUiState(
            applications = samples,
            summaries = samples.associate { it.id to budgetManager.summarize(it) }
        )
    }

    companion object {
        fun factory(storage: BudgetStorage?): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return ApplyBudgetViewModel(storage = storage) as T
                }
            }
    }
}
