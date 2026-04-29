package com.app.lockit.smartlock

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.widget.SwitchCompat
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.app.lockit.smartlock.activity.MainActivity
import com.app.lockit.smartlock.activity.SetPinCodeActivity

class SettingsFragment : Fragment() {
    private lateinit var pinCodeManager: PinCodeManager

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        val view = inflater.inflate(R.layout.fragment_settings, container, false)
        pinCodeManager = PinCodeManager(requireContext())
        val itemChangePassword: View = view.findViewById(R.id.itemChangePassword)
        val itemLanguage: View = view.findViewById(R.id.itemLanguage)
        val itemShare: View = view.findViewById(R.id.itemShare)
        val itemRate: View = view.findViewById(R.id.itemRate)
        val itemPolicy: View = view.findViewById(R.id.itemPolicy)
        val switchIntruder: SwitchCompat = view.findViewById(R.id.switchIntruder)

        switchIntruder.isChecked = pinCodeManager.isIntruderSelfieEnabled()
        switchIntruder.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                if (ContextCompat.checkSelfPermission(
                        requireContext(),
                        Manifest.permission.CAMERA
                    ) != PackageManager.PERMISSION_GRANTED
                ) {
                    ActivityCompat.requestPermissions(
                        requireActivity(),
                        arrayOf(Manifest.permission.CAMERA),
                        101
                    )
                    switchIntruder.isChecked = false
                } else {
                    pinCodeManager.setIntruderSelfieEnabled(true)
                }
            } else {
                pinCodeManager.setIntruderSelfieEnabled(false)
            }
        }

        itemChangePassword.setOnClickListener {
            activity?.startActivityForResult(
                Intent(requireContext(), SetPinCodeActivity::class.java),
                MainActivity.REQUEST_SET_PIN
            )
        }
        itemLanguage.setOnClickListener {
            Toast.makeText(requireContext(), "Language settings coming soon", Toast.LENGTH_SHORT).show()
        }
        itemShare.setOnClickListener {
            val shareIntent = Intent(Intent.ACTION_SEND)
            shareIntent.type = "text/plain"
            shareIntent.putExtra(Intent.EXTRA_SUBJECT, "AppLock")
            shareIntent.putExtra(
                Intent.EXTRA_TEXT,
                "Check out this awesome AppLock: https://play.google.com/store/apps/details?id=" + requireContext().packageName
            )
            startActivity(Intent.createChooser(shareIntent, "Share via"))
        }
        itemRate.setOnClickListener {
            Toast.makeText(requireContext(), "Redirecting to Play Store...", Toast.LENGTH_SHORT).show()
        }
        itemPolicy.setOnClickListener {
            val uri = Uri.parse("https://tr509-applock.vercel.app/policy")
            startActivity(Intent(Intent.ACTION_VIEW, uri))
        }
        return view
    }
}
