package com.app.testwizardfinal.screens.register

class RegisterContract {
    interface View {
        fun showMessage(message: String, isSuccess: Boolean = false)
        fun navigateToLogin()
        fun showFieldError(field: String, error: String)
        fun clearFieldErrors()
        fun showLoading(show: Boolean)
    }

    interface Presenter {
        fun registerUser(
            username: String,
            password: String,
            confirmPassword: String
        )
    }

    interface Model {
        fun saveUser(username: String, password: String): Boolean
        fun isUsernameTaken(username: String): Boolean
        fun validateUsername(username: String): ValidationResult
        fun validatePassword(password: String): ValidationResult
    }

    data class ValidationResult(
        val isValid: Boolean,
        val errorMessage: String? = null
    )
}