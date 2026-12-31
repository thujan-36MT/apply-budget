package com.example.applybudget.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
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
import com.example.applybudget.domain.ExpensePresets
import com.example.applybudget.domain.FormValidation
import com.example.applybudget.model.ApplicationBudget
import com.example.applybudget.model.ExpenseCategory
import com.example.applybudget.ui.components.AlertBanner
import com.example.applybudget.ui.components.CategoryChipRow
import com.example.applybudget.ui.components.EmptyStateView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val MAX_NOTE_LENGTH = 120

private fun formatExpenseDate(epochMillis: Long): String =
    SimpleDateFormat("dd MMM yyyy", Locale.US).format(Date(epochMillis))

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddExpenseScreen(
    applications: List<ApplicationBudget>,
    initialApplicationId: String?,
    errorMessage: String?,
    onClearError: () -> Unit,
    onSave: (
        applicationId: String,
        title: String,
        category: ExpenseCategory,
        estimatedAmount: Double,
        actualAmount: Double,
        dateLabel: String,
        isPaid: Boolean,
        notes: String
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedApplicationId by remember(initialApplicationId, applications) {
        mutableStateOf(initialApplicationId ?: applications.firstOrNull()?.id.orEmpty())
    }
    var title by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(ExpenseCategory.APPLICATION_FEE) }
    var plannedText by remember { mutableStateOf("") }
    var actualText by remember { mutableStateOf("") }
    var dateLabel by remember { mutableStateOf(formatExpenseDate(System.currentTimeMillis())) }
    var showDatePicker by remember { mutableStateOf(false) }
    var isPaid by remember { mutableStateOf(false) }
    var notes by remember { mutableStateOf("") }

    var titleError by remember { mutableStateOf<String?>(null) }
    var amountError by remember { mutableStateOf<String?>(null) }
    var dateError by remember { mutableStateOf<String?>(null) }

    val selectedApp = applications.find { it.id == selectedApplicationId }
    val showAppPicker = initialApplicationId == null && applications.size > 1

    if (applications.isEmpty()) {
        EmptyStateView(
            title = "No applications yet",
            subtitle = "Create a public service application plan first before recording expenses.",
            modifier = modifier
                .fillMaxSize()
                .padding(16.dp)
        )
        return
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (selectedApp != null) {
            Text(
                text = "Adding expense item to ${selectedApp.serviceName}",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (showAppPicker) {
            Text(
                text = "Select Application",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Medium
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(applications, key = { it.id }) { app ->
                    FilterChip(
                        selected = app.id == selectedApplicationId,
                        onClick = {
                            selectedApplicationId = app.id
                            onClearError()
                        },
                        label = { Text(text = app.serviceName) }
                    )
                }
            }
        }

        // Quick Common Expense Presets
        Text(
            text = "Quick Expense Items",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Medium
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(ExpensePresets.all, key = { it.title }) { preset ->
                FilterChip(
                    selected = title == preset.title && selectedCategory == preset.category,
                    onClick = {
                        title = preset.title
                        selectedCategory = preset.category
                        if (plannedText.isBlank()) {
                            plannedText = preset.suggestedAmount.toInt().toString()
                        }
                        titleError = null
                        amountError = null
                        onClearError()
                    },
                    label = { Text(text = preset.title) }
                )
            }
        }

        if (errorMessage != null) {
            AlertBanner(message = errorMessage, isError = true)
        }

        OutlinedTextField(
            value = title,
            onValueChange = {
                title = it
                titleError = null
                onClearError()
            },
            label = { Text(text = "Expense Item Title") },
            placeholder = { Text(text = "e.g., Application Fee, Photocopies, Travel") },
            isError = titleError != null,
            supportingText = titleError?.let { msg -> { Text(text = msg) } },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Text(
            text = "Expense Category",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Medium
        )
        CategoryChipRow(
            selectedCategory = selectedCategory,
            onCategorySelected = { selectedCategory = it }
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedTextField(
                value = plannedText,
                onValueChange = {
                    plannedText = it
                    amountError = null
                    onClearError()
                },
                label = { Text(text = "Estimated Amount") },
                placeholder = { Text(text = "0.00") },
                isError = amountError != null,
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = actualText,
                onValueChange = {
                    actualText = it
                    amountError = null
                    onClearError()
                },
                label = { Text(text = "Actual Amount") },
                placeholder = { Text(text = "0.00") },
                isError = amountError != null,
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.weight(1f)
            )
        }

        if (amountError != null) {
            Text(
                text = amountError.orEmpty(),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
        }

        OutlinedTextField(
            value = dateLabel,
            onValueChange = {
                dateLabel = it
                dateError = null
            },
            label = { Text(text = "Expense Date") },
            placeholder = { Text(text = "e.g., 31 Dec 2026") },
            isError = dateError != null,
            supportingText = dateError?.let { msg -> { Text(text = msg) } },
            trailingIcon = {
                IconButton(onClick = { showDatePicker = true }) {
                    Icon(
                        imageVector = Icons.Default.DateRange,
                        contentDescription = "Pick expense date"
                    )
                }
            },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = isPaid,
                    onCheckedChange = { checked ->
                        isPaid = checked
                        if (checked && actualText.isBlank() && plannedText.isNotBlank()) {
                            actualText = plannedText
                        }
                    }
                )
                Text(text = "Mark as paid")
            }
            if (plannedText.isNotBlank() && actualText != plannedText) {
                TextButton(onClick = { actualText = plannedText }) {
                    Text(text = "Match estimated")
                }
            }
        }

        OutlinedTextField(
            value = notes,
            onValueChange = { if (it.length <= MAX_NOTE_LENGTH) notes = it },
            label = { Text(text = "Short Note (Optional)") },
            placeholder = { Text(text = "Receipt #, vendor, or payment detail") },
            supportingText = { Text(text = "${notes.length}/$MAX_NOTE_LENGTH") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 2
        )

        Spacer(modifier = Modifier.height(6.dp))

        Button(
            onClick = {
                titleError = FormValidation.validateRequiredText(
                    value = title,
                    fieldLabel = "Expense title",
                    exampleHint = "Application Fee or Photocopies"
                )
                amountError = FormValidation.validateExpenseAmounts(
                    estimatedRaw = plannedText,
                    actualRaw = actualText
                )
                dateError = FormValidation.validateDateLabel(
                    rawValue = dateLabel,
                    fieldLabel = "Expense date"
                )
                if (titleError == null && amountError == null && dateError == null && selectedApplicationId.isNotBlank()) {
                    val planned = if (plannedText.isBlank()) 0.0 else plannedText.trim().toDouble()
                    val actual = if (actualText.isBlank()) 0.0 else actualText.trim().toDouble()
                    onSave(
                        selectedApplicationId,
                        title,
                        selectedCategory,
                        planned,
                        actual,
                        dateLabel,
                        isPaid,
                        notes
                    )
                }
            },
            enabled = selectedApp != null,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Save Expense Item",
                modifier = Modifier.padding(vertical = 4.dp),
                fontWeight = FontWeight.SemiBold
            )
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            dateLabel = formatExpenseDate(millis)
                            dateError = null
                        }
                        showDatePicker = false
                    }
                ) {
                    Text(text = "Select")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(text = "Cancel")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}
