package com.sachintha.wellnessv2

data class Habit(
    val id: Long,
    val name: String,
    var isCompleted: Boolean = false
)