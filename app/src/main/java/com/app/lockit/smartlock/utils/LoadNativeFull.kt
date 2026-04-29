package com.app.lockit.smartlock.utils

import android.content.Context
import android.content.Intent
import com.app.lockit.smartlock.R
import com.app.lockit.smartlock.activity.ActivityFullCallback
import com.app.lockit.smartlock.base.BaseActivity
import com.app.lockit.smartlock.databinding.ActivityNativeFullBinding

class LoadNativeFull : BaseActivity() {
    private lateinit var binding: ActivityNativeFullBinding
    private var count = 0

    override fun bind() {
        SystemConfiguration.setStatusBarColor(
            this,
            R.color.transparent,
            SystemConfiguration.IconColor.ICON_DARK
        )
        binding = ActivityNativeFullBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val adId = if (intent.hasExtra(EXTRA_NATIVE_AD_ID)) {
            intent.getStringExtra(EXTRA_NATIVE_AD_ID)
        } else {
            getString(Integer.parseInt(""))
        }
        loadNativeFull(adId)
    }

    private fun loadNativeFull(adId: String?) {
    }

    override fun onResume() {
        super.onResume()
        count++
        if (count >= 2) {
            if (callback != null) {
                callback!!.onResultFromActivityFull()
            }
            finish()
        }
    }

    companion object {
        const val EXTRA_NATIVE_AD_ID: String = "extra_native_ad_id"
        private var callback: ActivityFullCallback? = null

        @JvmStatic
        fun open(context: Context, id: String, cb: ActivityFullCallback?) {
            callback = cb
            val intent = Intent(context, LoadNativeFull::class.java)
            intent.putExtra(EXTRA_NATIVE_AD_ID, id)
            context.startActivity(intent)
        }
    }
}
