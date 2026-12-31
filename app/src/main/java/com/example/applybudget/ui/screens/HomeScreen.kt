package com.example.applybudget.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.AccountBox
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.applybudget.ui.components.NavigationOptionCard
import com.example.applybudget.ui.components.SummaryMetricTile
import com.example.applybudget.ui.components.formatCurrency
import com.example.applybudget.ui.state.ApplyBudgetUiState
import com.example.applybudget.ui.theme.BrandPrimary
import com.example.applybudget.ui.theme.BrandSecondary
import com.example.applybudget.ui.theme.DangerRed
import com.example.applybudget.ui.theme.SuccessGreen

@Composable
fun HomeScreen(
    uiState: ApplyBudgetUiState,
    onOpenDashboard: () -> Unit,
    onOpenApplications: () -> Unit,
    onAddApplication: () -> Unit,
    onQuickAddExpense: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Welcoming Hero Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(BrandPrimary, BrandSecondary)
                        )
                    )
                    .padding(24.dp)
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Welcome to",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                            Text(
                                text = "Apply Budget",
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Plan and track every expense for your public service applications—fees, documents, notary, travel, and postage—all in one simple place.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.92f)
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    Button(
                        onClick = onOpenDashboard,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White,
                            contentColor = BrandPrimary
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "Open Budget Overview",
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        // Compact Live Snapshot
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SummaryMetricTile(
                label = "Applications",
                value = uiState.applications.size.toString(),
                modifier = Modifier.weight(1f)
            )
            SummaryMetricTile(
                label = "Total Budget",
                value = formatCurrency(uiState.totalBudget),
                modifier = Modifier.weight(1f)
            )
            SummaryMetricTile(
                label = "Remaining",
                value = formatCurrency(uiState.totalRemaining),
                valueColor = if (uiState.totalSpent > uiState.totalBudget && uiState.totalBudget > 0.0) {
                    DangerRed
                } else {
                    SuccessGreen
                },
                modifier = Modifier.weight(1f)
            )
        }

        // Clear Navigation Options
        Text(
            text = "Where would you like to go?",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )

        NavigationOptionCard(
            title = "Budget Overview",
            description = "Check total spending, remaining balance, and recent expenses.",
            icon = Icons.Default.AccountBox,
            onClick = onOpenDashboard
        )

        NavigationOptionCard(
            title = "My Applications",
            description = "View and manage budgets for passports, licenses, and permits.",
            icon = Icons.AutoMirrored.Filled.List,
            onClick = onOpenApplications
        )

        NavigationOptionCard(
            title = "Plan New Application",
            description = "Set a target budget and deadline for a new public service.",
            icon = Icons.Default.Add,
            onClick = onAddApplication,
            iconContainerColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.14f),
            iconTint = MaterialTheme.colorScheme.secondary
        )

        if (uiState.applications.isNotEmpty()) {
            NavigationOptionCard(
                title = "Add Expense Item",
                description = "Log application fees, documents, travel, or other related costs.",
                icon = Icons.Default.CheckCircle,
                onClick = onQuickAddExpense
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
    }
}
