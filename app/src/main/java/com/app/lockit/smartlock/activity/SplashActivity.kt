package com.app.lockit.smartlock.activity

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.appcompat.app.AppCompatActivity
import com.app.lockit.smartlock.AppLockService
import com.app.lockit.smartlock.R

class SplashActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        Handler(Looper.getMainLooper()).postDelayed({
            if (hasRequiredPermissions()) {
                startActivity(Intent(this@SplashActivity, MainActivity::class.java))
            } else {
                startActivity(Intent(this@SplashActivity, PermissionActivity::class.java))
            }
            finish()
        }, 2000)
    }

    private fun hasRequiredPermissions(): Boolean {
        var overlay = true
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            overlay = Settings.canDrawOverlays(this)
        }

        val service = "$packageName/${AppLockService::class.java.name}"
        val enabledServices = Settings.Secure.getString(
            contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        )
        val accessibility = enabledServices?.contains(service) == true

        return overlay && accessibility
    }
}
