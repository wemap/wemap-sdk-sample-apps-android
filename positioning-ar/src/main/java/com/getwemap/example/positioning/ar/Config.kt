package com.getwemap.example.positioning.ar

import android.content.Context
import com.getwemap.example.common.AppPreferences
import com.getwemap.example.common.IPreferenceKey
import com.getwemap.example.common.getBoolean
import com.getwemap.example.common.getString
import com.getwemap.sdk.core.configs.SessionConfig
import com.getwemap.sdk.geoar.managers.ARNavigationManager
import com.getwemap.sdk.geoar.managers.ARNavigationStyle
import kotlin.time.Duration.Companion.seconds

object Config {

    fun makeSessionConfig(context: Context): SessionConfig {
        val prefs = AppPreferences.get(context)
        return SessionConfig(
            pointsOfInterestLoadingTimeout = prefs
                .getString(PreferenceKey.POINTS_OF_INTEREST_LOADING_TIMEOUT_SECONDS)?.toIntOrNull()?.seconds
                ?: 10.seconds,
            isAnalyticsEnabled = prefs
                .getBoolean(PreferenceKey.IS_ANALYTICS_ENABLED, SessionConfig().isAnalyticsEnabled)
        )
    }

    /** Applies the Settings screen's AR navigation values to [navigationManager], once the AR view has loaded. */
    fun applyARNavigationSettings(context: Context, navigationManager: ARNavigationManager) {
        val prefs = AppPreferences.get(context)
        val rawVisibilityDistance = prefs
            .getString(PreferenceKey.NAVIGATION_VISIBILITY_DISTANCE)?.toDoubleOrNull() ?: 10.0
        navigationManager.style = ARNavigationStyle(
            visibilityDistance = if (rawVisibilityDistance == 10.0) null else rawVisibilityDistance
        )
    }
}

enum class PreferenceKey : IPreferenceKey {
    // Core
    POINTS_OF_INTEREST_LOADING_TIMEOUT_SECONDS,
    IS_ANALYTICS_ENABLED,

    // AR
    NAVIGATION_VISIBILITY_DISTANCE
}
