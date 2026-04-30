package com.littlebridge.tossacoin.utils

import android.content.Context
import android.net.Uri
import android.os.Build
import androidx.browser.customtabs.CustomTabsIntent


fun getAppVersion(context: Context): String {
    val pm = context.packageManager
    val pkg = context.packageName
    val info = pm.getPackageInfo(pkg, 0)
    val versionCode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        info.longVersionCode
    } else {
        @Suppress("DEPRECATION")
        info.versionCode.toLong()
    }

    return "${info.versionName} ($versionCode)"
}



fun openCustomTab(context: Context, url: String) {
    val customTabsIntent = CustomTabsIntent.Builder()
        .setShowTitle(true)
        .setColorScheme(CustomTabsIntent.COLOR_SCHEME_SYSTEM)
        .build()

    customTabsIntent.launchUrl(context, Uri.parse(url))
}
