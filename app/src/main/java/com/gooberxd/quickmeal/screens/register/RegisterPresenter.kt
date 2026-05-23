package com.gooberxd.quickmeal.screens.register

class RegisterPresenter(
    private val view: RegisterContract.View,
    private val model: RegisterContract.Model
) : RegisterContract.Presenter {

    override fun register(email: String, pass: String, confirmPass: String) {
        if (email.isEmpty() || pass.isEmpty() || confirmPass.isEmpty()) {
            view.onRegisterError("Please fill all fields")
            return
        }

        if (pass != confirmPass) {
            view.onRegisterError("Passwords do not match")
            return
        }

        if (pass.length < 6) {
            view.onRegisterError("Password must be at least 6 characters")
            return
        }

        model.createAccount(email, pass) { isSuccess ->
            if (isSuccess) {
                view.onRegisterSuccess()
            } else {
                view.onRegisterError("Registration failed")
            }
        }
    }

    override fun onBackClicked() {
        view.navigateToLogin()
    }
}