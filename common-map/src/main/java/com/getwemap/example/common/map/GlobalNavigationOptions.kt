package com.getwemap.example.common.map

import android.content.Context
import android.graphics.Color
import com.getwemap.example.common.AppPreferences
import com.getwemap.example.common.IPreferenceKey
import com.getwemap.example.common.getBoolean
import com.getwemap.example.common.getString
import com.getwemap.sdk.core.location.ProjectionOptions
import com.getwemap.sdk.core.navigation.NavigationOptions
import com.getwemap.sdk.core.navigation.RecalculationOptions
import com.getwemap.sdk.map.itineraries.ItineraryOptions
import com.getwemap.sdk.map.itineraries.LineOptions
import org.maplibre.android.style.layers.PropertyFactory
import kotlin.time.Duration.Companion.seconds

enum class NavigationPreferenceKey: IPreferenceKey {
    // Navigation
    ARRIVED_DISTANCE_THRESHOLD,
    IS_USER_LOCATION_PROJECTION_ON_ITINERARY_ENABLED,
    // Recalculation
    IS_ITINERARY_RECALCULATION_ENABLED,
    USER_POSITION_THRESHOLD,
    OUTDOOR_OFF_ROUTE_DISTANCE,
    NAVIGATION_RECALCULATION_TIME_INTERVAL
}

object GlobalOptions {

    fun navigationOptions(context: Context): NavigationOptions {
        val prefs = AppPreferences.get(context)
        val defaults = RecalculationOptions()
        val projectsOnItinerary = prefs
            .getBoolean(NavigationPreferenceKey.IS_USER_LOCATION_PROJECTION_ON_ITINERARY_ENABLED, true)
        return NavigationOptions(
            arrivedDistanceThreshold = prefs.getString(NavigationPreferenceKey.ARRIVED_DISTANCE_THRESHOLD)
                ?.toDoubleOrNull() ?: 15.0,
            projection = if (projectsOnItinerary) ProjectionOptions() else ProjectionOptions.Disabled,
            recalculation = RecalculationOptions(
                isEnabled = prefs.getBoolean(NavigationPreferenceKey.IS_ITINERARY_RECALCULATION_ENABLED, true),
                indoorOffRouteDistance = prefs.getString(NavigationPreferenceKey.USER_POSITION_THRESHOLD)
                    ?.toDoubleOrNull() ?: defaults.indoorOffRouteDistance,
                minimumInterval = prefs.getString(NavigationPreferenceKey.NAVIGATION_RECALCULATION_TIME_INTERVAL)
                    ?.toLongOrNull()?.seconds ?: defaults.minimumInterval,
                outdoorOffRouteDistance = prefs.getString(NavigationPreferenceKey.OUTDOOR_OFF_ROUTE_DISTANCE)
                    ?.toDoubleOrNull() ?: defaults.outdoorOffRouteDistance
            )
        )
    }

    val itineraryOptions: ItineraryOptions get() {
        return ItineraryOptions(
            projectionLine = LineOptions(
                5F, color = Color.LTGRAY, dashPattern = PropertyFactory.lineDasharray(arrayOf(0.5F, 2F))
            ),
            outdoorLine = LineOptions(10F, color = Color.DKGRAY)
        )
    }
}