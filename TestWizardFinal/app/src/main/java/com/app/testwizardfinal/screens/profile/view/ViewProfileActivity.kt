package com.app.testwizardfinal.screens.profile.view

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.ArrayAdapter
import android.widget.ImageButton
import android.widget.ListView
import android.widget.TextView
import com.app.testwizardfinal.R
import com.app.testwizardfinal.screens.dashboard.DashboardActivity
import com.app.testwizardfinal.screens.login.LoginActivity
import com.app.testwizardfinal.screens.profile.edit.EditProfileActivity
import com.app.testwizardfinal.utils.toast
import com.google.android.material.button.MaterialButton

class ViewProfileActivity : Activity() {

    private var menuDialog: AlertDialog? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_view_profile)

        loadProfileData()
        setupClickListeners()
    }

    private fun loadProfileData() {
        val sharedPref = getSharedPreferences("MyAppPrefs", MODE_PRIVATE)

        val username = sharedPref.getString("user_name", "User") ?: "User"
        val firstName = sharedPref.getString("profile_first_name", "") ?: ""
        val middleName = sharedPref.getString("profile_middle_name", "") ?: ""
        val lastName = sharedPref.getString("profile_last_name", "") ?: ""
        val email = sharedPref.getString("profile_email", "") ?: ""

        val fullName = buildString {
            if (firstName.isNotEmpty()) append(firstName)
            if (middleName.isNotEmpty()) append(" $middleName")
            if (lastName.isNotEmpty()) append(" $lastName")
            if (isEmpty()) append("Not provided")
        }

        findViewById<TextView>(R.id.txtUsername).text = username
        findViewById<TextView>(R.id.txtFullName).text = fullName.ifEmpty { "Not provided" }
        findViewById<TextView>(R.id.txtEmail).text = email.ifEmpty { "Not provided" }

        val memberSince = sharedPref.getString("member_since", "2024")
        findViewById<TextView>(R.id.txtMemberSince).text = memberSince
    }

    private fun setupClickListeners() {
        findViewById<MaterialButton>(R.id.buttonMenu).setOnClickListener {
            showMenuDialog()
        }

        findViewById<MaterialButton>(R.id.btnEditProfile).setOnClickListener {
            val intent = Intent(this, EditProfileActivity::class.java)
            startActivity(intent)
        }

        findViewById<MaterialButton>(R.id.btnReturn).setOnClickListener {
            startActivity(Intent(this, DashboardActivity::class.java))
            finish()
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

    private fun toast(message: String) {
        android.widget.Toast.makeText(this, message, android.widget.Toast.LENGTH_SHORT).show()
    }

    override fun onBackPressed() {
        super.onBackPressed()
    }
}