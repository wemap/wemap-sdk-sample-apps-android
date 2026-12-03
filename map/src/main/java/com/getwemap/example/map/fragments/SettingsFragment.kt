package com.getwemap.example.map.fragments

import android.os.Bundle
import androidx.preference.PreferenceFragmentCompat
import com.getwemap.example.common.R as CommonR
import com.getwemap.example.common.addVersionsCategory
import com.getwemap.example.common.map.mapLibreVersion
import com.getwemap.example.map.Config
import com.getwemap.example.map.R
import com.getwemap.sdk.map.widgets.WemapMapWidgets

class SettingsFragment : PreferenceFragmentCompat() {

    override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
        setPreferencesFromResource(R.xml.root_preferences, rootKey)
        addVersionsCategory(
            CommonR.string.version_widgets to WemapMapWidgets.version,
            CommonR.string.version_maplibre to mapLibreVersion,
        )
    }

    override fun onDestroyView() {
        Config.applyAppOptions(requireContext())
        super.onDestroyView()
    }
}