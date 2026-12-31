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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.applybudget.model.ApplicationBudget
import com.example.applybudget.model.BudgetStatus
import com.example.applybudget.model.BudgetSummary
import com.example.applybudget.ui.components.AlertBanner
import com.example.applybudget.ui.components.BudgetSummaryCard
import com.example.applybudget.ui.components.EmptyStateView
import com.example.applybudget.ui.components.ExpenseItemCard
import com.example.applybudget.ui.components.MilestoneItemCard
import com.example.applybudget.ui.components.SummaryMetricTile
import com.example.applybudget.ui.components.formatCurrency
import com.example.applybudget.ui.theme.SuccessGreen

private val commonProcessSteps = listOf(
    "Submit Online Form",
    "Gather Documents",
    "Pay Application Fee",
    "Verification Appointment",
    "Track Delivery / Status"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BudgetDetailScreen(
    application: ApplicationBudget,
    summary: BudgetSummary,
    onAddExpense: () -> Unit,
    onUpdateBudgetLimit: (Double) -> Boolean,
    onToggleExpensePaid: (String) -> Unit,
    onDeleteExpense: (String) -> Unit,
    onToggleMilestoneCompleted: (String) -> Unit = {},
    onAddMilestone: (title: String, dueDateLabel: String) -> Boolean = { _, _ -> false },
    onDeleteMilestone: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var showBudgetDialog by remember { mutableStateOf(false) }
    var showMilestoneDialog by remember { mutableStateOf(false) }
    val completedSteps = application.milestones.count { it.isCompleted }
    val stepProgress = if (application.milestones.isNotEmpty()) {
        (completedSteps.toFloat() / application.milestones.size.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }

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
            BudgetSummaryCard(
                title = application.serviceName,
                subtitle = detailSubtitle,
                plannedBudget = summary.targetBudget,
                totalRecordedExpenses = summary.totalSpent
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SummaryMetricTile(
                    label = "Estimated Total",
                    value = formatCurrency(summary.totalPlanned),
                    modifier = Modifier.weight(1f)
                )
                SummaryMetricTile(
                    label = "Expense Items",
                    value = application.expenses.size.toString(),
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

        // Tasks & Milestones Section for key application steps
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Tasks & Milestones ($completedSteps/${application.milestones.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                TextButton(onClick = { showMilestoneDialog = true }) {
                    Text(text = "+ Add Step")
                }
            }
        }

        if (application.milestones.isNotEmpty()) {
            item {
                LinearProgressIndicator(
                    progress = { stepProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = SuccessGreen,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
            }
            items(items = application.milestones, key = { it.id }) { milestone ->
                MilestoneItemCard(
                    milestone = milestone,
                    applicationName = if (milestone.isCompleted) "Completed" else "Pending step",
                    onToggleCompleted = { onToggleMilestoneCompleted(milestone.id) },
                    onDelete = { onDeleteMilestone(milestone.id) }
                )
            }
        } else {
            item {
                EmptyStateView(
                    title = "No milestones added yet",
                    subtitle = "Add key steps like form submission, fee payment, or document verification.",
                    actionLabel = "Add First Step",
                    onActionClick = { showMilestoneDialog = true }
                )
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

    if (showMilestoneDialog) {
        var stepTitle by remember { mutableStateOf("") }
        var stepDueDate by remember { mutableStateOf("") }
        var stepError by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showMilestoneDialog = false },
            title = { Text(text = "Add Application Step / Milestone") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Quick presets",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(commonProcessSteps) { preset ->
                            FilterChip(
                                selected = stepTitle == preset,
                                onClick = {
                                    stepTitle = preset
                                    stepError = null
                                },
                                label = { Text(text = preset) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = stepTitle,
                        onValueChange = {
                            stepTitle = it
                            stepError = null
                        },
                        label = { Text(text = "Step / Milestone Title") },
                        placeholder = { Text(text = "e.g., Document Verification") },
                        isError = stepError != null,
                        supportingText = stepError?.let { msg -> { Text(text = msg) } },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = stepDueDate,
                        onValueChange = { stepDueDate = it },
                        label = { Text(text = "Target Date (Optional)") },
                        placeholder = { Text(text = "e.g., 18 Feb") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (stepTitle.isBlank()) {
                            stepError = "Enter a step or milestone title."
                        } else if (onAddMilestone(stepTitle, stepDueDate)) {
                            showMilestoneDialog = false
                        }
                    }
                ) {
                    Text(text = "Add Step")
                }
            },
            dismissButton = {
                TextButton(onClick = { showMilestoneDialog = false }) {
                    Text(text = "Cancel")
                }
            }
        )
    }
}
