package com.app.lockit.smartlock

import android.content.pm.ApplicationInfo

class AppInfo {
    @JvmField
    var info: ApplicationInfo? = null

    @JvmField
    var label: String? = null

    @JvmField
    var version: String? = null

    @JvmField
    var isLocked: Boolean = false
}
