package com.example.applybudget.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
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
import com.example.applybudget.domain.FormValidation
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

    var nameError by remember { mutableStateOf<String?>(null) }
    var departmentError by remember { mutableStateOf<String?>(null) }
    var budgetError by remember { mutableStateOf<String?>(null) }
    var formNotice by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Plan a new public service application by entering the details below.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        val bannerMessage = errorMessage ?: formNotice
        if (bannerMessage != null) {
            AlertBanner(message = bannerMessage, isError = true)
        }

        OutlinedTextField(
            value = serviceName,
            onValueChange = {
                serviceName = it
                nameError = null
                formNotice = null
                onClearError()
            },
            label = { Text(text = "Application Name *") },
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
                formNotice = null
                onClearError()
            },
            label = { Text(text = "Department or Service *") },
            placeholder = { Text(text = "e.g., Ministry of External Affairs") },
            isError = departmentError != null,
            supportingText = departmentError?.let { msg -> { Text(text = msg) } },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = targetBudgetText,
            onValueChange = {
                targetBudgetText = it
                budgetError = null
                formNotice = null
                onClearError()
            },
            label = { Text(text = "Estimated Cost *") },
            placeholder = { Text(text = "e.g., 2500") },
            isError = budgetError != null,
            supportingText = budgetError?.let { msg -> { Text(text = msg) } },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = deadlineLabel,
            onValueChange = { deadlineLabel = it },
            label = { Text(text = "Application Deadline (Optional)") },
            placeholder = { Text(text = "e.g., Due 28 Feb") },
            supportingText = { Text(text = "Leave blank if the deadline is not announced yet.") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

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
                budgetError = FormValidation.validatePositiveAmount(
                    rawValue = targetBudgetText,
                    fieldLabel = "Estimated cost"
                )
                if (nameError != null || departmentError != null || budgetError != null) {
                    formNotice = "Please fix the highlighted fields before continuing."
                } else {
                    formNotice = null
                    onSave(serviceName, department, targetBudgetText.trim().toDouble(), deadlineLabel)
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "Create & Apply Budget")
        }
    }
}
