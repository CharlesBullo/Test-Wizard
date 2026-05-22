package com.app.testwizardfinal.screens.register

class RegisterPresenter(
    private val view: RegisterContract.View,
    private val model: RegisterContract.Model
) : RegisterContract.Presenter {

    override fun registerUser(username: String, password: String, confirmPassword: String) {
        // Clear previous errors
        view.clearFieldErrors()

        // Validate username
        val usernameValidation = model.validateUsername(username)
        if (!usernameValidation.isValid) {
            view.showFieldError("username", usernameValidation.errorMessage ?: "Invalid username")
            view.showMessage(usernameValidation.errorMessage ?: "Invalid username", false)
            return
        }

        // Validate password
        val passwordValidation = model.validatePassword(password)
        if (!passwordValidation.isValid) {
            view.showFieldError("password", passwordValidation.errorMessage ?: "Invalid password")
            view.showMessage(passwordValidation.errorMessage ?: "Invalid password", false)
            return
        }

        // Validate confirm password
        if (confirmPassword.isEmpty()) {
            view.showFieldError("confirm", "Please confirm your password")
            view.showMessage("Please confirm your password", false)
            return
        }

        if (password != confirmPassword) {
            view.showFieldError("confirm", "Passwords do not match")
            view.showMessage("Passwords do not match", false)
            return
        }

        // Show loading state
        view.showLoading(true)

        // Simulate network/database delay (optional - remove if not needed)
        android.os.Handler().postDelayed({
            // Register the user
            val success = model.saveUser(username, password)
            view.showLoading(false)

            if (success) {
                view.showMessage("Registration Successful! Please login", true)
                view.navigateToLogin()
            } else {
                view.showMessage("Registration Failed. Please try again", false)
            }
        }, 500) // 500ms delay for better UX - remove if you don't want this
    }
}