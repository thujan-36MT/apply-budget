package com.example.applybudget.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.applybudget.ui.components.AlertBanner

@Composable
fun AddApplicationScreen(
    errorMessage: String?,
    onClearError: () -> Unit,
    onSave: (serviceName: String, department: String, estimatedCost: Double, deadlineLabel: String) -> Unit,
    modifier: Modifier = Modifier
) {
    var serviceName by remember { mutableStateOf("") }
    var department by remember { mutableStateOf("") }
    var targetBudgetText by remember { mutableStateOf("") }
    var deadlineLabel by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Plan a new public service application by entering the details below.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        if (errorMessage != null) {
            AlertBanner(message = errorMessage, isError = true)
        }

        OutlinedTextField(
            value = serviceName,
            onValueChange = {
                serviceName = it
                onClearError()
            },
            label = { Text(text = "Application Name") },
            placeholder = { Text(text = "e.g., Passport Renewal") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = department,
            onValueChange = {
                department = it
                onClearError()
            },
            label = { Text(text = "Department or Service") },
            placeholder = { Text(text = "e.g., Ministry of External Affairs") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = targetBudgetText,
            onValueChange = {
                targetBudgetText = it
                onClearError()
            },
            label = { Text(text = "Estimated Cost") },
            placeholder = { Text(text = "e.g., 2500") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = deadlineLabel,
            onValueChange = { deadlineLabel = it },
            label = { Text(text = "Application Deadline") },
            placeholder = { Text(text = "e.g., Due 28 Feb") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = {
                val parsedBudget = targetBudgetText.toDoubleOrNull() ?: -1.0
                onSave(serviceName, department, parsedBudget, deadlineLabel)
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "Create & Apply Budget")
        }
    }
}
