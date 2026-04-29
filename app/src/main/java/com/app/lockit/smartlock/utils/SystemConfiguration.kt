package com.app.lockit.smartlock.utils

import android.app.Activity
import android.graphics.Color
import android.os.Build
import android.util.DisplayMetrics
import android.view.View
import android.view.Window
import android.view.WindowInsetsController
import android.view.WindowManager
import androidx.core.content.ContextCompat

object SystemConfiguration {
    @JvmStatic
    fun isAndroidBetween(minSdk: Int, maxSdk: Int): Boolean {
        if (Build.VERSION.SDK_INT < minSdk && Build.VERSION.SDK_INT > maxSdk) {
            return false
        }
        return Build.VERSION.SDK_INT >= minSdk && Build.VERSION.SDK_INT <= maxSdk
    }

    @JvmStatic
    fun isAndroidLowerThen(androidVersion: Int): Boolean = Build.VERSION.SDK_INT <= androidVersion

    @JvmStatic
    fun isAndroidHigherThen(androidVersion: Int): Boolean = Build.VERSION.SDK_INT >= androidVersion

    @JvmStatic
    fun getStatusBarHeight(activity: Activity): Int {
        val resourceId = activity.resources.getIdentifier("status_bar_height", "dimen", "android")
        return if (resourceId > 0) {
            activity.resources.getDimensionPixelSize(resourceId)
        } else {
            Math.ceil(
                ((if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) 24 else 25) * activity.resources.displayMetrics.density).toDouble()
            ).toInt()
        }
    }

    @JvmStatic
    fun getNavigationBarHeight(activity: Activity): Int {
        var result = 0
        val resourceId = activity.resources.getIdentifier("navigation_bar_height", "dimen", "android")
        if (resourceId > 0) {
            result = activity.resources.getDimensionPixelSize(resourceId)
        }
        return result
    }

    @JvmStatic
    fun getScreenWidth(activity: Activity): Int {
        val metrics: DisplayMetrics = activity.resources.displayMetrics
        return metrics.widthPixels
    }

    @JvmStatic
    fun getScreenHeight(activity: Activity): Int {
        val metrics: DisplayMetrics = activity.resources.displayMetrics
        return metrics.heightPixels
    }

    @JvmStatic
    fun setTransparentStatusBar(activity: Activity, iconColor: IconColor) {
        val isLightIcon = IconColor.ICON_LIGHT == iconColor
        activity.window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS)
        if (Build.VERSION.SDK_INT >= 19 && Build.VERSION.SDK_INT < 21) {
            setWindowFlag(activity, WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS, true)
        }
        if (Build.VERSION.SDK_INT >= 19) {
            activity.window.decorView.systemUiVisibility =
                View.SYSTEM_UI_FLAG_LAYOUT_STABLE or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
        }
        if (Build.VERSION.SDK_INT >= 21) {
            setWindowFlag(activity, WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS, false)
            activity.window.statusBarColor = Color.TRANSPARENT
        }

        if (Build.VERSION.SDK_INT >= 30) {
            if (isLightIcon) {
                activity.window.decorView.windowInsetsController?.setSystemBarsAppearance(
                    0,
                    WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                )
            } else {
                activity.window.decorView.windowInsetsController?.setSystemBarsAppearance(
                    WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS,
                    WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                )
            }
        } else {
            changeStatusContrastStyle(activity.window, isLightIcon)
        }
    }

    @JvmStatic
    fun setTransparentNavigationBar(activity: Activity, iconColor: IconColor) {
        val isLightIcon = IconColor.ICON_LIGHT == iconColor
        activity.window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS)
        if (Build.VERSION.SDK_INT >= 19 && Build.VERSION.SDK_INT < 21) {
            setWindowFlag(activity, WindowManager.LayoutParams.FLAG_TRANSLUCENT_NAVIGATION, true)
        }
        if (Build.VERSION.SDK_INT >= 19) {
            activity.window.decorView.systemUiVisibility =
                View.SYSTEM_UI_FLAG_LAYOUT_STABLE or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
        }
        if (Build.VERSION.SDK_INT >= 21) {
            setWindowFlag(activity, WindowManager.LayoutParams.FLAG_TRANSLUCENT_NAVIGATION, false)
            activity.window.navigationBarColor = Color.TRANSPARENT
        }
        if (Build.VERSION.SDK_INT >= 30) {
            if (isLightIcon) {
                activity.window.decorView.windowInsetsController?.setSystemBarsAppearance(
                    0,
                    WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS
                )
            } else {
                activity.window.decorView.windowInsetsController?.setSystemBarsAppearance(
                    WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS,
                    WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS
                )
            }
        } else {
            changeNavigationContrastStyle(activity.window, isLightIcon)
        }
    }

    @JvmStatic
    fun setStatusBarNormal(activity: Activity) {
        activity.window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS)
        activity.window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS)
        setStatusColor(activity, Color.WHITE)
        setStatusLight(activity, true)
        changeStatusContrastStyle(activity.window, false)
    }

    @JvmStatic
    fun setTranslucentStatus(activity: Activity) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            activity.window.decorView.systemUiVisibility =
                View.SYSTEM_UI_FLAG_LAYOUT_STABLE or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
            activity.window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS)
            activity.window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS)
            activity.window.statusBarColor = Color.TRANSPARENT
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
            activity.window.addFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS)
        }
    }

    @JvmStatic
    fun setDecorFitsSystemWindows(activity: Activity, decorFitsSystemWindows: Boolean) {
        if (isAndroidHigherThen(Build.VERSION_CODES.R)) {
            activity.window.setDecorFitsSystemWindows(decorFitsSystemWindows)
        }
    }

    @JvmStatic
    fun setStatusBarColor(activity: Activity, colorResId: Int, iconColor: IconColor) {
        val isLightIcon = iconColor == IconColor.ICON_LIGHT
        setStatusColor(activity, colorResId)
        changeStatusContrastStyle(activity.window, isLightIcon)
    }

    @JvmStatic
    fun setStatusLight(activity: Activity, isLightStatusBar: Boolean) {
        if (isAndroidHigherThen(Build.VERSION_CODES.M)) {
            val decor = activity.window.decorView
            if (isLightStatusBar) {
                activity.window.setStatusBarColor(activity.resources.getColor(android.R.color.transparent))
                decor.systemUiVisibility = 0
            } else {
                activity.window.setStatusBarColor(activity.resources.getColor(android.R.color.white))
                decor.systemUiVisibility = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
            }
        }
    }

    private fun setWindowFlag(activity: Activity, bits: Int, on: Boolean) {
        val win = activity.window
        val winParams = win.attributes
        if (on) {
            winParams.flags = winParams.flags or bits
        } else {
            winParams.flags = winParams.flags and bits.inv()
        }
        win.attributes = winParams
    }

    private fun setStatusColor(activity: Activity, resId: Int) {
        val window = activity.window
        window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS)
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS)
        window.statusBarColor = ContextCompat.getColor(activity, resId)
    }

    private fun changeStatusContrastStyle(window: Window, lightIcons: Boolean) {
        val decorView = window.decorView
        decorView.systemUiVisibility =
            if (lightIcons) {
                decorView.systemUiVisibility and View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR.inv()
            } else {
                decorView.systemUiVisibility or View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
            }
    }

    private fun changeNavigationContrastStyle(window: Window, lightIcons: Boolean) {
        val decorView = window.decorView
        decorView.systemUiVisibility =
            if (lightIcons) {
                decorView.systemUiVisibility and View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR.inv()
            } else {
                decorView.systemUiVisibility or View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
            }
    }

    enum class IconColor {
        ICON_LIGHT, ICON_DARK
    }
}
