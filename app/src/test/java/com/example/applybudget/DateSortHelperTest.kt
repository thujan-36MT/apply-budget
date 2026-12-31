package com.example.applybudget

import com.example.applybudget.domain.DateSortHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class DateSortHelperTest {

    @Test
    fun parseSortKey_handlesFullDatesAndDuePrefix() {
        val first = DateSortHelper.parseSortKey("01 Jan 2027")
        val second = DateSortHelper.parseSortKey("Due 15 Jan 2027")
        val third = DateSortHelper.parseSortKey("due 20 Feb 2027")

        assertTrue(first < second)
        assertTrue(second < third)
    }

    @Test
    fun parseSortKey_putsBlankTbdAndUnparseableLabelsLast() {
        val valid = DateSortHelper.parseSortKey("10 Jan 2027")
        assertEquals(Long.MAX_VALUE, DateSortHelper.parseSortKey(""))
        assertEquals(Long.MAX_VALUE, DateSortHelper.parseSortKey("TBD"))
        assertEquals(Long.MAX_VALUE, DateSortHelper.parseSortKey("Next quarter"))
        assertTrue(valid < DateSortHelper.parseSortKey("TBD"))
    }

    @Test
    fun parseSortKey_supportsRelativeWeekLabels() {
        val week1 = DateSortHelper.parseSortKey("Week 1")
        val week3 = DateSortHelper.parseSortKey("Week 3")
        assertTrue(week1 < week3)
        assertTrue(week3 < Long.MAX_VALUE)
    }

    @Test
    fun parseYearMonthDay_extractsExactCalendarComponents() {
        assertEquals(
            Triple(2027, Calendar.FEBRUARY, 12),
            DateSortHelper.parseYearMonthDay("12 Feb 2027")
        )
        assertNull(DateSortHelper.parseYearMonthDay("TBD"))
        assertNull(DateSortHelper.parseYearMonthDay(""))
    }
}
