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
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.a211794_srehari_norizal_project2.data.local.AcousticSessionEntity
import com.example.a211794_srehari_norizal_project2.ui.components.SectionHeader
import com.example.a211794_srehari_norizal_project2.ui.components.StatusPill
import com.example.a211794_srehari_norizal_project2.ui.components.acousticTextFieldColors
import com.example.a211794_srehari_norizal_project2.ui.components.riskColor
import com.example.a211794_srehari_norizal_project2.ui.theme.AlertRed
import com.example.a211794_srehari_norizal_project2.ui.theme.MintPrimaryDark
import com.example.a211794_srehari_norizal_project2.ui.theme.SurfaceVariantDark

@Composable
fun SessionDetailScreen(
    session: AcousticSessionEntity?,
    onUpdate: (
        session: AcousticSessionEntity,
        title: String,
        eqPreset: String,
        outputDevice: String,
        durationMins: Int,
        estimatedDb: Int
    ) -> Unit,
    onPushToCloud: (AcousticSessionEntity, String) -> Unit,
    onDelete: (AcousticSessionEntity) -> Unit
) {
    if (session == null) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Session not found in Room SQLite.",
                style = MaterialTheme.typography.titleMedium
            )
        }
        return
    }

    var title by remember(session.id) { mutableStateOf(session.title) }
    var eqPreset by remember(session.id) { mutableStateOf(session.eqPreset) }
    var outputDevice by remember(session.id) { mutableStateOf(session.outputDevice) }
    var durationInput by remember(session.id) { mutableStateOf(session.durationMins.toString()) }
    var dbInput by remember(session.id) { mutableStateOf(session.estimatedDb.toString()) }
    var shareNote by remember(session.id) { mutableStateOf("Logged safely via Acoustic Wellness Project 2") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatusPill(label = "SQLite ID #${session.id}", color = MintPrimaryDark)
            StatusPill(
                label = "Motion: ${session.motionRiskLevel}",
                color = riskColor(session.motionRiskLevel)
            )
            StatusPill(
                label = if (session.syncedToCloud) "SYNCED" else "LOCAL ONLY",
                color = if (session.syncedToCloud) MintPrimaryDark else riskColor("CAUTION")
            )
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
                SectionHeader(title = "Edit Room Record")
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Session Title") },
                    colors = acousticTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = eqPreset,
                    onValueChange = { eqPreset = it },
                    label = { Text("EQ Preset") },
                    colors = acousticTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = outputDevice,
                    onValueChange = { outputDevice = it },
                    label = { Text("Output Device") },
                    colors = acousticTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = durationInput,
                        onValueChange = { value -> durationInput = value.filter { it.isDigit() } },
                        label = { Text("Duration (min)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = acousticTextFieldColors(),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = dbInput,
                        onValueChange = { value -> dbInput = value.filter { it.isDigit() } },
                        label = { Text("Est. dB") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = acousticTextFieldColors(),
                        modifier = Modifier.weight(1f)
                    )
                }
                Button(
                    onClick = {
                        onUpdate(
                            session,
                            title,
                            eqPreset,
                            outputDevice,
                            durationInput.toIntOrNull() ?: session.durationMins,
                            dbInput.toIntOrNull() ?: session.estimatedDb
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.Edit, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Update Record in Room")
                }
            }
        }

        Card(
            shape = MaterialTheme.shapes.medium,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MintPrimaryDark.copy(alpha = 0.35f))
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SectionHeader(title = "Sync to Firebase Firestore")
                OutlinedTextField(
                    value = shareNote,
                    onValueChange = { shareNote = it },
                    label = { Text("Note for Community Board") },
                    colors = acousticTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = { onPushToCloud(session, shareNote) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.CloudUpload, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Push Session to Community Cloud")
                }
            }
        }

        OutlinedButton(
            onClick = { onDelete(session) },
            colors = ButtonDefaults.outlinedButtonColors(contentColor = AlertRed),
            border = BorderStroke(1.dp, AlertRed.copy(alpha = 0.6f)),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Icon(Icons.Rounded.Delete, contentDescription = null)
            Spacer(modifier = Modifier.width(6.dp))
            Text("Delete from Room SQLite")
        }
    }
}
