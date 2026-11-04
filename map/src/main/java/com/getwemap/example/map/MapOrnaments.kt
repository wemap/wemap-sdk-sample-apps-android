package com.getwemap.example.map

import androidx.annotation.DimenRes
import com.getwemap.sdk.map.WemapMapView

/**
 * Raises MapLibre's bottom ornaments — the compass, when a screen anchors it to the bottom, and the attribution
 * button — by the dimension [by], clear of a widget spanning the map's bottom edge such as the collapsed
 * points-of-interest sheet. The attribution is the one that matters: map data licences generally require it to
 * stay reachable.
 */
fun WemapMapView.liftBottomOrnaments(@DimenRes by: Int) {
    val lift = resources.getDimensionPixelSize(by)
    with(map.uiSettings) {
        setCompassMargins(compassMarginLeft, compassMarginTop, compassMarginRight, compassMarginBottom + lift)
        setAttributionMargins(
            attributionMarginLeft, attributionMarginTop, attributionMarginRight, attributionMarginBottom + lift
        )
    }
}
