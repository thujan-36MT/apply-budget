package com.example.applybudget.ui.navigation

import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.AccountBox
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.applybudget.data.BudgetStorage
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.applybudget.ui.components.AppTopBar
import com.example.applybudget.ui.components.EmptyStateView
import com.example.applybudget.ui.components.ResponsiveContentContainer
import com.example.applybudget.ui.screens.AddExpenseScreen
import com.example.applybudget.ui.screens.AddTaskScreen
import com.example.applybudget.ui.screens.ApplicationsScreen
import com.example.applybudget.ui.screens.BudgetDetailScreen
import com.example.applybudget.ui.screens.CalendarScreen
import com.example.applybudget.ui.screens.DashboardScreen
import com.example.applybudget.ui.screens.ExpenseHistoryScreen
import com.example.applybudget.ui.screens.ExpensePlannerScreen
import com.example.applybudget.ui.screens.GuidanceScreen
import com.example.applybudget.ui.screens.HomeScreen
import com.example.applybudget.ui.screens.TaskDetailScreen
import com.example.applybudget.ui.state.ApplyBudgetViewModel

sealed class Screen(val route: String, val title: String) {
    data object Home : Screen("home", "Apply Budget")
    data object Dashboard : Screen("dashboard", "Budget Overview")
    data object Calendar : Screen("calendar", "Calendar")
    data object Applications : Screen("applications", "Applications")
    data object AddApplication : Screen("expense_planner", "Expense Planner")
    data object BudgetDetail : Screen("budget_detail/{applicationId}", "Budget Details") {
        fun createRoute(applicationId: String) = "budget_detail/$applicationId"
    }
    data object AddExpense : Screen("add_expense/{applicationId}", "Add Expense") {
        fun createRoute(applicationId: String) = "add_expense/$applicationId"
    }
    data object QuickAddExpense : Screen("add_expense", "Add Expense Item")
    data object ExpenseHistory : Screen("expense_history", "Expense History")
    data object Guidance : Screen("guidance", "Before You Apply")
    data object QuickAddTask : Screen("add_task", "Create Task")
    data object AddTask : Screen("add_task/{applicationId}", "Create Task") {
        fun createRoute(applicationId: String) = "add_task/$applicationId"
    }
    data object TaskDetail : Screen("task_detail/{applicationId}/{milestoneId}", "Task Details") {
        fun createRoute(applicationId: String, milestoneId: String) =
            "task_detail/$applicationId/$milestoneId"
    }
}

private data class BottomNavItem(
    val screen: Screen,
    val label: String,
    val icon: ImageVector
)

private val bottomNavItems = listOf(
    BottomNavItem(Screen.Home, "Home", Icons.Default.Home),
    BottomNavItem(Screen.Dashboard, "Overview", Icons.Default.AccountBox),
    BottomNavItem(Screen.Calendar, "Calendar", Icons.Default.DateRange),
    BottomNavItem(Screen.Applications, "Applications", Icons.AutoMirrored.Filled.List)
)

