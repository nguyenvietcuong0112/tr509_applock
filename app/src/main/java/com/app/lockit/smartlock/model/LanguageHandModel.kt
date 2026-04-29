package com.app.lockit.smartlock.model

class LanguageHandModel(
    @JvmField var languageName: String,
    @JvmField var isoLanguage: String,
    @JvmField var isCheck: Boolean?,
    @JvmField var image: Int,
    private var isHandVisible: Boolean
) {

    fun getLanguageName(): String {
        return languageName
    }

    fun setLanguageName(languageName: String) {
        this.languageName = languageName
    }

    fun getIsoLanguage(): String {
        return isoLanguage
    }

    fun setIsoLanguage(isoLanguage: String) {
        this.isoLanguage = isoLanguage
    }

    fun getCheck(): Boolean? {
        return isCheck
    }

    fun setCheck(check: Boolean?) {
        isCheck = check
    }

    fun getImage(): Int {
        return image
    }

    fun setImage(image: Int) {
        this.image = image
    }

    fun isHandVisible(): Boolean {
        return isHandVisible
    }

    fun setHandVisible(handVisible: Boolean) {
        isHandVisible = handVisible
    }
}
