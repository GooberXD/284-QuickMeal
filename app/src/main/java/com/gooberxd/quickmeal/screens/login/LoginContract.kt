package com.gooberxd.quickmeal.screens.login

interface LoginContract {
    interface View {
        fun onLoginSuccess()
        fun onLoginError(message: String)
        fun navigateToRegister()
    }

    interface Presenter {
        fun onLoginClicked(email: String, pass: String)
        fun onRegisterClicked()
    }

    interface Model {
        fun authenticate(email: String, pass: String, onResult: (Boolean) -> Unit)
    }
}