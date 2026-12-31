package com.example.applybudget

import com.example.applybudget.data.BudgetStorage
import com.example.applybudget.domain.BudgetManager
import com.example.applybudget.domain.DateSortHelper
import com.example.applybudget.domain.FormValidation
import com.example.applybudget.model.ApplicationBudget
import com.example.applybudget.model.ApplicationExpense
import com.example.applybudget.model.BudgetResult
import com.example.applybudget.model.BudgetStatus
import com.example.applybudget.model.ExpenseCategory
import com.example.applybudget.model.TimelineEntry
import com.example.applybudget.ui.state.ApplyBudgetViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

private class InMemoryBudgetStorage(
    initial: List<ApplicationBudget>? = emptyList()
) : BudgetStorage {
    var savedApplications: List<ApplicationBudget>? = initial

    override fun load(): List<ApplicationBudget>? = savedApplications

    override fun save(applications: List<ApplicationBudget>) {
        savedApplications = applications
    }
}

class ApplyBudgetFlowTest {

    @Test
    fun fullMainFlow_createPlan_addExpenses_scheduleTask_completeTask_reviewProgress() {
        val storage = InMemoryBudgetStorage(emptyList())
        val viewModel = ApplyBudgetViewModel(storage = storage)

        // 1. Create a public service application plan
        val appId = viewModel.createPlannedApplication(
            serviceName = "Passport Renewal",
            department = "Ministry of External Affairs",
            targetBudget = 2500.0,
            deadlineLabel = "Due 28 Feb 2027",
            checklistLabels = listOf("Old Passport", "Address Proof")
        )
        assertNotNull("Expected created application ID", appId)
        appId!!

        var state = viewModel.uiState.value
        assertEquals(1, state.applications.size)
        assertEquals(2500.0, state.totalBudget, 0.001)
        assertEquals(0.0, state.totalSpent, 0.001)
        assertEquals(2500.0, state.totalRemaining, 0.001)
        assertEquals(BudgetStatus.ON_TRACK, state.summaryFor(appId)?.status)

        // 2. Add categorized expenses
        assertTrue(
            viewModel.addExpense(
                applicationId = appId,
                title = "Online Application Fee",
                category = ExpenseCategory.APPLICATION_FEE,
                plannedAmount = 1500.0,
                actualAmount = 1500.0,
                dateLabel = "05 Jan 2027",
                isPaid = true,
                notes = "Portal receipt #1024"
            )
        )
        assertTrue(
            viewModel.addExpense(
                applicationId = appId,
                title = "Travel to Passport Office",
                category = ExpenseCategory.TRAVEL,
                plannedAmount = 500.0,
                actualAmount = 600.0,
                dateLabel = "12 Jan 2027",
                isPaid = true,
                notes = "Round trip"
            )
        )

        state = viewModel.uiState.value
        assertEquals(2000.0, state.totalPlanned, 0.001)
        assertEquals(2100.0, state.totalSpent, 0.001)
        assertEquals(400.0, state.totalRemaining, 0.001)
        assertEquals(BudgetStatus.APPROACHING_LIMIT, state.summaryFor(appId)?.status)
        assertTrue(state.summaryFor(appId)?.alerts?.isNotEmpty() == true)

        // 3. Schedule dated tasks (intentionally added out of chronological order)
        assertTrue(
            viewModel.addMilestone(
                applicationId = appId,
                title = "Document Verification",
                dueDateLabel = "15 Jan 2027",
                description = "Bring originals and copies",
                isCompleted = false
            )
        )
        assertTrue(
            viewModel.addMilestone(
                applicationId = appId,
                title = "Biometrics Appointment",
                dueDateLabel = "10 Jan 2027",
                description = "Morning slot",
                isCompleted = false
            )
        )

        // Verify chronological order: 10 Jan -> 15 Jan -> 28 Feb deadline
        val timeline = viewModel.uiState.value.upcomingTimeline
        assertEquals(3, timeline.size)
        val first = timeline[0] as TimelineEntry.TaskItem
        val second = timeline[1] as TimelineEntry.TaskItem
        val third = timeline[2] as TimelineEntry.DeadlineItem
        assertEquals("Biometrics Appointment", first.milestone.title)
        assertEquals("Document Verification", second.milestone.title)
        assertEquals("Due 28 Feb 2027", third.deadlineLabel)

        // 4. Mark first task complete and review progress
        viewModel.toggleMilestoneCompleted(appId, first.milestone.id)
        state = viewModel.uiState.value
        assertEquals(1, state.completedMilestonesCount)
        assertEquals(2, state.totalMilestonesCount)
        assertEquals(3, state.completedTasksCount) // 2 paid expenses + 1 done milestone
        assertEquals(4, state.totalTasksCount)
        assertEquals(1, state.upcomingMilestones.size)

        // Edit and complete second task
        assertTrue(
            viewModel.updateMilestone(
                applicationId = appId,
                milestoneId = second.milestone.id,
                title = "Document Verification (Confirmed)",
                dueDateLabel = "15 Jan 2027",
                description = "Bring printed confirmation",
                isCompleted = true
            )
        )
        state = viewModel.uiState.value
        assertEquals(2, state.completedMilestonesCount)
        assertEquals(0, state.upcomingMilestones.size)

        // 5. Verify checklist toggle and persistence snapshot
        val firstChecklistId = state.applicationById(appId)!!.checklist.first().id
        viewModel.toggleChecklistItem(appId, firstChecklistId)
        val persisted = storage.savedApplications
        assertNotNull(persisted)
        assertEquals(1, persisted!!.size)
        assertEquals(2, persisted.first().expenses.size)
        assertTrue(persisted.first().checklist.first().isChecked)

        // 6. Reload into a new ViewModel to simulate reopening the app
        val reopenedVm = ApplyBudgetViewModel(storage = storage)
        val reopenedApp = reopenedVm.uiState.value.applicationById(appId)
        assertNotNull(reopenedApp)
        assertEquals("Passport Renewal", reopenedApp!!.serviceName)
        assertEquals(2, reopenedApp.milestones.count { it.isCompleted })

        // 7. Delete plan and confirm removal
        reopenedVm.deleteApplication(appId)
        assertNull(reopenedVm.uiState.value.applicationById(appId))
        assertEquals(0, storage.savedApplications!!.size)
    }

