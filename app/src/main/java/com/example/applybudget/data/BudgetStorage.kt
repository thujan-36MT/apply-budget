package com.example.applybudget.data

import android.content.Context
import com.example.applybudget.model.ApplicationBudget
import com.example.applybudget.model.ApplicationExpense
import com.example.applybudget.model.ApplicationMilestone
import com.example.applybudget.model.ChecklistItem
import com.example.applybudget.model.ExpenseCategory
import org.json.JSONArray
import org.json.JSONObject

interface BudgetStorage {
    /**
     * Loads saved application plans, expenses, tasks, and checklists.
     * Returns null when no data has been persisted yet (first launch).
     */
    fun load(): List<ApplicationBudget>?

    /**
     * Saves all application plans, expenses, tasks, and checklists locally.
     */
    fun save(applications: List<ApplicationBudget>)
}

object JsonBudgetCodec {

    fun encode(applications: List<ApplicationBudget>): String {
        val rootArray = JSONArray()
        applications.forEach { app ->
            val expensesArray = JSONArray()
            app.expenses.forEach { exp ->
                expensesArray.put(
                    JSONObject().apply {
                        put("id", exp.id)
                        put("title", exp.title)
                        put("category", exp.category.name)
                        put("plannedAmount", exp.plannedAmount)
                        put("actualAmount", exp.actualAmount)
                        put("dateLabel", exp.dateLabel)
                        put("isPaid", exp.isPaid)
                        put("notes", exp.notes)
                    }
                )
            }

            val milestonesArray = JSONArray()
            app.milestones.forEach { ms ->
                milestonesArray.put(
                    JSONObject().apply {
                        put("id", ms.id)
                        put("title", ms.title)
                        put("dueDateLabel", ms.dueDateLabel)
                        put("description", ms.description)
                        put("isCompleted", ms.isCompleted)
                    }
                )
            }

            val checklistArray = JSONArray()
            app.checklist.forEach { item ->
                checklistArray.put(
                    JSONObject().apply {
                        put("id", item.id)
                        put("label", item.label)
                        put("notes", item.notes)
                        put("isChecked", item.isChecked)
                    }
                )
            }

            rootArray.put(
                JSONObject().apply {
                    put("id", app.id)
                    put("serviceName", app.serviceName)
                    put("targetBudget", app.targetBudget)
                    put("department", app.department)
                    put("deadlineLabel", app.deadlineLabel)
                    put("expenses", expensesArray)
                    put("milestones", milestonesArray)
                    put("checklist", checklistArray)
                }
            )
        }
        return rootArray.toString()
    }

    fun decode(json: String): List<ApplicationBudget>? = runCatching {
        val rootArray = JSONArray(json)
        List(rootArray.length()) { index ->
            val obj = rootArray.getJSONObject(index)

            val expensesArray = obj.optJSONArray("expenses") ?: JSONArray()
            val expenses = List(expensesArray.length()) { i ->
                val exp = expensesArray.getJSONObject(i)
                val categoryName = exp.optString("category", ExpenseCategory.MISCELLANEOUS.name)
                val category = ExpenseCategory.entries.find { it.name == categoryName }
                    ?: ExpenseCategory.MISCELLANEOUS
                ApplicationExpense(
                    id = exp.getString("id"),
                    title = exp.optString("title"),
                    category = category,
                    plannedAmount = exp.optDouble("plannedAmount", 0.0),
                    actualAmount = exp.optDouble("actualAmount", 0.0),
                    dateLabel = exp.optString("dateLabel"),
                    isPaid = exp.optBoolean("isPaid", false),
                    notes = exp.optString("notes")
                )
            }

            val milestonesArray = obj.optJSONArray("milestones") ?: JSONArray()
            val milestones = List(milestonesArray.length()) { i ->
                val ms = milestonesArray.getJSONObject(i)
                ApplicationMilestone(
                    id = ms.getString("id"),
                    title = ms.optString("title"),
                    dueDateLabel = ms.optString("dueDateLabel"),
                    description = ms.optString("description"),
                    isCompleted = ms.optBoolean("isCompleted", false)
                )
            }

            val checklistArray = obj.optJSONArray("checklist") ?: JSONArray()
            val checklist = List(checklistArray.length()) { i ->
                val item = checklistArray.getJSONObject(i)
                ChecklistItem(
                    id = item.getString("id"),
                    label = item.optString("label"),
                    notes = item.optString("notes"),
                    isChecked = item.optBoolean("isChecked", false)
                )
            }

            ApplicationBudget(
                id = obj.getString("id"),
                serviceName = obj.optString("serviceName"),
                targetBudget = obj.optDouble("targetBudget", 0.0),
                department = obj.optString("department"),
                deadlineLabel = obj.optString("deadlineLabel"),
                expenses = expenses,
                milestones = milestones,
                checklist = checklist
            )
        }
    }.getOrNull()
}

class SharedPreferencesBudgetStorage(
    context: Context
) : BudgetStorage {

    private val prefs = context.applicationContext.getSharedPreferences(
        PREFS_NAME,
        Context.MODE_PRIVATE
    )

    override fun load(): List<ApplicationBudget>? {
        val raw = prefs.getString(KEY_APPLICATIONS, null) ?: return null
        return JsonBudgetCodec.decode(raw)
    }

    override fun save(applications: List<ApplicationBudget>) {
        prefs.edit()
            .putString(KEY_APPLICATIONS, JsonBudgetCodec.encode(applications))
            .apply()
    }

    companion object {
        private const val PREFS_NAME = "apply_budget_prefs"
        private const val KEY_APPLICATIONS = "applications_json"
    }
}
