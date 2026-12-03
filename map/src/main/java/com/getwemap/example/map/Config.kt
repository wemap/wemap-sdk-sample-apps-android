
package com.getwemap.example.map

import android.content.Context
import com.getwemap.example.common.AppPreferences
import com.getwemap.example.common.CommonAppConstants
import com.getwemap.example.common.IPreferenceKey
import com.getwemap.example.common.getBoolean
import com.getwemap.example.common.getString
import com.getwemap.sdk.core.configs.SessionConfig
import com.getwemap.sdk.core.location.ProjectionOptions
import com.getwemap.sdk.map.MapSession
import com.getwemap.sdk.map.WemapMapView
import com.getwemap.sdk.map.location.UserLocationManager
import kotlin.time.Duration.Companion.seconds

object Config {

    fun makeSessionConfig(context: Context): SessionConfig {
        val prefs = AppPreferences.get(context)
        return SessionConfig(
            graphProjection = if (prefs.getBoolean(PreferenceKey.IS_USER_LOCATION_PROJECTION_ON_GRAPH_ENABLED, false))
                ProjectionOptions() else ProjectionOptions.Disabled,
            pointsOfInterestLoadingTimeout = prefs
                .getString(PreferenceKey.POINTS_OF_INTEREST_LOADING_TIMEOUT_SECONDS)?.toInt()?.seconds ?: 10.seconds,
            isAnalyticsEnabled = prefs
                .getBoolean(PreferenceKey.IS_ANALYTICS_ENABLED, SessionConfig().isAnalyticsEnabled)
        )
    }

    /**
     * Configures [mapView] for [session].
     */
    fun configureMapView(mapView: WemapMapView, session: MapSession, context: Context) {
        mapView.configure(session)
    }

    /** Applies the Settings screen's user location values to [userLocationManager], once the map has loaded. */
    fun applyUserLocationSettings(context: Context, userLocationManager: UserLocationManager) {
        val prefs = AppPreferences.get(context)
        userLocationManager.switchesLevelsAutomatically = prefs
            .getBoolean(PreferenceKey.SWITCHES_LEVELS_AUTOMATICALLY_ON_USER_MOVEMENTS, true)
        userLocationManager.staleStateTimeout = prefs
            .getString(PreferenceKey.STALE_TIMEOUT_SECONDS)?.toLong()?.seconds ?: 5.seconds
    }

    fun applyAppOptions(context: Context) {
        val prefs = AppPreferences.get(context)
        with(CommonAppConstants) {
            SIMULATOR_DEVIATION_RANGE = prefs.getString(PreferenceKey.SIMULATOR_DEVIATION_RANGE)
                ?.toDouble() ?: SIMULATOR_DEVIATION_RANGE
        }
    }
}

enum class PreferenceKey: IPreferenceKey {
    // App
    SIMULATOR_DEVIATION_RANGE,
    // Core
    IS_USER_LOCATION_PROJECTION_ON_GRAPH_ENABLED,
    POINTS_OF_INTEREST_LOADING_TIMEOUT_SECONDS,
    IS_ANALYTICS_ENABLED,

    // Map
    SWITCHES_LEVELS_AUTOMATICALLY_ON_USER_MOVEMENTS,
    STALE_TIMEOUT_SECONDS
}
