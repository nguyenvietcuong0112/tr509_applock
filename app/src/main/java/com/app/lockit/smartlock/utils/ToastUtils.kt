package com.app.lockit.smartlock.utils

import android.content.Context
import android.widget.Toast

class ToastUtils private constructor(context: Context) {
    private val toast: Toast = Toast.makeText(context, "", Toast.LENGTH_SHORT)

    fun showToast(message: String) {
        toast.setText(message)
        toast.duration = Toast.LENGTH_SHORT
        toast.show()
    }

    companion object {
        private var instance: ToastUtils? = null

        @JvmStatic
        fun getInstance(context: Context): ToastUtils {
            if (instance == null) {
                instance = ToastUtils(context)
            }
            return instance!!
        }

        @JvmStatic
        fun release() {
            instance = null
        }
    }
}
