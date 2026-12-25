package com.example.a211794_srehari_norizal_project2.data.cloud

data class CommunitySession(
    val docId: String = "",
    val author: String = "",
    val title: String = "",
    val eqPreset: String = "",
    val outputDevice: String = "",
    val durationMins: Int = 0,
    val estimatedDb: Int = 78,
    val motionRiskLevel: String = "LOW",
    val note: String = "",
    val likes: Int = 0,
    val timestampMillis: Long = 0L
)
