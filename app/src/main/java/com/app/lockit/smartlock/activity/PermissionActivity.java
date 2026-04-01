package com.app.lockit.smartlock.activity;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.PowerManager;
import android.provider.Settings;
import android.widget.Button;
import androidx.appcompat.widget.SwitchCompat;

import androidx.appcompat.app.AppCompatActivity;

import com.app.lockit.smartlock.AppLockService;
import com.app.lockit.smartlock.R;

public class PermissionActivity extends AppCompatActivity {

    private androidx.cardview.widget.CardView cardOverlay, cardAccessibility, cardBattery;
    private SwitchCompat swOverlay, swAccessibility, swBattery;
    private Button btnContinue;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_permission);

        cardOverlay = findViewById(R.id.cardOverlay);
        cardAccessibility = findViewById(R.id.cardAccessibility);
        cardBattery = findViewById(R.id.cardBattery);
        swOverlay = findViewById(R.id.swOverlay);
        swAccessibility = findViewById(R.id.swAccessibility);
        swBattery = findViewById(R.id.swBattery);
        btnContinue = findViewById(R.id.btnContinue);

        cardOverlay.setOnClickListener(v -> {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                if (!Settings.canDrawOverlays(this)) {
                    Intent intent = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                            Uri.parse("package:" + getPackageName()));
                    startActivity(intent);
                }
            }
        });

        cardAccessibility.setOnClickListener(v -> {
            if (!isAccessibilityServiceEnabled()) {
                showAccessibilityDisclosure();
            }
        });

        cardBattery.setOnClickListener(v -> {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                PowerManager pm = (PowerManager) getSystemService(Context.POWER_SERVICE);
                if (pm != null && !pm.isIgnoringBatteryOptimizations(getPackageName())) {
                    Intent intent = new Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS);
                    intent.setData(Uri.parse("package:" + getPackageName()));
                    startActivity(intent);
                }
            }
        });

        btnContinue.setOnClickListener(v -> {
            startActivity(new Intent(this, MainActivity.class));
            finish();
        });
    }

    private void showAccessibilityDisclosure() {
        android.app.Dialog dialog = new android.app.Dialog(this);
        dialog.setContentView(R.layout.dialog_accessibility_disclosure);
        dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        dialog.setCancelable(false);
        dialog.setCanceledOnTouchOutside(false);

        android.widget.CheckBox cbAgree = dialog.findViewById(R.id.cbAgree);
        Button btnAgree = dialog.findViewById(R.id.btnAgree);
        Button btnDisagree = dialog.findViewById(R.id.btnDisagree);

        cbAgree.setOnCheckedChangeListener((buttonView, isChecked) -> {
            btnAgree.setEnabled(isChecked);
            btnAgree.setAlpha(isChecked ? 1.0f : 0.5f);
        });

        btnAgree.setOnClickListener(v -> {
            dialog.dismiss();
            startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS));
        });

        btnDisagree.setOnClickListener(v -> {
            dialog.dismiss();
            swAccessibility.setChecked(false);
        });

        dialog.show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        checkPermissions();
    }

    private void checkPermissions() {
        boolean overlayGranted = true;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            overlayGranted = Settings.canDrawOverlays(this);
        }
        swOverlay.setChecked(overlayGranted);

        boolean accessibilityGranted = isAccessibilityServiceEnabled();
        swAccessibility.setChecked(accessibilityGranted);

        boolean batteryGranted = true;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            PowerManager pm = (PowerManager) getSystemService(Context.POWER_SERVICE);
            batteryGranted = (pm != null && pm.isIgnoringBatteryOptimizations(getPackageName()));
        }
        swBattery.setChecked(batteryGranted);

        btnContinue.setEnabled(overlayGranted && accessibilityGranted);
    }

    private boolean isAccessibilityServiceEnabled() {
        String service = getPackageName() + "/" + AppLockService.class.getName();
        String enabledServices = Settings.Secure.getString(getContentResolver(),
                Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES);
        return enabledServices != null && enabledServices.contains(service);
    }
}
