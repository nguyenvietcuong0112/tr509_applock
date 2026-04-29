package com.app.lockit.smartlock.utils

import com.app.lockit.smartlock.R
import com.app.lockit.smartlock.model.LanguageHandModel
import com.google.android.gms.ads.interstitial.InterstitialAd
import java.util.ArrayList

object Constant {
    @JvmField
    var interIntro: InterstitialAd? = null

    @JvmField
    var interNavBar: InterstitialAd? = null

    @JvmField
    var inter_splash: Boolean = true

    @JvmField
    var interBudgetDetail: InterstitialAd? = null

    @JvmField
    var interAddTransaction: InterstitialAd? = null

    @JvmField
    var interSaveTransaction: InterstitialAd? = null

    @JvmField
    var interEditTransaction: InterstitialAd? = null

    @JvmStatic
    fun getLanguage(): ArrayList<LanguageHandModel> {
        val listLanguage = ArrayList<LanguageHandModel>()
        listLanguage.add(LanguageHandModel("Hindi", "hi", false, R.drawable.flag_hi, false))
        listLanguage.add(LanguageHandModel("Spanish", "es", false, R.drawable.flag_es, false))
        listLanguage.add(LanguageHandModel("English", "en", false, R.drawable.flag_en, true))
        listLanguage.add(LanguageHandModel("French", "fr", false, R.drawable.flag_fr, false))
        listLanguage.add(LanguageHandModel("German", "de", false, R.drawable.flag_de, false))
        listLanguage.add(LanguageHandModel("Italia", "it", false, R.drawable.flag_italia, false))
        listLanguage.add(LanguageHandModel("Portuguese", "pt", false, R.drawable.flag_portugese, false))
        listLanguage.add(LanguageHandModel("Korea", "ko", false, R.drawable.flag_korea, false))
        return listLanguage
    }
}
