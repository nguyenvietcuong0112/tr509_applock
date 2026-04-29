package com.app.lockit.smartlock

import android.app.Activity
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo
import android.graphics.Color
import android.os.AsyncTask
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ListView
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.google.android.material.snackbar.Snackbar
import java.util.ArrayList
import java.util.LinkedHashSet

class AllAppsFragment : Fragment() {
    private lateinit var root: View
    private lateinit var listView: ListView
    private lateinit var swipeRefreshLayout: SwipeRefreshLayout
    private lateinit var searchEditText: EditText
    private lateinit var tabUnlocked: LinearLayout
    private lateinit var tabLocked: LinearLayout
    private lateinit var iconUnlocked: ImageView
    private lateinit var iconLocked: ImageView
    private lateinit var textUnlocked: TextView
    private lateinit var textLocked: TextView
    private lateinit var pinCodeManager: PinCodeManager
    private var currentTask: LoadAppInfoTask? = null
    private var adapter: AppAdapter? = null
    private var allApps: List<AppInfo> = ArrayList()
    private var isShowingLocked = false

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        root = inflater.inflate(R.layout.fragment_all_apps, container, false)
        initViews()
        setupTabs()
        setupSearch()
        pinCodeManager = PinCodeManager(requireContext())
        swipeRefreshLayout.setColorSchemeResources(android.R.color.holo_blue_bright)
        swipeRefreshLayout.setOnRefreshListener { refreshIt() }
        refreshIt()
        return root
    }

    private fun initViews() {
        listView = root.findViewById(R.id.listView)
        swipeRefreshLayout = root.findViewById(R.id.swipeToRefresh)
        searchEditText = root.findViewById(R.id.searchEditText)
        tabUnlocked = root.findViewById(R.id.tabUnlocked)
        tabLocked = root.findViewById(R.id.tabLocked)
        iconUnlocked = root.findViewById(R.id.iconUnlocked)
        iconLocked = root.findViewById(R.id.iconLocked)
        textUnlocked = root.findViewById(R.id.textUnlocked)
        textLocked = root.findViewById(R.id.textLocked)
    }

    private fun setupTabs() {
        updateTabUI()
        tabUnlocked.setOnClickListener {
            if (isShowingLocked) {
                isShowingLocked = false
                updateTabUI()
                filterList(searchEditText.text.toString())
            }
        }
        tabLocked.setOnClickListener {
            if (!isShowingLocked) {
                isShowingLocked = true
                updateTabUI()
                filterList(searchEditText.text.toString())
            }
        }
    }

    private fun updateTabUI() {
        if (!isShowingLocked) {
            tabUnlocked.setBackgroundResource(R.drawable.bg_tab_active)
            iconUnlocked.setImageResource(R.drawable.ic_unlock_tab_white)
            textUnlocked.setTextColor(Color.WHITE)
            tabLocked.setBackgroundResource(R.drawable.bg_tab_inactive)
            iconLocked.setImageResource(R.drawable.ic_lock_tab_gray)
            textLocked.setTextColor(Color.parseColor("#999999"))
        } else {
            tabUnlocked.setBackgroundResource(R.drawable.bg_tab_inactive)
            iconUnlocked.setImageResource(R.drawable.ic_unlock_tab_gray)
            textUnlocked.setTextColor(Color.parseColor("#999999"))
            tabLocked.setBackgroundResource(R.drawable.bg_tab_active)
            iconLocked.setImageResource(R.drawable.ic_lock_tab_white)
            textLocked.setTextColor(Color.WHITE)
        }
    }

    private fun setupSearch() {
        searchEditText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence, start: Int, before: Int, count: Int) {
                filterList(s.toString())
            }

            override fun afterTextChanged(s: Editable) {}
        })
    }

    private fun filterList(query: String) {
        val filtered = ArrayList<AppInfo>()
        val lowerQuery = query.lowercase()
        for (app in allApps) {
            if (isShowingLocked && !app.isLocked) continue
            if (!isShowingLocked && app.isLocked) continue
            if (app.label?.lowercase()?.contains(lowerQuery) == true) filtered.add(app)
        }
        filtered.sortBy { it.label ?: "" }
        adapter = AppAdapter(requireContext(), filtered, object : AppAdapter.OnLockStateChangedListener {
            override fun onLockStateChanged() {
                onAppLockStateChanged()
            }
        })
        listView.adapter = adapter
    }

    private fun onAppLockStateChanged() {
        filterList(searchEditText.text.toString())
    }

    override fun onDestroyView() {
        super.onDestroyView()
        currentTask?.cancel(true)
        currentTask = null
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQUEST_PIN_CODE) {
            if (resultCode == Activity.RESULT_OK && data != null) {
                val pinCode = data.getStringExtra("pinCode")
                if (!pinCode.isNullOrEmpty()) pinCodeManager.savePinCode(pinCode)
                refreshIt()
            } else {
                Snackbar.make(listView, "PIN required to proceed", Snackbar.LENGTH_SHORT).show()
            }
        }
    }

    private fun refreshIt() {
        currentTask?.cancel(true)
        currentTask = LoadAppInfoTask()
        currentTask?.execute()
    }

    inner class LoadAppInfoTask : AsyncTask<Void, Void, List<AppInfo>>() {
        override fun doInBackground(vararg params: Void): List<AppInfo> {
            val pm = requireContext().packageManager
            val myPkg = requireContext().packageName
            val main = Intent(Intent.ACTION_MAIN, null)
            main.addCategory(Intent.CATEGORY_LAUNCHER)
            val launchables: List<ResolveInfo> = pm.queryIntentActivities(main, 0)
            val launchablePkgs = LinkedHashSet<String>()
            for (ri in launchables) {
                if (isCancelled) break
                val pkg = ri.activityInfo?.packageName
                if (pkg != null) launchablePkgs.add(pkg)
            }
            val apps = ArrayList<AppInfo>()
            for (pkg in launchablePkgs) {
                if (isCancelled) break
                if (myPkg == pkg) continue
                try {
                    val ai = pm.getApplicationInfo(pkg, 0)
                    val isPureSystem =
                        (ai.flags and ApplicationInfo.FLAG_SYSTEM) != 0 &&
                            (ai.flags and ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) == 0
                    if (isPureSystem) continue
                    val label = ai.loadLabel(pm).toString()
                    if (label.isEmpty()) continue
                    val appInfo = AppInfo()
                    appInfo.info = ai
                    appInfo.label = label
                    appInfo.version = try {
                        pm.getPackageInfo(pkg, 0).versionName
                    } catch (_: Exception) {
                        ""
                    }
                    appInfo.isLocked = pinCodeManager.isAppLocked(pkg)
                    apps.add(appInfo)
                } catch (_: PackageManager.NameNotFoundException) {
                }
            }
            return apps
        }

        override fun onPostExecute(result: List<AppInfo>) {
            if (!isAdded) return
            allApps = result
            filterList(searchEditText.text.toString())
            swipeRefreshLayout.isRefreshing = false
        }
    }

    override fun onResume() {
        super.onResume()
        if (allApps.isEmpty()) refreshIt() else filterList(searchEditText.text.toString())
    }

    companion object {
        private const val REQUEST_PIN_CODE = 1234
    }
}
