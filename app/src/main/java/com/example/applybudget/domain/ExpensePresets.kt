package com.example.applybudget.domain

import com.example.applybudget.model.ExpenseCategory

data class ExpenseItemPreset(
    val title: String,
    val category: ExpenseCategory,
    val suggestedAmount: Double
)

object ExpensePresets {
    val all: List<ExpenseItemPreset> = listOf(
        ExpenseItemPreset("Online Application Fee", ExpenseCategory.APPLICATION_FEE, 1000.0),
        ExpenseItemPreset("Priority / Fast-Track Fee", ExpenseCategory.APPLICATION_FEE, 500.0),
        ExpenseItemPreset("Photocopies & Printouts", ExpenseCategory.DOCUMENTATION, 150.0),
        ExpenseItemPreset("Passport-Size Photos", ExpenseCategory.DOCUMENTATION, 100.0),
        ExpenseItemPreset("Stamp Paper / Affidavit", ExpenseCategory.NOTARY_LEGAL, 250.0),
        ExpenseItemPreset("Notary / Attestation", ExpenseCategory.NOTARY_LEGAL, 300.0),
        ExpenseItemPreset("Travel to Service Center", ExpenseCategory.TRAVEL, 250.0),
        ExpenseItemPreset("Parking / Local Transit", ExpenseCategory.TRAVEL, 100.0),
        ExpenseItemPreset("Courier / Speed Post", ExpenseCategory.COURIER_POSTAGE, 150.0),
        ExpenseItemPreset("Other Related Expense", ExpenseCategory.MISCELLANEOUS, 100.0)
    )
}
