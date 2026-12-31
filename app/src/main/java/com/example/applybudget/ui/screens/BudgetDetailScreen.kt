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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.applybudget.domain.FormValidation
import com.example.applybudget.model.ApplicationBudget
import com.example.applybudget.model.BudgetStatus
import com.example.applybudget.model.BudgetSummary
import com.example.applybudget.model.ChecklistItem
import com.example.applybudget.ui.components.AlertBanner
import com.example.applybudget.ui.components.ApplicationTaskProgressBar
import com.example.applybudget.ui.components.BudgetSummaryCard
import com.example.applybudget.ui.components.ChecklistItemCard
import com.example.applybudget.ui.components.EmptyStateView
import com.example.applybudget.ui.components.ExpenseItemCard
import com.example.applybudget.ui.components.MilestoneItemCard
import com.example.applybudget.ui.components.SummaryMetricTile
import com.example.applybudget.ui.components.formatCurrency

@Composable
fun BudgetDetailScreen(
    application: ApplicationBudget,
    summary: BudgetSummary,
    onAddExpense: () -> Unit,
    onUpdateBudgetLimit: (Double) -> Boolean,
    onToggleExpensePaid: (String) -> Unit,
    onDeleteExpense: (String) -> Unit,
    onToggleMilestoneCompleted: (String) -> Unit = {},
    onAddMilestone: () -> Unit = {},
    onDeleteMilestone: (String) -> Unit = {},
    onTaskClick: (String) -> Unit = {},
    onToggleChecklistItem: (String) -> Unit = {},
    onAddChecklistItem: (label: String, notes: String) -> Boolean = { _, _ -> false },
    onUpdateChecklistItem: (itemId: String, label: String, notes: String) -> Boolean = { _, _, _ -> false },
    onDeleteChecklistItem: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var showBudgetDialog by remember { mutableStateOf(false) }
    var showChecklistDialog by remember { mutableStateOf(false) }
    var editingChecklistItem by remember { mutableStateOf<ChecklistItem?>(null) }
    val completedSteps = application.milestones.count { it.isCompleted }
    val checkedDocs = application.checklist.count { it.isChecked }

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
                TextButton(onClick = onAddMilestone) {
                    Text(text = "+ Add Task")
                }
            }
        }

        if (application.milestones.isNotEmpty()) {
            item {
                ApplicationTaskProgressBar(
                    completedTasks = completedSteps,
                    totalTasks = application.milestones.size,
                    label = "Plan Progress"
                )
            }
            items(items = application.milestones, key = { it.id }) { milestone ->
                MilestoneItemCard(
                    milestone = milestone,
                    applicationName = application.serviceName,
                    onToggleCompleted = { onToggleMilestoneCompleted(milestone.id) },
                    onDelete = { onDeleteMilestone(milestone.id) },
                    onClick = { onTaskClick(milestone.id) }
                )
            }
        } else {
            item {
                EmptyStateView(
                    title = "No tasks added yet",
                    subtitle = "Add key steps like form submission, fee payment, or document verification.",
                    actionLabel = "Add First Task",
                    onActionClick = onAddMilestone
                )
            }
        }

        // Document & Prep Checklist Section (Editable)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Document Checklist ($checkedDocs/${application.checklist.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                TextButton(
                    onClick = {
                        editingChecklistItem = null
                        showChecklistDialog = true
                    }
                ) {
                    Text(text = "+ Add Item")
                }
            }
        }

        if (application.checklist.isNotEmpty()) {
            item {
                ApplicationTaskProgressBar(
                    completedTasks = checkedDocs,
                    totalTasks = application.checklist.size,
                    label = "Documents Ready"
                )
            }
            items(items = application.checklist, key = { it.id }) { docItem ->
                ChecklistItemCard(
                    item = docItem,
                    onToggleChecked = { onToggleChecklistItem(docItem.id) },
                    onEdit = {
                        editingChecklistItem = docItem
                        showChecklistDialog = true
                    },
                    onDelete = { onDeleteChecklistItem(docItem.id) }
                )
            }
        } else {
            item {
                EmptyStateView(
                    title = "No checklist items yet",
                    subtitle = "Add documents, copies, photos, or details you need to prepare.",
                    actionLabel = "Add First Item",
                    onActionClick = {
                        editingChecklistItem = null
                        showChecklistDialog = true
                    }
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
                    subtitle = "Log application fees, documents, travel, or postage to track your budget.",
                    actionLabel = "Add Expense",
                    onActionClick = onAddExpense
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
                        val validation = FormValidation.validatePositiveAmount(
                            rawValue = budgetInput,
                            fieldLabel = "Budget limit"
                        )
                        if (validation != null) {
                            dialogError = validation
                        } else if (onUpdateBudgetLimit(budgetInput.trim().toDouble())) {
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

    if (showChecklistDialog) {
        val currentItem = editingChecklistItem
        var labelInput by remember(currentItem?.id) { mutableStateOf(currentItem?.label.orEmpty()) }
        var notesInput by remember(currentItem?.id) { mutableStateOf(currentItem?.notes.orEmpty()) }
        var itemError by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = {
                showChecklistDialog = false
                editingChecklistItem = null
            },
            title = {
                Text(text = if (currentItem == null) "Add Checklist Item" else "Edit Checklist Item")
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = labelInput,
                        onValueChange = {
                            labelInput = it
                            itemError = null
                        },
                        label = { Text(text = "Document / Detail") },
                        placeholder = { Text(text = "e.g., Valid Photo ID") },
                        isError = itemError != null,
                        supportingText = itemError?.let { msg -> { Text(text = msg) } },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = notesInput,
                        onValueChange = { notesInput = it },
                        label = { Text(text = "Details / Note (Optional)") },
                        placeholder = { Text(text = "e.g., Original + 2 photocopies") },
                        minLines = 2
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val validation = FormValidation.validateRequiredText(
                            value = labelInput,
                            fieldLabel = "Document or detail",
                            exampleHint = "Valid Photo ID"
                        )
                        if (validation != null) {
                            itemError = validation
                        } else {
                            val ok = if (currentItem == null) {
                                onAddChecklistItem(labelInput, notesInput)
                            } else {
                                onUpdateChecklistItem(currentItem.id, labelInput, notesInput)
                            }
                            if (ok) {
                                showChecklistDialog = false
                                editingChecklistItem = null
                            }
                        }
                    }
                ) {
                    Text(text = if (currentItem == null) "Add Item" else "Save")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showChecklistDialog = false
                        editingChecklistItem = null
                    }
                ) {
                    Text(text = "Cancel")
                }
            }
        )
    }
}
