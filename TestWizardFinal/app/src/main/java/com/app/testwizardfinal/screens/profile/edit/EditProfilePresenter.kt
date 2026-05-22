package com.app.testwizardfinal.screens.profile.edit

class EditProfilePresenter(
    private val view: EditProfileContract.View,
    private val model: EditProfileContract.Model
) : EditProfileContract.Presenter {

    override fun loadProfile() {
        val profile = model.getProfile()
        view.showProfile(
            profile.username,
            profile.firstName,
            profile.middleName,
            profile.lastName,
            profile.email
        )
    }

    override fun saveProfile(username: String, firstName: String, middleName: String, lastName: String, email: String) {
        // Validate username
        if (!model.validateUsername(username)) {
            view.showValidationError("username", "Username must be at least 3 characters")
            return
        }

        // Validate email
        if (!model.validateEmail(email)) {
            view.showValidationError("email", "Please enter a valid email address")
            return
        }

        val profile = EditProfileContract.ProfileData(username, firstName, middleName, lastName, email)

        if (model.saveProfile(profile)) {
            view.showMessage("Profile updated successfully! ✅")
            view.navigateToViewProfile()
        } else {
            view.showMessage("Failed to update profile")
        }
    }

    override fun onChangePhotoClicked() {
        view.showMessage("Photo change feature coming soon!")
    }
}