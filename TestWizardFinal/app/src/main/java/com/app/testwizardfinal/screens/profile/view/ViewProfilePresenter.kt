package com.app.testwizardfinal.screens.profile.view

class ViewProfilePresenter(
    private val view: ViewProfileContract.View,
    private val model: ViewProfileContract.Model
) : ViewProfileContract.Presenter {

    override fun loadProfile() {
        val profile = model.getProfile()
        val fullName = buildString {
            if (profile.firstName.isNotEmpty()) append(profile.firstName)
            if (profile.middleName.isNotEmpty()) append(" ${profile.middleName}")
            if (profile.lastName.isNotEmpty()) append(" ${profile.lastName}")
            if (isEmpty()) append("Not provided")
        }

        view.showProfile(
            profile.username,
            fullName,
            profile.email.ifEmpty { "Not provided" },
            profile.memberSince
        )
    }

    override fun onEditProfileClicked() {
        view.navigateToEditProfile()
    }

    override fun onReturnClicked() {
        view.navigateToDashboard()
    }
}