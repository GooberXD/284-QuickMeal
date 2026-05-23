package com.gooberxd.quickmeal.screens.login

import android.content.Context
import com.gooberxd.quickmeal.app.AppUtils
import com.gooberxd.quickmeal.app.database.QuickMealDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class LoginModel(private val context: Context) : LoginContract.Model {
    private val db = QuickMealDatabase.getInstance(context)

    override fun authenticate(email: String, password: String, onResult: (Boolean) -> Unit) {
        CoroutineScope(Dispatchers.Main).launch {
            val user = withContext(Dispatchers.IO) {
                db.userDao().loginUser(email, password)
            }
            if (user != null) {
                AppUtils.saveUserId(context, user.id)
                onResult(true)
            } else {
                onResult(false)
            }
        }
    }
}
