package com.app.lockit.smartlock

import android.content.Context
import android.content.Intent
import android.graphics.drawable.Drawable
import android.util.Log
import android.util.LruCache
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.ImageView
import android.widget.TextView
import com.app.lockit.smartlock.activity.SetPinCodeActivity
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

class AppAdapter(
    private val ctx: Context,
    private val apps: List<AppInfo>,
    private val listener: OnLockStateChangedListener? = null
) : ArrayAdapter<AppInfo>(ctx, R.layout.app_item_layout, apps) {
    interface OnLockStateChangedListener {
        fun onLockStateChanged()
    }

    private val layoutInflater: LayoutInflater = LayoutInflater.from(ctx)
    private val packageManager = ctx.packageManager
    private val pinCodeManager = PinCodeManager(ctx)
    private val executor: ExecutorService = Executors.newFixedThreadPool(3)
    private val iconCache: LruCache<String, Drawable>

    init {
        val maxMemory = (Runtime.getRuntime().maxMemory() / 1024).toInt()
        val cacheSize = maxMemory / 8
        iconCache = object : LruCache<String, Drawable>(cacheSize) {
            override fun sizeOf(key: String, value: Drawable): Int = 1
        }
    }

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val rowView: View
        val holder: ViewHolder
        if (convertView == null) {
            rowView = layoutInflater.inflate(R.layout.app_item_layout, parent, false)
            holder = ViewHolder()
            holder.textViewTitle = rowView.findViewById(R.id.titleTextView)
            holder.textVersion = rowView.findViewById(R.id.versionId)
            holder.imageView = rowView.findViewById(R.id.iconImage)
            holder.lockIcon = rowView.findViewById(R.id.lockIcon)
            rowView.tag = holder
        } else {
            rowView = convertView
            holder = rowView.tag as ViewHolder
        }

        val current = apps[position]
        val pkg = current.info?.packageName ?: ""
        holder.imageView?.tag = pkg
        val cachedIcon = iconCache[pkg]
        if (cachedIcon != null) {
            holder.imageView?.setImageDrawable(cachedIcon)
        } else {
            holder.imageView?.setImageResource(android.R.color.transparent)
            executor.execute {
                val icon = current.info?.loadIcon(packageManager)
                if (icon != null) {
                    iconCache.put(pkg, icon)
                    holder.imageView?.post {
                        if (pkg == holder.imageView?.tag) {
                            holder.imageView?.setImageDrawable(icon)
                        }
                    }
                }
            }
        }

        holder.textViewTitle?.text = current.label ?: pkg
        holder.textVersion?.text = if (!current.version.isNullOrEmpty()) "v${current.version}" else ""
        val isLocked = pinCodeManager.isAppLocked(pkg)
        holder.lockIcon?.setImageResource(
            if (isLocked) R.drawable.ic_lock_tab_gray else R.drawable.ic_unlock_tab_gray
        )
        current.isLocked = isLocked
        holder.lockIcon?.setOnClickListener {
            if (!pinCodeManager.isPinCodeSet()) {
                ctx.startActivity(Intent(ctx, SetPinCodeActivity::class.java))
                return@setOnClickListener
            }
            val newLockState = !pinCodeManager.isAppLocked(pkg)
            if (newLockState) {
                pinCodeManager.lockApp(pkg)
                holder.lockIcon?.setImageResource(R.drawable.ic_lock_tab_gray)
            } else {
                pinCodeManager.unlockApp(pkg)
                holder.lockIcon?.setImageResource(R.drawable.ic_unlock_tab_gray)
            }
            current.isLocked = newLockState
            Log.d(TAG, "App $pkg lock state changed to: $newLockState")
            listener?.onLockStateChanged()
        }
        return rowView
    }

    class ViewHolder {
        var textViewTitle: TextView? = null
        var textVersion: TextView? = null
        var imageView: ImageView? = null
        var lockIcon: ImageView? = null
    }

    companion object {
        private const val TAG = "AppAdapter"
    }
}
