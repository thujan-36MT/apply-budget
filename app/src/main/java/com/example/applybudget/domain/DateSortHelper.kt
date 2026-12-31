package com.example.applybudget.domain

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

object DateSortHelper {
    private val fullDateFormat = SimpleDateFormat("dd MMM yyyy", Locale.US).apply {
        isLenient = false
    }
    private val shortDateFormat = SimpleDateFormat("dd MMM", Locale.US).apply {
        isLenient = false
    }
    private val weekRegex = Regex("""(?i)week\s+(\d+)""")

    /**
     * Converts a date or deadline label (e.g. "15 Jan 2027", "Due 20 Jan", "Week 2")
     * into a sortable epoch-millis key. Unparseable or "TBD" labels sort last.
     */
    fun parseSortKey(rawLabel: String): Long {
        val cleaned = rawLabel.trim()
            .removePrefix("Due ")
            .removePrefix("due ")
            .trim()
        if (cleaned.isEmpty() || cleaned.equals("TBD", ignoreCase = true)) {
            return Long.MAX_VALUE
        }

        // Try full date: "15 Jan 2027"
        runCatching { fullDateFormat.parse(cleaned)?.time }.getOrNull()?.let { return it }

        // Try short date: "20 Jan" (assume upcoming year matching calendar)
        runCatching { shortDateFormat.parse(cleaned) }.getOrNull()?.let { parsed ->
            val now = Calendar.getInstance()
            val candidate = Calendar.getInstance().apply {
                time = parsed
                set(Calendar.YEAR, now.get(Calendar.YEAR))
            }
            if (candidate.before(now) &&
                now.get(Calendar.MONTH) > Calendar.OCTOBER &&
                candidate.get(Calendar.MONTH) < Calendar.MARCH
            ) {
                candidate.add(Calendar.YEAR, 1)
            }
            return candidate.timeInMillis
        }

        // Try relative week label: "Week 2"
        weekRegex.find(cleaned)?.groupValues?.getOrNull(1)?.toIntOrNull()?.let { weekNum ->
            return Calendar.getInstance().apply {
                add(Calendar.DAY_OF_YEAR, weekNum * 7)
            }.timeInMillis
        }

        return Long.MAX_VALUE
    }

    /**
     * Extracts (year, zeroBasedMonth, dayOfMonth) for calendar placement,
     * or returns null for "TBD" / unparseable labels.
     */
    fun parseYearMonthDay(rawLabel: String): Triple<Int, Int, Int>? {
        val sortKey = parseSortKey(rawLabel)
        if (sortKey == Long.MAX_VALUE) return null
        val cal = Calendar.getInstance().apply { timeInMillis = sortKey }
        return Triple(
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH)
        )
    }
}
