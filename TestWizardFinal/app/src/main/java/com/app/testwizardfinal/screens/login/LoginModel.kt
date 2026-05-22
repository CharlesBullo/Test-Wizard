package com.app.testwizardfinal.screens.login

import com.app.testwizardfinal.app.CustomApp

class LoginModel(private val app: CustomApp) {
    fun isValidCredentials(username: String, password: String): Boolean {
        val user = app.getUser()
        return user.username.equals(username, false) && user.password.equals(password, false)
    }
}