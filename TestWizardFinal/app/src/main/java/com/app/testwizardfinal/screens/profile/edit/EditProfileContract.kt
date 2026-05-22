package com.app.testwizardfinal.screens.profile.edit

class EditProfileContract {
    interface View {
        fun showProfile(username: String, firstName: String, middleName: String, lastName: String, email: String)
        fun showValidationError(field: String, error: String)
        fun showMessage(message: String)
        fun navigateToViewProfile()
    }

    interface Presenter {
        fun loadProfile()
        fun saveProfile(username: String, firstName: String, middleName: String, lastName: String, email: String)
        fun onChangePhotoClicked()
    }

    interface Model {
        fun getProfile(): ProfileData
        fun saveProfile(profile: ProfileData): Boolean
        fun validateUsername(username: String): Boolean
        fun validateEmail(email: String): Boolean
    }

    data class ProfileData(
        val username: String,
        val firstName: String,
        val middleName: String,
        val lastName: String,
        val email: String
    )
}