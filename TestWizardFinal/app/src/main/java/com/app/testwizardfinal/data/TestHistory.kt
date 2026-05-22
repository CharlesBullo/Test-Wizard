package com.app.testwizardfinal.data

data class TestHistory(
    val totalTestsTaken: Int,
    val averageScore: Int,
    val highestScore: Int,
    val lowestScore: Int,
    val recentTests: List<TestResult>
)