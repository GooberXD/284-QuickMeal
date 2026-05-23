package com.gooberxd.quickmeal.screens.login

import android.os.Bundle
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.gooberxd.quickmeal.R
import com.gooberxd.quickmeal.screens.dashboard.DashboardActivity
import com.gooberxd.quickmeal.screens.register.RegisterActivity
import com.gooberxd.quickmeal.utils.getButtonView
import com.gooberxd.quickmeal.utils.getEditTextValue
import com.gooberxd.quickmeal.utils.start
import com.gooberxd.quickmeal.utils.toast

class LoginActivity : AppCompatActivity(), LoginContract.View {

    private lateinit var presenter: LoginContract.Presenter
    private lateinit var etEmail: EditText
    private lateinit var etPassword: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        etEmail = findViewById(R.id.etEmail)
        etPassword = findViewById(R.id.etPassword)
        val btnLogin = getButtonView(R.id.btnLogin)
        val tvRegisterNow = findViewById<TextView>(R.id.tvRegisterNow)

        // passes activity context to model for Database access
        presenter = LoginPresenter(this, LoginModel(this))

        btnLogin.setOnClickListener {
            val email = getEditTextValue(R.id.etEmail)
            val password = getEditTextValue(R.id.etPassword)
            presenter.onLoginClicked(email, password)
        }

        tvRegisterNow.setOnClickListener {
            presenter.onRegisterClicked()
        }
    }

    override fun onLoginSuccess() {
        start(DashboardActivity::class.java)
        finish()
    }

    override fun onLoginError(message: String) {
        toast(message)
    }

    override fun navigateToRegister() {
        start(RegisterActivity::class.java)
    }
}
