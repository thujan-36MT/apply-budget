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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.applybudget.model.ApplicationBudget
import com.example.applybudget.model.BudgetStatus
import com.example.applybudget.model.BudgetSummary
import com.example.applybudget.ui.components.AlertBanner
import com.example.applybudget.ui.components.BudgetProgressCard
import com.example.applybudget.ui.components.EmptyStateView
import com.example.applybudget.ui.components.ExpenseItemCard
import com.example.applybudget.ui.components.SummaryMetricTile
import com.example.applybudget.ui.components.formatCurrency
import com.example.applybudget.ui.theme.DangerRed
import com.example.applybudget.ui.theme.SuccessGreen

@Composable
fun BudgetDetailScreen(
    application: ApplicationBudget,
    summary: BudgetSummary,
    onAddExpense: () -> Unit,
    onUpdateBudgetLimit: (Double) -> Boolean,
    onToggleExpensePaid: (String) -> Unit,
    onDeleteExpense: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var showBudgetDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            val detailSubtitle = listOf(application.department, application.deadlineLabel)
                .filter { it.isNotBlank() }
                .joinToString(" • ")
                .ifBlank { null }
            BudgetProgressCard(
                title = application.serviceName,
                subtitle = detailSubtitle,
                totalSpent = summary.totalSpent,
                targetBudget = summary.targetBudget,
                status = summary.status
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SummaryMetricTile(
                    label = "Planned",
                    value = formatCurrency(summary.totalPlanned),
                    modifier = Modifier.weight(1f)
                )
                SummaryMetricTile(
                    label = if (summary.overBudgetAmount > 0.0) "Over By" else "Remaining",
                    value = formatCurrency(
                        if (summary.overBudgetAmount > 0.0) summary.overBudgetAmount else summary.remainingBudget
                    ),
                    valueColor = if (summary.overBudgetAmount > 0.0) DangerRed else SuccessGreen,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onAddExpense,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(text = "Add Expense")
                }
                TextButton(
                    onClick = { showBudgetDialog = true },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(text = "Edit Budget Limit")
                }
            }
        }

        items(summary.alerts) { alert ->
            AlertBanner(
                message = alert,
                isError = summary.status == BudgetStatus.OVER_BUDGET
            )
        }

        if (summary.categoryBreakdown.isNotEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "Category Breakdown",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        summary.categoryBreakdown.entries.forEachIndexed { index, (category, totals) ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = category.label,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Text(
                                    text = "${formatCurrency(totals.spent)} / ${formatCurrency(totals.planned)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (index < summary.categoryBreakdown.size - 1) {
                                HorizontalDivider()
                            }
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "Expenses (${application.expenses.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
        }

        if (application.expenses.isEmpty()) {
            item {
                EmptyStateView(
                    title = "No expenses recorded",
                    subtitle = "Tap \"Add Expense\" to log fees, documents, travel, or postage."
                )
            }
        } else {
            items(items = application.expenses, key = { it.id }) { expense ->
                ExpenseItemCard(
                    expense = expense,
                    onTogglePaid = { onToggleExpensePaid(expense.id) },
                    onDelete = { onDeleteExpense(expense.id) }
                )
            }
        }
    }

    if (showBudgetDialog) {
        var budgetInput by remember { mutableStateOf(application.targetBudget.toString()) }
        var dialogError by remember { mutableStateOf<String?>(null) }
        AlertDialog(
            onDismissRequest = { showBudgetDialog = false },
            title = { Text(text = "Apply New Budget Limit") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(
                        value = budgetInput,
                        onValueChange = {
                            budgetInput = it
                            dialogError = null
                        },
                        label = { Text(text = "Target Budget") },
                        isError = dialogError != null,
                        supportingText = dialogError?.let { msg -> { Text(text = msg) } },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val parsed = budgetInput.toDoubleOrNull()
                        if (parsed == null || parsed <= 0.0) {
                            dialogError = "Budget limit must be a positive amount."
                        } else if (onUpdateBudgetLimit(parsed)) {
                            showBudgetDialog = false
                        }
                    }
                ) {
                    Text(text = "Apply")
                }
            },
            dismissButton = {
                TextButton(onClick = { showBudgetDialog = false }) {
                    Text(text = "Cancel")
                }
            }
        )
    }
}
