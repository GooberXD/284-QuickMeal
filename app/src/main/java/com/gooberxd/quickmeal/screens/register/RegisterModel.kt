package com.gooberxd.quickmeal.screens.register

import android.content.Context
import com.gooberxd.quickmeal.app.database.QuickMealDatabase
import com.gooberxd.quickmeal.app.database.User
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class RegisterModel(context: Context) : RegisterContract.Model {
    private val db = QuickMealDatabase.getInstance(context)

    override fun createAccount(email: String, pass: String, callback: (Boolean) -> Unit) {
        CoroutineScope(Dispatchers.Main).launch {
            val newUser = User(username = email.substringBefore("@"), email = email, password = pass)
            val resultId = withContext(Dispatchers.IO) {
                db.userDao().registerUser(newUser)
            }
            callback(resultId > 0)
        }
    }
}
