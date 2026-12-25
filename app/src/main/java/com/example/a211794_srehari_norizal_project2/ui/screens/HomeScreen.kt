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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddCircle
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Sensors
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.a211794_srehari_norizal_project2.data.local.AcousticSessionEntity
import com.example.a211794_srehari_norizal_project2.sensor.MotionReading
import com.example.a211794_srehari_norizal_project2.ui.components.MetricCard
import com.example.a211794_srehari_norizal_project2.ui.components.PillarStatusRow
import com.example.a211794_srehari_norizal_project2.ui.components.SectionHeader
import com.example.a211794_srehari_norizal_project2.ui.components.StatusPill
import com.example.a211794_srehari_norizal_project2.ui.components.riskColor
import com.example.a211794_srehari_norizal_project2.ui.theme.CyanTertiaryDark
import com.example.a211794_srehari_norizal_project2.ui.theme.MintPrimaryDark
import com.example.a211794_srehari_norizal_project2.ui.theme.SurfaceVariantDark
import com.example.a211794_srehari_norizal_project2.ui.viewmodel.CloudUiState
import com.example.a211794_srehari_norizal_project2.ui.viewmodel.WeatherUiState

@Composable
fun HomeScreen(
    sessions: List<AcousticSessionEntity>,
    motionReading: MotionReading,
    weatherState: WeatherUiState,
    cloudState: CloudUiState,
    onNavigateLog: () -> Unit,
    onNavigateCalculator: () -> Unit,
    onNavigateHistory: () -> Unit,
    onNavigateSensor: () -> Unit,
    onNavigateApi: () -> Unit,
    onNavigateCloud: () -> Unit,
    onSeedSamples: () -> Unit
) {
    val totalMinutes = sessions.sumOf { it.durationMins }
    val avgDb = if (sessions.isNotEmpty()) sessions.map { it.estimatedDb }.average().toInt() else 0
    val safeSharePercent = if (sessions.isNotEmpty()) {
        (sessions.count { it.estimatedDb <= 85 } * 100) / sessions.size
    } else 100

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // SDG 3 Hero Card
        Card(
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MintPrimaryDark.copy(alpha = 0.35f))
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusPill(label = "SDG 3: GOOD HEALTH", color = MintPrimaryDark)
                    Icon(
                        imageVector = Icons.Rounded.Headphones,
                        contentDescription = "Audio wellness icon",
                        tint = MintPrimaryDark
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Hi-Res Acoustic Wellness Player",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Preventing noise-induced hearing loss (>85 dB) using Room SQLite, live weather API acoustics, motion sensing, and Firebase community pledges.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 6.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = onNavigateLog,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            Icons.Rounded.AddCircle,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Log Session")
                    }
                    OutlinedButton(
                        onClick = onNavigateCalculator,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            Icons.Rounded.Calculate,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("85 dB Calc")
                    }
                }
            }
        }

        // Key Local Summary Metrics
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            MetricCard(
                label = "Room Logs",
                value = "${sessions.size}",
                subtitle = "$totalMinutes min total",
                modifier = Modifier.weight(1f)
            )
            MetricCard(
                label = "Avg Level",
                value = if (sessions.isEmpty()) "--" else "$avgDb dB",
                accent = if (avgDb > 85) riskColor("HIGH") else CyanTertiaryDark,
                subtitle = "$safeSharePercent% safe (<=85)",
                modifier = Modifier.weight(1f)
            )
        }

        // Live 4-Pillar Status Board
        SectionHeader(title = "4 Technical Pillars Status", trailing = "A211794")
        Card(
            shape = MaterialTheme.shapes.medium,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, SurfaceVariantDark)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                PillarStatusRow(
                    title = "1. Room SQLite (Offline)",
                    detail = "${sessions.size} local acoustic sessions stored",
                    badge = "LOCAL",
                    badgeColor = MintPrimaryDark,
                    modifier = Modifier.clickable { onNavigateHistory() }
                )
                HorizontalDivider(color = SurfaceVariantDark)
                PillarStatusRow(
                    title = "2. Accelerometer Sensor",
                    detail = motionReading.statusLabel,
                    badge = motionReading.riskLevel,
                    badgeColor = riskColor(motionReading.riskLevel),
                    modifier = Modifier.clickable { onNavigateSensor() }
                )
                HorizontalDivider(color = SurfaceVariantDark)
                val weatherDetail = weatherState.response?.let {
                    "${weatherState.selectedLocation.label} • ${it.current.temperatureCelsius}°C • Wind ${it.current.windSpeedKmh} km/h"
                } ?: weatherState.errorMessage ?: "Fetching Open-Meteo..."
                val weatherBadge = weatherState.guidance?.level ?: if (weatherState.isLoading) "LOAD" else "ERR"
                PillarStatusRow(
                    title = "3. Open-Meteo REST API",
                    detail = weatherDetail,
                    badge = weatherBadge,
                    badgeColor = if (weatherState.guidance != null) riskColor(weatherBadge) else CyanTertiaryDark,
                    modifier = Modifier.clickable { onNavigateApi() }
                )
                HorizontalDivider(color = SurfaceVariantDark)
                val cloudDetail = cloudState.errorMessage
                    ?: "${cloudState.sessions.size} shared community pledges synced"
                val cloudBadge = when {
                    cloudState.errorMessage != null -> "CHECK"
                    cloudState.isConnecting -> "SYNC"
                    else -> "LIVE"
                }
                PillarStatusRow(
                    title = "4. Firebase Firestore",
                    detail = cloudDetail,
                    badge = cloudBadge,
                    badgeColor = if (cloudState.errorMessage != null) riskColor("CAUTION") else MintPrimaryDark,
                    modifier = Modifier.clickable { onNavigateCloud() }
                )
            }
        }

        // Quick Navigation Grid
        SectionHeader(title = "Explore Screens (8 Total)")
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            QuickNavCard(
                title = "Room History",
                subtitle = "Edit & inspect SQLite",
                icon = Icons.Rounded.History,
                accent = MintPrimaryDark,
                onClick = onNavigateHistory,
                modifier = Modifier.weight(1f)
            )
            QuickNavCard(
                title = "Motion Sensor",
                subtitle = "Live X/Y/Z risk",
                icon = Icons.Rounded.Sensors,
                accent = riskColor(motionReading.riskLevel),
                onClick = onNavigateSensor,
                modifier = Modifier.weight(1f)
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            QuickNavCard(
                title = "Ambient API",
                subtitle = "Open-Meteo Retrofit",
                icon = Icons.Rounded.Cloud,
                accent = CyanTertiaryDark,
                onClick = onNavigateApi,
                modifier = Modifier.weight(1f)
            )
            QuickNavCard(
                title = "Cloud Board",
                subtitle = "Firebase Firestore",
                icon = Icons.Rounded.Groups,
                accent = MintPrimaryDark,
                onClick = onNavigateCloud,
                modifier = Modifier.weight(1f)
            )
        }

        if (sessions.isEmpty()) {
            OutlinedButton(
                onClick = onSeedSamples,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Load 3 Demo Sessions into Room SQLite")
            }
        }
    }
}

@Composable
private fun QuickNavCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.clickable { onClick() },
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, SurfaceVariantDark)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = accent,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
