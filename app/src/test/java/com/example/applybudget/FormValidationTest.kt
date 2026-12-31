package com.example.applybudget

import com.example.applybudget.domain.FormValidation
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FormValidationTest {

    @Test
    fun validateRequiredText_checksBlankAndMinLength() {
        assertNotNull(FormValidation.validateRequiredText("", "Name"))
        assertNotNull(FormValidation.validateRequiredText("   ", "Name"))
        assertNotNull(FormValidation.validateRequiredText("A", "Name", minLength = 2))
        assertNull(FormValidation.validateRequiredText("Visa", "Name", minLength = 2))
        assertTrue(
            FormValidation.validateRequiredText("", "Name", exampleHint = "Passport")!!
                .contains("Passport")
        )
    }

    @Test
    fun validatePositiveAmount_rejectsInvalidCommaAndNonPositiveValues() {
        assertNotNull(FormValidation.validatePositiveAmount("", "Cost"))
        assertNotNull(FormValidation.validatePositiveAmount("0", "Cost"))
        assertNotNull(FormValidation.validatePositiveAmount("-25", "Cost"))
        assertNotNull(FormValidation.validatePositiveAmount("1,500", "Cost"))
        assertNull(FormValidation.validatePositiveAmount("1500", "Cost"))
        assertNull(FormValidation.validatePositiveAmount("250.75", "Cost"))
    }

    @Test
    fun validateNonNegativeOptionalAmount_allowsBlankOrZero() {
        assertNull(FormValidation.validateNonNegativeOptionalAmount("", "Actual"))
        assertNull(FormValidation.validateNonNegativeOptionalAmount("0", "Actual"))
        assertNull(FormValidation.validateNonNegativeOptionalAmount("100.5", "Actual"))
        assertNotNull(FormValidation.validateNonNegativeOptionalAmount("-1", "Actual"))
        assertNotNull(FormValidation.validateNonNegativeOptionalAmount("abc", "Actual"))
    }

    @Test
    fun validateExpenseAmounts_requiresAtLeastOnePositiveAmount() {
        assertNotNull(FormValidation.validateExpenseAmounts("", ""))
        assertNotNull(FormValidation.validateExpenseAmounts("0", "0"))
        assertNull(FormValidation.validateExpenseAmounts("150", ""))
        assertNull(FormValidation.validateExpenseAmounts("", "150"))
        assertNull(FormValidation.validateExpenseAmounts("100", "120"))
    }

    @Test
    fun validateDateLabel_rejectsBlankDates() {
        assertNotNull(FormValidation.validateDateLabel("", "Expense date"))
        assertNotNull(FormValidation.validateDateLabel("   ", "Due date"))
        assertNull(FormValidation.validateDateLabel("15 Jan 2027", "Due date"))
    }
}
