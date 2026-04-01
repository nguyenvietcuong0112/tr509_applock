package com.app.lockit.smartlock.activity;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.view.View;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

import com.app.lockit.smartlock.AppLockService;
import com.app.lockit.smartlock.PinCodeManager;
import com.app.lockit.smartlock.R;

public class EnterPinCodeActivity extends AppCompatActivity implements View.OnClickListener {

    private PinCodeManager pinCodeManager;
    private View pinContainer;
    private View rootLayout;
    private LinearLayout pinEntryGroup;
    private ImageView[] dots;
    private StringBuilder currentPin = new StringBuilder();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Premium security: block screenshot/recents
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_SECURE, WindowManager.LayoutParams.FLAG_SECURE);
        setContentView(R.layout.activity_enter_pin_code);

        pinCodeManager = new PinCodeManager(this);

        initViews();
        applyTheme();
        setupKeypad();
        showPinEntry();
    }

    private void initViews() {
        rootLayout = findViewById(R.id.rootLayout);
        pinContainer = findViewById(R.id.pinContainer);
        pinEntryGroup = findViewById(R.id.pinEntryGroup);

        dots = new ImageView[4];
        dots[0] = findViewById(R.id.dot1);
        dots[1] = findViewById(R.id.dot2);
        dots[2] = findViewById(R.id.dot3);
        dots[3] = findViewById(R.id.dot4);
    }

    private void applyTheme() {
        if (pinCodeManager.isThemeImage()) {
            rootLayout.setBackgroundResource(pinCodeManager.getThemeValue());
        } else {
            rootLayout.setBackgroundColor(pinCodeManager.getThemeValue());
        }
    }

    private void setupKeypad() {
        int[] buttonIds = {
                R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3, R.id.btn4,
                R.id.btn5, R.id.btn6, R.id.btn7, R.id.btn8, R.id.btn9
        };

        for (int id : buttonIds) {
            findViewById(id).setOnClickListener(this);
        }

        findViewById(R.id.btnDelete).setOnClickListener(v -> onDeleteClick());
    }

    @Override
    public void onClick(View v) {
        if (v instanceof AppCompatButton) {
            String text = ((AppCompatButton) v).getText().toString();
            onNumberClick(text);
        }
    }

    private void onNumberClick(String digit) {
        if (currentPin.length() < 4) {
            currentPin.append(digit);
            updateDots();

            if (currentPin.length() == 4) {
                new Handler(Looper.getMainLooper()).postDelayed(this::validatePin, 200);
            }
        }
    }

    private void onDeleteClick() {
        if (currentPin.length() > 0) {
            currentPin.deleteCharAt(currentPin.length() - 1);
            updateDots();
        }
    }

    private void updateDots() {
        for (int i = 0; i < dots.length; i++) {
            if (i < currentPin.length()) {
                dots[i].setImageResource(R.drawable.pin_dot_filled);
            } else {
                dots[i].setImageResource(R.drawable.pin_dot_empty);
            }
        }
    }

    private void validatePin() {
        String enteredPin = currentPin.toString();
        if (pinCodeManager.validatePinCode(enteredPin)) {
            onUnlockSuccess();
        } else {
            Toast.makeText(this, "Incorrect Password", Toast.LENGTH_SHORT).show();
            currentPin.setLength(0);
            updateDots();
        }
    }

    private void showPinEntry() {
        pinContainer.setVisibility(View.VISIBLE);
        pinEntryGroup.setVisibility(View.VISIBLE);
    }

    private static final long DEFAULT_GRACE_MS = 60_000L; // 1 minute grace

    private void onUnlockSuccess() {
        String pkg = getIntent().getStringExtra("locked_package_name");
        if (TextUtils.isEmpty(pkg))
            pkg = getPackageName();

        // No grace period for security-sensitive system windows
        boolean isSystemAction = "qs_internet_dialog".equals(pkg)
                || (pkg != null && (pkg.equals("com.android.settings") || pkg.contains("packageinstaller")));

        long graceMs = isSystemAction ? 0L : DEFAULT_GRACE_MS;
        pinCodeManager.unlockAppTemporarily(pkg, graceMs);

        sendUnlockBroadcast(pkg);

        setResult(Activity.RESULT_OK);
        finishAndRemoveTask();
    }

    private void sendUnlockBroadcast(String pkg) {
        Intent b = new Intent(AppLockService.ACTION_UNLOCK);
        b.putExtra("pkg", pkg);
        sendBroadcast(b);
    }

    private void exitToHome() {
        sendUnlockBroadcast(getIntent().getStringExtra("locked_package_name"));

        Intent home = new Intent(Intent.ACTION_MAIN);
        home.addCategory(Intent.CATEGORY_HOME);
        home.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(home);
        finishAndRemoveTask();
    }

    @Override
    protected void onStop() {
        super.onStop();
        sendUnlockBroadcast(getIntent().getStringExtra("locked_package_name"));
    }

    @Override
    public void onBackPressed() {
        exitToHome();
    }
}
