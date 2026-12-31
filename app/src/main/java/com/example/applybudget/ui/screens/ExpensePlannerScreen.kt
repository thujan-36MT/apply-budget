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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.applybudget.domain.FormValidation
import com.example.applybudget.domain.MilestoneDraft
import com.example.applybudget.domain.PlannedExpenseDraft
import com.example.applybudget.domain.ServiceTemplates
import com.example.applybudget.model.ExpenseCategory
import com.example.applybudget.ui.components.AlertBanner
import com.example.applybudget.ui.components.CategoryChipRow
import com.example.applybudget.ui.components.EmptyStateView
import com.example.applybudget.ui.components.formatCurrency
import com.example.applybudget.ui.theme.DangerRed
import com.example.applybudget.ui.theme.SuccessGreen
import com.example.applybudget.ui.theme.WarningAmber
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpensePlannerScreen(
    errorMessage: String?,
    onClearError: () -> Unit,
    onCreatePlan: (
        serviceName: String,
        department: String,
        targetBudget: Double,
        deadlineLabel: String,
        plannedExpenses: List<PlannedExpenseDraft>,
        milestones: List<MilestoneDraft>,
        checklistLabels: List<String>
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTemplateId by remember { mutableStateOf<String?>(null) }
    var serviceName by remember { mutableStateOf("") }
    var department by remember { mutableStateOf("") }
    var targetBudgetText by remember { mutableStateOf("") }
    var deadlineLabel by remember { mutableStateOf("") }

    var nameError by remember { mutableStateOf<String?>(null) }
    var departmentError by remember { mutableStateOf<String?>(null) }
    var costError by remember { mutableStateOf<String?>(null) }

    val plannedItems = remember { mutableStateListOf<PlannedExpenseDraft>() }
    val draftMilestones = remember { mutableStateListOf<MilestoneDraft>() }
    val draftChecklist = remember { mutableStateListOf<String>() }

    var newItemTitle by remember { mutableStateOf("") }
    var newItemCategory by remember { mutableStateOf(ExpenseCategory.APPLICATION_FEE) }
    var newItemAmountText by remember { mutableStateOf("") }
    var itemError by remember { mutableStateOf<String?>(null) }

    val targetBudget = targetBudgetText.toDoubleOrNull() ?: 0.0
    val totalPlanned = plannedItems.sumOf { it.plannedAmount }
    val isOverBudget = targetBudget > 0.0 && totalPlanned > targetBudget
    val fitProgress = if (targetBudget > 0.0) {
        (totalPlanned / targetBudget).toFloat().coerceIn(0f, 1f)
    } else {
        0f
    }
    val progressColor = when {
        isOverBudget -> DangerRed
        targetBudget > 0.0 && (totalPlanned / targetBudget) >= 0.8 -> WarningAmber
        else -> SuccessGreen
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Start from a common public service or build your own custom expense plan.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Preset Service Templates
        item {
            Text(
                text = "Quick Templates",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(ServiceTemplates.all, key = { it.id }) { template ->
                    FilterChip(
                        selected = selectedTemplateId == template.id,
                        onClick = {
                            selectedTemplateId = template.id
                            serviceName = template.name
                            department = template.department
                            targetBudgetText = template.suggestedBudget.toInt().toString()
                            nameError = null
                            departmentError = null
                            costError = null
                            plannedItems.clear()
                            plannedItems.addAll(
                                template.defaultExpenses.map {
                                    it.copy(id = UUID.randomUUID().toString())
                                }
                            )
                            draftMilestones.clear()
                            draftMilestones.addAll(template.defaultMilestones)
                            draftChecklist.clear()
                            draftChecklist.addAll(template.defaultChecklist)
                            onClearError()
                        },
                        label = { Text(text = template.name) }
                    )
                }
                item {
                    FilterChip(
                        selected = selectedTemplateId == "custom",
                        onClick = {
                            selectedTemplateId = "custom"
                            serviceName = ""
                            department = ""
                            targetBudgetText = ""
                            deadlineLabel = ""
                            nameError = null
                            departmentError = null
                            costError = null
                            plannedItems.clear()
                            draftMilestones.clear()
                            draftChecklist.clear()
                            onClearError()
                        },
                        label = { Text(text = "Custom Service") }
                    )
                }
            }
        }

        if (errorMessage != null) {
            item {
                AlertBanner(message = errorMessage, isError = true)
            }
        }

        // Application Details Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Application Details",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    OutlinedTextField(
                        value = serviceName,
                        onValueChange = {
                            serviceName = it
                            nameError = null
                            onClearError()
                        },
                        label = { Text(text = "Application Name") },
                        placeholder = { Text(text = "e.g., Passport Renewal") },
                        isError = nameError != null,
                        supportingText = nameError?.let { msg -> { Text(text = msg) } },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = department,
                        onValueChange = {
                            department = it
                            departmentError = null
                            onClearError()
                        },
                        label = { Text(text = "Department or Service") },
                        placeholder = { Text(text = "e.g., Ministry of External Affairs / RTO") },
                        isError = departmentError != null,
                        supportingText = departmentError?.let { msg -> { Text(text = msg) } },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = targetBudgetText,
                            onValueChange = {
                                targetBudgetText = it
                                costError = null
                                onClearError()
                            },
                            label = { Text(text = "Estimated Cost") },
                            placeholder = { Text(text = "e.g., 2500") },
                            isError = costError != null,
                            supportingText = costError?.let { msg -> { Text(text = msg) } },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = deadlineLabel,
                            onValueChange = { deadlineLabel = it },
                            label = { Text(text = "Application Deadline") },
                            placeholder = { Text(text = "e.g., 28 Feb") },
                            trailingIcon = {
                                Icon(
                                    imageVector = Icons.Default.DateRange,
                                    contentDescription = null
                                )
                            },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Live Budget Fit Summary
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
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
                            text = "Plan Summary",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "${plannedItems.size} item(s)",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { fitProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = progressColor,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Planned: ${formatCurrency(totalPlanned)}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "Target: ${formatCurrency(targetBudget)}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (isOverBudget) {
                        Spacer(modifier = Modifier.height(8.dp))
                        AlertBanner(
                            message = "Planned expenses exceed target by ${formatCurrency(totalPlanned - targetBudget)}.",
                            isError = true
                        )
                        TextButton(
                            onClick = { targetBudgetText = totalPlanned.toInt().toString() }
                        ) {
                            Text(text = "Auto-adjust budget to ${formatCurrency(totalPlanned)}")
                        }
                    }
                }
            }
        }

        // Planned Expense Items List
        item {
            Text(
                text = "Planned Expenses",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
        }

        if (plannedItems.isEmpty()) {
            item {
                EmptyStateView(
                    title = "No planned expenses yet",
                    subtitle = "Choose a quick template above or add expected fees, documents, and travel below."
                )
            }
        } else {
            items(items = plannedItems, key = { it.id }) { item ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = item.category.label,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = formatCurrency(item.plannedAmount),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        IconButton(onClick = { plannedItems.remove(item) }) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Remove planned expense",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // Add Custom Planned Expense Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Add Expected Expense",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    OutlinedTextField(
                        value = newItemTitle,
                        onValueChange = {
                            newItemTitle = it
                            itemError = null
                        },
                        label = { Text(text = "Expense Name (e.g., Stamp Duty)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    CategoryChipRow(
                        selectedCategory = newItemCategory,
                        onCategorySelected = { newItemCategory = it }
                    )
                    OutlinedTextField(
                        value = newItemAmountText,
                        onValueChange = {
                            newItemAmountText = it
                            itemError = null
                        },
                        label = { Text(text = "Estimated Amount") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (itemError != null) {
                        Text(
                            text = itemError.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = DangerRed
                        )
                    }
                    OutlinedButton(
                        onClick = {
                            val titleValidation = FormValidation.validateRequiredText(
                                value = newItemTitle,
                                fieldLabel = "Expense name",
                                exampleHint = "Stamp Duty"
                            )
                            val amountValidation = FormValidation.validatePositiveAmount(
                                rawValue = newItemAmountText,
                                fieldLabel = "Estimated amount"
                            )
                            itemError = titleValidation ?: amountValidation
                            if (itemError == null) {
                                plannedItems.add(
                                    PlannedExpenseDraft(
                                        id = UUID.randomUUID().toString(),
                                        title = newItemTitle.trim(),
                                        category = newItemCategory,
                                        plannedAmount = newItemAmountText.trim().toDouble()
                                    )
                                )
                                newItemTitle = ""
                                newItemAmountText = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = "Add to Plan")
                    }
                }
            }
        }

        // Save Plan CTA
        item {
            Spacer(modifier = Modifier.height(4.dp))
            Button(
                onClick = {
                    nameError = FormValidation.validateRequiredText(
                        value = serviceName,
                        fieldLabel = "Application name",
                        exampleHint = "Passport Renewal"
                    )
                    departmentError = FormValidation.validateRequiredText(
                        value = department,
                        fieldLabel = "Department or service",
                        exampleHint = "RTO or Municipal Office"
                    )
                    costError = FormValidation.validatePositiveAmount(
                        rawValue = targetBudgetText,
                        fieldLabel = "Estimated cost"
                    )
                    if (nameError == null && departmentError == null && costError == null) {
                        onCreatePlan(
                            serviceName,
                            department,
                            targetBudgetText.trim().toDouble(),
                            deadlineLabel,
                            plannedItems.toList(),
                            draftMilestones.toList(),
                            draftChecklist.toList()
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = "Save & Apply Expense Plan",
                    modifier = Modifier.padding(vertical = 4.dp),
                    fontWeight = FontWeight.SemiBold
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
