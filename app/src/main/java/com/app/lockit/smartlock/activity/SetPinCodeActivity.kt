package com.app.lockit.smartlock.activity

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton
import com.app.lockit.smartlock.PinCodeManager
import com.app.lockit.smartlock.R

class SetPinCodeActivity : AppCompatActivity(), View.OnClickListener {

    private lateinit var tvTitle: TextView
    private lateinit var progressBar1: View
    private lateinit var progressBar2: View
    private lateinit var dots: Array<ImageView>
    private val currentPin = StringBuilder()
    private var firstPin: String? = null
    private var isConfirmStep = false
    private lateinit var pinCodeManager: PinCodeManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_set_pin_code)

        pinCodeManager = PinCodeManager(this)

        initViews()
        setupKeypad()
        updateStateUI()

        findViewById<View>(R.id.btnBack).setOnClickListener { onBackClick() }
    }

    private fun onBackClick() {
        if (isConfirmStep) {
            // Go back to the first step
            isConfirmStep = false
            firstPin = null
            currentPin.setLength(0)
            updateDots()
            updateStateUI()
        } else {
            // Exit the activity
            finish()
        }
    }

    private fun initViews() {
        tvTitle = findViewById(R.id.tvTitle)
        progressBar1 = findViewById(R.id.progressBar1)
        progressBar2 = findViewById(R.id.progressBar2)

        dots = arrayOf(
            findViewById(R.id.dot1),
            findViewById(R.id.dot2),
            findViewById(R.id.dot3),
            findViewById(R.id.dot4)
        )
    }

    private fun setupKeypad() {
        val buttonIds = intArrayOf(
            R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3, R.id.btn4,
            R.id.btn5, R.id.btn6, R.id.btn7, R.id.btn8, R.id.btn9
        )

        for (id in buttonIds) {
            findViewById<View>(id).setOnClickListener(this)
        }

        findViewById<View>(R.id.btnDelete).setOnClickListener { onDeleteClick() }
    }

    override fun onClick(v: View) {
        if (v is AppCompatButton) {
            val text = v.text.toString()
            onNumberClick(text)
        }
    }

    private fun onNumberClick(digit: String) {
        if (currentPin.length < 4) {
            currentPin.append(digit)
            updateDots()

            if (currentPin.length == 4) {
                Handler(Looper.getMainLooper()).postDelayed({ onPinComplete() }, 200)
            }
        }
    }

    private fun onDeleteClick() {
        if (currentPin.isNotEmpty()) {
            currentPin.deleteAt(currentPin.length - 1)
            updateDots()
        }
    }

    private fun updateDots() {
        for (i in dots.indices) {
            if (i < currentPin.length) {
                dots[i].setImageResource(R.drawable.pin_dot_filled)
            } else {
                dots[i].setImageResource(R.drawable.pin_dot_empty)
            }
        }
    }

    private fun onPinComplete() {
        if (!isConfirmStep) {
            firstPin = currentPin.toString()
            currentPin.setLength(0)
            updateDots()
            isConfirmStep = true
            updateStateUI()
        } else {
            if (currentPin.toString() == firstPin) {
                saveAndFinish()
            } else {
                Toast.makeText(this, "PINs do not match. Please start over.", Toast.LENGTH_SHORT).show()
                // Reset to first step
                isConfirmStep = false
                firstPin = null
                currentPin.setLength(0)
                updateDots()
                updateStateUI()
            }
        }
    }

    private fun updateStateUI() {
        if (!isConfirmStep) {
            tvTitle.text = "Create a password"
            progressBar1.alpha = 1.0f
            progressBar2.alpha = 0.3f
        } else {
            tvTitle.text = "Confirm password"
            progressBar1.alpha = 0.3f
            progressBar2.alpha = 1.0f
        }
    }

    private fun saveAndFinish() {
        pinCodeManager.savePinCode(firstPin!!)

        // Ensure pro settings match (set lock type to PIN = 0)
        pinCodeManager.setLockType(0)

        val data = Intent().apply {
            putExtra("pinCode", firstPin)
        }
        setResult(Activity.RESULT_OK, data)
        finish()
    }
}
