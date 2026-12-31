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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.unit.dp
import com.example.applybudget.domain.DateSortHelper
import com.example.applybudget.model.ApplicationExpense
import com.example.applybudget.model.ExpenseCategory
import com.example.applybudget.ui.components.EmptyStateView
import com.example.applybudget.ui.components.ExpenseItemCard
import com.example.applybudget.ui.components.formatCurrency
import com.example.applybudget.ui.state.ApplyBudgetUiState
import com.example.applybudget.ui.theme.DangerRed
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private enum class ExpenseDateFilter(val label: String) {
    ALL("All Dates"),
    THIS_MONTH("This Month"),
    UPCOMING_30("Next 30 Days"),
    SPECIFIC_DATE("Pick Date")
}

private fun formatHistoryDate(epochMillis: Long): String =
    SimpleDateFormat("dd MMM yyyy", Locale.US).format(Date(epochMillis))

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpenseHistoryScreen(
    uiState: ApplyBudgetUiState,
    onToggleExpensePaid: (applicationId: String, expenseId: String) -> Unit,
    onDeleteExpense: (applicationId: String, expenseId: String) -> Unit,
    onQuickAddExpense: () -> Unit,
    modifier: Modifier = Modifier
) {
    var dateFilter by remember { mutableStateOf(ExpenseDateFilter.ALL) }
    var pickedDateLabel by remember { mutableStateOf<String?>(null) }
    var showDatePicker by remember { mutableStateOf(false) }
    var selectedApplicationId by remember { mutableStateOf<String?>(null) }
    var selectedCategory by remember { mutableStateOf<ExpenseCategory?>(null) }
    var pendingDelete by remember { mutableStateOf<Pair<String, ApplicationExpense>?>(null) }

    val hasActiveFilters = dateFilter != ExpenseDateFilter.ALL ||
        selectedApplicationId != null ||
        selectedCategory != null

    val clearFilters: () -> Unit = {
        dateFilter = ExpenseDateFilter.ALL
        pickedDateLabel = null
        selectedApplicationId = null
        selectedCategory = null
    }

    val allExpenses = remember(uiState.applications) {
        uiState.applications.flatMap { app ->
            app.expenses.map { expense -> app to expense }
        }
    }

    val filteredExpenses = remember(
        allExpenses,
        dateFilter,
        pickedDateLabel,
        selectedApplicationId,
        selectedCategory
    ) {
        val nowCal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val currentYear = nowCal.get(Calendar.YEAR)
        val currentMonth = nowCal.get(Calendar.MONTH)
        val nowMillis = nowCal.timeInMillis
        val thirtyDaysMillis = nowMillis + 30L * 24L * 60L * 60L * 1000L

        allExpenses.filter { (app, expense) ->
            val matchesApp = selectedApplicationId == null || app.id == selectedApplicationId
            val matchesCategory = selectedCategory == null || expense.category == selectedCategory
            val matchesDate = when (dateFilter) {
                ExpenseDateFilter.ALL -> true
                ExpenseDateFilter.THIS_MONTH -> {
                    val ymd = DateSortHelper.parseYearMonthDay(expense.dateLabel)
                    ymd != null && ymd.first == currentYear && ymd.second == currentMonth
                }
                ExpenseDateFilter.UPCOMING_30 -> {
                    val key = DateSortHelper.parseSortKey(expense.dateLabel)
                    key != Long.MAX_VALUE && key in nowMillis..thirtyDaysMillis
                }
                ExpenseDateFilter.SPECIFIC_DATE -> {
                    val target = pickedDateLabel ?: return@filter true
                    val targetYmd = DateSortHelper.parseYearMonthDay(target)
                    val expYmd = DateSortHelper.parseYearMonthDay(expense.dateLabel)
                    targetYmd != null && expYmd == targetYmd
                }
            }
            matchesApp && matchesCategory && matchesDate
        }.sortedByDescending { (_, expense) ->
            val key = DateSortHelper.parseSortKey(expense.dateLabel)
            if (key == Long.MAX_VALUE) Long.MIN_VALUE else key
        }
    }

    val totalEstimated = filteredExpenses.sumOf { (_, e) -> e.plannedAmount }
    val totalActual = filteredExpenses.sumOf { (_, e) -> e.actualAmount }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Filtered Totals Summary Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${filteredExpenses.size} Expense Item(s)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        if (hasActiveFilters) {
                            TextButton(onClick = clearFilters) {
                                Text(text = "Clear Filters")
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "Total Estimated",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = formatCurrency(totalEstimated),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "Total Recorded (Actual)",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = formatCurrency(totalActual),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }

        // Date Filter Row
        item {
            Text(
                text = "Filter by Date",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(ExpenseDateFilter.entries) { option ->
                    val label = if (option == ExpenseDateFilter.SPECIFIC_DATE && pickedDateLabel != null) {
                        pickedDateLabel.orEmpty()
                    } else {
                        option.label
                    }
                    FilterChip(
                        selected = dateFilter == option,
                        onClick = {
                            if (option == ExpenseDateFilter.SPECIFIC_DATE) {
                                showDatePicker = true
                            } else {
                                dateFilter = option
                                pickedDateLabel = null
                            }
                        },
                        leadingIcon = if (option == ExpenseDateFilter.SPECIFIC_DATE) {
                            {
                                Icon(
                                    imageVector = Icons.Default.DateRange,
                                    contentDescription = null
                                )
                            }
                        } else {
                            null
                        },
                        label = { Text(text = label) }
                    )
                }
            }
        }

        // Application Filter Row
        item {
            Text(
                text = "Filter by Application",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = selectedApplicationId == null,
                        onClick = { selectedApplicationId = null },
                        label = { Text(text = "All Applications") }
                    )
                }
                items(uiState.applications, key = { it.id }) { app ->
                    FilterChip(
                        selected = selectedApplicationId == app.id,
                        onClick = { selectedApplicationId = app.id },
                        label = { Text(text = app.serviceName) }
                    )
                }
            }
        }

        // Category Filter Row
        item {
            Text(
                text = "Filter by Category",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = selectedCategory == null,
                        onClick = { selectedCategory = null },
                        label = { Text(text = "All Categories") }
                    )
                }
                items(ExpenseCategory.entries) { category ->
                    FilterChip(
                        selected = selectedCategory == category,
                        onClick = { selectedCategory = category },
                        label = { Text(text = category.label) }
                    )
                }
            }
        }

        // Filtered Expenses List
        if (filteredExpenses.isEmpty()) {
            item {
                EmptyStateView(
                    title = if (hasActiveFilters) "No matching expenses" else "No expenses recorded",
                    subtitle = if (hasActiveFilters) {
                        "Try adjusting or clearing your date, application, or category filters."
                    } else {
                        "Add application fees, document costs, travel, or other expenses to see history here."
                    },
                    actionLabel = if (hasActiveFilters) "Clear Filters" else "Add Expense",
                    onActionClick = if (hasActiveFilters) clearFilters else onQuickAddExpense
                )
            }
        } else {
            items(
                items = filteredExpenses,
                key = { (app, expense) -> "history-${app.id}-${expense.id}" }
            ) { (app, expense) ->
                ExpenseItemCard(
                    expense = expense,
                    applicationName = app.serviceName,
                    onTogglePaid = { onToggleExpensePaid(app.id, expense.id) },
                    onDelete = { pendingDelete = app.id to expense }
                )
            }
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
                            pickedDateLabel = formatHistoryDate(millis)
                            dateFilter = ExpenseDateFilter.SPECIFIC_DATE
                        }
                        showDatePicker = false
                    }
                ) {
                    Text(text = "Apply")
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

    pendingDelete?.let { (appId, exp) ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text(text = "Delete Expense?") },
            text = {
                Text(text = "Are you sure you want to delete \"${exp.title}\"? This action cannot be undone.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteExpense(appId, exp.id)
                        pendingDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DangerRed)
                ) {
                    Text(text = "Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) {
                    Text(text = "Cancel")
                }
            }
        )
    }
}
