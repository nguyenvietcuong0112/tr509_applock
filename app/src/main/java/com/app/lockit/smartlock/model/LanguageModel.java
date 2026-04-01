package com.app.lockit.smartlock.model;



public class LanguageModel {

    private String languageName;
    private String isoLanguage;
    private boolean isCheck;
    private int image;
    private String nativeName;

    public LanguageModel(String languageName, String isoLanguage, boolean isCheck, int image, String nativeName) {
        this.languageName = languageName;
        this.isoLanguage = isoLanguage;
        this.isCheck = isCheck;
        this.image = image;
        this.nativeName = nativeName;
    }

    public String getLanguageName() {
        return languageName;
    }

    public void setLanguageName(String languageName) {
        this.languageName = languageName;
    }

    public String getIsoLanguage() {
        return isoLanguage;
    }

    public void setIsoLanguage(String isoLanguage) {
        this.isoLanguage = isoLanguage;
    }

    public boolean isCheck() {
        return isCheck;
    }

    public void setCheck(boolean check) {
        isCheck = check;
    }

    public int getImage() {
        return image;
    }

    public void setImage(int image) {
        this.image = image;
    }

    public String getNativeName() {
        return nativeName;
    }

    public void setNativeName(String nativeName) {
        this.nativeName = nativeName;
    }

    @Override
    public String toString() {
        return "LanguageModel{" +
                "languageName='" + languageName + '\'' +
                ", isoLanguage='" + isoLanguage + '\'' +
                ", isCheck=" + isCheck +
                ", image=" + image +
                ", nativeName='" + nativeName + '\'' +
                '}';
    }
}