package com.app.lockit.smartlock.activity;

import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.app.lockit.smartlock.PinCodeManager;
import com.app.lockit.smartlock.R;

public class ThemePreviewActivity extends AppCompatActivity {

    public static final String EXTRA_IS_IMAGE = "is_image";
    public static final String EXTRA_THEME_VALUE = "theme_value";

    private boolean isImage;
    private int themeValue;
    private PinCodeManager pinCodeManager;
    private View rootPreviewLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Fullscreen/Secure
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_SECURE, WindowManager.LayoutParams.FLAG_SECURE);
        setContentView(R.layout.activity_theme_preview);

        pinCodeManager = new PinCodeManager(this);

        // Get extras
        isImage = getIntent().getBooleanExtra(EXTRA_IS_IMAGE, true);
        themeValue = getIntent().getIntExtra(EXTRA_THEME_VALUE, R.drawable.bg_lock_gradient);

        rootPreviewLayout = findViewById(R.id.rootPreviewLayout);
        View btnBack = findViewById(R.id.btnBack);
        Button btnSave = findViewById(R.id.btnSave);

        // Preview
        applyPreview();

        // Listeners
        btnBack.setOnClickListener(v -> finish());

        btnSave.setOnClickListener(v -> {
            pinCodeManager.saveTheme(isImage, themeValue);
            Toast.makeText(ThemePreviewActivity.this, "Theme Applied Successfully", Toast.LENGTH_SHORT).show();
            setResult(RESULT_OK);
            finish();
        });
    }

    private void applyPreview() {
        if (rootPreviewLayout == null)
            return;

        if (isImage) {
            rootPreviewLayout.setBackgroundResource(themeValue);
        } else {
            rootPreviewLayout.setBackgroundColor(themeValue);
        }
    }
}
