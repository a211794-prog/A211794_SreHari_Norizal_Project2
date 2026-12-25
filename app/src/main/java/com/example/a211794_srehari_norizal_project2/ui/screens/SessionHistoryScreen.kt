package com.example.a211794_srehari_norizal_project2.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.a211794_srehari_norizal_project2.data.local.AcousticSessionEntity
import com.example.a211794_srehari_norizal_project2.ui.components.SectionHeader
import com.example.a211794_srehari_norizal_project2.ui.components.StatusPill
import com.example.a211794_srehari_norizal_project2.ui.components.riskColor
import com.example.a211794_srehari_norizal_project2.ui.theme.AlertRed
import com.example.a211794_srehari_norizal_project2.ui.theme.CyanTertiaryDark
import com.example.a211794_srehari_norizal_project2.ui.theme.MintPrimaryDark
import com.example.a211794_srehari_norizal_project2.ui.theme.SurfaceVariantDark

@Composable
fun SessionHistoryScreen(
    sessions: List<AcousticSessionEntity>,
    onToggleComplete: (AcousticSessionEntity) -> Unit,
    onDelete: (AcousticSessionEntity) -> Unit,
    onOpenDetail: (Int) -> Unit,
    onAddNew: () -> Unit,
    onSeedSamples: () -> Unit
) {
    var filterMode by remember { mutableStateOf("ALL") }
    val filtered = when (filterMode) {
        "DONE" -> sessions.filter { it.isCompleted }
        "OPEN" -> sessions.filter { !it.isCompleted }
        else -> sessions
    }
    val totalMins = filtered.sumOf { it.durationMins }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SectionHeader(
            title = "Room SQLite Records (${filtered.size})",
            trailing = "Total: $totalMins mins"
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = filterMode == "ALL",
                onClick = { filterMode = "ALL" },
                label = { Text("All") }
            )
            FilterChip(
                selected = filterMode == "OPEN",
                onClick = { filterMode = "OPEN" },
                label = { Text("Active") }
            )
            FilterChip(
                selected = filterMode == "DONE",
                onClick = { filterMode = "DONE" },
                label = { Text("Completed") }
            )
        }

        if (filtered.isEmpty()) {
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, SurfaceVariantDark),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "No Room SQLite sessions match this view.",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "Add a listening session or load sample data for your demo.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(onClick = onAddNew) {
                            Icon(Icons.Rounded.Add, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Add Session")
                        }
                        OutlinedButton(onClick = onSeedSamples) {
                            Text("Seed 3 Samples")
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filtered, key = { it.id }) { session ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenDetail(session.id) },
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        border = BorderStroke(
                            1.dp,
                            if (session.isCompleted) MintPrimaryDark.copy(alpha = 0.45f)
                            else SurfaceVariantDark
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = session.isCompleted,
                                onCheckedChange = { onToggleComplete(session) }
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = session.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    textDecoration = if (session.isCompleted)
                                        TextDecoration.LineThrough else TextDecoration.None,
                                    color = if (session.isCompleted)
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    else MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "#${session.id} • ${session.eqPreset} • ${session.durationMins} min • ${session.estimatedDb} dB",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CyanTertiaryDark
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    StatusPill(
                                        label = "Motion: ${session.motionRiskLevel}",
                                        color = riskColor(session.motionRiskLevel)
                                    )
                                    if (session.syncedToCloud) {
                                        Icon(
                                            imageVector = Icons.Rounded.CloudDone,
                                            contentDescription = "Synced to Firestore",
                                            tint = MintPrimaryDark
                                        )
                                    }
                                }
                            }
                            IconButton(onClick = { onDelete(session) }) {
                                Icon(
                                    imageVector = Icons.Rounded.Delete,
                                    contentDescription = "Delete session",
                                    tint = AlertRed
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
