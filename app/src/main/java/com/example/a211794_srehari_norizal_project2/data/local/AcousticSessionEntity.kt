package com.example.a211794_srehari_norizal_project2.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "acoustic_sessions")
data class AcousticSessionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    val eqPreset: String,
    val outputDevice: String = "Simgot EW200",
    val durationMins: Int,
    val estimatedDb: Int = 78,
    val motionRiskLevel: String = "LOW",
    val isCompleted: Boolean = false,
    val syncedToCloud: Boolean = false,
    val createdAtMillis: Long = System.currentTimeMillis()
)
