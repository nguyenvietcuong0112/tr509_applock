package com.app.lockit.smartlock.activity

import android.os.Bundle
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.app.lockit.smartlock.PinCodeManager
import com.app.lockit.smartlock.R

class ThemePreviewActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_IS_IMAGE = "is_image"
        const val EXTRA_THEME_VALUE = "theme_value"
    }

    private var isImage: Boolean = true
    private var themeValue: Int = R.drawable.bg_lock_gradient
    private lateinit var pinCodeManager: PinCodeManager
    private var rootPreviewLayout: View? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Fullscreen/Secure
        window.setFlags(WindowManager.LayoutParams.FLAG_SECURE, WindowManager.LayoutParams.FLAG_SECURE)
        setContentView(R.layout.activity_theme_preview)

        pinCodeManager = PinCodeManager(this)

        // Get extras
        isImage = intent.getBooleanExtra(EXTRA_IS_IMAGE, true)
        themeValue = intent.getIntExtra(EXTRA_THEME_VALUE, R.drawable.bg_lock_gradient)

        rootPreviewLayout = findViewById(R.id.rootPreviewLayout)
        val btnBack = findViewById<View>(R.id.btnBack)
        val btnSave = findViewById<Button>(R.id.btnSave)

        // Preview
        applyPreview()

        // Listeners
        btnBack.setOnClickListener { finish() }

        btnSave.setOnClickListener {
            pinCodeManager.saveTheme(isImage, themeValue)
            Toast.makeText(this@ThemePreviewActivity, "Theme Applied Successfully", Toast.LENGTH_SHORT).show()
            setResult(RESULT_OK)
            finish()
        }
    }

    private fun applyPreview() {
        rootPreviewLayout?.let {
            if (isImage) {
                it.setBackgroundResource(themeValue)
            } else {
                it.setBackgroundColor(themeValue)
            }
        }
    }
}
