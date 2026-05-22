package com.app.testwizardfinal.screens.register

import com.app.testwizardfinal.app.CustomApp
import com.app.testwizardfinal.data.User
import java.util.regex.Pattern

class RegisterModel(private val app: CustomApp) : RegisterContract.Model {

    override fun saveUser(username: String, password: String): Boolean {
        if (username.isEmpty() || password.isEmpty()) {
            return false
        }

        val newUser = User(username, password)
        app.setUser(newUser)

        // Also save to SharedPreferences for persistence
        val sharedPref = app.getSharedPreferences("MyAppPrefs", android.content.Context.MODE_PRIVATE)
        val editor = sharedPref.edit()
        editor.putString("registered_username", username)
        editor.putString("registered_password", password)
        editor.apply()

        return true
    }

    override fun isUsernameTaken(username: String): Boolean {
        val currentUser = app.getUser()
        return currentUser.username.equals(username, ignoreCase = true)
    }

    override fun validateUsername(username: String): RegisterContract.ValidationResult {
        when {
            username.isEmpty() -> {
                return RegisterContract.ValidationResult(false, "Username is required")
            }
            username.length < 3 -> {
                return RegisterContract.ValidationResult(false, "Username must be at least 3 characters")
            }
            username.length > 20 -> {
                return RegisterContract.ValidationResult(false, "Username must be less than 20 characters")
            }
            username.contains(" ") -> {
                return RegisterContract.ValidationResult(false, "Username cannot contain spaces")
            }
            !Pattern.matches("^[a-zA-Z0-9_]+$", username) -> {
                return RegisterContract.ValidationResult(false, "Username can only contain letters, numbers, and underscores")
            }
            isUsernameTaken(username) -> {
                return RegisterContract.ValidationResult(false, "Username already exists")
            }
            else -> {
                return RegisterContract.ValidationResult(true)
            }
        }
    }

    override fun validatePassword(password: String): RegisterContract.ValidationResult {
        when {
            password.isEmpty() -> {
                return RegisterContract.ValidationResult(false, "Password is required")
            }
            password.length < 4 -> {
                return RegisterContract.ValidationResult(false, "Password must be at least 4 characters")
            }
            password.length > 50 -> {
                return RegisterContract.ValidationResult(false, "Password must be less than 50 characters")
            }
            password.contains(" ") -> {
                return RegisterContract.ValidationResult(false, "Password cannot contain spaces")
            }
            else -> {
                return RegisterContract.ValidationResult(true)
            }
        }
    }
}