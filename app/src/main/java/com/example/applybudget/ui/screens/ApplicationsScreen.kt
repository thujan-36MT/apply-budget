package com.example.applybudget.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.applybudget.ui.components.ApplicationCard
import com.example.applybudget.ui.components.EmptyStateView
import com.example.applybudget.ui.state.ApplyBudgetUiState

@Composable
fun ApplicationsScreen(
    uiState: ApplyBudgetUiState,
    onApplicationClick: (String) -> Unit,
    onAddApplication: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (uiState.applications.isEmpty()) {
        EmptyStateView(
            title = "No applications added",
            subtitle = "Plan your passport, license, permit, or certificate expenses in one place.",
            actionLabel = "New Application",
            onActionClick = onAddApplication,
            modifier = modifier.fillMaxSize()
        )
        return
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(items = uiState.applications, key = { it.id }) { app ->
            val summary = uiState.summaryFor(app.id) ?: return@items
            ApplicationCard(
                application = app,
                summary = summary,
                onClick = { onApplicationClick(app.id) }
            )
        }
    }
}
