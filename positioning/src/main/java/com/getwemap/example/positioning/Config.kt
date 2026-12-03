package com.getwemap.example.positioning

import android.content.Context
import com.getwemap.example.common.AppPreferences
import com.getwemap.example.common.IPreferenceKey
import com.getwemap.example.common.getBoolean
import com.getwemap.sdk.core.configs.SessionConfig
import com.getwemap.sdk.core.location.ProjectionOptions

object Config {

    fun makeSessionConfig(context: Context): SessionConfig {
        val prefs = AppPreferences.get(context)
        return SessionConfig(
            graphProjection = if (prefs.getBoolean(PreferenceKey.IS_USER_LOCATION_PROJECTION_ON_GRAPH_ENABLED, false))
                ProjectionOptions() else ProjectionOptions.Disabled,
            isAnalyticsEnabled = prefs
                .getBoolean(PreferenceKey.IS_ANALYTICS_ENABLED, SessionConfig().isAnalyticsEnabled)
        )
    }
}

enum class PreferenceKey: IPreferenceKey {
    // Global
    IS_USER_LOCATION_PROJECTION_ON_GRAPH_ENABLED,
    IS_ANALYTICS_ENABLED
}
