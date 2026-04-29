package com.app.lockit.smartlock.activity

import android.content.Intent
import com.app.lockit.smartlock.R
import com.app.lockit.smartlock.base.BaseActivity
import com.app.lockit.smartlock.databinding.ActivitySplashBinding
import com.app.lockit.smartlock.utils.SystemUtil
import com.mallegan.ads.callback.AdCallback
import com.mallegan.ads.util.AppOpenManager
import com.mallegan.ads.util.ConsentHelper

class SplashActivityUninstall : BaseActivity() {
    private lateinit var binding: ActivitySplashBinding

    override fun bind() {
        SystemUtil.setLocale(this)
        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        val consentHelper = ConsentHelper.getInstance(this)
        if (!consentHelper.canLoadAndShowAds()) {
            consentHelper.reset()
        }
        consentHelper.obtainConsentAndShow(this) { loadAds() }
    }

    private fun loadAds() {
        Thread {
            for (progress in 0..99) {
                try {
                    Thread.sleep(50)
                } catch (e: InterruptedException) {
                    e.printStackTrace()
                }
                if (progress == 99) {
                    runOnUiThread {
                        AppOpenManager.getInstance().loadOpenAppAdSplash(
                            this@SplashActivityUninstall,
                            getString(R.string.open_splash_uninstall),
                            1000,
                            60000,
                            true,
                            object : AdCallback() {
                                override fun onNextAction() {
                                    super.onNextAction()
                                    val intent = Intent(this@SplashActivityUninstall, UninstallActivity::class.java)
                                    startActivity(intent)
                                    finish()
                                }
                            }
                        )
                    }
                }
            }
        }.start()
    }

    override fun onBackPressed() {
        // Disable back button
    }
}
