package com.gooberxd.quickmeal.utils

import android.app.Activity
import android.content.Intent
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import com.gooberxd.quickmeal.app.CustomApp

fun Activity.getEditTextValue(id: Int): String = findViewById<EditText>(id).text.toString()

fun Activity.app(): CustomApp = application as CustomApp

fun Activity.start(toClass: Class<*>?) {
    startActivity(Intent(this, toClass))
}

fun Activity.startWithNav(toClass: Class<*>?) {
    startActivity(Intent(this, toClass))
    overridePendingTransition(com.gooberxd.quickmeal.R.anim.nav_enter, com.gooberxd.quickmeal.R.anim.nav_exit)
}

fun Activity.toast(msg: String) {
    Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
}

fun Activity.getButtonView(id: Int): Button = findViewById(id)

