package com.example.applybudget

import com.example.applybudget.domain.ServiceTemplates
import org.junit.Assert.assertTrue
import org.junit.Test

class ServiceTemplatesTest {

    @Test
    fun allTemplates_haveValidNamesDepartmentsBudgetsAndDefaults() {
        assertTrue(ServiceTemplates.all.isNotEmpty())
        val ids = ServiceTemplates.all.map { it.id }.toSet()
        assertTrue("Template IDs must be unique", ids.size == ServiceTemplates.all.size)

        ServiceTemplates.all.forEach { template ->
            assertTrue("Blank template name: ${template.id}", template.name.isNotBlank())
            assertTrue("Blank department: ${template.id}", template.department.isNotBlank())
            assertTrue("Budget must be positive: ${template.id}", template.suggestedBudget > 0.0)
            assertTrue("Expected default expenses: ${template.id}", template.defaultExpenses.isNotEmpty())
            assertTrue("Expected default checklist: ${template.id}", template.defaultChecklist.isNotEmpty())
            template.defaultExpenses.forEach { expense ->
                assertTrue("Blank expense title in ${template.id}", expense.title.isNotBlank())
                assertTrue("Negative amount in ${template.id}", expense.plannedAmount >= 0.0)
            }
        }
    }
}
