package com.app.lockit.smartlock.activity

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.app.lockit.smartlock.AllAppsFragment
import com.app.lockit.smartlock.AppLockService
import com.app.lockit.smartlock.IntruderLogsFragment
import com.app.lockit.smartlock.PinCodeManager
import com.app.lockit.smartlock.R
import com.app.lockit.smartlock.SettingsFragment
import com.app.lockit.smartlock.ThemeFragment
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {

    private lateinit var pinCodeManager: PinCodeManager
    private var isAuthenticated = false

    companion object {
        const val REQUEST_PIN_CODE = 9999
        const val REQUEST_SET_PIN = 9998
        const val REQUEST_THEME = 9997
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        pinCodeManager = PinCodeManager(this)

        // Ensure services are running
        startService(Intent(this, AppLockService::class.java))

        val bottomNavigationView = findViewById<BottomNavigationView>(R.id.bottomNavigation)

        // Initial fragment
        if (savedInstanceState == null) {
            replaceFragment(AllAppsFragment())
        }

        bottomNavigationView.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_applock -> {
                    replaceFragment(AllAppsFragment())
                    true
                }
                R.id.nav_theme -> {
                    replaceFragment(ThemeFragment())
                    true
                }
                R.id.nav_intruder -> {
                    replaceFragment(IntruderLogsFragment())
                    true
                }
                R.id.nav_settings -> {
                    replaceFragment(SettingsFragment())
                    true
                }
                else -> false
            }
        }
    }

    override fun onResume() {
        super.onResume()
        // Require PIN if not authenticated and app is locked
        if (!isAuthenticated && pinCodeManager.isPinCodeSet()) {
            val intent = Intent(this, EnterPinCodeActivity::class.java).apply {
                putExtra("locked_package_name", packageName)
            }
            startActivityForResult(intent, REQUEST_PIN_CODE)
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQUEST_PIN_CODE) {
            if (resultCode == RESULT_OK) {
                isAuthenticated = true
            } else {
                finish()
            }
        } else if (requestCode == REQUEST_SET_PIN || requestCode == REQUEST_THEME) {
            // If user just set the PIN or changed Theme, consider them authenticated
            // so we don't prompt immediately when returning to MainActivity
            if (resultCode == RESULT_OK) {
                isAuthenticated = true
            }
        }
    }

    override fun onPause() {
        super.onPause()
        isAuthenticated = false
    }

    private fun replaceFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainerView, fragment)
            .commit()
    }
}
