package com.app.lockit.smartlock.utils

import android.content.Context
import android.content.SharedPreferences
import android.content.res.Configuration
import android.database.Cursor
import android.net.ConnectivityManager
import android.net.Uri
import android.provider.MediaStore
import android.util.Log
import android.webkit.MimeTypeMap
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.net.URLDecoder
import java.nio.charset.StandardCharsets
import java.util.Locale

object SystemUtil {
    private var myLocale: Locale? = null

    @JvmStatic
    fun saveLocale(context: Context, lang: String?) {
        setPreLanguage(context, lang)
    }

    @JvmStatic
    fun setLocale(context: Context) {
        val language = getPreLanguage(context)
        if (language == "") {
            val config = Configuration()
            val locale = Locale.getDefault()
            Locale.setDefault(locale)
            config.locale = locale
            context.resources.updateConfiguration(config, context.resources.displayMetrics)
        } else {
            changeLang(language, context)
        }
    }

    @JvmStatic
    fun changeLang(lang: String, context: Context) {
        if (lang.equals("", ignoreCase = true)) return
        myLocale = Locale(lang)
        saveLocale(context, lang)
        Locale.setDefault(myLocale)
        val config = Configuration()
        config.locale = myLocale
        context.resources.updateConfiguration(config, context.resources.displayMetrics)
    }

    @JvmStatic
    fun getPreLanguage(context: Context): String {
        val preferences = context.getSharedPreferences("data", Context.MODE_PRIVATE)
        return preferences.getString("KEY_LANGUAGE", "en") ?: "en"
    }

    @JvmStatic
    fun setPreLanguage(context: Context, language: String?) {
        if (language.isNullOrEmpty()) return
        val preferences: SharedPreferences = context.getSharedPreferences("data", Context.MODE_PRIVATE)
        val editor = preferences.edit()
        editor.putString("KEY_LANGUAGE", language)
        editor.apply()
    }

    @JvmStatic
    fun getPath(context: Context, uri: Uri): String? {
        val projection = arrayOf(MediaStore.Images.Media.DATA)
        val cursor: Cursor? = context.contentResolver.query(uri, projection, null, null, null)
        cursor ?: return null
        val columnIndex = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATA)
        cursor.moveToFirst()
        val s = cursor.getString(columnIndex)
        cursor.close()
        return s
    }

    @JvmStatic
    @Throws(IOException::class)
    fun fileFromContentUri(context: Context, contentUri: Uri): File {
        var abc = ""
        try {
            val fileDevice = getPath(context, contentUri)
            val file = File(fileDevice!!)
            abc = file.name
        } catch (_: Exception) {
            val fileExtension = getFileExtension(context, contentUri)
            try {
                val listUri = contentUri.toString().split("/")
                val fileNameEx = listUri[listUri.size - 1]
                Log.e("fileNameEx", fileNameEx)
                val urlDecodedTitle = URLDecoder.decode(fileNameEx, StandardCharsets.UTF_8.toString())
                val listUri2 = urlDecodedTitle.split("_")
                if (listUri2.size > 1) {
                    for (i in 0 until listUri2.size - 1) {
                        abc += listUri2[i]
                        if (i < listUri2.size - 2) {
                            abc += "_"
                        }
                    }
                } else {
                    abc = urlDecodedTitle
                }
                abc += ".$fileExtension"
            } catch (_: Exception) {
                abc = if (fileExtension != null) abc + fileExtension else ""
            }
        }

        val tempFile = File(context.cacheDir, abc)
        tempFile.createNewFile()
        return try {
            FileOutputStream(tempFile).use { oStream ->
                context.contentResolver.openInputStream(contentUri)?.use { inputStream ->
                    val buf = ByteArray(1024)
                    var len: Int
                    while (inputStream.read(buf).also { len = it } > 0) {
                        oStream.write(buf, 0, len)
                    }
                    oStream.flush()
                }
            }
            tempFile
        } catch (e: Exception) {
            e.printStackTrace()
            tempFile
        }
    }

    private fun getFileExtension(context: Context, uri: Uri): String? {
        val fileType = context.contentResolver.getType(uri)
        return MimeTypeMap.getSingleton().getExtensionFromMimeType(fileType)
    }

    @JvmStatic
    fun isNetworkConnected(context: Context): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        return cm.activeNetworkInfo != null && cm.activeNetworkInfo!!.isConnected
    }
}
