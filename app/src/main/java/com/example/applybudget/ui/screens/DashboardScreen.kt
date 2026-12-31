package com.example.applybudget.ui.screens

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
import com.example.applybudget.model.BudgetStatus
import com.example.applybudget.ui.components.BudgetProgressCard
import com.example.applybudget.ui.components.EmptyStateView
import com.example.applybudget.ui.components.ExpenseItemCard
import com.example.applybudget.ui.components.MilestoneItemCard
import com.example.applybudget.ui.components.SummaryMetricTile
import com.example.applybudget.ui.components.formatCurrency
import com.example.applybudget.ui.state.ApplyBudgetUiState
import com.example.applybudget.ui.theme.DangerRed
import com.example.applybudget.ui.theme.SuccessGreen

@Composable
fun DashboardScreen(
    uiState: ApplyBudgetUiState,
    onViewAllApplications: () -> Unit,
    onAddApplication: () -> Unit,
    onToggleExpensePaid: (applicationId: String, expenseId: String) -> Unit,
    onToggleMilestoneCompleted: (applicationId: String, milestoneId: String) -> Unit = { _, _ -> },
    onQuickAddExpense: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val overallStatus = when {
        uiState.totalBudget > 0.0 && uiState.totalSpent > uiState.totalBudget -> BudgetStatus.OVER_BUDGET
        uiState.totalBudget > 0.0 && (uiState.totalSpent / uiState.totalBudget) >= 0.8 -> BudgetStatus.APPROACHING_LIMIT
        else -> BudgetStatus.ON_TRACK
    }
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
        item {
            BudgetProgressCard(
                title = "Overall Application Budget",
                subtitle = "${uiState.applications.size} active application(s)",
                totalSpent = uiState.totalSpent,
                targetBudget = uiState.totalBudget,
                status = overallStatus
            )
        }

        // Key Dashboard Metrics: Planned Expenses, Remaining, Completed Tasks, Upcoming Milestones
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SummaryMetricTile(
                    label = "Total Planned Expenses",
                    value = formatCurrency(uiState.totalPlanned),
                    modifier = Modifier.weight(1f)
                )
                SummaryMetricTile(
                    label = "Remaining Budget",
                    value = formatCurrency(uiState.totalRemaining),
                    valueColor = if (overallStatus == BudgetStatus.OVER_BUDGET) DangerRed else SuccessGreen,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SummaryMetricTile(
                    label = "Completed Tasks",
                    value = "${uiState.completedTasksCount} / ${uiState.totalTasksCount}",
                    valueColor = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                SummaryMetricTile(
                    label = "Upcoming Milestones",
                    value = uiState.upcomingMilestones.size.toString(),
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

        // Upcoming Milestones Section
        item {
            Spacer(modifier = Modifier.height(2.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Upcoming Milestones",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                TextButton(onClick = onViewAllApplications) {
                    Text(text = "Applications")
                }
            }
        }

        if (uiState.upcomingMilestones.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Text(
                        text = "All milestones completed! Great job staying on track.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SuccessGreen,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(
                items = uiState.upcomingMilestones,
                key = { (app, milestone) -> "${app.id}-${milestone.id}" }
            ) { (app, milestone) ->
                MilestoneItemCard(
                    milestone = milestone,
                    applicationName = app.serviceName,
                    onToggleCompleted = { onToggleMilestoneCompleted(app.id, milestone.id) }
                )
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
                    TextButton(onClick = onViewAllApplications) {
                        Text(text = "View All")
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
