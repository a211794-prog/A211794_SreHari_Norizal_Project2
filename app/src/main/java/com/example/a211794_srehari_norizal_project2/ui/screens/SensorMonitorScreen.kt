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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Sensors
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.a211794_srehari_norizal_project2.sensor.MotionReading
import com.example.a211794_srehari_norizal_project2.sensor.MotionSensorManager
import com.example.a211794_srehari_norizal_project2.ui.components.MetricCard
import com.example.a211794_srehari_norizal_project2.ui.components.SectionHeader
import com.example.a211794_srehari_norizal_project2.ui.components.StatusPill
import com.example.a211794_srehari_norizal_project2.ui.components.riskColor
import com.example.a211794_srehari_norizal_project2.ui.theme.CyanTertiaryDark
import com.example.a211794_srehari_norizal_project2.ui.theme.SurfaceVariantDark
import java.util.Locale

@Composable
fun SensorMonitorScreen(
    reading: MotionReading,
    onStartSensor: () -> Unit,
    onStopSensor: () -> Unit,
    onLogSnapshot: () -> Unit
) {
    // Lifecycle-safe sensor registration: active only while screen is visible
    DisposableEffect(Unit) {
        onStartSensor()
        onDispose {
            onStopSensor()
        }
    }

    val accent = riskColor(reading.riskLevel)
    val deltaProgress = (reading.dynamicAcceleration / 6.0f).coerceIn(0f, 1f)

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
            border = BorderStroke(1.dp, accent.copy(alpha = 0.45f))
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
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Sensors,
                            contentDescription = "Accelerometer",
                            tint = accent
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "TYPE_ACCELEROMETER",
                            style = MaterialTheme.typography.titleSmall,
                            color = CyanTertiaryDark
                        )
                    }
                    StatusPill(label = "RISK: ${reading.riskLevel}", color = accent)
                }
                Text(
                    text = reading.statusLabel,
                    style = MaterialTheme.typography.headlineMedium,
                    color = accent,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = reading.recommendation,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                LinearProgressIndicator(
                    progress = { deltaProgress },
                    color = accent,
                    trackColor = SurfaceVariantDark,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                )
                Text(
                    text = "Dynamic motion above gravity: ${String.format(Locale.US, "%.2f", reading.dynamicAcceleration)} m/s²",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        SectionHeader(
            title = "Live 3-Axis Telemetry",
            trailing = if (reading.isListening) "Streaming" else "Paused"
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            MetricCard(
                label = "X-Axis",
                value = String.format(Locale.US, "%.2f", reading.x),
                accent = CyanTertiaryDark,
                subtitle = "m/s²",
                modifier = Modifier.weight(1f)
            )
            MetricCard(
                label = "Y-Axis",
                value = String.format(Locale.US, "%.2f", reading.y),
                accent = CyanTertiaryDark,
                subtitle = "m/s²",
                modifier = Modifier.weight(1f)
            )
            MetricCard(
                label = "Z-Axis",
                value = String.format(Locale.US, "%.2f", reading.z),
                accent = CyanTertiaryDark,
                subtitle = "m/s²",
                modifier = Modifier.weight(1f)
            )
        }

        MetricCard(
            label = "Total Acceleration Magnitude (sqrt(x² + y² + z²))",
            value = "${String.format(Locale.US, "%.2f", reading.totalMagnitude)} m/s²",
            accent = accent,
            subtitle = "Baseline Earth gravity ≈ 9.81 m/s²",
            modifier = Modifier.fillMaxWidth()
        )

        Card(
            shape = MaterialTheme.shapes.medium,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, SurfaceVariantDark)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                SectionHeader(title = "Configured Thresholds")
                Text(
                    text = "• LOW (Stationary): < ${MotionSensorManager.MODERATE_MOTION_THRESHOLD} m/s²",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "• MODERATE (Walking): >= ${MotionSensorManager.MODERATE_MOTION_THRESHOLD} m/s²",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "• HIGH (Shake / Transit): >= ${MotionSensorManager.HIGH_MOTION_THRESHOLD} m/s²",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Button(
            onClick = onLogSnapshot,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) {
            Icon(Icons.Rounded.Save, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Save Sensor Check-In to Room SQLite")
        }
    }
}
