package com.example.applybudget.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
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
import com.example.applybudget.model.ExpenseCategory
import com.example.applybudget.ui.components.AlertBanner
import com.example.applybudget.ui.components.CategoryChipRow

@Composable
fun AddExpenseScreen(
    applicationName: String,
    errorMessage: String?,
    onClearError: () -> Unit,
    onSave: (
        title: String,
        category: ExpenseCategory,
        plannedAmount: Double,
        actualAmount: Double,
        isPaid: Boolean,
        notes: String
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    var title by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(ExpenseCategory.APPLICATION_FEE) }
    var plannedText by remember { mutableStateOf("") }
    var actualText by remember { mutableStateOf("") }
    var isPaid by remember { mutableStateOf(false) }
    var notes by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Adding expense to $applicationName",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        if (errorMessage != null) {
            AlertBanner(message = errorMessage, isError = true)
        }

        OutlinedTextField(
            value = title,
            onValueChange = {
                title = it
                onClearError()
            },
            label = { Text(text = "Expense Title") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Text(
            text = "Category",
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
                    onClearError()
                },
                label = { Text(text = "Planned Amount") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = actualText,
                onValueChange = {
                    actualText = it
                    onClearError()
                },
                label = { Text(text = "Actual Spent") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.weight(1f)
            )
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(
                checked = isPaid,
                onCheckedChange = { isPaid = it }
            )
            Text(text = "Mark as paid")
        }

        OutlinedTextField(
            value = notes,
            onValueChange = { notes = it },
            label = { Text(text = "Notes (Optional)") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 2
        )

        Spacer(modifier = Modifier.height(6.dp))

        Button(
            onClick = {
                val planned = plannedText.toDoubleOrNull() ?: 0.0
                val actual = actualText.toDoubleOrNull() ?: 0.0
                onSave(title, selectedCategory, planned, actual, isPaid, notes)
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "Save Expense")
        }
    }
}
