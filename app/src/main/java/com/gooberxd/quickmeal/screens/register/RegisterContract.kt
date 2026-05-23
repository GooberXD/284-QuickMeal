package com.gooberxd.quickmeal.screens.register

interface RegisterContract {
    interface View {
        fun onRegisterSuccess()
        fun onRegisterError(message: String)
        fun navigateToLogin()
    }

    interface Presenter {
        fun register(email: String, pass: String, confirmPass: String)
        fun onBackClicked()
    }

    interface Model {
        fun createAccount(email: String, pass: String, callback: (Boolean) -> Unit)
    }
}