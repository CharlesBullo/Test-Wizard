package com.app.testwizardfinal.data

data class TestResult(
    val id: Long = System.currentTimeMillis(),
    val testName: String,
    val score: Int,
    val correctAnswers: Int,
    val totalQuestions: Int,
    val date: String,
    val timeSpent: Int,
    val answers: Map<Int, Int>? = null
)