package com.app.lockit.smartlock.activity;

import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.provider.Settings;
import androidx.appcompat.app.AppCompatActivity;

import com.app.lockit.smartlock.AppLockService;
import com.app.lockit.smartlock.R;

public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        new Handler().postDelayed(() -> {
            if (hasRequiredPermissions()) {
                startActivity(new Intent(SplashActivity.this, MainActivity.class));
            } else {
                startActivity(new Intent(SplashActivity.this, PermissionActivity.class));
            }
            finish();
        }, 2000);
    }

    private boolean hasRequiredPermissions() {
        boolean overlay = true;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            overlay = Settings.canDrawOverlays(this);
        }
        
        String service = getPackageName() + "/" + AppLockService.class.getName();
        String enabledServices = Settings.Secure.getString(getContentResolver(),
                Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES);
        boolean accessibility = enabledServices != null && enabledServices.contains(service);
        
        return overlay && accessibility;
    }
}
