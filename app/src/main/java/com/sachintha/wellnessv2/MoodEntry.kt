package com.sachintha.wellnessv2

import java.util.Date

data class MoodEntry(
    val id: Long,
    val emoji: String,      // We'll store the emoji character itself (e.g., "😊")
    val timestamp: Long,    // We'll store the time as a Long for easy sorting
    val note: String? = null // Optional note
)