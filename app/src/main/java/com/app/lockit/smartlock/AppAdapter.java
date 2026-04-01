package com.app.lockit.smartlock;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.app.lockit.smartlock.activity.SetPinCodeActivity;

import java.util.List;

public class AppAdapter extends ArrayAdapter<AppInfo> {

    public interface OnLockStateChangedListener {
        void onLockStateChanged();
    }

    private static final String TAG = "AppAdapter";
    private final LayoutInflater layoutInflater;
    private final PackageManager packageManager;
    private final List<AppInfo> apps;
    private final PinCodeManager pinCodeManager;
    private final Context context;
    private final OnLockStateChangedListener listener;

    public AppAdapter(Context context, List<AppInfo> apps) {
        this(context, apps, null);
    }

    public AppAdapter(Context context, List<AppInfo> apps, OnLockStateChangedListener listener) {
        super(context, R.layout.app_item_layout, apps);
        layoutInflater = LayoutInflater.from(context);
        packageManager = context.getPackageManager();
        this.apps = apps;
        this.context = context;
        this.pinCodeManager = new PinCodeManager(context);
        this.listener = listener;
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        ViewHolder holder;
        if (convertView == null) {
            convertView = layoutInflater.inflate(R.layout.app_item_layout, parent, false);
            holder = new ViewHolder();
            holder.textViewTitle = convertView.findViewById(R.id.titleTextView);
            holder.textVersion = convertView.findViewById(R.id.versionId);
            holder.imageView = convertView.findViewById(R.id.iconImage);
            holder.lockIcon = convertView.findViewById(R.id.lockIcon);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        AppInfo current = apps.get(position);

        // Icon
        holder.imageView.setImageDrawable(current.info.loadIcon(packageManager));

        // App name
        CharSequence label = current.info.loadLabel(packageManager);
        holder.textViewTitle.setText(TextUtils.isEmpty(label) ? current.info.packageName : label);

        // Version (optional)
        String versionText = "";
        try {
            PackageInfo pi;
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                pi = packageManager.getPackageInfo(
                        current.info.packageName,
                        PackageManager.PackageInfoFlags.of(0));
            } else {
                pi = packageManager.getPackageInfo(current.info.packageName, 0);
            }
            versionText = pi.versionName != null ? "v" + pi.versionName : "";
        } catch (PackageManager.NameNotFoundException e) {
            Log.w(TAG, "getPackageInfo failed for " + current.info.packageName, e);
        }
        if (holder.textVersion != null)
            holder.textVersion.setText(versionText);

        // Lock Icon
        boolean isLocked = pinCodeManager.isAppLocked(current.info.packageName);
        holder.lockIcon.setImageResource(isLocked ? R.drawable.ic_lock_tab_gray : R.drawable.ic_unlock_tab_gray);
        current.isLocked = isLocked;

        holder.lockIcon.setOnClickListener(v -> {
            if (!pinCodeManager.isPinCodeSet()) {
                Intent intent = new Intent(context, SetPinCodeActivity.class);
                context.startActivity(intent);
                return;
            }

            boolean newLockState = !pinCodeManager.isAppLocked(current.info.packageName);
            if (newLockState) {
                pinCodeManager.lockApp(current.info.packageName);
                holder.lockIcon.setImageResource(R.drawable.ic_lock_tab_gray);
            } else {
                pinCodeManager.unlockApp(current.info.packageName);
                holder.lockIcon.setImageResource(R.drawable.ic_unlock_tab_gray);
            }
            current.isLocked = newLockState;

            Log.d(TAG, "App " + current.info.packageName + " lock state changed to: " + newLockState);

            if (listener != null) {
                listener.onLockStateChanged();
            }
        });

        return convertView;
    }

    static class ViewHolder {
        TextView textViewTitle;
        TextView textVersion;
        ImageView imageView;
        ImageView lockIcon;
    }
}