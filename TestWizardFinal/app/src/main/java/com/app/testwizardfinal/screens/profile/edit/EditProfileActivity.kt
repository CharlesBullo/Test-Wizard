package com.app.testwizardfinal.screens.profile.edit

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.ArrayAdapter
import android.widget.ImageButton
import android.widget.ListView
import android.widget.Toast
import com.app.testwizardfinal.R
import com.app.testwizardfinal.app.CustomApp
import com.app.testwizardfinal.screens.dashboard.DashboardActivity
import com.app.testwizardfinal.screens.login.LoginActivity
import com.app.testwizardfinal.screens.profile.view.ViewProfileActivity
import com.app.testwizardfinal.utils.toast
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout

class EditProfileActivity : Activity(), EditProfileContract.View {
    lateinit var presenter: EditProfileContract.Presenter
    private var menuDialog: AlertDialog? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_profile)

        val app = application as CustomApp
        val model = EditProfileModel(app)
        presenter = EditProfilePresenter(this, model)

        setupClickListeners()
        presenter.loadProfile()
    }

    private fun setupClickListeners() {
        // Menu button - SAME FUNCTIONALITY AS DASHBOARD
        findViewById<MaterialButton>(R.id.buttonMenu).setOnClickListener {
            showMenuDialog()
        }

        findViewById<MaterialButton>(R.id.btnSave).setOnClickListener {
            val username = findViewById<TextInputEditText>(R.id.editUsername).text.toString().trim()
            val firstName = findViewById<TextInputEditText>(R.id.editFirstName).text.toString().trim()
            val middleName = findViewById<TextInputEditText>(R.id.editMiddleName).text.toString().trim()
            val lastName = findViewById<TextInputEditText>(R.id.editLastName).text.toString().trim()
            val email = findViewById<TextInputEditText>(R.id.editEmail).text.toString().trim()

            presenter.saveProfile(username, firstName, middleName, lastName, email)
        }

        findViewById<MaterialButton>(R.id.btnCancel).setOnClickListener {
            onBackPressed()
        }

        findViewById<MaterialButton>(R.id.btnChangePhoto).setOnClickListener {
            presenter.onChangePhotoClicked()
        }
    }

    private fun showMenuDialog() {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_menu, null)

        menuDialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .setCancelable(true)
            .create()

        menuDialog?.window?.setBackgroundDrawableResource(android.R.color.transparent)

        dialogView.findViewById<View>(R.id.menuClose).setOnClickListener {
            menuDialog?.dismiss()
        }

        val menuItems = arrayOf("Dashboard", "Statistics", "Settings", "Logout")

        val listView = dialogView.findViewById<ListView>(R.id.listViewMenu)

        val adapter = ArrayAdapter<String>(
            this,
            android.R.layout.simple_list_item_1,
            menuItems
        )

        listView.adapter = adapter

        listView.setOnItemClickListener { _, _, position, _ ->
            when (position) {
                0 -> {
                    menuDialog?.dismiss()
                    startActivity(Intent(this, DashboardActivity::class.java))
                }
                1 -> {
                    menuDialog?.dismiss()
                    toast("Statistics coming soon!")
                }
                2 -> {
                    menuDialog?.dismiss()
                    toast("Settings coming soon!")
                }
                3 -> {
                    menuDialog?.dismiss()
                    startActivity(Intent(this, LoginActivity::class.java))
                }
            }
        }

        menuDialog?.show()
    }

    private fun logout() {
        toast("Logging out...")
        val sharedPref = getSharedPreferences("MyAppPrefs", MODE_PRIVATE)
        val editor = sharedPref.edit()
        editor.putBoolean("is_logged_in", false)
        editor.apply()

        startActivity(Intent(this, com.app.testwizardfinal.screens.login.LoginActivity::class.java))
        finish()
    }

    override fun showProfile(username: String, firstName: String, middleName: String, lastName: String, email: String) {
        findViewById<TextInputEditText>(R.id.editUsername).setText(username)
        findViewById<TextInputEditText>(R.id.editFirstName).setText(firstName)
        findViewById<TextInputEditText>(R.id.editMiddleName).setText(middleName)
        findViewById<TextInputEditText>(R.id.editLastName).setText(lastName)
        findViewById<TextInputEditText>(R.id.editEmail).setText(email)
    }

    override fun showValidationError(field: String, error: String) {
        val layout = when (field) {
            "username" -> findViewById<TextInputLayout>(R.id.usernameLayout)
            "email" -> findViewById<TextInputLayout>(R.id.emailLayout)
            else -> null
        }
        layout?.error = error
    }

    override fun showMessage(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    override fun navigateToViewProfile() {
        startActivity(Intent(this, ViewProfileActivity::class.java))
        finish()
    }

    override fun onBackPressed() {
        super.onBackPressed()
    }
}