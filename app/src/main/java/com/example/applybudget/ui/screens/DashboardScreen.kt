package com.example.applybudget.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.applybudget.model.TimelineEntry
import com.example.applybudget.ui.components.ApplicationTaskProgressBar
import com.example.applybudget.ui.components.BudgetSummaryCard
import com.example.applybudget.ui.components.DeadlineItemCard
import com.example.applybudget.ui.components.EmptyStateView
import com.example.applybudget.ui.components.ExpenseItemCard
import com.example.applybudget.ui.components.MilestoneItemCard
import com.example.applybudget.ui.components.SummaryMetricTile
import com.example.applybudget.ui.components.formatCurrency
import com.example.applybudget.ui.state.ApplyBudgetUiState
import com.example.applybudget.ui.theme.SuccessGreen

@Composable
fun DashboardScreen(
    uiState: ApplyBudgetUiState,
    onViewAllApplications: () -> Unit,
    onViewExpenseHistory: () -> Unit = onViewAllApplications,
    onAddApplication: () -> Unit,
    onToggleExpensePaid: (applicationId: String, expenseId: String) -> Unit,
    onToggleMilestoneCompleted: (applicationId: String, milestoneId: String) -> Unit = { _, _ -> },
    onTaskClick: (applicationId: String, milestoneId: String) -> Unit = { _, _ -> },
    onApplicationClick: (String) -> Unit = {},
    onQuickAddExpense: () -> Unit = {},
    onQuickAddTask: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val taskProgress = if (uiState.totalTasksCount > 0) {
        (uiState.completedTasksCount.toFloat() / uiState.totalTasksCount.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Simple Summary: Planned Budget, Total Recorded Expenses, Remaining Amount
        item {
            BudgetSummaryCard(
                title = "Overall Budget Summary",
                subtitle = "${uiState.applications.size} active application(s) • ${uiState.totalExpensesCount} recorded item(s)",
                plannedBudget = uiState.totalBudget,
                totalRecordedExpenses = uiState.totalSpent
            )
        }

        // Secondary Dashboard Metrics: Planned Estimate, Completed Tasks, Upcoming Milestones
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SummaryMetricTile(
                    label = "Est. Expenses",
                    value = formatCurrency(uiState.totalPlanned),
                    modifier = Modifier.weight(1f)
                )
                SummaryMetricTile(
                    label = "Completed Tasks",
                    value = "${uiState.completedTasksCount}/${uiState.totalTasksCount}",
                    valueColor = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                SummaryMetricTile(
                    label = "Upcoming",
                    value = uiState.upcomingTimeline.size.toString(),
                    valueColor = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Task Completion Progress Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Task Completion",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "${(taskProgress * 100).toInt()}%",
                            style = MaterialTheme.typography.labelLarge,
                            color = SuccessGreen,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { taskProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = SuccessGreen,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "${uiState.completedExpensesCount}/${uiState.totalExpensesCount} paid expense(s) • " +
                            "${uiState.completedMilestonesCount}/${uiState.totalMilestonesCount} milestone(s) done",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Per-Application Task Progress Indicator Card
        if (uiState.applications.isNotEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Progress by Application Plan",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        uiState.applications.forEach { app ->
                            val completed = app.milestones.count { it.isCompleted }
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onApplicationClick(app.id) }
                            ) {
                                ApplicationTaskProgressBar(
                                    completedTasks = completed,
                                    totalTasks = app.milestones.size,
                                    label = app.serviceName
                                )
                            }
                        }
                    }
                }
            }
        }

        // Upcoming Tasks & Deadlines Section (Chronological Order)
        item {
            Spacer(modifier = Modifier.height(2.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Upcoming Tasks & Deadlines",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Row {
                    if (uiState.applications.isNotEmpty()) {
                        TextButton(onClick = onQuickAddTask) {
                            Text(text = "+ Task")
                        }
                    }
                    TextButton(onClick = onViewAllApplications) {
                        Text(text = "Applications")
                    }
                }
            }
        }

        if (uiState.upcomingTimeline.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Text(
                        text = "All tasks and deadlines cleared! Great job staying on track.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SuccessGreen,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(
                items = uiState.upcomingTimeline,
                key = { it.key }
            ) { entry ->
                when (entry) {
                    is TimelineEntry.TaskItem -> MilestoneItemCard(
                        milestone = entry.milestone,
                        applicationName = entry.application.serviceName,
                        onToggleCompleted = {
                            onToggleMilestoneCompleted(entry.application.id, entry.milestone.id)
                        },
                        onClick = {
                            onTaskClick(entry.application.id, entry.milestone.id)
                        }
                    )
                    is TimelineEntry.DeadlineItem -> DeadlineItemCard(
                        applicationName = entry.application.serviceName,
                        department = entry.application.department,
                        deadlineLabel = entry.deadlineLabel,
                        onClick = { onApplicationClick(entry.application.id) }
                    )
                }
            }
        }

        // Recent Expenses Section
        item {
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Recent Expenses",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Row {
                    if (uiState.applications.isNotEmpty()) {
                        TextButton(onClick = onQuickAddExpense) {
                            Text(text = "+ Add")
                        }
                    }
                    TextButton(onClick = onViewExpenseHistory) {
                        Text(text = "History")
                    }
                }
            }
        }

        if (uiState.recentExpenses.isEmpty()) {
            item {
                EmptyStateView(
                    title = "No expenses yet",
                    subtitle = "Create a public service application and start tracking your costs.",
                    actionLabel = "Add Application",
                    onActionClick = onAddApplication
                )
            }
        } else {
            items(
                items = uiState.recentExpenses,
                key = { (app, expense) -> "${app.id}-${expense.id}" }
            ) { (app, expense) ->
                ExpenseItemCard(
                    expense = expense,
                    applicationName = app.serviceName,
                    onTogglePaid = { onToggleExpensePaid(app.id, expense.id) }
                )
            }
        }
    }
}
