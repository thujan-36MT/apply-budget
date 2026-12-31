package com.example.applybudget.domain

import com.example.applybudget.model.ExpenseCategory

data class PlannedExpenseDraft(
    val id: String,
    val title: String,
    val category: ExpenseCategory,
    val plannedAmount: Double
)

data class MilestoneDraft(
    val title: String,
    val dueDateLabel: String
)

data class ServiceTemplate(
    val id: String,
    val name: String,
    val department: String,
    val suggestedBudget: Double,
    val defaultExpenses: List<PlannedExpenseDraft>,
    val defaultMilestones: List<MilestoneDraft> = emptyList(),
    val defaultChecklist: List<String> = emptyList()
)

object ServiceTemplates {
    val all: List<ServiceTemplate> = listOf(
        ServiceTemplate(
            id = "passport",
            name = "Passport Application",
            department = "Ministry of External Affairs",
            suggestedBudget = 2500.0,
            defaultExpenses = listOf(
                PlannedExpenseDraft("tpl-p1", "Online Application Fee", ExpenseCategory.APPLICATION_FEE, 1500.0),
                PlannedExpenseDraft("tpl-p2", "Document Photocopies & Photos", ExpenseCategory.DOCUMENTATION, 250.0),
                PlannedExpenseDraft("tpl-p3", "Travel to Service Center", ExpenseCategory.TRAVEL, 450.0),
                PlannedExpenseDraft("tpl-p4", "Courier & Dispatch", ExpenseCategory.COURIER_POSTAGE, 150.0)
            ),
            defaultMilestones = listOf(
                MilestoneDraft("Submit online passport form", "Week 1"),
                MilestoneDraft("Attend verification appointment", "Week 2")
            ),
            defaultChecklist = listOf(
                "Valid photo ID (original + 2 copies)",
                "Address proof (utility bill / bank statement)",
                "Old passport (for renewal)",
                "Printed application confirmation & receipt"
            )
        ),
        ServiceTemplate(
            id = "driving-license",
            name = "Driving License",
            department = "Regional Transport Office (RTO)",
            suggestedBudget = 1500.0,
            defaultExpenses = listOf(
                PlannedExpenseDraft("tpl-d1", "Learner & Test Fee", ExpenseCategory.APPLICATION_FEE, 800.0),
                PlannedExpenseDraft("tpl-d2", "Medical Certificate", ExpenseCategory.NOTARY_LEGAL, 300.0),
                PlannedExpenseDraft("tpl-d3", "Travel to RTO", ExpenseCategory.TRAVEL, 250.0)
            ),
            defaultMilestones = listOf(
                MilestoneDraft("Complete learner test", "Week 1"),
                MilestoneDraft("Driving skill test", "Week 3")
            ),
            defaultChecklist = listOf(
                "Age & address proof copies",
                "Passport-size photographs",
                "Signed Medical Form 1A",
                "Fee payment receipt"
            )
        ),
        ServiceTemplate(
            id = "visa",
            name = "Visa Application",
            department = "Immigration & Consular Services",
            suggestedBudget = 8000.0,
            defaultExpenses = listOf(
                PlannedExpenseDraft("tpl-v1", "Visa Processing Fee", ExpenseCategory.APPLICATION_FEE, 5500.0),
                PlannedExpenseDraft("tpl-v2", "Notary & Translations", ExpenseCategory.NOTARY_LEGAL, 1200.0),
                PlannedExpenseDraft("tpl-v3", "Photos & Printouts", ExpenseCategory.DOCUMENTATION, 400.0),
                PlannedExpenseDraft("tpl-v4", "Courier Return Service", ExpenseCategory.COURIER_POSTAGE, 500.0)
            ),
            defaultMilestones = listOf(
                MilestoneDraft("Gather supporting documents", "Week 1"),
                MilestoneDraft("Biometrics appointment", "Week 2")
            ),
            defaultChecklist = listOf(
                "Passport valid for 6+ months",
                "Visa-spec photographs",
                "Bank statement / financial proof",
                "Travel itinerary & confirmation"
            )
        ),
        ServiceTemplate(
            id = "certificate",
            name = "Birth / Income Certificate",
            department = "Revenue & Civil Registration Dept",
            suggestedBudget = 600.0,
            defaultExpenses = listOf(
                PlannedExpenseDraft("tpl-c1", "Certificate Processing Fee", ExpenseCategory.APPLICATION_FEE, 200.0),
                PlannedExpenseDraft("tpl-c2", "Affidavit / Stamp Paper", ExpenseCategory.NOTARY_LEGAL, 250.0),
                PlannedExpenseDraft("tpl-c3", "Photocopies", ExpenseCategory.DOCUMENTATION, 100.0)
            ),
            defaultMilestones = listOf(
                MilestoneDraft("Submit signed affidavit", "Week 1")
            ),
            defaultChecklist = listOf(
                "Identity & family/residence proof",
                "Supporting affidavit or stamp paper",
                "2 photocopies of each document"
            )
        ),
        ServiceTemplate(
            id = "national-id",
            name = "ID / Voter / PAN Card",
            department = "Civil Identity / Tax Department",
            suggestedBudget = 500.0,
            defaultExpenses = listOf(
                PlannedExpenseDraft("tpl-n1", "Application / Reprint Fee", ExpenseCategory.APPLICATION_FEE, 150.0),
                PlannedExpenseDraft("tpl-n2", "ID Photocopies & Photos", ExpenseCategory.DOCUMENTATION, 150.0),
                PlannedExpenseDraft("tpl-n3", "Postage / Delivery", ExpenseCategory.COURIER_POSTAGE, 100.0)
            ),
            defaultMilestones = listOf(
                MilestoneDraft("Verify application status", "Week 2")
            ),
            defaultChecklist = listOf(
                "Identity & address proof copies",
                "Passport-size photograph",
                "Application acknowledgment number"
            )
        )
    )
}
