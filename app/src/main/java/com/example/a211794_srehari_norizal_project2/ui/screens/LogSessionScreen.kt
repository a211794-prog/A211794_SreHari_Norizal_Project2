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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.a211794_srehari_norizal_project2.sensor.MotionReading
import com.example.a211794_srehari_norizal_project2.ui.components.SectionHeader
import com.example.a211794_srehari_norizal_project2.ui.components.StatusPill
import com.example.a211794_srehari_norizal_project2.ui.components.acousticTextFieldColors
import com.example.a211794_srehari_norizal_project2.ui.components.riskColor
import com.example.a211794_srehari_norizal_project2.ui.theme.SurfaceVariantDark

@Composable
fun LogSessionScreen(
    motionReading: MotionReading,
    onSave: (
        title: String,
        eqPreset: String,
        outputDevice: String,
        durationMins: Int,
        estimatedDb: Int,
        shareToCloud: Boolean,
        note: String
    ) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var eqPreset by remember { mutableStateOf("Crinacle 711 AutoEQ") }
    var outputDevice by remember { mutableStateOf("Simgot EW200 + KA11") }
    var durationInput by remember { mutableStateOf("45") }
    var estimatedDbSlider by remember { mutableFloatStateOf(78f) }
    var shareToCloud by remember { mutableStateOf(false) }
    var cloudNote by remember { mutableStateOf("Keeping listening volume under 85 dB.") }

    val quickPresets = listOf("Crinacle 711 AutoEQ", "Warm Balanced", "Flat Reference")
    val dbValue = estimatedDbSlider.toInt()
    val dbRisk = when {
        dbValue > 85 -> "DANGER"
        dbValue >= 80 -> "CAUTION"
        else -> "SAFE"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Card(
            shape = MaterialTheme.shapes.medium,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, SurfaceVariantDark)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SectionHeader(title = "New Room Entry", modifier = Modifier.weight(1f))
                    StatusPill(
                        label = "Motion: ${motionReading.riskLevel}",
                        color = riskColor(motionReading.riskLevel)
                    )
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Session Title / Track Focus") },
                    placeholder = { Text("e.g., Powerhouse Study FLAC") },
                    singleLine = true,
                    colors = acousticTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    quickPresets.forEach { preset ->
                        FilterChip(
                            selected = eqPreset == preset,
                            onClick = { eqPreset = preset },
                            label = { Text(preset.split(" ").first()) }
                        )
                    }
                }

                OutlinedTextField(
                    value = eqPreset,
                    onValueChange = { eqPreset = it },
                    label = { Text("EQ Preset") },
                    singleLine = true,
                    colors = acousticTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = outputDevice,
                        onValueChange = { outputDevice = it },
                        label = { Text("Output Gear") },
                        singleLine = true,
                        colors = acousticTextFieldColors(),
                        modifier = Modifier.weight(1.6f)
                    )
                    OutlinedTextField(
                        value = durationInput,
                        onValueChange = { value -> durationInput = value.filter { it.isDigit() } },
                        label = { Text("Mins") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = acousticTextFieldColors(),
                        modifier = Modifier.weight(1f)
                    )
                }

                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Estimated Volume: $dbValue dB",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        StatusPill(label = dbRisk, color = riskColor(dbRisk))
                    }
                    Slider(
                        value = estimatedDbSlider,
                        onValueChange = { estimatedDbSlider = it },
                        valueRange = 55f..105f
                    )
                    Text(
                        text = if (dbValue > 85)
                            "Warning: Above WHO 85 dB safe threshold."
                        else
                            "Safe listening estimate below 85 dB.",
                        style = MaterialTheme.typography.bodySmall,
                        color = riskColor(dbRisk)
                    )
                }
            }
        }

        Card(
            shape = MaterialTheme.shapes.medium,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, SurfaceVariantDark)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Share to Firebase Community",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "Also posts this session to Firestore 'community_sessions'",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = shareToCloud,
                        onCheckedChange = { shareToCloud = it }
                    )
                }
                if (shareToCloud) {
                    OutlinedTextField(
                        value = cloudNote,
                        onValueChange = { cloudNote = it },
                        label = { Text("Community Safe-Listening Note") },
                        colors = acousticTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        Button(
            onClick = {
                val mins = durationInput.toIntOrNull() ?: 30
                onSave(title, eqPreset, outputDevice, mins, dbValue, shareToCloud, cloudNote)
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Icon(Icons.Rounded.Save, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(if (shareToCloud) "Save to Room & Push to Cloud" else "Save Session to Room Database")
        }
    }
}
