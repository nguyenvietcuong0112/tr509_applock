package com.example.applock;

import android.accessibilityservice.AccessibilityService;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Build;
import android.os.Handler;
import android.util.Log;
import android.view.accessibility.AccessibilityEvent;

public class AppLockService extends AccessibilityService {
    private static final String TAG = "AppLockService";
    public static final String ACTION_UNLOCK = "com.example.applock.ACTION_UNLOCK";

    private PinCodeManager pinCodeManager;
    private boolean lockUiShowing = false;
    private String lastPromptedPkg = null;

    private final Handler handler = new Handler();

    // Debounce for normal apps
    private static final long PROMPT_DEBOUNCE_MS = 300L;
    private long lastPromptTs = 0L;

    // SystemUI / QS Internet panel
    private static final String SYNTH_QS_INTERNET = "qs_internet_dialog";
    private static final long QS_PROMPT_DEBOUNCE_MS = 250L;
    private long lastQsPromptTs = 0L;

    // Collapse sweep control
    private boolean collapsingPanels = false;
    private static final long COLLAPSE_STEP_MS = 120L;  // between actions
    private static final int COLLAPSE_STEPS = 4;        // number of dismiss/back pulses
    private static final long PIN_AFTER_COLLAPSE_MS = 260L; // wait after final collapse action

    // ---- Receivers ----
    private final BroadcastReceiver screenOffReceiver = new BroadcastReceiver() {
        @Override public void onReceive(Context c, Intent i) {
            if (Intent.ACTION_SCREEN_OFF.equals(i.getAction())) {
                pinCodeManager.clearAllTempUnlocks();
                lockUiShowing = false;
                lastPromptedPkg = null;
                Log.d(TAG, "Screen off -> cleared all temp unlocks");
            }
        }
    };

    private final BroadcastReceiver closeSystemDialogsReceiver = new BroadcastReceiver() {
        @Override public void onReceive(Context c, Intent i) {
            if (Intent.ACTION_CLOSE_SYSTEM_DIALOGS.equals(i.getAction())) {
                pinCodeManager.resetTempUnlock(SYNTH_QS_INTERNET);
                lockUiShowing = false;
                Log.d(TAG, "System dialogs closed -> cleared QS temp unlock");
            }
        }
    };

    private final BroadcastReceiver unlockReceiver = new BroadcastReceiver() {
        @Override public void onReceive(Context context, Intent intent) {
            if (!ACTION_UNLOCK.equals(intent.getAction())) return;
            lockUiShowing = false;
            Log.d(TAG, "Received ACTION_UNLOCK for " + intent.getStringExtra("pkg"));
        }
    };

