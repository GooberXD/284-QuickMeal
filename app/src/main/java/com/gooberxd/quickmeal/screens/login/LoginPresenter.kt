package com.gooberxd.quickmeal.screens.login

class LoginPresenter(
    private val view: LoginContract.View,
    private val model: LoginContract.Model
) : LoginContract.Presenter {

    override fun onLoginClicked(email: String, pass: String) {
        if (email.isBlank() || pass.isBlank()) {
            view.onLoginError("Email and Password cannot be empty")
            return
        }

        model.authenticate(email, pass) { isSuccess ->
            if (isSuccess) {
                view.onLoginSuccess()
            } else {
                view.onLoginError("Invalid credentials")
            }
        }
    }

    override fun onRegisterClicked() {
        view.navigateToRegister()
    }
}