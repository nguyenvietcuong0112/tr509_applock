package com.app.lockit.smartlock;

import android.accessibilityservice.AccessibilityService;
import android.annotation.SuppressLint;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.accessibility.AccessibilityEvent;

import com.app.lockit.smartlock.activity.EnterPinCodeActivity;

public class AppLockService extends AccessibilityService {
    private static final String TAG = "AppLockService";
    public static final String ACTION_UNLOCK = "com.example.com.app.lockit.smartlock.ACTION_UNLOCK";

    private PinCodeManager pinCodeManager;
    private boolean lockUiShowing = false;
    private String lastPromptedPkg = null;

    private final Handler handler = new Handler(Looper.getMainLooper());

    private static final long PROMPT_DEBOUNCE_MS = 200L;
    private long lastPromptTs = 0L;

    private final BroadcastReceiver unlockReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (!ACTION_UNLOCK.equals(intent.getAction()))
                return;
            lockUiShowing = false;
            Log.d(TAG, "Received ACTION_UNLOCK for " + intent.getStringExtra("pkg"));
        }
    };

    @SuppressLint("UnspecifiedRegisterReceiverFlag")
    @Override
    public void onCreate() {
        super.onCreate();
        pinCodeManager = new PinCodeManager(this);
        if (Build.VERSION.SDK_INT >= 33) {
            registerReceiver(unlockReceiver, new IntentFilter(ACTION_UNLOCK), Context.RECEIVER_NOT_EXPORTED);
        } else {
            registerReceiver(unlockReceiver, new IntentFilter(ACTION_UNLOCK));
        }

        Intent serviceIntent = new Intent(this, AppLockForegroundService.class);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
            startForegroundService(serviceIntent);
        else
            startService(serviceIntent);

        Log.d(TAG, "AppLockService Started");
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        try {
            unregisterReceiver(unlockReceiver);
        } catch (Exception ignored) {
        }
        stopService(new Intent(this, AppLockForegroundService.class));
    }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        if (event.getEventType() != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED)
            return;

        CharSequence pkgCs = event.getPackageName();
        if (pkgCs == null)
            return;
        String currentPkg = pkgCs.toString();

        // 1. Reset logic: If we switch to a different app or system UI, allow locking
        // again
        if (lastPromptedPkg != null && !currentPkg.equals(lastPromptedPkg)) {
            // We moved away from the app we just locked/were locking
            if (!isSystemUiPkg(currentPkg) && !currentPkg.equals(getPackageName())) {
                lockUiShowing = false;
            }
        }

        // 2. Our own app has internal lock logic, so we just reset flags here
        if (currentPkg.equals(getPackageName())) {
            lockUiShowing = false;
            return;
        }

        // 3. System UI/Launcher checks (optional but safer)
        if (isSystemUiPkg(currentPkg))
            return;

        // 4. Main Lock Logic
        if (pinCodeManager.isAppLocked(currentPkg)) {
            if (!pinCodeManager.isAppTemporarilyUnlocked(currentPkg)) {
                if (!lockUiShowing) {
                    triggerLock(currentPkg);
                }
            }
        } else {
            // Not a locked app, reset flag to be safe
            lockUiShowing = false;
        }
    }

    private void triggerLock(String targetPkg) {
        lockUiShowing = true;
        lastPromptedPkg = targetPkg;

        // Use a slight delay to allow the target app to settle
        handler.postDelayed(() -> {
            // Re-check lock status inside the thread
            if (pinCodeManager.isAppLocked(targetPkg) && !pinCodeManager.isAppTemporarilyUnlocked(targetPkg)) {
                Intent i = new Intent(AppLockService.this, EnterPinCodeActivity.class);
                i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                        | Intent.FLAG_ACTIVITY_CLEAR_TOP
                        | Intent.FLAG_ACTIVITY_SINGLE_TOP
                        | Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS
                        | Intent.FLAG_ACTIVITY_NO_HISTORY);
                i.putExtra("locked_package_name", targetPkg);
                startActivity(i);
            }
        }, 100);
    }

    @Override
    public void onInterrupt() {
    }

    private static boolean isSystemUiPkg(String pkg) {
        return pkg != null && (pkg.startsWith("com.android.systemui") || pkg.startsWith("com.google.android.systemui"));
    }
}