    // ---- Lifecycle ----
    @Override public void onCreate() {
        super.onCreate();
        pinCodeManager = new PinCodeManager(this);
        registerReceiver(unlockReceiver, new IntentFilter(ACTION_UNLOCK));
        registerReceiver(screenOffReceiver, new IntentFilter(Intent.ACTION_SCREEN_OFF));
        registerReceiver(closeSystemDialogsReceiver, new IntentFilter(Intent.ACTION_CLOSE_SYSTEM_DIALOGS));

        // Foreground keep-alive
        Intent serviceIntent = new Intent(this, AppLockForegroundService.class);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) startForegroundService(serviceIntent);
        else startService(serviceIntent);
    }

    @Override public void onDestroy() {
        super.onDestroy();
        try { unregisterReceiver(unlockReceiver); } catch (Exception ignored) {}
        try { unregisterReceiver(screenOffReceiver); } catch (Exception ignored) {}
        try { unregisterReceiver(closeSystemDialogsReceiver); } catch (Exception ignored) {}
        stopService(new Intent(this, AppLockForegroundService.class));
        handler.removeCallbacksAndMessages(null);
    }

    // ---- Core logic ----
    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        final int type = event.getEventType();
        if (type != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED
                && type != AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED
                && type != AccessibilityEvent.TYPE_WINDOWS_CHANGED) return;

        final CharSequence pkgCs = event.getPackageName();
        if (pkgCs == null) return;
        final String currentPkg = pkgCs.toString();

        // 1) Skip our own app
        if (currentPkg.equals(getPackageName())) return;

        // 2) Any SystemUI shade/QS opening → collapse immediately to avoid race
        if (isSystemUiPkg(currentPkg) && (isShadeOrQuickSettings(event) || isInternetDialog(event))) {
            // If Internet dialog is visible, we’ll also show PIN (zero TTL) after collapsing.
            final boolean isInternetPanel = isInternetDialog(event);

            // Tiny debounce for repeated content changes
            long nowQs = System.currentTimeMillis();
            if (nowQs - lastQsPromptTs < QS_PROMPT_DEBOUNCE_MS && SYNTH_QS_INTERNET.equals(lastPromptedPkg)) {
                // Still ensure collapse continues if a new swipe occurred
                if (!collapsingPanels) startCollapseSweep();
                return;
            }
            lastQsPromptTs = nowQs;

            // Start/continue collapsing panels
            if (!collapsingPanels) startCollapseSweep();

            if (isInternetPanel && !pinCodeManager.isAppTemporarilyUnlocked(SYNTH_QS_INTERNET)) {
                lockUiShowing = true;
                lastPromptedPkg = SYNTH_QS_INTERNET;

                // Launch PIN *after* collapse sweep finishes
                handler.postDelayed(() -> {
                    if (!pinCodeManager.isAppTemporarilyUnlocked(SYNTH_QS_INTERNET)) {
                        Intent i = new Intent(AppLockService.this, EnterPinCodeActivity.class);
                        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                                | Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS
                                | Intent.FLAG_ACTIVITY_NO_HISTORY);
                        i.putExtra("locked_package_name", SYNTH_QS_INTERNET);
                        startActivity(i);
                    }
                }, (COLLAPSE_STEPS * COLLAPSE_STEP_MS) + PIN_AFTER_COLLAPSE_MS);
            }
            return; // handled shade/QS path
        }

        // 3) If lock UI already showing for this exact target, chill
        if (lockUiShowing && currentPkg.equals(lastPromptedPkg)) return;

        // 4) On package switch, revoke the last app’s temp unlock and clear QS synthetic key
        if (lastPromptedPkg != null && !currentPkg.equals(lastPromptedPkg)) {
            pinCodeManager.resetTempUnlock(lastPromptedPkg);
            pinCodeManager.resetTempUnlock(SYNTH_QS_INTERNET);
            lastPromptedPkg = null;
        }

        // 5) Normal app locking flow
        if (!pinCodeManager.isAppLocked(currentPkg)) return;
        if (pinCodeManager.isAppTemporarilyUnlocked(currentPkg)) return;

        final long now = System.currentTimeMillis();
        if (now - lastPromptTs < PROMPT_DEBOUNCE_MS && currentPkg.equals(lastPromptedPkg)) return;
        lastPromptTs = now;

        Log.d(TAG, "Locked app detected: " + currentPkg);
        lockUiShowing = true;
        lastPromptedPkg = currentPkg;

        handler.postDelayed(() -> {
            if (!pinCodeManager.isAppTemporarilyUnlocked(currentPkg)) {
                Intent i = new Intent(AppLockService.this, EnterPinCodeActivity.class);
                i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                        | Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS
                        | Intent.FLAG_ACTIVITY_NO_HISTORY);
                i.putExtra("locked_package_name", currentPkg);
                startActivity(i);
            }
        }, 120);
    }

    @Override
    public void onInterrupt() { /* no-op */ }

    // ---- Helpers ----

    private static boolean isSystemUiPkg(String pkg) {
        return pkg != null
                && (pkg.startsWith("com.android.systemui") || pkg.startsWith("com.google.android.systemui"));
    }

    // Detect any notification shade / QS container opening
    private boolean isShadeOrQuickSettings(AccessibilityEvent e) {
        CharSequence cls = e.getClassName();
        String c = cls != null ? cls.toString() : "";

        // Common containers across AOSP/Pixel/OEMs
        if (c.contains("StatusBarWindowView")) return true;
        if (c.contains("NotificationShadeWindowView")) return true;
        if (c.contains("ShadeHeader")) return true;
        if (c.contains("QSPanel")) return true;
        if (c.contains("QuickSettings")) return true; // e.g., QuickSettingsContainerView
        if (c.contains("PanelView")) return true;
        if (c.contains("CollapsedStatusBarFragment")) return true;
        if (c.contains("LargeScreenShadeHeader")) return true;

        // Text heuristics
        if (e.getText() != null) {
            for (CharSequence t : e.getText()) {
                if (t == null) continue;
                String s = t.toString();
                if (s.contains("Quick settings") || s.contains("Internet") || s.contains("Wi-Fi")) return true;
            }
        }
        CharSequence desc = e.getContentDescription();
        if (desc != null) {
            String s = desc.toString();
            if (s.contains("Quick settings") || s.contains("Internet") || s.contains("Wi-Fi")) return true;
        }
        return false;
    }

    // Detect the specific Internet/Wi-Fi panel
    private boolean isInternetDialog(AccessibilityEvent e) {
        CharSequence cls = e.getClassName();
        String c = cls != null ? cls.toString() : "";

        if (c.contains("InternetDialog")) return true;           // AOSP/Pixel
        if (c.contains("WifiDialog")) return true;               // some OEMs
        if (c.contains("SystemUIDialog")) return true;           // generic
        if (c.contains("SettingsPanelActivity")) return true;    // container
        if (c.endsWith("Dialog") && isSystemUiPkg(String.valueOf(e.getPackageName()))) return true;

        // Text/desc fallback
        if (e.getText() != null) {
            for (CharSequence t : e.getText()) {
                if (t == null) continue;
                String s = t.toString();
                if (s.contains("Internet") || s.contains("Wi-Fi") || s.contains("Wi-Fi preferences")) return true;
            }
        }
        CharSequence desc = e.getContentDescription();
        if (desc != null) {
            String s = desc.toString();
            if (s.contains("Internet") || s.contains("Wi-Fi")) return true;
        }
        return false;
    }

    // Robustly collapse the shade/QS with multiple pulses to win races with fast double-swipes
    private void startCollapseSweep() {
        collapsingPanels = true;
        for (int step = 0; step < COLLAPSE_STEPS; step++) {
            final int s = step;
            handler.postDelayed(() -> {
                boolean dismissed = false;
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    dismissed = performGlobalAction(GLOBAL_ACTION_DISMISS_NOTIFICATION_SHADE);
                }
                if (!dismissed) {
                    // Fallback: BACK collapses shade/QS
                    performGlobalAction(GLOBAL_ACTION_BACK);
                }
                if (s == COLLAPSE_STEPS - 1) {
                    // Finished sweep
                    collapsingPanels = false;
                }
            }, step * COLLAPSE_STEP_MS);
        }
    }
}
