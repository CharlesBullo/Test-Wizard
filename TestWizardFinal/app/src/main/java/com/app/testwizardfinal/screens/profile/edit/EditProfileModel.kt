package com.app.testwizardfinal.screens.profile.edit

import android.content.Context
import android.content.SharedPreferences
import com.app.testwizardfinal.app.CustomApp

class EditProfileModel(private val app: CustomApp) : EditProfileContract.Model {

    private val sharedPreferences: SharedPreferences = app.getSharedPreferences("MyAppPrefs", Context.MODE_PRIVATE)

    override fun getProfile(): EditProfileContract.ProfileData {
        val username = sharedPreferences.getString("user_name", "") ?: ""
        val firstName = sharedPreferences.getString("profile_first_name", "") ?: ""
        val middleName = sharedPreferences.getString("profile_middle_name", "") ?: ""
        val lastName = sharedPreferences.getString("profile_last_name", "") ?: ""
        val email = sharedPreferences.getString("profile_email", "") ?: ""

        return EditProfileContract.ProfileData(
            username = username,
            firstName = firstName,
            middleName = middleName,
            lastName = lastName,
            email = email
        )
    }

    override fun saveProfile(profile: EditProfileContract.ProfileData): Boolean {
        val editor = sharedPreferences.edit()
        editor.putString("user_name", profile.username)
        editor.putString("profile_first_name", profile.firstName)
        editor.putString("profile_middle_name", profile.middleName)
        editor.putString("profile_last_name", profile.lastName)
        editor.putString("profile_email", profile.email)
        return editor.commit()
    }

    override fun validateUsername(username: String): Boolean {
        return username.isNotEmpty() && username.length >= 3
    }

    override fun validateEmail(email: String): Boolean {
        return email.isEmpty() || android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }
}