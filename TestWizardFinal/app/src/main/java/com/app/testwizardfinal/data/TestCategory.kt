package com.app.testwizardfinal.data

data class TestCategory(
    val id: Int,
    val name: String,
    val description: String,
    val icon: String,
    val questionCount: Int,
    val timeLimit: Int, // in minutes
    val difficulty: String // Easy, Medium, Hard
)