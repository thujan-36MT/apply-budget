# Apply Budget

> Plan, track, and complete public service applications without budget surprises or missed deadlines.

**Download APK:** [`app-debug.apk`](https://github.com/thujan-36MT/apply-budget/raw/main/app-debug.apk) (Android 7.0+ / API 24+, ~9.8 MB)

---

## 1. App Description

**Apply Budget** is a calm, offline-first Android application built with **Kotlin**, **Jetpack Compose**, and **Material 3** designed to help people plan, organize, and track everything involved in **public and government service applications**.

Applying for essential services—such as a **passport**, **driving license**, **visa**, **birth or income certificate**, **ID/voter/PAN card**, or any custom permit—rarely costs just the headline application fee. Applicants regularly juggle photocopies, passport-size photos, stamp paper, notary and attestation charges, medical certificates, travel to government offices, parking, and courier or speed-post delivery. At the same time, they have to remember strict deadlines, verification appointments, original documents, and payment receipts. When these details are scattered across notes, SMS messages, and paper slips, it is easy to overspend or arrive at a service center missing a required document.

**Apply Budget** brings all of those pieces together into one clear, reassuring, and easy-to-navigate mobile workspace:

### Complete Feature Set

- **Welcoming Home Screen**
  - Introduces the app with a calm civic navy-to-teal hero card, live overall budget summary (**Planned Budget**, **Recorded Expenses**, and **Remaining / Over By**), quick navigation cards (**Budget Overview**, **My Applications**, **Calendar View**, **Plan New Application**, **Add Expense Item**, and **Expense History**), and a preview of **Before You Apply** guidance cards.
- **Dashboard Overview**
  - Displays an overall budget summary card with utilization percentage and status badge (*On Track*, *Approaching Limit*, or *Over Budget*).
  - Tracks **Estimated Expenses**, **Completed Tasks**, and **Upcoming Items** at a glance, alongside a **Task Completion** progress bar breaking down paid expenses and completed milestones.
  - Lists **Progress by Application Plan** so users can see how close each individual application is to completion.
  - Shows **Upcoming Tasks & Deadlines** merged into a single **chronologically sorted timeline** (with checkable tasks and tappable amber deadline alerts) plus **Recent Expenses**.
- **Guided Expense Planner & Public Service Templates**
  - Lets users start from ready-made templates (**Passport Application**, **Driving License**, **Visa Application**, **Birth / Income Certificate**, and **ID / Voter / PAN Card**) or choose **Custom Service**.
  - Captures **Application Name**, **Department or Service**, **Estimated Cost (Target Budget)**, and optional **Application Deadline** with clear inline validation.
  - Pre-populates expected expenses, starter tasks/milestones, and a document checklist, while showing a live **Plan Summary** bar, over-budget warnings, and a one-tap **Auto-adjust budget** shortcut.
- **Categorized Expense Tracking**
  - Supports six structured categories: **Application Fee**, **Documents & Photocopies**, **Notary & Verification**, **Travel & Transport**, **Courier & Postage**, and **Miscellaneous**.
  - Provides one-tap **Quick Expense Items** presets, **Estimated Amount** and **Actual Amount** fields (with a **Match estimated** shortcut), a **Material 3 Calendar Date Picker**, a **Mark as paid** toggle (which automatically updates actual spend from planned when toggled), and a 120-character **Short Note** for receipt numbers or vendor details.
- **Expense History & Multi-Criteria Filtering**
  - Lets users review all recorded expenses sorted newest-first and filter them simultaneously by **Date** (*All Dates*, *This Month*, *Next 30 Days*, or *Pick Date*), **Application**, and **Expense Category**.
  - Shows live **Filtered Totals** (*item count*, *Total Estimated*, and *Total Recorded / Actual*) and a **Clear Filters** action.
- **Tasks, Milestones & Calendar View**
  - Users can create dated tasks tied to any application with **Title** (plus quick presets), **Due Date** (calendar picker), **Description**, and **Pending / Completed** status.
  - A dedicated **Task Detail** screen supports editing every field, toggling completion status in one tap, or deleting with a confirmation dialog.
  - A month-grid **Calendar** screen highlights *today* and *selected day*, marks **tasks/milestones** and **deadlines** with color-coded dots, lists the selected day's schedule, and keeps **Undated / TBD** items visible underneath.
- **Editable Document & Preparation Checklist**
  - Every application plan includes a dedicated **Document Checklist** with a **Documents Ready** progress bar. Users can add, check off, edit (label and optional details/notes), or delete items as they gather originals, photocopies, photos, and printed confirmations.
- **Before You Apply Guidance Cards**
  - Expandable guidance cards explain six practical preparation topics—*Identity & Address Proofs*, *Official Fees & Buffer Budget*, *Deadlines & Appointments*, *Photos & Digital Formats*, *Attestation & Signatures*, and *Receipts & Tracking IDs*.
- **Safe Editing, Deletion & Local Persistence**
  - Users can edit an application's name, department, target budget, and deadline, or quickly update its budget limit.
  - Confirmation dialogs guard destructive actions (deleting plans, expenses, and tasks) and clearly summarize what will be removed.
  - All plans, expenses, tasks, and checklists persist locally on the device using **SharedPreferences + JSON**, remaining intact after closing and reopening the app—with **zero account sign-up and zero internet required**.
- **Accessible & Responsive Civic Design**
  - Uses a calm government-service color palette (**Deep Civic Slate Navy `#1B4965`**, **Calm Civic Teal `#2A6F72`**, warm mist background `#F5F7FA`, and high-contrast status indicators) with full **Dark Theme** support.
  - Features readable typography, consistent rounded shapes, `48dp` minimum button touch targets, keyboard-safe insets (`imePadding` + `adjustResize`), and a responsive `760dp` max-width container across compact, standard, and large Android devices.

---

## 2. Technical Flow

Apply Budget uses a **single-activity**, **unidirectional data flow (UDF)** architecture built cleanly with Jetpack Compose and standard Android APIs—requiring **no external database plugins or backend servers**.

### Architecture & Unidirectional Data Flow

```mermaid
flowchart TD
    UI["Compose Screens & Reusable Components"] -->|"User actions (create, edit, toggle, filter, delete)"| VM["ApplyBudgetViewModel (StateFlow)"]
    VM -->|"Validate & compute totals, alerts, status"| DM["Domain Layer (BudgetManager, DateSortHelper, FormValidation)"]
    VM -->|"Seed presets & guides"| DATA_STATIC["Static Domain Data (ServiceTemplates, ExpensePresets, ApplicationGuidance)"]
    VM -->|"Save JSON snapshot on every mutation"| STORE["SharedPreferencesBudgetStorage (JsonBudgetCodec)"]
    STORE -->|"Restore persisted plans on launch"| VM
    VM -->|"Emit immutable ApplyBudgetUiState"| UI
```

### Step-by-Step Runtime Flow

1. **App Launch & State Restoration**
   - `MainActivity` enables edge-to-edge display, creates `SharedPreferencesBudgetStorage(applicationContext)`, and launches `ApplyBudgetApp(storage)` inside `ApplyBudgetTheme`.
   - `ApplyBudgetViewModel.factory(storage)` loads previously saved applications from `apply_budget_prefs` (`applications_json`) via `JsonBudgetCodec.decode(...)`.
   - On first launch (when storage returns `null`), realistic sample plans (*Passport Renewal* and *Driving License*) are seeded and immediately persisted.
   - `BudgetManager.summarize(...)` computes a `BudgetSummary` for each application (planned total, spent total, remaining/over-budget amount, utilization percentage, `BudgetStatus`, category breakdown, and alerts).

2. **Navigation Flow Across Screens**

```mermaid
flowchart LR
    Home["Home (Welcome)"] --> Overview["Dashboard (Overview)"]
    Home --> Calendar["Calendar (Month View)"]
    Home --> Applications["Applications List"]
    Home --> Planner["Expense Planner"]
    Home --> QuickExp["Quick Add Expense"]
    Home --> History["Expense History"]
    Home --> Guidance["Before You Apply"]

    Overview --> Detail["Budget Detail"]
    Overview --> TaskDetail["Task Detail"]
    Overview --> History
    Overview --> QuickExp
    Overview --> QuickTask["Create Task"]

    Calendar --> Detail
    Calendar --> TaskDetail
    Calendar --> QuickTask

    Applications --> Detail
    Planner --> Detail
    Detail --> AddExp["Add Expense"]
    Detail --> AddTask["Create Task"]
    Detail --> TaskDetail
```

   - All routes are defined as type-safe `sealed class Screen` entries in `AppNavigation.kt` inside a single `NavHost`.
   - `ResponsiveContentContainer` centers content and caps line width on large displays, while `imePadding()` keeps inputs visible above the soft keyboard.
   - Bottom navigation (`Home`, `Overview`, `Calendar`, `Applications`) avoids redundant reloads and preserves tab state; `safePopBack` and recovery `EmptyStateView` screens handle missing or deleted IDs safely.

3. **Domain Processing & Validation**
   - **`BudgetManager.applyBudget(...)`** validates positive finite budget limits, threshold percentages (`1%–100%`), and expense fields; recalculates planned vs. actual totals, category breakdowns, and warning/over-budget alerts (default warning threshold: `80%`).
   - **`FormValidation`** provides consistent, human-readable inline errors for required text, positive numbers (flagging commas/invalid text), optional non-negative expense pairs, and dates.
   - **`DateSortHelper`** parses full dates (`dd MMM yyyy`), short labels (`Due dd MMM`), and relative labels (`Week N`) into sortable timestamps for the chronological Dashboard timeline, Calendar grid placement, and Expense History filters (`TBD` and unparseable labels sort safely to the end).

4. **Mutation & Automatic Persistence**
   - Every create, edit, toggle, or delete action updates `MutableStateFlow<ApplyBudgetUiState>` immutably and triggers `persistCurrentState()`.
   - `JsonBudgetCodec.encode(...)` serializes applications, expenses, tasks/milestones, and checklists via Android's built-in `org.json` APIs and writes asynchronously with `SharedPreferences.Editor.apply()`.
   - Android `backup_rules.xml` and `data_extraction_rules.xml` explicitly include `apply_budget_prefs.xml` for safe backup and device transfer.

5. **Automated Testing & Build Pipeline**
   - Unit tests (`app/src/test/`) cover the end-to-end main flow (`ApplyBudgetFlowTest`), budget math and alerts (`BudgetManagerTest`), chronological date parsing (`DateSortHelperTest`), form validation (`FormValidationTest`), and template integrity (`ServiceTemplatesTest`) — **18 / 18 passing**.
   - Gradle 8.9 + AGP 8.7.3 + Kotlin 2.0.21 + Compose BOM `2024.12.01` compile `app-debug.apk` (minSdk `24`, targetSdk `35`, JDK `17`), both locally and via GitHub Actions (`.github/workflows/android-build.yml`).

### Project Structure

See [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) for the complete file-by-file module guide.

---

## 3. End Users

**Apply Budget** is built for everyday people navigating public and administrative procedures who want clarity, calm organization, and zero financial surprises:

| End User Group | How They Use Apply Budget |
| :--- | :--- |
| **Citizens & Residents** | Plan renewals and applications for passports, driving licenses, birth/income certificates, national ID, voter, or PAN cards—tracking fees, stamps, travel, and document checklists in one place. |
| **Students & Scholarship Applicants** | Track exam/application fees, transcript and photocopy costs, attestation charges, postal fees, and hard submission deadlines across multiple institutions or government schemes. |
| **Job Seekers (Public & Civil Services)** | Manage registration fees, travel expenses for exams/interviews, printout costs, and step-by-step preparation tasks for multiple public sector applications simultaneously. |
| **Travelers & Visa Applicants** | Use the Visa template to budget consular fees, notarized translations, biometric appointments, photos, and courier return services while monitoring deadlines on the Calendar view. |
| **Families & Caregivers** | Organize and track multiple household applications side by side (e.g., parents' renewals, children's certificates) with separate budgets, progress bars, and document checklists. |
| **First-Time Applicants** | Rely on the built-in **Before You Apply** guidance cards and starter templates so they know what proofs, photos, formats, and extra buffer funds to prepare before visiting an office. |
| **Small Business & Permit Applicants** | Create custom service plans for municipal permits, trade licenses, or tax filings—logging every miscellaneous receipt note and comparing estimated vs. actual costs. |
| **Budget-Conscious & Offline Users** | Manage tight budgets with instant *Approaching Limit* and *Over Budget* alerts, working completely offline on older and newer Android phones (API 24+) with no sign-up or data tracking. |

---

## Build, Test & Install

### Requirements
- Android Studio Ladybug (or newer) or Android Command-Line Tools with **Android SDK 35**
- **JDK 17**

### Commands

```bash
# Run all unit tests (18 tests)
gradle testDebugUnitTest

# Build debug APK
gradle assembleDebug
```

The generated APK is saved to:
- `app/build/outputs/apk/debug/app-debug.apk`
- Root release copy in repo: [`app-debug.apk`](app-debug.apk)

### Install on Android Phone
1. Download [`app-debug.apk`](https://github.com/thujan-36MT/apply-budget/raw/main/app-debug.apk) directly to your phone.
2. Tap the downloaded APK and allow **Install from unknown sources** if prompted.
3. Tap **Install** and launch **Apply Budget**.

## CI / Automated APK Builds

Every push to `main` triggers `.github/workflows/android-build.yml`, which sets up JDK 17, Android SDK, and Gradle 8.9, runs `testDebugUnitTest`, builds `app-debug.apk`, and uploads it as a downloadable artifact.
