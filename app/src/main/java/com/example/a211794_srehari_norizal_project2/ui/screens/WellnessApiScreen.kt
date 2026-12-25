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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.a211794_srehari_norizal_project2.data.remote.AcousticLocationPreset
import com.example.a211794_srehari_norizal_project2.data.remote.AcousticLocationPresets
import com.example.a211794_srehari_norizal_project2.ui.components.MetricCard
import com.example.a211794_srehari_norizal_project2.ui.components.SectionHeader
import com.example.a211794_srehari_norizal_project2.ui.components.StatusPill
import com.example.a211794_srehari_norizal_project2.ui.components.riskColor
import com.example.a211794_srehari_norizal_project2.ui.theme.AlertRed
import com.example.a211794_srehari_norizal_project2.ui.theme.CyanTertiaryDark
import com.example.a211794_srehari_norizal_project2.ui.theme.SurfaceVariantDark
import com.example.a211794_srehari_norizal_project2.ui.viewmodel.WeatherUiState

@Composable
fun WellnessApiScreen(
    weatherState: WeatherUiState,
    onSelectLocation: (AcousticLocationPreset) -> Unit,
    onRefresh: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        SectionHeader(title = "Select Monitoring Location", trailing = "Open-Meteo API")
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AcousticLocationPresets.ALL.forEach { preset ->
                FilterChip(
                    selected = weatherState.selectedLocation == preset,
                    onClick = { onSelectLocation(preset) },
                    label = { Text(preset.label.split(" ").first()) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.LocationOn,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                )
            }
        }

        when {
            weatherState.isLoading -> {
                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CircularProgressIndicator()
                        Text("Fetching live JSON via Retrofit...")
                    }
                }
            }

            weatherState.errorMessage != null -> {
                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, AlertRed.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StatusPill(label = "API ERROR", color = AlertRed)
                        Text(
                            text = weatherState.errorMessage,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            weatherState.response != null && weatherState.guidance != null -> {
                val current = weatherState.response.current
                val guidance = weatherState.guidance
                val accent = riskColor(guidance.level)

                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.45f))
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${weatherState.selectedLocation.label}, ${weatherState.selectedLocation.area}",
                                style = MaterialTheme.typography.titleMedium
                            )
                            StatusPill(label = "NOISE: ${guidance.level}", color = accent)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Air,
                                contentDescription = null,
                                tint = accent
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = guidance.conditionLabel,
                                style = MaterialTheme.typography.headlineMedium,
                                color = accent,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = guidance.advice,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Updated: ${current.time} (${weatherState.response.timezone})",
                            style = MaterialTheme.typography.labelSmall,
                            color = CyanTertiaryDark
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricCard(
                        label = "Temperature",
                        value = "${current.temperatureCelsius}°C",
                        accent = CyanTertiaryDark,
                        modifier = Modifier.weight(1f)
                    )
                    MetricCard(
                        label = "Wind Speed",
                        value = "${current.windSpeedKmh} km/h",
                        accent = accent,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricCard(
                        label = "Humidity",
                        value = "${current.humidityPercent}%",
                        accent = CyanTertiaryDark,
                        modifier = Modifier.weight(1f)
                    )
                    MetricCard(
                        label = "Rain",
                        value = "${current.rain} mm",
                        accent = if (current.rain > 0) riskColor("CAUTION") else CyanTertiaryDark,
                        modifier = Modifier.weight(1f)
                    )
                }

                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, SurfaceVariantDark)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Estimated Outdoor Ambient Noise",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "~${guidance.estimatedAmbientDb} dB SPL",
                                style = MaterialTheme.typography.titleMedium,
                                color = accent
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "Suggested Volume Cap",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "<= ${guidance.recommendedMaxVolumeDb} dB",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }

        Button(
            onClick = onRefresh,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) {
            Icon(Icons.Rounded.Refresh, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Refresh Live Data from Open-Meteo")
        }
    }
}
