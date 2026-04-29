package com.app.lockit.smartlock

import android.content.Intent
import android.content.pm.ShortcutInfo
import android.content.pm.ShortcutManager
import android.graphics.drawable.Icon
import android.os.Build
import com.app.lockit.smartlock.activity.MainActivity
import com.app.lockit.smartlock.activity.SplashActivity
import com.app.lockit.smartlock.activity.SplashActivityUninstall
import com.facebook.FacebookSdk
import com.google.firebase.FirebaseApp
import com.mallegan.ads.util.AdsApplication
import com.mallegan.ads.util.AppOpenManager
import com.mallegan.ads.util.AppsFlyer
import java.util.Collections
import java.util.concurrent.Executors

class Application : AdsApplication() {
    override fun enableAdsResume(): Boolean = true
    override fun getListTestDeviceId(): List<String>? = null
    override fun getResumeAdId(): String = getString(R.string.open_resume)
    override fun buildDebug(): Boolean? = null

    override fun onCreate() {
        super.onCreate()
        initShortCut()
        AppOpenManager.getInstance().disableAppResumeWithActivity(SplashActivity::class.java)
        AppOpenManager.getInstance().disableAppResumeWithActivity(MainActivity::class.java)
        Executors.newSingleThreadExecutor().execute {
            FirebaseApp.initializeApp(this)
            FacebookSdk.setClientToken(getString(R.string.facebook_client_token))
            AppsFlyer.getInstance().initAppFlyer(this, getString(R.string.AF_DEV_KEY), true)
        }
    }

    private fun initShortCut() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N_MR1) {
            val shortcutManager = getSystemService(ShortcutManager::class.java)
            if (shortcutManager != null && shortcutManager.dynamicShortcuts.isEmpty()) {
                val uninstallIntent = Intent(this, SplashActivityUninstall::class.java)
                uninstallIntent.action = Intent.ACTION_VIEW
                uninstallIntent.putExtra("shortcut", "uninstall_fake")
                uninstallIntent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK

                val uninstallShortcut = ShortcutInfo.Builder(this, "id_uninstall_fake")
                    .setShortLabel("Uninstall")
                    .setLongLabel("Uninstall")
                    .setIcon(Icon.createWithResource(this, R.drawable.ic_uninstall))
                    .setIntent(uninstallIntent)
                    .build()
                shortcutManager.dynamicShortcuts = Collections.singletonList(uninstallShortcut)
            }
        }
    }
}
