package com.sachintha.wellnessv2

import java.util.Date

data class MoodEntry(
    val id: Long,
    val emoji: String,
    val timestamp: Long,
    val note: String? = null
)