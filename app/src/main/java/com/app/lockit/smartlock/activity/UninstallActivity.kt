package com.app.lockit.smartlock.activity

import android.content.Intent
import android.net.Uri
import android.view.LayoutInflater
import androidx.activity.OnBackPressedCallback
import com.app.lockit.smartlock.R
import com.app.lockit.smartlock.base.AbsBaseActivity
import com.app.lockit.smartlock.databinding.ActivityUninstallBinding
import com.app.lockit.smartlock.utils.SystemConfiguration
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.nativead.NativeAdView
import com.mallegan.ads.callback.NativeCallback
import com.mallegan.ads.util.Admob

class UninstallActivity : AbsBaseActivity() {

    private lateinit var binding: ActivityUninstallBinding

    override fun bind() {
        binding = ActivityUninstallBinding.inflate(layoutInflater)
        SystemConfiguration.setStatusBarColor(this, R.color.transparent, SystemConfiguration.IconColor.ICON_DARK)
        setContentView(binding.root)

        val navigateToMain = {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }

        binding.btnBack.setOnClickListener { navigateToMain() }
        binding.TryAgain.setOnClickListener { navigateToMain() }
        binding.Explore.setOnClickListener { navigateToMain() }
        binding.dont.setOnClickListener { navigateToMain() }

        binding.still.setOnClickListener {
            val intent = Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.parse("package:$packageName")
            }
            startActivity(intent)
        }

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                navigateToMain()
            }
        })
    }

    override fun onResume() {
        super.onResume()
        loadAds()
    }

    private fun loadAds() {
        Admob.getInstance().loadNativeAd(this, getString(R.string.native_keep_user), object : NativeCallback() {
            override fun onNativeAdLoaded(nativeAd: NativeAd) {
                val adView = LayoutInflater.from(this@UninstallActivity)
                    .inflate(R.layout.layout_native_home, null) as NativeAdView
                binding.llAds.apply {
                    removeAllViews()
                    addView(adView)
                }
                Admob.getInstance().pushAdsToViewCustom(nativeAd, adView)
            }

            override fun onAdFailedToLoad() {
                binding.llAds.removeAllViews()
            }
        })
    }
}
