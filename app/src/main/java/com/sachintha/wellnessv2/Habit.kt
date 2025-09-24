package com.sachintha.wellnessv2

data class Habit(
    val id: Long,
    var name: String,
    var isCompleted: Boolean = false
)