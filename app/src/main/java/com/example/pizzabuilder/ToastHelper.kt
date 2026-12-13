package com.example.pizzabuilder

import android.app.Activity
import android.view.Gravity
import android.widget.TextView
import android.widget.Toast
import androidx.annotation.StringRes

/**
 * Короткое всплывающее сообщение.
 * Используется свой макет, поэтому показывается только текст без иконки приложения.
 */
object ToastHelper {

    @Suppress("DEPRECATION", "InflateParams")
    fun show(activity: Activity, @StringRes messageRes: Int) {
        val messageView = activity.layoutInflater.inflate(R.layout.toast_message, null) as TextView
        messageView.setText(messageRes)

        Toast(activity).apply {
            view = messageView
            duration = Toast.LENGTH_SHORT
            setGravity(Gravity.BOTTOM, 0, 330)
            show()
        }
    }
}
