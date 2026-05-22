package com.app.testwizardfinal.screens.login

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.TextView
import com.app.testwizardfinal.R
import com.app.testwizardfinal.app.CustomApp
import com.app.testwizardfinal.screens.dashboard.DashboardActivity
import com.app.testwizardfinal.screens.register.RegisterActivity
import com.app.testwizardfinal.utils.getEditTextValue
import com.app.testwizardfinal.utils.toast
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout

class LoginActivity : Activity(), LoginContract.View {
    lateinit var presenter: LoginPresenter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        val app: CustomApp = (application as CustomApp)
        val model = LoginModel(app)
        presenter = LoginPresenter(this, model)

        // Handle "Sign Up" separately
        findViewById<TextView>(R.id.registerLink).setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }

        val loginButton = findViewById<MaterialButton>(R.id.buttonLogin)
        val passwordInput = findViewById<TextInputEditText>(R.id.textPassword)

        loginButton.setOnClickListener {
            val username = getEditTextValue(R.id.textUsername)
            val password = getEditTextValue(R.id.textPassword)
            presenter.validateCredentials(username, password)
        }

        // Press "Done" on keyboard to trigger login
        passwordInput.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                loginButton.performClick()
                true
            } else false
        }
    }

    override fun showEmptyMessage() {
        toast("Fields cannot be empty!")
    }

    override fun showSuccessMessage() {
        toast("Login Successful!")
    }

    override fun showDashboardScreen() {
        saveUserInfo()
        startActivity(Intent(this, DashboardActivity::class.java))
        finish()
    }

    override fun showInvalidCredentials() {
        toast("Invalid Credentials")
    }

    private fun saveUserInfo() {
        val username = getEditTextValue(R.id.textUsername)
        val password = getEditTextValue(R.id.textPassword)

        val sharedPref = getSharedPreferences("MyAppPrefs", MODE_PRIVATE)
        val editor = sharedPref.edit()

        editor.putString("user_name", username)
        editor.putString("user_email", "$username@example.com")
        editor.putBoolean("is_logged_in", true)
        editor.putInt("tests_taken", 0)
        editor.putInt("avg_score", 0)
        editor.apply()

        android.util.Log.d("LoginActivity", "User info saved: $username")
    }
}