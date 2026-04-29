package com.app.lockit.smartlock

import android.accessibilityservice.AccessibilityService
import android.annotation.SuppressLint
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import com.app.lockit.smartlock.activity.EnterPinCodeActivity
import com.app.lockit.smartlock.utils.DeviceUtils

class AppLockService : AccessibilityService() {
    private lateinit var pinCodeManager: PinCodeManager
    private var lockUiShowing = false
    private var lastPromptedPkg: String? = null
    private val handler = Handler(Looper.getMainLooper())

    private val unlockReceiver: BroadcastReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            if (ACTION_UNLOCK != intent.action) return
            lockUiShowing = false
            Log.d(TAG, "Received ACTION_UNLOCK for " + intent.getStringExtra("pkg"))
        }
    }

    @SuppressLint("UnspecifiedRegisterReceiverFlag")
    override fun onCreate() {
        super.onCreate()
        instance = this
        pinCodeManager = PinCodeManager(this)
        Log.d(TAG, "AppLockService Created. isMIUI: " + DeviceUtils.isMIUI())
        logLockedPackages()
        if (Build.VERSION.SDK_INT >= 33) {
            registerReceiver(unlockReceiver, IntentFilter(ACTION_UNLOCK), Context.RECEIVER_NOT_EXPORTED)
        } else {
            registerReceiver(unlockReceiver, IntentFilter(ACTION_UNLOCK))
        }

        val serviceIntent = Intent(this, AppLockForegroundService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(serviceIntent)
        } else {
            startService(serviceIntent)
        }
        Log.d(TAG, "AppLockService Started")
    }

    override fun onDestroy() {
        super.onDestroy()
        try {
            unregisterReceiver(unlockReceiver)
        } catch (_: Exception) {
        }
        stopService(Intent(this, AppLockForegroundService::class.java))
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent) {
        if (event.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        val pkgCs = event.packageName ?: return
        val currentPkg = pkgCs.toString()

        if (lastPromptedPkg != null && currentPkg != lastPromptedPkg) {
            Log.d(TAG, "Navigated away from $lastPromptedPkg to $currentPkg")
            if (!isSystemUiPkg(currentPkg) && currentPkg != packageName) {
                Log.d(TAG, "Resetting lockUiShowing because the front app is not a system app or our app")
                lockUiShowing = false
            }
        }

        if (currentPkg == packageName) {
            Log.d(TAG, "Our app in foreground, resetting lockUiShowing")
            lockUiShowing = false
            return
        }

        if (isSystemUiPkg(currentPkg)) return
        val isLocked = pinCodeManager.isAppLocked(currentPkg)
        val isTempUnlocked = pinCodeManager.isAppTemporarilyUnlocked(currentPkg)
        Log.d(TAG, "Checking lock for: $currentPkg | isLocked: $isLocked | isTempUnlocked: $isTempUnlocked | lockUiShowing: $lockUiShowing")

        if (isLocked && !isTempUnlocked) {
            if (!lockUiShowing) {
                triggerLock(currentPkg)
            } else {
                Log.d(TAG, "Skipping triggerLock because lockUiShowing is already true")
            }
        } else if (lockUiShowing) {
            Log.d(TAG, "Resetting lockUiShowing because $currentPkg doesn't need a lock right now")
            lockUiShowing = false
        }

        if (isSystemUiPkg(currentPkg) && lockUiShowing) {
            Log.d(TAG, "Final fallback reset for System UI: $currentPkg")
            lockUiShowing = false
        }
    }

    private fun triggerLock(targetPkg: String) {
        Log.d(TAG, "triggerLock called for: $targetPkg")
        lockUiShowing = true
        lastPromptedPkg = targetPkg
        handler.postDelayed({
            val shouldLock =
                pinCodeManager.isAppLocked(targetPkg) && !pinCodeManager.isAppTemporarilyUnlocked(targetPkg)
            Log.d(TAG, "Executing triggerLock Handler for $targetPkg | shouldLock: $shouldLock")
            if (shouldLock) {
                val i = Intent(this@AppLockService, EnterPinCodeActivity::class.java)
                i.addFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK or
                        Intent.FLAG_ACTIVITY_CLEAR_TOP or
                        Intent.FLAG_ACTIVITY_SINGLE_TOP or
                        Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS or
                        Intent.FLAG_ACTIVITY_NO_HISTORY
                )
                i.putExtra("locked_package_name", targetPkg)
                try {
                    startActivity(i)
                    Log.d(TAG, "startActivity(EnterPinCodeActivity) called successfully")
                } catch (e: Exception) {
                    Log.e(TAG, "Failed to start EnterPinCodeActivity: ${e.message}", e)
                    lockUiShowing = false
                }
            } else {
                lockUiShowing = false
            }
        }, 100)
    }

    private fun logLockedPackages() {
        val locked = pinCodeManager.getLockedPackages()
        Log.d(TAG, "Currently Locked Packages (" + locked.size + "): " + locked.toString())
    }

    override fun onInterrupt() {}

    companion object {
        private const val TAG = "AppLockService"
        const val ACTION_UNLOCK: String = "com.example.com.app.lockit.smartlock.ACTION_UNLOCK"
        private var instance: AppLockService? = null

        @JvmStatic
        fun getInstance(): AppLockService? = instance

        private fun isSystemUiPkg(pkg: String?): Boolean {
            return pkg != null && (pkg.startsWith("com.android.systemui") || pkg.startsWith("com.google.android.systemui"))
        }
    }
}
