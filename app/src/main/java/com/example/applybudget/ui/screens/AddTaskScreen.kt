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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.Button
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.applybudget.domain.FormValidation
import com.example.applybudget.model.ApplicationBudget
import com.example.applybudget.ui.components.AlertBanner
import com.example.applybudget.ui.components.EmptyStateView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val taskTitlePresets = listOf(
    "Submit Online Form",
    "Gather Documents",
    "Pay Application Fee",
    "Verification Appointment",
    "Follow Up Status"
)

private fun formatTaskDate(epochMillis: Long): String =
    SimpleDateFormat("dd MMM yyyy", Locale.US).format(Date(epochMillis))

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTaskScreen(
    applications: List<ApplicationBudget>,
    initialApplicationId: String?,
    errorMessage: String?,
    onClearError: () -> Unit,
    onSave: (
        applicationId: String,
        title: String,
        dueDateLabel: String,
        description: String,
        isCompleted: Boolean
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedApplicationId by remember(initialApplicationId, applications) {
        mutableStateOf(initialApplicationId ?: applications.firstOrNull()?.id.orEmpty())
    }
    var title by remember { mutableStateOf("") }
    var dueDateLabel by remember { mutableStateOf(formatTaskDate(System.currentTimeMillis())) }
    var showDatePicker by remember { mutableStateOf(false) }
    var description by remember { mutableStateOf("") }
    var isCompleted by remember { mutableStateOf(false) }

    var titleError by remember { mutableStateOf<String?>(null) }
    var dueDateError by remember { mutableStateOf<String?>(null) }

    val selectedApp = applications.find { it.id == selectedApplicationId }
    val showAppPicker = initialApplicationId == null && applications.size > 1

    if (applications.isEmpty()) {
        EmptyStateView(
            title = "No applications yet",
            subtitle = "Create a public service application plan first before adding tasks or milestones.",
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
                text = "Creating task for ${selectedApp.serviceName}",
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

        Text(
            text = "Quick Task Presets",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Medium
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(taskTitlePresets) { preset ->
                FilterChip(
                    selected = title == preset,
                    onClick = {
                        title = preset
                        titleError = null
                        onClearError()
                    },
                    label = { Text(text = preset) }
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
            label = { Text(text = "Task Title") },
            placeholder = { Text(text = "e.g., Document Verification") },
            isError = titleError != null,
            supportingText = titleError?.let { msg -> { Text(text = msg) } },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = dueDateLabel,
            onValueChange = {
                dueDateLabel = it
                dueDateError = null
            },
            label = { Text(text = "Due Date") },
            placeholder = { Text(text = "e.g., 18 Feb 2027") },
            isError = dueDateError != null,
            supportingText = dueDateError?.let { msg -> { Text(text = msg) } },
            trailingIcon = {
                IconButton(onClick = { showDatePicker = true }) {
                    Icon(
                        imageVector = Icons.Default.DateRange,
                        contentDescription = "Pick due date"
                    )
                }
            },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = { Text(text = "Description") },
            placeholder = { Text(text = "Documents to bring, office address, or checklist notes") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 3
        )

        Text(
            text = "Task Status",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Medium
        )
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            FilterChip(
                selected = !isCompleted,
                onClick = { isCompleted = false },
                label = { Text(text = "Pending") }
            )
            FilterChip(
                selected = isCompleted,
                onClick = { isCompleted = true },
                label = { Text(text = "Completed") }
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        Button(
            onClick = {
                titleError = FormValidation.validateRequiredText(
                    value = title,
                    fieldLabel = "Task title",
                    exampleHint = "Document Verification"
                )
                dueDateError = FormValidation.validateDateLabel(
                    rawValue = dueDateLabel,
                    fieldLabel = "Due date"
                )
                if (titleError == null && dueDateError == null && selectedApplicationId.isNotBlank()) {
                    onSave(
                        selectedApplicationId,
                        title,
                        dueDateLabel,
                        description,
                        isCompleted
                    )
                }
            },
            enabled = selectedApp != null,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Save Task",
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
                            dueDateLabel = formatTaskDate(millis)
                            dueDateError = null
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
