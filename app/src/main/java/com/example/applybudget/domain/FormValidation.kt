package com.example.applybudget.domain

object FormValidation {

    fun validateRequiredText(
        value: String,
        fieldLabel: String,
        minLength: Int = 2,
        exampleHint: String? = null
    ): String? {
        val trimmed = value.trim()
        val hintSuffix = if (!exampleHint.isNullOrBlank()) " (e.g., $exampleHint)" else ""
        return when {
            trimmed.isEmpty() -> "$fieldLabel is required$hintSuffix."
            trimmed.length < minLength -> "$fieldLabel must be at least $minLength characters."
            else -> null
        }
    }

    fun validatePositiveAmount(
        rawValue: String,
        fieldLabel: String = "Amount"
    ): String? {
        val trimmed = rawValue.trim()
        if (trimmed.isEmpty()) {
            return "$fieldLabel is required. Enter a number greater than 0."
        }
        val parsed = trimmed.toDoubleOrNull()
        return when {
            parsed == null || !parsed.isFinite() -> "$fieldLabel must be a plain number without commas (e.g., 1500 or 250.50)."
            parsed <= 0.0 -> "$fieldLabel must be greater than 0."
            else -> null
        }
    }

    fun validateNonNegativeOptionalAmount(
        rawValue: String,
        fieldLabel: String = "Amount"
    ): String? {
        val trimmed = rawValue.trim()
        if (trimmed.isEmpty()) return null
        val parsed = trimmed.toDoubleOrNull()
        return when {
            parsed == null || !parsed.isFinite() -> "$fieldLabel must be a valid number (e.g., 250)."
            parsed < 0.0 -> "$fieldLabel cannot be negative."
            else -> null
        }
    }

    fun validateExpenseAmounts(
        estimatedRaw: String,
        actualRaw: String
    ): String? {
        validateNonNegativeOptionalAmount(estimatedRaw, "Estimated amount")?.let { return it }
        validateNonNegativeOptionalAmount(actualRaw, "Actual amount")?.let { return it }
        val estimated = if (estimatedRaw.isBlank()) 0.0 else estimatedRaw.trim().toDouble()
        val actual = if (actualRaw.isBlank()) 0.0 else actualRaw.trim().toDouble()
        if (estimated == 0.0 && actual == 0.0) {
            return "Enter an estimated or actual amount greater than 0."
        }
        return null
    }

    fun validateDateLabel(
        rawValue: String,
        fieldLabel: String = "Date"
    ): String? {
        if (rawValue.trim().isEmpty()) {
            return "$fieldLabel is required. Pick a date from the calendar or type one (e.g., 18 Feb 2027)."
        }
        return null
    }
}
