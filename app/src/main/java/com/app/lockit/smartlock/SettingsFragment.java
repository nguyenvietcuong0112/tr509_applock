package com.app.lockit.smartlock;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import com.app.lockit.smartlock.activity.MainActivity;
import com.app.lockit.smartlock.activity.SetPinCodeActivity;

public class SettingsFragment extends Fragment {

    private PinCodeManager pinCodeManager;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
            Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_settings, container, false);
        pinCodeManager = new PinCodeManager(requireContext());

        View itemChangePassword = view.findViewById(R.id.itemChangePassword);
        View itemLanguage = view.findViewById(R.id.itemLanguage);
        View itemShare = view.findViewById(R.id.itemShare);
        View itemRate = view.findViewById(R.id.itemRate);
        View itemPolicy = view.findViewById(R.id.itemPolicy);

        // Change Password
        itemChangePassword.setOnClickListener(v -> {
            /*
             * if (pinCodeManager.getLockType() == 1) {
             * getActivity().startActivityForResult(new Intent(requireContext(),
             * SetPatternActivity.class),
             * MainActivity.REQUEST_SET_PIN);
             * } else {
             * getActivity().startActivityForResult(new Intent(requireContext(),
             * SetPinCodeActivity.class),
             * MainActivity.REQUEST_SET_PIN);
             * }
             */
            // Force PIN only
            getActivity().startActivityForResult(new Intent(requireContext(), SetPinCodeActivity.class),
                    MainActivity.REQUEST_SET_PIN);
        });

        // Language
        itemLanguage.setOnClickListener(v -> {
            Toast.makeText(requireContext(), "Language settings coming soon", Toast.LENGTH_SHORT).show();
        });

        // Share App
        itemShare.setOnClickListener(v -> {
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/plain");
            shareIntent.putExtra(Intent.EXTRA_SUBJECT, "AppLock");
            shareIntent.putExtra(Intent.EXTRA_TEXT,
                    "Check out this awesome AppLock: https://play.google.com/store/apps/details?id="
                            + requireContext().getPackageName());
            startActivity(Intent.createChooser(shareIntent, "Share via"));
        });

        // Rate
        itemRate.setOnClickListener(v -> {
            Toast.makeText(requireContext(), "Redirecting to Play Store...", Toast.LENGTH_SHORT).show();
        });

        // Policy
        itemPolicy.setOnClickListener(v -> {
            Uri uri = Uri.parse("https://tr509-applock.vercel.app/policy");
            Intent intent = new Intent(Intent.ACTION_VIEW, uri);
            startActivity(intent);
        });

        return view;
    }
}