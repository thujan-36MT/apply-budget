package com.example.applybudget.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.applybudget.domain.DateSortHelper
import com.example.applybudget.model.TimelineEntry
import com.example.applybudget.ui.components.DeadlineItemCard
import com.example.applybudget.ui.components.MilestoneItemCard
import com.example.applybudget.ui.state.ApplyBudgetUiState
import com.example.applybudget.ui.theme.WarningAmber
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

private val weekDays = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")

@Composable
fun CalendarScreen(
    uiState: ApplyBudgetUiState,
    onToggleMilestoneCompleted: (applicationId: String, milestoneId: String) -> Unit,
    onApplicationClick: (String) -> Unit,
    onQuickAddTask: () -> Unit,
    onTaskClick: (applicationId: String, milestoneId: String) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier
) {
    val allEntries = remember(uiState.applications) {
        buildList {
            uiState.applications.forEach { app ->
                app.milestones.forEach { milestone ->
                    add(
                        TimelineEntry.TaskItem(
                            application = app,
                            milestone = milestone,
                            sortOrder = DateSortHelper.parseSortKey(milestone.dueDateLabel)
                        )
                    )
                }
                if (app.deadlineLabel.isNotBlank()) {
                    add(
                        TimelineEntry.DeadlineItem(
                            application = app,
                            deadlineLabel = app.deadlineLabel,
                            sortOrder = DateSortHelper.parseSortKey(app.deadlineLabel)
                        )
                    )
                }
            }
        }
    }

    val datedEntriesMap = remember(allEntries) {
        allEntries.mapNotNull { entry ->
            val label = when (entry) {
                is TimelineEntry.TaskItem -> entry.milestone.dueDateLabel
                is TimelineEntry.DeadlineItem -> entry.deadlineLabel
            }
            val ymd = DateSortHelper.parseYearMonthDay(label) ?: return@mapNotNull null
            ymd to entry
        }.groupBy({ it.first }, { it.second })
    }

    val undatedEntries = remember(allEntries) {
        allEntries.filter { entry ->
            val label = when (entry) {
                is TimelineEntry.TaskItem -> entry.milestone.dueDateLabel
                is TimelineEntry.DeadlineItem -> entry.deadlineLabel
            }
            DateSortHelper.parseYearMonthDay(label) == null
        }
    }

    val initialDate = remember(datedEntriesMap) {
        datedEntriesMap.keys
            .minByOrNull { (y, m, d) -> y * 10000 + m * 100 + d }
            ?: run {
                val now = Calendar.getInstance()
                Triple(now.get(Calendar.YEAR), now.get(Calendar.MONTH), now.get(Calendar.DAY_OF_MONTH))
            }
    }

    var displayedYear by remember { mutableIntStateOf(initialDate.first) }
    var displayedMonth by remember { mutableIntStateOf(initialDate.second) }
    var selectedDate by remember { mutableStateOf(initialDate) }

    val today = remember {
        val cal = Calendar.getInstance()
        Triple(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH))
    }

    val monthCalendar = remember(displayedYear, displayedMonth) {
        Calendar.getInstance().apply {
            clear()
            set(displayedYear, displayedMonth, 1)
        }
    }
    val monthTitle = remember(displayedYear, displayedMonth) {
        SimpleDateFormat("MMMM yyyy", Locale.US).format(monthCalendar.time)
    }
    val daysInMonth = monthCalendar.getActualMaximum(Calendar.DAY_OF_MONTH)
    val startDayOffset = monthCalendar.get(Calendar.DAY_OF_WEEK) - 1 // 0 = Sun

    val monthEntries = remember(datedEntriesMap, displayedYear, displayedMonth) {
        datedEntriesMap.entries
            .filter { (ymd, _) -> ymd.first == displayedYear && ymd.second == displayedMonth }
            .flatMap { it.value }
    }
    val monthTaskCount = monthEntries.count { it is TimelineEntry.TaskItem }
    val monthDeadlineCount = monthEntries.count { it is TimelineEntry.DeadlineItem }

    val selectedEntries = datedEntriesMap[selectedDate].orEmpty()
    val selectedDateLabel = remember(selectedDate) {
        val cal = Calendar.getInstance().apply {
            clear()
            set(selectedDate.first, selectedDate.second, selectedDate.third)
        }
        SimpleDateFormat("dd MMM yyyy", Locale.US).format(cal.time)
    }

    val totalCells = ((startDayOffset + daysInMonth + 6) / 7) * 7

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    // Month navigation header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        IconButton(
                            onClick = {
                                if (displayedMonth == 0) {
                                    displayedMonth = 11
                                    displayedYear -= 1
                                } else {
                                    displayedMonth -= 1
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Previous month"
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = monthTitle,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "$monthTaskCount task(s) • $monthDeadlineCount deadline(s)",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(
                            onClick = {
                                if (displayedMonth == 11) {
                                    displayedMonth = 0
                                    displayedYear += 1
                                } else {
                                    displayedMonth += 1
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = "Next month"
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Weekday headers
                    Row(modifier = Modifier.fillMaxWidth()) {
                        weekDays.forEach { dayName ->
                            Text(
                                text = dayName,
                                modifier = Modifier.weight(1f),
                                textAlign = TextAlign.Center,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Calendar grid rows
                    for (rowStart in 0 until totalCells step 7) {
                        Row(modifier = Modifier.fillMaxWidth()) {
                            for (col in 0 until 7) {
                                val cellIndex = rowStart + col
                                val dayNum = cellIndex - startDayOffset + 1
                                if (dayNum !in 1..daysInMonth) {
                                    Spacer(
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(1f)
                                    )
                                } else {
                                    val cellDate = Triple(displayedYear, displayedMonth, dayNum)
                                    val cellEvents = datedEntriesMap[cellDate].orEmpty()
                                    val hasTask = cellEvents.any { it is TimelineEntry.TaskItem }
                                    val hasDeadline = cellEvents.any { it is TimelineEntry.DeadlineItem }
                                    val isSelected = cellDate == selectedDate
                                    val isToday = cellDate == today

                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(1f)
                                            .padding(2.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent
                                            )
                                            .then(
                                                if (isToday && !isSelected) {
                                                    Modifier.border(
                                                        width = 1.dp,
                                                        color = MaterialTheme.colorScheme.primary,
                                                        shape = CircleShape
                                                    )
                                                } else {
                                                    Modifier
                                                }
                                            )
                                            .clickable { selectedDate = cellDate },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(
                                                text = dayNum.toString(),
                                                style = MaterialTheme.typography.bodySmall,
                                                fontWeight = if (isSelected || cellEvents.isNotEmpty()) {
                                                    FontWeight.Bold
                                                } else {
                                                    FontWeight.Normal
                                                },
                                                color = if (isSelected) {
                                                    MaterialTheme.colorScheme.onPrimary
                                                } else {
                                                    MaterialTheme.colorScheme.onSurface
                                                }
                                            )
                                            if (hasTask || hasDeadline) {
                                                Spacer(modifier = Modifier.height(2.dp))
                                                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                                    if (hasTask) {
                                                        Box(
                                                            modifier = Modifier
                                                                .size(5.dp)
                                                                .clip(CircleShape)
                                                                .background(
                                                                    if (isSelected) {
                                                                        MaterialTheme.colorScheme.onPrimary
                                                                    } else {
                                                                        MaterialTheme.colorScheme.primary
                                                                    }
                                                                )
                                                        )
                                                    }
                                                    if (hasDeadline) {
                                                        Box(
                                                            modifier = Modifier
                                                                .size(5.dp)
                                                                .clip(CircleShape)
                                                                .background(
                                                                    if (isSelected) {
                                                                        Color.White.copy(alpha = 0.8f)
                                                                    } else {
                                                                        WarningAmber
                                                                    }
                                                                )
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Legend
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LegendDot(color = MaterialTheme.colorScheme.primary, label = "Task / Milestone")
                        LegendDot(color = WarningAmber, label = "Deadline")
                    }
                }
            }
        }

        // Selected Date Section
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Schedule • $selectedDateLabel",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                if (uiState.applications.isNotEmpty()) {
                    TextButton(onClick = onQuickAddTask) {
                        Text(text = "+ Task")
                    }
                }
            }
        }

        if (selectedEntries.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Text(
                        text = "No tasks or deadlines scheduled for $selectedDateLabel.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(items = selectedEntries, key = { it.key }) { entry ->
                when (entry) {
                    is TimelineEntry.TaskItem -> MilestoneItemCard(
                        milestone = entry.milestone,
                        applicationName = entry.application.serviceName,
                        onToggleCompleted = {
                            onToggleMilestoneCompleted(entry.application.id, entry.milestone.id)
                        },
                        onClick = {
                            onTaskClick(entry.application.id, entry.milestone.id)
                        }
                    )
                    is TimelineEntry.DeadlineItem -> DeadlineItemCard(
                        applicationName = entry.application.serviceName,
                        department = entry.application.department,
                        deadlineLabel = entry.deadlineLabel,
                        onClick = { onApplicationClick(entry.application.id) }
                    )
                }
            }
        }

        if (undatedEntries.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Undated / TBD (${undatedEntries.size})",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            items(items = undatedEntries, key = { "undated-${it.key}" }) { entry ->
                when (entry) {
                    is TimelineEntry.TaskItem -> MilestoneItemCard(
                        milestone = entry.milestone,
                        applicationName = entry.application.serviceName,
                        onToggleCompleted = {
                            onToggleMilestoneCompleted(entry.application.id, entry.milestone.id)
                        },
                        onClick = {
                            onTaskClick(entry.application.id, entry.milestone.id)
                        }
                    )
                    is TimelineEntry.DeadlineItem -> DeadlineItemCard(
                        applicationName = entry.application.serviceName,
                        department = entry.application.department,
                        deadlineLabel = entry.deadlineLabel,
                        onClick = { onApplicationClick(entry.application.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun LegendDot(
    color: Color,
    label: String
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.padding(horizontal = 3.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
