package com.example.applybudget.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.applybudget.domain.ApplicationGuidance
import com.example.applybudget.ui.components.GuidanceCard

@Composable
fun GuidanceScreen(
    onStartPlanning: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Prepare Before You Apply",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }
        item {
            Text(
                text = "Review these quick checklists before starting a public service application to avoid delays or surprise costs.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        items(items = ApplicationGuidance.items, key = { it.id }) { guide ->
            GuidanceCard(
                title = guide.title,
                summary = guide.summary,
                checklist = guide.checklist,
                initiallyExpanded = guide.id == "identity"
            )
        }
        item {
            Button(
                onClick = onStartPlanning,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = "Start Planning an Application")
            }
        }
    }
}
