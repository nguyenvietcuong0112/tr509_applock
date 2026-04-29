package com.app.lockit.smartlock.activity;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

import com.app.lockit.smartlock.PinCodeManager;
import com.app.lockit.smartlock.R;

public class SetPinCodeActivity extends AppCompatActivity implements View.OnClickListener {

    private TextView tvTitle;
    private View progressBar1, progressBar2;
    private ImageView[] dots;
    private StringBuilder currentPin = new StringBuilder();
    private String firstPin = null;
    private boolean isConfirmStep = false;
    private PinCodeManager pinCodeManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_set_pin_code);

        pinCodeManager = new PinCodeManager(this);

        initViews();
        setupKeypad();
        updateStateUI();
    }

    private void initViews() {
        tvTitle = findViewById(R.id.tvTitle);
        progressBar1 = findViewById(R.id.progressBar1);
        progressBar2 = findViewById(R.id.progressBar2);

        dots = new ImageView[4];
        dots[0] = findViewById(R.id.dot1);
        dots[1] = findViewById(R.id.dot2);
        dots[2] = findViewById(R.id.dot3);
        dots[3] = findViewById(R.id.dot4);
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
                new Handler(Looper.getMainLooper()).postDelayed(this::onPinComplete, 200);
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

    private void onPinComplete() {
        if (!isConfirmStep) {
            firstPin = currentPin.toString();
            currentPin.setLength(0);
            updateDots();
            isConfirmStep = true;
            updateStateUI();
        } else {
            if (currentPin.toString().equals(firstPin)) {
                saveAndFinish();
            } else {
                Toast.makeText(this, "PINs do not match. Try again.", Toast.LENGTH_SHORT).show();
                currentPin.setLength(0);
                updateDots();
                // Optional: Vibrate or shake animation
            }
        }
    }

    private void updateStateUI() {
        if (!isConfirmStep) {
            tvTitle.setText("Create a password");
            progressBar1.setAlpha(1.0f);
            progressBar2.setAlpha(0.3f);
        } else {
            tvTitle.setText("Confirm password");
            progressBar1.setAlpha(0.3f);
            progressBar2.setAlpha(1.0f);
        }
    }

    private void saveAndFinish() {
        pinCodeManager.savePinCode(firstPin);
        
        // Ensure pro settings match (set lock type to PIN = 0)
        pinCodeManager.setLockType(0);

        Intent data = new Intent();
        data.putExtra("pinCode", firstPin);
        setResult(Activity.RESULT_OK, data);
        finish();
    }
}