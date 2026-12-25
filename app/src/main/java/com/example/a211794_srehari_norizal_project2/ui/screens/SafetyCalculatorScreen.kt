package com.example.a211794_srehari_norizal_project2.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.a211794_srehari_norizal_project2.ui.components.MetricCard
import com.example.a211794_srehari_norizal_project2.ui.components.SectionHeader
import com.example.a211794_srehari_norizal_project2.ui.components.StatusPill
import com.example.a211794_srehari_norizal_project2.ui.components.riskColor
import com.example.a211794_srehari_norizal_project2.ui.theme.CyanTertiaryDark
import com.example.a211794_srehari_norizal_project2.ui.theme.SurfaceVariantDark
import com.example.a211794_srehari_norizal_project2.ui.viewmodel.SafetyCalcResult
import java.util.Locale

@Composable
fun SafetyCalculatorScreen(
    calcState: SafetyCalcResult,
    onUpdate: (volumeDb: Int, plannedMins: Int) -> Unit
) {
    val riskAccent = riskColor(calcState.riskLabel)
    val maxHoursText = if (calcState.maxSafeMins >= 960.0) {
        "16+ hrs"
    } else if (calcState.maxSafeMins >= 60.0) {
        String.format(Locale.US, "%.1f hrs", calcState.maxSafeMins / 60.0)
    } else {
        String.format(Locale.US, "%.0f min", calcState.maxSafeMins)
    }
    val doseFormatted = String.format(Locale.US, "%.1f%%", calcState.dailyDosePercent)
    val progress = (calcState.dailyDosePercent / 100.0).toFloat().coerceIn(0f, 1f)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Card(
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, riskAccent.copy(alpha = 0.4f))
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "WHO 3 dB Exchange Rate",
                        style = MaterialTheme.typography.titleSmall,
                        color = CyanTertiaryDark
                    )
                    StatusPill(label = calcState.riskLabel, color = riskAccent)
                }
                Text(
                    text = "Daily Noise Dose: $doseFormatted",
                    style = MaterialTheme.typography.headlineMedium,
                    color = riskAccent,
                    fontWeight = FontWeight.Bold
                )
                LinearProgressIndicator(
                    progress = { progress },
                    color = riskAccent,
                    trackColor = SurfaceVariantDark,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                )
                Text(
                    text = calcState.recommendation,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            MetricCard(
                label = "Max Safe Time",
                value = maxHoursText,
                accent = CyanTertiaryDark,
                subtitle = "at ${calcState.volumeDb} dB",
                modifier = Modifier.weight(1f)
            )
            MetricCard(
                label = "Planned",
                value = "${calcState.plannedMins} min",
                accent = riskAccent,
                subtitle = "per session",
                modifier = Modifier.weight(1f)
            )
        }

        Card(
            shape = MaterialTheme.shapes.medium,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, SurfaceVariantDark)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Column {
                    Text(
                        text = "Listening Level: ${calcState.volumeDb} dB SPL",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Slider(
                        value = calcState.volumeDb.toFloat(),
                        onValueChange = { onUpdate(it.toInt(), calcState.plannedMins) },
                        valueRange = 60f..110f
                    )
                }
                Column {
                    Text(
                        text = "Planned Duration: ${calcState.plannedMins} minutes",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Slider(
                        value = calcState.plannedMins.toFloat(),
                        onValueChange = { onUpdate(calcState.volumeDb, it.toInt()) },
                        valueRange = 5f..480f
                    )
                }
            }
        }

        SectionHeader(title = "Reference Safe Exposure Table")
        Card(
            shape = MaterialTheme.shapes.medium,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, SurfaceVariantDark)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                RefRow("85 dB", "8 hours / day (WHO reference)")
                RefRow("88 dB", "4 hours / day")
                RefRow("91 dB", "2 hours / day")
                RefRow("94 dB", "1 hour / day")
                RefRow("100 dB", "15 minutes / day")
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
    }
}

@Composable
private fun RefRow(db: String, limit: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = db,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = limit,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
