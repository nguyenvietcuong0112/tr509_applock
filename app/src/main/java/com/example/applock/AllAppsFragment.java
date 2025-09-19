package com.example.applock;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.drawable.Drawable;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ListView;

import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class AllAppsFragment extends Fragment {

    private static final int REQUEST_PIN_CODE = 1234;

    private View view;
    private ListView listView;
    private SwipeRefreshLayout swipeRefreshLayout;

    private PinCodeManager pinCodeManager;
    private boolean isPinVerified = false;

    private LoadAppInfoTask currentTask;
    private AppAdapter adapter;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        view = inflater.inflate(R.layout.fragment_all_apps, container, false);
        listView = view.findViewById(R.id.listView);
        swipeRefreshLayout = view.findViewById(R.id.swipeToRefresh);
        listView.setTextFilterEnabled(true);

        // Optional: default Android color set
        swipeRefreshLayout.setColorSchemeResources(
                android.R.color.holo_blue_bright,
                android.R.color.holo_green_light,
                android.R.color.holo_orange_light,
                android.R.color.holo_red_light
        );

        pinCodeManager = new PinCodeManager(requireContext());

        // Pull-to-refresh listener
        swipeRefreshLayout.setOnRefreshListener(() -> {
            refreshIt();
        });

        // Initial load
        refreshIt();

        return view;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        // Cancel any running task to avoid leaks/crashes
        if (currentTask != null) {
            currentTask.cancel(true);
            currentTask = null;
        }
    }

    private void setPinCode() {
        Intent intent = new Intent(requireContext(), SetPinCodeActivity.class);
        startActivityForResult(intent, REQUEST_PIN_CODE);
    }

    private void checkPinCode() {
        Intent intent = new Intent(requireContext(), EnterPinCodeActivity.class);
        startActivityForResult(intent, REQUEST_PIN_CODE);
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_PIN_CODE) {
            if (resultCode == Activity.RESULT_OK && data != null) {
                String pinCode = data.getStringExtra("pinCode");
                if (pinCode != null && !pinCode.isEmpty()) {
                    pinCodeManager.savePinCode(pinCode);
                }
                isPinVerified = true;
                refreshIt();
            } else {
                // Optionally notify user or close fragment
                Snackbar.make(listView, "PIN required to proceed", Snackbar.LENGTH_SHORT).show();
            }
        }
    }

    private void refreshIt() {
        if (currentTask != null) {
            currentTask.cancel(true);
        }
        currentTask = new LoadAppInfoTask();
        currentTask.execute();
    }

    private class LoadAppInfoTask extends AsyncTask<Void, Void, List<AppInfo>> {
        @Override
        protected List<AppInfo> doInBackground(Void... voids) {
            PackageManager pm = requireContext().getPackageManager();
            String myPkg = requireContext().getPackageName();

            // 1) Find all launchable activities (apps with launcher icon)
            Intent main = new Intent(Intent.ACTION_MAIN, null);
            main.addCategory(Intent.CATEGORY_LAUNCHER);
            List<ResolveInfo> launchables = pm.queryIntentActivities(main, 0);

            // 2) Deduplicate by package name
            Set<String> launchablePkgs = new LinkedHashSet<>();
            for (ResolveInfo ri : launchables) {
                if (isCancelled()) break;
                if (ri.activityInfo != null && ri.activityInfo.packageName != null) {
                    launchablePkgs.add(ri.activityInfo.packageName);
                }
            }

            // 3) Build list, skipping system packages and our own app
            List<AppInfo> apps = new ArrayList<>();
            for (String pkg : launchablePkgs) {
                if (isCancelled()) break;
                if (myPkg.equals(pkg)) continue;

                try {
                    ApplicationInfo ai = pm.getApplicationInfo(pkg, 0);

                    // Exclude system apps (allow updated system apps if you want—currently excluded)
                    boolean isPureSystem = (ai.flags & ApplicationInfo.FLAG_SYSTEM) != 0
                            && (ai.flags & ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) == 0;
                    if (isPureSystem) continue;

                    CharSequence label = ai.loadLabel(pm);
                    if (label == null || label.length() == 0) continue;

                    AppInfo appInfo = new AppInfo();
                    appInfo.info = ai;
                    appInfo.label = label;
                    appInfo.icon = ai.loadIcon(pm);
                    appInfo.isLocked = pinCodeManager.isAppLocked(pkg);
                    apps.add(appInfo);
                } catch (PackageManager.NameNotFoundException ignored) { }
            }

            // 4) Sort by label
            apps.sort((a, b) -> {
                String la = a.label != null ? a.label.toString() : a.info.packageName;
                String lb = b.label != null ? b.label.toString() : b.info.packageName;
                return la.compareToIgnoreCase(lb);
            });

            return apps;
        }


        @Override
        protected void onPostExecute(List<AppInfo> appInfos) {
            if (!isAdded()) return;
            adapter = new AppAdapter(requireContext(), appInfos);
            listView.setAdapter(adapter);
            swipeRefreshLayout.setRefreshing(false);
        }
    }


    @Override
    public void onResume() {
        super.onResume();
        // Refresh list to update lock states
        refreshIt();
    }
}
