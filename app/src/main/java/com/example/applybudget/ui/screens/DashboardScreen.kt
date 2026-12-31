package com.example.applybudget.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.applybudget.model.BudgetStatus
import com.example.applybudget.ui.components.BudgetProgressCard
import com.example.applybudget.ui.components.EmptyStateView
import com.example.applybudget.ui.components.ExpenseItemCard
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
    modifier: Modifier = Modifier
) {
    val overallStatus = when {
        uiState.totalBudget > 0.0 && uiState.totalSpent > uiState.totalBudget -> BudgetStatus.OVER_BUDGET
        uiState.totalBudget > 0.0 && (uiState.totalSpent / uiState.totalBudget) >= 0.8 -> BudgetStatus.APPROACHING_LIMIT
        else -> BudgetStatus.ON_TRACK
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

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SummaryMetricTile(
                    label = "Planned",
                    value = formatCurrency(uiState.totalPlanned),
                    modifier = Modifier.weight(1f)
                )
                SummaryMetricTile(
                    label = "Remaining",
                    value = formatCurrency(uiState.totalRemaining),
                    valueColor = if (overallStatus == BudgetStatus.OVER_BUDGET) DangerRed else SuccessGreen,
                    modifier = Modifier.weight(1f)
                )
            }
        }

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
                TextButton(onClick = onViewAllApplications) {
                    Text(text = "View All")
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
