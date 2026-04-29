package com.app.lockit.smartlock.activity

import android.app.Dialog
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.PowerManager
import android.provider.Settings
import android.view.View
import android.widget.Button
import android.widget.CheckBox
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SwitchCompat
import androidx.cardview.widget.CardView
import com.app.lockit.smartlock.AppLockService
import com.app.lockit.smartlock.R
import com.app.lockit.smartlock.utils.DeviceUtils

class PermissionActivity : AppCompatActivity() {

    private lateinit var cardOverlay: CardView
    private lateinit var cardAccessibility: CardView
    private lateinit var cardBattery: CardView
    private lateinit var cardMiui: CardView
    private lateinit var swOverlay: SwitchCompat
    private lateinit var swAccessibility: SwitchCompat
    private lateinit var swBattery: SwitchCompat
    private lateinit var swMiui: SwitchCompat
    private lateinit var btnContinue: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_permission)

        cardOverlay = findViewById(R.id.cardOverlay)
        cardAccessibility = findViewById(R.id.cardAccessibility)
        cardBattery = findViewById(R.id.cardBattery)
        cardMiui = findViewById(R.id.cardMiui)
        swOverlay = findViewById(R.id.swOverlay)
        swAccessibility = findViewById(R.id.swAccessibility)
        swBattery = findViewById(R.id.swBattery)
        swMiui = findViewById(R.id.swMiui)
        btnContinue = findViewById(R.id.btnContinue)

        if (DeviceUtils.isMIUI()) {
            cardMiui.visibility = View.VISIBLE
        }

        cardOverlay.setOnClickListener {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                if (!Settings.canDrawOverlays(this)) {
                    val intent = Intent(
                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:$packageName")
                    )
                    startActivity(intent)
                }
            }
        }

        cardAccessibility.setOnClickListener {
            if (!isAccessibilityServiceEnabled()) {
                showAccessibilityDisclosure()
            }
        }

        cardBattery.setOnClickListener {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                val pm = getSystemService(Context.POWER_SERVICE) as? PowerManager
                if (pm != null && !pm.isIgnoringBatteryOptimizations(packageName)) {
                    val intent = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
                        data = Uri.parse("package:$packageName")
                    }
                    startActivity(intent)
                }
            }
        }

        cardMiui.setOnClickListener {
            DeviceUtils.openMiuiPermissionActivity(this)
        }

        btnContinue.setOnClickListener {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }
    }

    private fun showAccessibilityDisclosure() {
        val dialog = Dialog(this)
        dialog.setContentView(R.layout.dialog_accessibility_disclosure)
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        dialog.setCancelable(false)
        dialog.setCanceledOnTouchOutside(false)

        val cbAgree = dialog.findViewById<CheckBox>(R.id.cbAgree)
        val btnAgree = dialog.findViewById<Button>(R.id.btnAgree)
        val btnDisagree = dialog.findViewById<Button>(R.id.btnDisagree)

        cbAgree.setOnCheckedChangeListener { _, isChecked ->
            btnAgree.isEnabled = isChecked
            btnAgree.alpha = if (isChecked) 1.0f else 0.5f
        }

        btnAgree.setOnClickListener {
            dialog.dismiss()
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }

        btnDisagree.setOnClickListener {
            dialog.dismiss()
            swAccessibility.isChecked = false
        }

        dialog.show()
    }

    override fun onResume() {
        super.onResume()
        checkPermissions()
    }

    private fun checkPermissions() {
        var overlayGranted = true
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            overlayGranted = Settings.canDrawOverlays(this)
        }
        swOverlay.isChecked = overlayGranted

        val accessibilityGranted = isAccessibilityServiceEnabled()
        swAccessibility.isChecked = accessibilityGranted

        var batteryGranted = true
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val pm = getSystemService(Context.POWER_SERVICE) as? PowerManager
            batteryGranted = pm != null && pm.isIgnoringBatteryOptimizations(packageName)
        }
        swBattery.isChecked = batteryGranted

        if (DeviceUtils.isMIUI()) {
            // There is no direct API to check the MIUI background pop-up permission status.
            // We just set it based on whether we think it's granted or let the user click it.
            swMiui.isChecked = false // Default to false until we can find a reliable check
        }

        btnContinue.isEnabled = overlayGranted && accessibilityGranted
    }

    private fun isAccessibilityServiceEnabled(): Boolean {
        val service = "$packageName/${AppLockService::class.java.name}"
        val enabledServices = Settings.Secure.getString(
            contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        )
        return enabledServices?.contains(service) == true
    }
}
