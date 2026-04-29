package com.app.lockit.smartlock.activity

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.TextUtils
import android.view.View
import android.view.WindowManager
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton
import com.app.lockit.smartlock.AppLockService
import com.app.lockit.smartlock.PinCodeManager
import com.app.lockit.smartlock.R
import com.app.lockit.smartlock.utils.IntruderManager

class EnterPinCodeActivity : AppCompatActivity(), View.OnClickListener {

    private lateinit var pinCodeManager: PinCodeManager
    private lateinit var pinContainer: View
    private lateinit var rootLayout: View
    private lateinit var pinEntryGroup: LinearLayout
    private lateinit var dots: Array<ImageView>
    private val currentPin = StringBuilder()

    companion object {
        private const val DEFAULT_GRACE_MS = 60_000L // 1 minute grace
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Premium security: block screenshot/recents
        window.setFlags(WindowManager.LayoutParams.FLAG_SECURE, WindowManager.LayoutParams.FLAG_SECURE)
        setContentView(R.layout.activity_enter_pin_code)

        pinCodeManager = PinCodeManager(this)

        initViews()
        applyTheme()
        setupKeypad()
        showPinEntry()
    }

    private fun initViews() {
        rootLayout = findViewById(R.id.rootLayout)
        pinContainer = findViewById(R.id.pinContainer)
        pinEntryGroup = findViewById(R.id.pinEntryGroup)

        dots = arrayOf(
            findViewById(R.id.dot1),
            findViewById(R.id.dot2),
            findViewById(R.id.dot3),
            findViewById(R.id.dot4)
        )
    }

    private fun applyTheme() {
        if (pinCodeManager.isThemeImage()) {
            rootLayout.setBackgroundResource(pinCodeManager.getThemeValue())
        } else {
            rootLayout.setBackgroundColor(pinCodeManager.getThemeValue())
        }
    }

    private fun setupKeypad() {
        val buttonIds = intArrayOf(
            R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3, R.id.btn4,
            R.id.btn5, R.id.btn6, R.id.btn7, R.id.btn8, R.id.btn9
        )

        for (id in buttonIds) {
            findViewById<View>(id).setOnClickListener(this)
        }

        findViewById<View>(R.id.btnDelete).setOnClickListener { onDeleteClick() }
    }

    override fun onClick(v: View) {
        if (v is AppCompatButton) {
            val text = v.text.toString()
            onNumberClick(text)
        }
    }

    private fun onNumberClick(digit: String) {
        if (currentPin.length < 4) {
            currentPin.append(digit)
            updateDots()

            if (currentPin.length == 4) {
                Handler(Looper.getMainLooper()).postDelayed({ validatePin() }, 200)
            }
        }
    }

    private fun onDeleteClick() {
        if (currentPin.isNotEmpty()) {
            currentPin.deleteAt(currentPin.length - 1)
            updateDots()
        }
    }

    private fun updateDots() {
        for (i in dots.indices) {
            if (i < currentPin.length) {
                dots[i].setImageResource(R.drawable.pin_dot_filled)
            } else {
                dots[i].setImageResource(R.drawable.pin_dot_empty)
            }
        }
    }

    private fun validatePin() {
        val enteredPin = currentPin.toString()
        if (pinCodeManager.validatePinCode(enteredPin)) {
            onUnlockSuccess()
        } else {
            Toast.makeText(this, "Incorrect Password", Toast.LENGTH_SHORT).show()

            // Intruder Selfie trigger
            if (pinCodeManager.isIntruderSelfieEnabled()) {
                val fails = pinCodeManager.getFailedAttemptsCount()
                if (fails >= 3) {
                    IntruderManager.takeSelfie(this, this)
                }
            }

            currentPin.setLength(0)
            updateDots()
        }
    }

    private fun showPinEntry() {
        pinContainer.visibility = View.VISIBLE
        pinEntryGroup.visibility = View.VISIBLE
    }

    private fun onUnlockSuccess() {
        var pkg = intent.getStringExtra("locked_package_name")
        if (TextUtils.isEmpty(pkg)) {
            pkg = packageName
        }

        // No grace period for security-sensitive system windows
        val isSystemAction = "qs_internet_dialog" == pkg ||
                (pkg != null && (pkg == "com.android.settings" || pkg.contains("packageinstaller")))

        val graceMs = if (isSystemAction) 0L else DEFAULT_GRACE_MS
        pinCodeManager.unlockAppTemporarily(pkg ?: packageName, graceMs)

        sendUnlockBroadcast(pkg)

        setResult(Activity.RESULT_OK)
        finishAndRemoveTask()
    }

    private fun sendUnlockBroadcast(pkg: String?) {
        val b = Intent(AppLockService.ACTION_UNLOCK)
        b.putExtra("pkg", pkg)
        sendBroadcast(b)
    }

    private fun exitToHome() {
        sendUnlockBroadcast(intent.getStringExtra("locked_package_name"))

        val home = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_HOME)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        startActivity(home)
        finishAndRemoveTask()
    }

    override fun onStop() {
        super.onStop()
        sendUnlockBroadcast(intent.getStringExtra("locked_package_name"))
    }

    override fun onBackPressed() {
        exitToHome()
    }
}
