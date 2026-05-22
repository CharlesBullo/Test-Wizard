package com.app.testwizardfinal.screens.profile.view

import android.content.Context
import android.content.SharedPreferences
import com.app.testwizardfinal.app.CustomApp

class ViewProfileModel(private val app: CustomApp) : ViewProfileContract.Model {

    private val sharedPreferences: SharedPreferences = app.getSharedPreferences("MyAppPrefs", Context.MODE_PRIVATE)

    override fun getProfile(): ViewProfileContract.ProfileData {
        val username = sharedPreferences.getString("user_name", "User") ?: "User"
        val firstName = sharedPreferences.getString("profile_first_name", "") ?: ""
        val middleName = sharedPreferences.getString("profile_middle_name", "") ?: ""
        val lastName = sharedPreferences.getString("profile_last_name", "") ?: ""
        val email = sharedPreferences.getString("profile_email", "") ?: ""
        val memberSince = sharedPreferences.getString("member_since", "2024") ?: "2024"

        return ViewProfileContract.ProfileData(
            username = username,
            firstName = firstName,
            middleName = middleName,
            lastName = lastName,
            email = email,
            memberSince = memberSince
        )
    }
}