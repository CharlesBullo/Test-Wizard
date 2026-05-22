package com.app.testwizardfinal.data

data class User(
    val username: String,
    val password: String,
    val createdAt: Long = System.currentTimeMillis()
)