    @Test
    fun overBudgetExpense_triggersOverBudgetStatusAndAlert() {
        val manager = BudgetManager()
        val base = ApplicationBudget(
            id = "visa-1",
            serviceName = "Visa Application",
            targetBudget = 1000.0
        )
        val result = manager.applyBudget(
            current = base,
            targetBudget = 1000.0,
            newExpense = ApplicationExpense(
                id = "e-1",
                title = "Priority Fee",
                category = ExpenseCategory.APPLICATION_FEE,
                plannedAmount = 1200.0,
                actualAmount = 1250.0,
                isPaid = true
            )
        )
        assertTrue(result is BudgetResult.Success)
        val summary = (result as BudgetResult.Success).summary
        assertEquals(BudgetStatus.OVER_BUDGET, summary.status)
        assertEquals(0.0, summary.remainingBudget, 0.001)
        assertEquals(250.0, summary.overBudgetAmount, 0.001)
        assertTrue(summary.alerts.any { it.contains("Over budget") })
    }

    @Test
    fun formValidation_rejectsMissingAndInvalidInputs() {
        assertNotNull(FormValidation.validateRequiredText("", "Application name"))
        assertNotNull(FormValidation.validateRequiredText("A", "Application name"))
        assertNull(FormValidation.validateRequiredText("Passport", "Application name"))

        assertNotNull(FormValidation.validatePositiveAmount("", "Budget"))
        assertNotNull(FormValidation.validatePositiveAmount("abc", "Budget"))
        assertNotNull(FormValidation.validatePositiveAmount("-50", "Budget"))
        assertNull(FormValidation.validatePositiveAmount("1500.50", "Budget"))

        assertNotNull(FormValidation.validateExpenseAmounts("", ""))
        assertNotNull(FormValidation.validateExpenseAmounts("0", "0"))
        assertNull(FormValidation.validateExpenseAmounts("250", ""))

        assertNotNull(FormValidation.validateDateLabel("", "Due date"))
        assertNull(FormValidation.validateDateLabel("18 Feb 2027", "Due date"))
    }

    @Test
    fun dateSortHelper_sortsChronologicallyAndParsesCalendarDay() {
        val jan5 = DateSortHelper.parseSortKey("05 Jan 2027")
        val jan15 = DateSortHelper.parseSortKey("15 Jan 2027")
        val feb2 = DateSortHelper.parseSortKey("Due 02 Feb 2027")
        val tbd = DateSortHelper.parseSortKey("TBD")

        assertTrue(jan5 < jan15)
        assertTrue(jan15 < feb2)
        assertTrue(feb2 < tbd)

        val ymd = DateSortHelper.parseYearMonthDay("15 Jan 2027")
        assertEquals(Triple(2027, Calendar.JANUARY, 15), ymd)
        assertNull(DateSortHelper.parseYearMonthDay("TBD"))
    }
}
