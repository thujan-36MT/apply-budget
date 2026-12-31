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
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.applybudget.domain.ApplicationGuidance
import com.example.applybudget.ui.components.BudgetSummaryCard
import com.example.applybudget.ui.components.GuidanceCard
import com.example.applybudget.ui.components.NavigationOptionCard
import com.example.applybudget.ui.components.responsiveHorizontalPadding
import com.example.applybudget.ui.state.ApplyBudgetUiState
import com.example.applybudget.ui.theme.BrandPrimary
import com.example.applybudget.ui.theme.BrandSecondary

@Composable
fun HomeScreen(
    uiState: ApplyBudgetUiState,
    onOpenDashboard: () -> Unit,
    onOpenApplications: () -> Unit,
    onAddApplication: () -> Unit,
    onOpenCalendar: () -> Unit = {},
    onOpenExpenseHistory: () -> Unit = {},
    onOpenGuidance: () -> Unit = {},
    onQuickAddExpense: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val horizontalPadding = responsiveHorizontalPadding()
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = horizontalPadding, vertical = 16.dp),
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
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.heightIn(min = 48.dp)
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

        // Simple Budget Summary Snapshot
        BudgetSummaryCard(
            title = "Budget Summary",
            subtitle = "${uiState.applications.size} application(s) • ${uiState.totalExpensesCount} expense(s)",
            plannedBudget = uiState.totalBudget,
            totalRecordedExpenses = uiState.totalSpent
        )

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
            title = "Calendar View",
            description = "Review dated tasks, milestones, and deadlines by month.",
            icon = Icons.Default.DateRange,
            onClick = onOpenCalendar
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
            NavigationOptionCard(
                title = "Expense History",
                description = "Filter past expenses by date, application, or category.",
                icon = Icons.AutoMirrored.Filled.List,
                onClick = onOpenExpenseHistory
            )
        }

        // Before You Apply Guidance Cards Preview
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Before You Apply",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            TextButton(onClick = onOpenGuidance) {
                Text(text = "View All")
            }
        }

        ApplicationGuidance.items.take(2).forEach { guide ->
            GuidanceCard(
                title = guide.title,
                summary = guide.summary,
                checklist = guide.checklist
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
    }
}