@Composable
fun ApplyBudgetApp(
    storage: BudgetStorage? = null,
    viewModel: ApplyBudgetViewModel = viewModel(
        factory = ApplyBudgetViewModel.factory(storage)
    )
) {
    val navController = rememberNavController()
    val uiState by viewModel.uiState.collectAsState()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val showBottomBar = currentRoute == Screen.Home.route ||
        currentRoute == Screen.Dashboard.route ||
        currentRoute == Screen.Calendar.route ||
        currentRoute == Screen.Applications.route
    val showTopBar = currentRoute != Screen.Home.route
    val showFab = currentRoute == Screen.Dashboard.route || currentRoute == Screen.Applications.route
    val topBarTitle = when (currentRoute) {
        Screen.Dashboard.route -> Screen.Dashboard.title
        Screen.Calendar.route -> Screen.Calendar.title
        Screen.Applications.route -> Screen.Applications.title
        Screen.AddApplication.route -> Screen.AddApplication.title
        Screen.BudgetDetail.route -> Screen.BudgetDetail.title
        Screen.AddExpense.route -> Screen.AddExpense.title
        Screen.QuickAddExpense.route -> Screen.QuickAddExpense.title
        Screen.ExpenseHistory.route -> Screen.ExpenseHistory.title
        Screen.Guidance.route -> Screen.Guidance.title
        Screen.QuickAddTask.route -> Screen.QuickAddTask.title
        Screen.AddTask.route -> Screen.AddTask.title
        Screen.TaskDetail.route -> Screen.TaskDetail.title
        else -> Screen.Home.title
    }

    val navigateToTab: (String) -> Unit = { route ->
        if (currentRoute != route) {
            navController.navigate(route) {
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }
    }

    val safePopBack: () -> Unit = {
        viewModel.clearError()
        if (!navController.popBackStack()) {
            navigateToTab(Screen.Home.route)
        }
    }

    Scaffold(
        topBar = {
            if (showTopBar) {
                AppTopBar(
                    title = topBarTitle,
                    onNavigateBack = if (!showBottomBar) safePopBack else null
                )
            }
        },
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    bottomNavItems.forEach { item ->
                        NavigationBarItem(
                            selected = currentRoute == item.screen.route,
                            onClick = { navigateToTab(item.screen.route) },
                            icon = { Icon(imageVector = item.icon, contentDescription = item.label) },
                            label = {
                                Text(
                                    text = item.label,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        )
                    }
                }
            }
        },
        floatingActionButton = {
            if (showFab) {
                FloatingActionButton(
                    onClick = {
                        viewModel.clearError()
                        navController.navigate(Screen.AddApplication.route)
                    }
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "New Application")
                }
            }
        }
    ) { innerPadding ->
        ResponsiveContentContainer(
            modifier = Modifier
                .padding(innerPadding)
                .imePadding()
        ) {
            NavHost(
                navController = navController,
                startDestination = Screen.Home.route
            ) {
            composable(Screen.Home.route) {
                HomeScreen(
                    uiState = uiState,
                    onOpenDashboard = { navigateToTab(Screen.Dashboard.route) },
                    onOpenCalendar = { navigateToTab(Screen.Calendar.route) },
                    onOpenExpenseHistory = {
                        viewModel.clearError()
                        navController.navigate(Screen.ExpenseHistory.route)
                    },
                    onOpenGuidance = {
                        navController.navigate(Screen.Guidance.route)
                    },
                    onOpenApplications = { navigateToTab(Screen.Applications.route) },
                    onAddApplication = {
                        viewModel.clearError()
                        navController.navigate(Screen.AddApplication.route)
                    },
                    onQuickAddExpense = {
                        viewModel.clearError()
                        navController.navigate(Screen.QuickAddExpense.route)
                    }
                )
            }

            composable(Screen.Calendar.route) {
                CalendarScreen(
                    uiState = uiState,
                    onToggleMilestoneCompleted = { appId, milestoneId ->
                        viewModel.toggleMilestoneCompleted(appId, milestoneId)
                    },
                    onTaskClick = { appId, milestoneId ->
                        viewModel.clearError()
                        navController.navigate(Screen.TaskDetail.createRoute(appId, milestoneId))
                    },
                    onApplicationClick = { appId ->
                        navController.navigate(Screen.BudgetDetail.createRoute(appId))
                    },
                    onQuickAddTask = {
                        viewModel.clearError()
                        navController.navigate(Screen.QuickAddTask.route)
                    }
                )
            }

            composable(Screen.Dashboard.route) {
                DashboardScreen(
                    uiState = uiState,
                    onViewAllApplications = { navigateToTab(Screen.Applications.route) },
                    onViewExpenseHistory = {
                        viewModel.clearError()
                        navController.navigate(Screen.ExpenseHistory.route)
                    },
                    onAddApplication = {
                        viewModel.clearError()
                        navController.navigate(Screen.AddApplication.route)
                    },
                    onToggleExpensePaid = { appId, expenseId ->
                        viewModel.toggleExpensePaid(appId, expenseId)
                    },
                    onToggleMilestoneCompleted = { appId, milestoneId ->
                        viewModel.toggleMilestoneCompleted(appId, milestoneId)
                    },
                    onTaskClick = { appId, milestoneId ->
                        viewModel.clearError()
                        navController.navigate(Screen.TaskDetail.createRoute(appId, milestoneId))
                    },
                    onApplicationClick = { appId ->
                        navController.navigate(Screen.BudgetDetail.createRoute(appId))
                    },
                    onQuickAddExpense = {
                        viewModel.clearError()
                        navController.navigate(Screen.QuickAddExpense.route)
                    },
                    onQuickAddTask = {
                        viewModel.clearError()
                        navController.navigate(Screen.QuickAddTask.route)
                    }
                )
            }

            composable(Screen.Applications.route) {
                ApplicationsScreen(
                    uiState = uiState,
                    onApplicationClick = { appId ->
                        navController.navigate(Screen.BudgetDetail.createRoute(appId))
                    },
                    onAddApplication = {
                        viewModel.clearError()
                        navController.navigate(Screen.AddApplication.route)
                    }
                )
            }

            composable(Screen.AddApplication.route) {
                ExpensePlannerScreen(
                    errorMessage = uiState.errorMessage,
                    onClearError = viewModel::clearError,
                    onCreatePlan = { name, department, budget, deadline, plannedExpenses, milestones, checklist ->
                        val createdId = viewModel.createPlannedApplication(
                            serviceName = name,
                            department = department,
                            targetBudget = budget,
                            deadlineLabel = deadline,
                            plannedExpenses = plannedExpenses,
                            milestones = milestones,
                            checklistLabels = checklist
                        )
                        if (createdId != null) {
                            navController.popBackStack()
                            navController.navigate(Screen.BudgetDetail.createRoute(createdId))
                        }
                    }
                )
            }

            composable(
                route = Screen.BudgetDetail.route,
                arguments = listOf(navArgument("applicationId") { type = NavType.StringType })
            ) { entry ->
                val appId = entry.arguments?.getString("applicationId")
                val application = appId?.let { uiState.applicationById(it) }
                val summary = appId?.let { uiState.summaryFor(it) }
                if (appId == null || application == null || summary == null) {
                    EmptyStateView(
                        title = "Application not found",
                        subtitle = "This plan may have been removed.",
                        actionLabel = "Back to Applications",
                        onActionClick = { navigateToTab(Screen.Applications.route) },
                        modifier = Modifier.padding(16.dp)
                    )
                    return@composable
                }

                BudgetDetailScreen(
                    application = application,
                    summary = summary,
                    onAddExpense = {
                        viewModel.clearError()
                        navController.navigate(Screen.AddExpense.createRoute(appId))
                    },
                    onUpdateBudgetLimit = { newLimit ->
                        viewModel.updateBudgetLimit(appId, newLimit)
                    },
                    onUpdateApplication = { name, department, targetBudget, deadline ->
                        viewModel.updateApplicationDetails(
                            applicationId = appId,
                            serviceName = name,
                            department = department,
                            targetBudget = targetBudget,
                            deadlineLabel = deadline
                        )
                    },
                    onDeleteApplication = {
                        viewModel.deleteApplication(appId)
                        navController.popBackStack()
                    },
                    onToggleExpensePaid = { expenseId ->
                        viewModel.toggleExpensePaid(appId, expenseId)
                    },
                    onDeleteExpense = { expenseId ->
                        viewModel.deleteExpense(appId, expenseId)
                    },
                    onToggleMilestoneCompleted = { milestoneId ->
                        viewModel.toggleMilestoneCompleted(appId, milestoneId)
                    },
                    onAddMilestone = {
                        viewModel.clearError()
                        navController.navigate(Screen.AddTask.createRoute(appId))
                    },
                    onDeleteMilestone = { milestoneId ->
                        viewModel.deleteMilestone(appId, milestoneId)
                    },
                    onTaskClick = { milestoneId ->
                        viewModel.clearError()
                        navController.navigate(Screen.TaskDetail.createRoute(appId, milestoneId))
                    },
                    onToggleChecklistItem = { itemId ->
                        viewModel.toggleChecklistItem(appId, itemId)
                    },
                    onAddChecklistItem = { label, notes ->
                        viewModel.addChecklistItem(appId, label, notes)
                    },
                    onUpdateChecklistItem = { itemId, label, notes ->
                        viewModel.updateChecklistItem(appId, itemId, label, notes)
                    },
                    onDeleteChecklistItem = { itemId ->
                        viewModel.deleteChecklistItem(appId, itemId)
                    }
                )
            }

            composable(Screen.Guidance.route) {
                GuidanceScreen(
                    onStartPlanning = {
                        viewModel.clearError()
                        navController.navigate(Screen.AddApplication.route)
                    }
                )
            }

            composable(Screen.ExpenseHistory.route) {
                ExpenseHistoryScreen(
                    uiState = uiState,
                    onToggleExpensePaid = { appId, expenseId ->
                        viewModel.toggleExpensePaid(appId, expenseId)
                    },
                    onDeleteExpense = { appId, expenseId ->
                        viewModel.deleteExpense(appId, expenseId)
                    },
                    onQuickAddExpense = {
                        viewModel.clearError()
                        navController.navigate(Screen.QuickAddExpense.route)
                    }
                )
            }

            composable(Screen.QuickAddExpense.route) {
                AddExpenseScreen(
                    applications = uiState.applications,
                    initialApplicationId = null,
                    errorMessage = uiState.errorMessage,
                    onClearError = viewModel::clearError,
                    onSave = { selectedAppId, title, category, estimated, actual, dateLabel, isPaid, notes ->
                        val saved = viewModel.addExpense(
                            applicationId = selectedAppId,
                            title = title,
                            category = category,
                            plannedAmount = estimated,
                            actualAmount = actual,
                            dateLabel = dateLabel,
                            isPaid = isPaid,
                            notes = notes
                        )
                        if (saved) {
                            navController.popBackStack()
                        }
                    }
                )
            }

            composable(
                route = Screen.AddExpense.route,
                arguments = listOf(navArgument("applicationId") { type = NavType.StringType })
            ) { entry ->
                val appId = entry.arguments?.getString("applicationId") ?: return@composable

                AddExpenseScreen(
                    applications = uiState.applications,
                    initialApplicationId = appId,
                    errorMessage = uiState.errorMessage,
                    onClearError = viewModel::clearError,
                    onSave = { selectedAppId, title, category, estimated, actual, dateLabel, isPaid, notes ->
                        val saved = viewModel.addExpense(
                            applicationId = selectedAppId,
                            title = title,
                            category = category,
                            plannedAmount = estimated,
                            actualAmount = actual,
                            dateLabel = dateLabel,
                            isPaid = isPaid,
                            notes = notes
                        )
                        if (saved) {
                            navController.popBackStack()
                        }
                    }
                )
            }
            composable(Screen.QuickAddTask.route) {
                AddTaskScreen(
                    applications = uiState.applications,
                    initialApplicationId = null,
                    errorMessage = uiState.errorMessage,
                    onClearError = viewModel::clearError,
                    onSave = { selectedAppId, title, dueDate, description, isCompleted ->
                        val saved = viewModel.addMilestone(
                            applicationId = selectedAppId,
                            title = title,
                            dueDateLabel = dueDate,
                            description = description,
                            isCompleted = isCompleted
                        )
                        if (saved) {
                            navController.popBackStack()
                        }
                    }
                )
            }

            composable(
                route = Screen.AddTask.route,
                arguments = listOf(navArgument("applicationId") { type = NavType.StringType })
            ) { entry ->
                val appId = entry.arguments?.getString("applicationId") ?: return@composable

                AddTaskScreen(
                    applications = uiState.applications,
                    initialApplicationId = appId,
                    errorMessage = uiState.errorMessage,
                    onClearError = viewModel::clearError,
                    onSave = { selectedAppId, title, dueDate, description, isCompleted ->
                        val saved = viewModel.addMilestone(
                            applicationId = selectedAppId,
                            title = title,
                            dueDateLabel = dueDate,
                            description = description,
                            isCompleted = isCompleted
                        )
                        if (saved) {
                            navController.popBackStack()
                        }
                    }
                )
            }

            composable(
                route = Screen.TaskDetail.route,
                arguments = listOf(
                    navArgument("applicationId") { type = NavType.StringType },
                    navArgument("milestoneId") { type = NavType.StringType }
                )
            ) { entry ->
                val appId = entry.arguments?.getString("applicationId")
                val milestoneId = entry.arguments?.getString("milestoneId")
                val application = appId?.let { uiState.applicationById(it) }
                val milestone = application?.milestones?.find { it.id == milestoneId }
                if (appId == null || milestoneId == null || application == null || milestone == null) {
                    EmptyStateView(
                        title = "Task not found",
                        subtitle = "This task may have been completed or deleted.",
                        actionLabel = "Go Back",
                        onActionClick = safePopBack,
                        modifier = Modifier.padding(16.dp)
                    )
                    return@composable
                }

                TaskDetailScreen(
                    application = application,
                    milestone = milestone,
                    errorMessage = uiState.errorMessage,
                    onClearError = viewModel::clearError,
                    onSave = { title, dueDate, description, isCompleted ->
                        val saved = viewModel.updateMilestone(
                            applicationId = appId,
                            milestoneId = milestoneId,
                            title = title,
                            dueDateLabel = dueDate,
                            description = description,
                            isCompleted = isCompleted
                        )
                        if (saved) {
                            navController.popBackStack()
                        }
                        saved
                    },
                    onToggleCompleted = {
                        viewModel.toggleMilestoneCompleted(appId, milestoneId)
                    },
                    onDelete = {
                        viewModel.deleteMilestone(appId, milestoneId)
                        safePopBack()
                    }
                )
            }
            }
        }
    }
}
