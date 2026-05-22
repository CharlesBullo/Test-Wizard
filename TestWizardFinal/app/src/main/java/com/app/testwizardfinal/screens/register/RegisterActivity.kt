package com.app.testwizardfinal.screens.register

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.inputmethod.EditorInfo
import com.app.testwizardfinal.R
import com.app.testwizardfinal.app.CustomApp
import com.app.testwizardfinal.screens.login.LoginActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout

class RegisterActivity : Activity(), RegisterContract.View {
    lateinit var presenter: RegisterContract.Presenter
    lateinit var model: RegisterContract.Model

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        val app = application as CustomApp
        model = RegisterModel(app)
        presenter = RegisterPresenter(this, model)

        setupUI()
    }

    private fun setupUI() {
        val usernameInput = findViewById<TextInputEditText>(R.id.editUsername)
        val passwordInput = findViewById<TextInputEditText>(R.id.editPassword)
        val confirmInput = findViewById<TextInputEditText>(R.id.editConfirmPassword)
        val buttonSubmit = findViewById<MaterialButton>(R.id.buttonSubmit)
        val buttonReturn = findViewById<MaterialButton>(R.id.buttonReturn)

        // Clear errors when user starts typing
        usernameInput.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus) {
                findViewById<TextInputLayout>(R.id.usernameLayout).error = null
            }
        }

        passwordInput.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus) {
                findViewById<TextInputLayout>(R.id.passwordLayout).error = null
            }
        }

        confirmInput.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus) {
                findViewById<TextInputLayout>(R.id.confirmPasswordLayout).error = null
            }
        }

        buttonSubmit.setOnClickListener {
            presenter.registerUser(
                usernameInput.text.toString().trim(),
                passwordInput.text.toString().trim(),
                confirmInput.text.toString().trim()
            )
        }

        buttonReturn.setOnClickListener {
            finish()
        }

        // Press "Done" on keyboard to trigger registration
        confirmInput.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                buttonSubmit.performClick()
                true
            } else false
        }
    }

    override fun showMessage(message: String, isSuccess: Boolean) {
        android.widget.Toast.makeText(this, message, android.widget.Toast.LENGTH_SHORT).show()
    }

    override fun navigateToLogin() {
        startActivity(Intent(this, LoginActivity::class.java))
        finish()
    }

    override fun showFieldError(field: String, error: String) {
        val layout = when (field) {
            "username" -> findViewById<TextInputLayout>(R.id.usernameLayout)
            "password" -> findViewById<TextInputLayout>(R.id.passwordLayout)
            "confirm" -> findViewById<TextInputLayout>(R.id.confirmPasswordLayout)
            else -> null
        }
        layout?.error = error

        // Request focus on the field with error
        when (field) {
            "username" -> findViewById<TextInputEditText>(R.id.editUsername).requestFocus()
            "password" -> findViewById<TextInputEditText>(R.id.editPassword).requestFocus()
            "confirm" -> findViewById<TextInputEditText>(R.id.editConfirmPassword).requestFocus()
        }
    }

    override fun clearFieldErrors() {
        findViewById<TextInputLayout>(R.id.usernameLayout).error = null
        findViewById<TextInputLayout>(R.id.passwordLayout).error = null
        findViewById<TextInputLayout>(R.id.confirmPasswordLayout).error = null
    }

    override fun showLoading(show: Boolean) {
        val buttonSubmit = findViewById<MaterialButton>(R.id.buttonSubmit)
        buttonSubmit.isEnabled = !show
        buttonSubmit.text = if (show) "Creating Account..." else "Sign Up"

        // Disable return button while loading
        findViewById<MaterialButton>(R.id.buttonReturn).isEnabled = !show
    }
}