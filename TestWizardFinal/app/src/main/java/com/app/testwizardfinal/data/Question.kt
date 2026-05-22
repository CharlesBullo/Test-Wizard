package com.app.testwizardfinal.data

data class Question(
    val id: Int,
    val text: String,
    val options: List<String>,
    val correctAnswer: Int, // index of correct option (0-based)
    val explanation: String
)