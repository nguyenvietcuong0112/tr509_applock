package com.app.lockit.smartlock;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Color;
import android.os.AsyncTask;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.app.lockit.smartlock.R;
import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class AllAppsFragment extends Fragment {

    private static final int REQUEST_PIN_CODE = 1234;

    private View view;
    private ListView listView;
    private SwipeRefreshLayout swipeRefreshLayout;
    private EditText searchEditText;

    private LinearLayout tabUnlocked, tabLocked;
    private ImageView iconUnlocked, iconLocked;
    private TextView textUnlocked, textLocked;

    private PinCodeManager pinCodeManager;
    private LoadAppInfoTask currentTask;
    private AppAdapter adapter;
    private List<AppInfo> allApps = new ArrayList<>();
    private boolean isShowingLocked = false; // false = Unlocked tab, true = Locked tab

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        view = inflater.inflate(R.layout.fragment_all_apps, container, false);
        
        initViews();
        setupTabs();
        setupSearch();

        pinCodeManager = new PinCodeManager(requireContext());
        
        swipeRefreshLayout.setColorSchemeResources(android.R.color.holo_blue_bright);
        swipeRefreshLayout.setOnRefreshListener(this::refreshIt);

        refreshIt();

        return view;
    }

    private void initViews() {
        listView = view.findViewById(R.id.listView);
        swipeRefreshLayout = view.findViewById(R.id.swipeToRefresh);
        searchEditText = view.findViewById(R.id.searchEditText);

        tabUnlocked = view.findViewById(R.id.tabUnlocked);
        tabLocked = view.findViewById(R.id.tabLocked);
        iconUnlocked = view.findViewById(R.id.iconUnlocked);
        iconLocked = view.findViewById(R.id.iconLocked);
        textUnlocked = view.findViewById(R.id.textUnlocked);
        textLocked = view.findViewById(R.id.textLocked);
    }

    private void setupTabs() {
        updateTabUI();

        tabUnlocked.setOnClickListener(v -> {
            if (isShowingLocked) {
                isShowingLocked = false;
                updateTabUI();
                filterList(searchEditText.getText().toString());
            }
        });

        tabLocked.setOnClickListener(v -> {
            if (!isShowingLocked) {
                isShowingLocked = true;
                updateTabUI();
                filterList(searchEditText.getText().toString());
            }
        });
    }

    private void updateTabUI() {
        if (!isShowingLocked) {
            // Unlocked Active
            tabUnlocked.setBackgroundResource(R.drawable.bg_tab_active);
            iconUnlocked.setImageResource(R.drawable.ic_unlock_tab_white);
            textUnlocked.setTextColor(Color.WHITE);

            tabLocked.setBackgroundResource(R.drawable.bg_tab_inactive);
            iconLocked.setImageResource(R.drawable.ic_lock_tab_gray);
            textLocked.setTextColor(Color.parseColor("#999999"));
        } else {
            // Locked Active
            tabUnlocked.setBackgroundResource(R.drawable.bg_tab_inactive);
            iconUnlocked.setImageResource(R.drawable.ic_unlock_tab_gray);
            textUnlocked.setTextColor(Color.parseColor("#999999"));

            tabLocked.setBackgroundResource(R.drawable.bg_tab_active);
            iconLocked.setImageResource(R.drawable.ic_lock_tab_white);
            textLocked.setTextColor(Color.WHITE);
        }
    }

    private void setupSearch() {
        searchEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterList(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void filterList(String query) {
        if (allApps == null) return;

        List<AppInfo> filtered = new ArrayList<>();
        String lowerQuery = query.toLowerCase();

        for (AppInfo app : allApps) {
            // Tab filtering
            if (isShowingLocked && !app.isLocked) continue;
            if (!isShowingLocked && app.isLocked) continue;

            // Search filtering
            if (app.label != null && app.label.toString().toLowerCase().contains(lowerQuery)) {
                filtered.add(app);
            }
        }
        
        // Sort
        filtered.sort(Comparator.comparing(a -> a.label != null ? a.label.toString() : ""));

        adapter = new AppAdapter(requireContext(), filtered, this::onAppLockStateChanged);
        listView.setAdapter(adapter);
    }

    // Callback when adapter changes a lock state
    private void onAppLockStateChanged() {
        // Reload data to reflect changes (e.g. move app from Unlocked to Locked tab)
        // We delay slightly or just re-filter to avoid jarring UI changes immediately?
        // Better to re-filter to keep lists accurate.
        refreshIt();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (currentTask != null) {
            currentTask.cancel(true);
            currentTask = null;
        }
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
                refreshIt();
            } else {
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

            Intent main = new Intent(Intent.ACTION_MAIN, null);
            main.addCategory(Intent.CATEGORY_LAUNCHER);
            List<ResolveInfo> launchables = pm.queryIntentActivities(main, 0);

            Set<String> launchablePkgs = new LinkedHashSet<>();
            for (ResolveInfo ri : launchables) {
                if (isCancelled()) break;
                if (ri.activityInfo != null && ri.activityInfo.packageName != null) {
                    launchablePkgs.add(ri.activityInfo.packageName);
                }
            }

            List<AppInfo> apps = new ArrayList<>();
            for (String pkg : launchablePkgs) {
                if (isCancelled()) break;
                if (myPkg.equals(pkg)) continue;

                try {
                    ApplicationInfo ai = pm.getApplicationInfo(pkg, 0);
                    // Filter system apps logic if needed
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
            return apps;
        }

        @Override
        protected void onPostExecute(List<AppInfo> appInfos) {
            if (!isAdded()) return;
            allApps = appInfos;
            filterList(searchEditText.getText().toString());
            swipeRefreshLayout.setRefreshing(false);
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        refreshIt();
    }
}
