package com.app.lockit.smartlock.utils

import android.graphics.Bitmap
import android.net.Uri

object SharedClass {
    @JvmField
    var template_no: Int = 0

    @JvmField
    var flag: Int = 0

    @JvmField
    var page: Int = 0

    @JvmField
    var status: Int = 0

    @JvmField
    var email: String? = null

    @JvmField
    var interestsData: MutableList<String> = ArrayList()

    @JvmField
    var languageData: MutableList<String> = ArrayList()

    @JvmField
    var HobbiesData: MutableList<String> = ArrayList()

    @JvmField
    var mImageUri: Uri? = null

    @JvmField
    var imgDecodableString: String = ""

    @JvmField
    var htmlContent: StringBuilder = StringBuilder()

    @JvmField
    var bitmapAvatar: Bitmap? = null

    @JvmField
    var template: Int = 0

    @JvmField
    var openInterests: Boolean? = true

    @JvmField
    var openAchievements: Boolean? = true

    @JvmField
    var openActivitis: Boolean? = true

    @JvmField
    var openPublication: Boolean? = true

    @JvmField
    var openLanguages: Boolean? = true

    @JvmField
    var openAdditional: Boolean? = true

    @JvmField
    var openProject: Boolean? = true

    @JvmField
    var openReference: Boolean? = true

    @JvmField
    var openSignature: Boolean? = false

    @JvmField
    var Page_break_default: Boolean? = true

    @JvmField
    var Page_break_size: Boolean? = true

    @JvmField
    var PageMarginPosition: Int = 0

    @JvmField
    var filePath: String? = null
}
