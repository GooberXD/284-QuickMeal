package com.gooberxd.quickmeal.screens.register

import android.os.Bundle
import android.widget.EditText
import android.widget.ImageButton
import androidx.appcompat.app.AppCompatActivity
import com.gooberxd.quickmeal.R
import com.gooberxd.quickmeal.utils.getButtonView
import com.gooberxd.quickmeal.utils.getEditTextValue
import com.gooberxd.quickmeal.utils.toast

class RegisterActivity : AppCompatActivity(), RegisterContract.View {

    private lateinit var presenter: RegisterContract.Presenter
    private lateinit var etEmail: EditText
    private lateinit var etPassword: EditText
    private lateinit var etConfirmPassword: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        etEmail = findViewById(R.id.etEmail)
        etPassword = findViewById(R.id.etPassword)
        etConfirmPassword = findViewById(R.id.etConfirmPassword)
        val btnRegister = getButtonView(R.id.btnRegister)
        val btnBack = findViewById<ImageButton>(R.id.btnBack)

        // Pass activity context to RegisterModel for database access
        presenter = RegisterPresenter(this, RegisterModel(this))

        btnRegister.setOnClickListener {
            val email = getEditTextValue(R.id.etEmail)
            val password = getEditTextValue(R.id.etPassword)
            val confirmPassword = getEditTextValue(R.id.etConfirmPassword)
            presenter.register(email, password, confirmPassword)
        }

        btnBack.setOnClickListener {
            presenter.onBackClicked()
        }
    }

    override fun onRegisterSuccess() {
        toast("Registration Successful")
        finish()
    }

    override fun onRegisterError(message: String) {
        toast(message)
    }

    override fun navigateToLogin() {
        onBackPressedDispatcher.onBackPressed()
    }
}