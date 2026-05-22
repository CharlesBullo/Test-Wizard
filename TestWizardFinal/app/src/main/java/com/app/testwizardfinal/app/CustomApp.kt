package com.app.testwizardfinal.app

import android.app.Application
import android.util.Log
import com.app.testwizardfinal.data.User

class CustomApp : Application() {
    // Default credentials: username: "admin", password: "admin123"
    private var user = User("admin", "admin123")

    override fun onCreate() {
        super.onCreate()
        Log.d("CustomApp", "Application initialized with default user: ${user.username}")
    }

    fun getUser(): User = user

    fun setUser(updatedUser: User) {
        user = updatedUser
        Log.d("CustomApp", "User updated to: ${user.username}")
    }
}