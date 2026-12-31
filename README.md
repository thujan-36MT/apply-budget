# Apply Budget

An Android app built with **Kotlin**, **Jetpack Compose**, and **Material 3** to help users plan, organize, and track expenses, tasks, deadlines, and document checklists for public service applications (passport, driving license, visa, certificates, ID cards, and custom services).

## Features

- **Welcoming Home Screen** — App intro, live budget summary, quick navigation cards, and *Before You Apply* preview cards.
- **Dashboard Overview** — Overall budget summary, planned vs. remaining balance, completed task ratio, per-application progress indicators, chronologically sorted **Upcoming Tasks & Deadlines**, and recent expenses.
- **Expense Planner & Templates** — Start from preset public service templates (Passport, Driving License, Visa, Birth/Income Certificate, ID/Voter/PAN Card) or build a custom plan with application name, department/service, estimated cost, deadline, and pre-planned items.
- **Categorized Expense Tracking** — Add application fees, documents/photocopies, notary/verification, travel, courier/postage, and miscellaneous expenses with quick presets, estimated vs. actual amounts, calendar date picker, paid toggle, and short notes.
- **Expense History & Filters** — Filter recorded expenses by **Date** (*All*, *This Month*, *Next 30 Days*, or *Pick Date*), **Application**, and **Category** with live filtered totals.
- **Tasks, Milestones & Calendar** — Create tasks with title, due date, description, and Pending/Completed status; edit, complete, or delete tasks from **Task Details**; review dated items in a month-grid **Calendar** view.
- **Editable Document Checklist** — Per-application checklist of documents and details to prepare, with add, edit, check-off, delete, and readiness progress bar.
- **Before You Apply Guidance** — Expandable preparation cards explaining common proofs, fees, deadlines, photo formats, attestation, and receipts.
- **Local Persistence** — All plans, expenses, tasks, and checklists persist locally using `SharedPreferences` + JSON across app restarts.
- **Safe Editing & Deletion** — Edit/delete application plans with confirmation dialogs warning before removing important data.
- **Accessible & Responsive UI** — Calm civic/government service palette (Slate Navy & Teal), dark theme support, readable typography scale, 48dp minimum button targets, keyboard-safe insets, and responsive width handling.

## Project Structure

See [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) for the complete module and screen layout.

## Build & Test

### Requirements
- Android Studio Ladybug (or newer) with **Android SDK 35**
- **JDK 17**

### Commands

```bash
# Run unit tests
gradle test

# Build debug APK
gradle assembleDebug
```

The debug APK is generated at:
`app/build/outputs/apk/debug/app-debug.apk`

## CI / Automated APK Builds

Every push to `main` runs the GitHub Actions workflow in `.github/workflows/android-build.yml`, which compiles the project, runs unit tests, builds `app-debug.apk`, and uploads it as a downloadable artifact.
