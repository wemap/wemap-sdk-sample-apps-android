package com.getwemap.example.common

import androidx.core.content.pm.PackageInfoCompat
import androidx.preference.Preference
import androidx.preference.PreferenceCategory
import androidx.preference.PreferenceFragmentCompat
import com.getwemap.sdk.core.WemapSDKs

/**
 * Adds a read-only "Versions" category at the top of the settings screen: the app's version and build, the Wemap
 * SDKs' version, then [extraRows], each a title string resource and a version — the same rows as the iOS samples'
 * Settings.bundle.
 */
fun PreferenceFragmentCompat.addVersionsCategory(vararg extraRows: Pair<Int, String>) {
    val context = preferenceManager.context
    val packageInfo = context.packageManager.getPackageInfo(context.packageName, 0)

    val category = PreferenceCategory(context).apply {
        setTitle(R.string.versions_preferences)
        order = -1
    }
    preferenceScreen.addPreference(category)

    val rows = listOf(
        R.string.version_app to packageInfo.versionName.orEmpty(),
        R.string.version_build to PackageInfoCompat.getLongVersionCode(packageInfo).toString(),
        R.string.version_sdks to WemapSDKs.version,
    ) + extraRows

    rows.forEach { (title, version) ->
        category.addPreference(
            Preference(context).apply {
                layoutResource = R.layout.preference_version_row
                setTitle(title)
                summary = version
                isSelectable = false
                isPersistent = false
            }
        )
    }
}
