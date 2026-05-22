package com.app.testwizardfinal.screens.profile.view

class ViewProfileContract {
    interface View {
        fun showProfile(username: String, fullName: String, email: String, memberSince: String)
        fun navigateToEditProfile()
        fun navigateToDashboard()
    }

    interface Presenter {
        fun loadProfile()
        fun onEditProfileClicked()
        fun onReturnClicked()
    }

    interface Model {
        fun getProfile(): ProfileData
    }

    data class ProfileData(
        val username: String,
        val firstName: String,
        val middleName: String,
        val lastName: String,
        val email: String,
        val memberSince: String
    )
}