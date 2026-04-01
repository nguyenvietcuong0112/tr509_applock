package com.app.lockit.smartlock.activity;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import android.content.Intent;
import android.os.Bundle;

import com.app.lockit.smartlock.AllAppsFragment;
import com.app.lockit.smartlock.AppLockService;
import com.app.lockit.smartlock.PinCodeManager;
import com.app.lockit.smartlock.R;
import com.app.lockit.smartlock.SettingsFragment;
import com.app.lockit.smartlock.ThemeFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    private PinCodeManager pinCodeManager;
    private boolean isAuthenticated = false;
    public static final int REQUEST_PIN_CODE = 9999;
    public static final int REQUEST_SET_PIN = 9998;
    public static final int REQUEST_THEME = 9997;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        pinCodeManager = new PinCodeManager(this);

        // Ensure services are running
        startService(new Intent(this, AppLockService.class));

        BottomNavigationView bottomNavigationView = findViewById(R.id.bottomNavigation);

        // Initial fragment
        replaceFragment(new AllAppsFragment());

        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_applock) {
                replaceFragment(new AllAppsFragment());
                return true;
            } else if (itemId == R.id.nav_theme) {
                replaceFragment(new ThemeFragment());
                return true;
            } else if (itemId == R.id.nav_settings) {
                replaceFragment(new SettingsFragment());
                return true;
            }
            return false;
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Require PIN if not authenticated and app is locked
        if (!isAuthenticated && pinCodeManager.isPinCodeSet()) {
            Intent intent = new Intent(this, EnterPinCodeActivity.class);
            intent.putExtra("locked_package_name", getPackageName());
            startActivityForResult(intent, REQUEST_PIN_CODE);
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_PIN_CODE) {
            if (resultCode == RESULT_OK) {
                isAuthenticated = true;
            } else {
                finish();
            }
        } else if (requestCode == REQUEST_SET_PIN || requestCode == REQUEST_THEME) {
            // If user just set the PIN or changed Theme, consider them authenticated
            // so we don't prompt immediately when returning to MainActivity
            if (resultCode == RESULT_OK) {
                isAuthenticated = true;
            }
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        isAuthenticated = false;
    }

    private void replaceFragment(Fragment fragment) {
        FragmentManager fragmentManager = getSupportFragmentManager();
        FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
        fragmentTransaction.replace(R.id.fragmentContainerView, fragment);
        fragmentTransaction.commit();
    }
}