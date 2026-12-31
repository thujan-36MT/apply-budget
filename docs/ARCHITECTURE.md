# Apply Budget — Architecture Guide

Apply Budget is a single-activity Jetpack Compose Android application structured with clean separation between **models**, **domain logic**, **local persistence**, **ViewModel state**, **reusable UI components**, and **navigation screens**.

## Layer Overview

```text
app/src/main/java/com/example/applybudget/
├── MainActivity.kt                  # Entry point & edge-to-edge setup
├── data/
│   └── BudgetStorage.kt             # SharedPreferences + JSON persistence
├── model/
│   └── BudgetModels.kt              # Immutable data models & sealed results
├── domain/
│   ├── BudgetManager.kt             # applyBudget() validation & summaries
│   ├── DateSortHelper.kt            # Chronological date/deadline parsing
│   ├── FormValidation.kt            # Reusable inline form validation
│   ├── ServiceTemplates.kt          # Preset public service templates
│   ├── ExpensePresets.kt            # Common fee/document/travel presets
│   └── ApplicationGuidance.kt       # "Before You Apply" prep checklists
└── ui/
    ├── state/
    │   └── ApplyBudgetViewModel.kt  # StateFlow state + CRUD + persistence
    ├── theme/
    │   └── Theme.kt                 # Calm civic palette, typography, shapes
    ├── components/
    │   ├── CommonComponents.kt      # Top bar, buttons, alert, empty, guidance
    │   ├── BudgetCards.kt           # Summary, progress, expense, task, checklist
    │   ├── CategorySelector.kt      # Horizontal expense category chip selector
    │   └── ResponsiveLayout.kt      # Width classes & max-width container
    ├── navigation/
    │   └── AppNavigation.kt         # Single NavHost + bottom bar + safe pops
    └── screens/
        ├── HomeScreen.kt            # Welcome hero, summary & quick links
        ├── DashboardScreen.kt       # Metrics, progress, timeline, recent items
        ├── CalendarScreen.kt        # Month view for tasks & deadlines
        ├── ApplicationsScreen.kt    # Active public service application list
        ├── BudgetDetailScreen.kt    # Plan details, checklist, tasks, expenses
        ├── ExpensePlannerScreen.kt  # Guided plan creator with templates
        ├── AddApplicationScreen.kt  # Standalone minimal application form
        ├── AddExpenseScreen.kt      # Categorized expense form + date picker
        ├── ExpenseHistoryScreen.kt  # Filterable history (date/app/category)
        ├── AddTaskScreen.kt         # Task form (title, date, desc, status)
        ├── TaskDetailScreen.kt      # Task editor with complete & delete
        └── GuidanceScreen.kt        # Full "Before You Apply" guide list
```

## Key Design Decisions

- **Zero extra runtime plugins:** Persistence uses Android's built-in `SharedPreferences` and `org.json`, keeping the Gradle configuration minimal and reliable.
- **Unidirectional data flow:** `ApplyBudgetViewModel` exposes an immutable `StateFlow<ApplyBudgetUiState>` and persists every mutation automatically.
- **Accessible civic design:** Deep Slate Navy (`#1B4965`) and Calm Civic Teal (`#2A6F72`) with WCAG AA+ contrast, full dark theme support, readable line heights, and 48dp minimum touch targets.
- **Responsive layout:** `ResponsiveContentContainer` caps line widths at `760dp` and adapts horizontal padding for compact (`<360dp`), standard (`360–599dp`), and expanded (`>=600dp`) screens.
