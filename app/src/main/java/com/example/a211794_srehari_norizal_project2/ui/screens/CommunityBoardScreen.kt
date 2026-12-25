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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.a211794_srehari_norizal_project2.data.cloud.FirestoreRepository
import com.example.a211794_srehari_norizal_project2.ui.components.SectionHeader
import com.example.a211794_srehari_norizal_project2.ui.components.StatusPill
import com.example.a211794_srehari_norizal_project2.ui.components.acousticTextFieldColors
import com.example.a211794_srehari_norizal_project2.ui.components.riskColor
import com.example.a211794_srehari_norizal_project2.ui.theme.AlertRed
import com.example.a211794_srehari_norizal_project2.ui.theme.CyanTertiaryDark
import com.example.a211794_srehari_norizal_project2.ui.theme.MintPrimaryDark
import com.example.a211794_srehari_norizal_project2.ui.theme.SurfaceVariantDark
import com.example.a211794_srehari_norizal_project2.ui.viewmodel.CloudUiState

@Composable
fun CommunityBoardScreen(
    cloudState: CloudUiState,
    onReconnect: () -> Unit,
    onPublish: (
        author: String,
        title: String,
        eqPreset: String,
        estimatedDb: Int,
        durationMins: Int,
        note: String,
        onDone: () -> Unit
    ) -> Unit,
    onCheer: (String) -> Unit,
    onDeletePost: (String) -> Unit
) {
    var author by remember { mutableStateOf("Sre Hari (A211794)") }
    var title by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("Keeping playback safe under 80 dB today!") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Card(
            shape = MaterialTheme.shapes.medium,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MintPrimaryDark.copy(alpha = 0.35f))
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SectionHeader(
                        title = "Firestore: ${FirestoreRepository.COLLECTION_NAME}",
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onReconnect) {
                        Icon(
                            Icons.Rounded.Refresh,
                            contentDescription = "Reconnect Firestore",
                            tint = MintPrimaryDark
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = author,
                        onValueChange = { author = it },
                        label = { Text("Author") },
                        singleLine = true,
                        colors = acousticTextFieldColors(),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Track / Pledge") },
                        placeholder = { Text("Safe Study Mix") },
                        singleLine = true,
                        colors = acousticTextFieldColors(),
                        modifier = Modifier.weight(1.2f)
                    )
                }
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Safe-Listening Message") },
                    singleLine = true,
                    colors = acousticTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = {
                        onPublish(author, title, "AutoEQ Safe", 76, 45, note) {
                            title = ""
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Post Safe-Listening Pledge to Firestore")
                }
            }
        }

        SectionHeader(
            title = "Live Community Feed",
            trailing = cloudState.statusMessage ?: ""
        )

        when {
            cloudState.isConnecting -> {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator()
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("Connecting to Firebase Firestore...")
                }
            }

            cloudState.errorMessage != null -> {
                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, AlertRed.copy(alpha = 0.5f))
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        StatusPill(label = "FIRESTORE NOTICE", color = AlertRed)
                        Text(
                            text = cloudState.errorMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            cloudState.sessions.isEmpty() -> {
                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, SurfaceVariantDark),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "No cloud posts yet. Publish a safe-listening pledge above or share a Room session!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }

            else -> {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(cloudState.sessions, key = { it.docId }) { post ->
                        Card(
                            shape = MaterialTheme.shapes.medium,
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surface
                            ),
                            border = BorderStroke(1.dp, SurfaceVariantDark)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = post.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        modifier = Modifier.weight(1f)
                                    )
                                    StatusPill(
                                        label = "${post.estimatedDb} dB",
                                        color = if (post.estimatedDb > 85)
                                            riskColor("DANGER") else MintPrimaryDark
                                    )
                                }
                                Text(
                                    text = "${post.author} • ${post.eqPreset} • ${post.durationMins} min • Motion ${post.motionRiskLevel}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CyanTertiaryDark
                                )
                                if (post.note.isNotBlank()) {
                                    Text(
                                        text = post.note,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    TextButton(onClick = { onCheer(post.docId) }) {
                                        Icon(
                                            Icons.Rounded.Favorite,
                                            contentDescription = "Cheer",
                                            tint = MintPrimaryDark
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("${post.likes} Cheers")
                                    }
                                    IconButton(onClick = { onDeletePost(post.docId) }) {
                                        Icon(
                                            Icons.Rounded.Delete,
                                            contentDescription = "Delete post",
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
    }
}
