package com.app.lockit.smartlock.model

class LanguageModel(
    var languageName: String,
    var isoLanguage: String,
    var isCheck: Boolean,
    var image: Int,
    var nativeName: String
) {
    override fun toString(): String {
        return "LanguageModel{" +
            "languageName='" + languageName + '\'' +
            ", isoLanguage='" + isoLanguage + '\'' +
            ", isCheck=" + isCheck +
            ", image=" + image +
            ", nativeName='" + nativeName + '\'' +
            '}'
    }
}
