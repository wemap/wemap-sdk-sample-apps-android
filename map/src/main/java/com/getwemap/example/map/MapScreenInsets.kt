package com.getwemap.example.map

import android.util.TypedValue
import android.view.View
import androidx.core.graphics.Insets
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.getwemap.sdk.map.WemapMapView

/**
 * Clears the transparent app bar and the system bars for every control inside this container, in one call.
 *
 * The sample screens draw their map full-bleed, under the app bar and every system bar, and `InitialActivity`
 * reports that app bar as part of the content's system-bars inset — so these four numbers cover the status bar
 * and the app bar together at the top, and the navigation bar or taskbar on whichever edge it is.
 *
 * **Call it once per screen, on the container holding the screen's overlay controls** — not on each control.
 * Grouping them is the whole point: a screen that insets control-by-control needs a call per control and a
 * new one every time a control is added, and forgetting it is invisible until someone looks. This is the
 * View-side answer to what iOS gets from a safe area, which propagates to descendants on its own; Android has
 * no equivalent for chrome the *app* draws, `fitsSystemWindows` knowing only about system windows.
 *
 * The map is deliberately *not* inside that container: the map is what is meant to be under the bars. Neither is
 * an overlay that was given the map's own bounds because something it draws marks the map's centre — padding it
 * would carry that mark with it, and an overlay like that insets its own contents.
 *
 * Padding and not a margin, so the container stays the size of the map and only its contents move; the
 * original padding is read once and the inset added to it, so a listener firing again — a rotation, a window
 * resize, a destination change — cannot accumulate.
 */
internal fun View.insetOverlayClearOfBars() {

    val original = Insets.of(paddingLeft, paddingTop, paddingRight, paddingBottom)

    ViewCompat.setOnApplyWindowInsetsListener(this) { view, insets ->
        val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
        view.setPadding(
            original.left + bars.left,
            original.top + bars.top,
            original.right + bars.right,
            original.bottom + bars.bottom
        )
        insets
    }
}

/**
 * Moves the map's compass and attribution button clear of the bars, on every edge.
 *
 * MapLibre's ornaments are child views positioned by **fixed pixel margins from the map's own edge** — there
 * is no inset-aware API and the SDK installs no inset listener — so on these screens, where the map is drawn
 * full-bleed, a top-end compass lands in the status bar and the bottom-end attribution in the navigation bar.
 * The compass is only visible once the map is rotated, which is why it went unnoticed: MapLibre fades it while
 * the map faces north. The logo needs nothing: the SDK hides it.
 *
 * The same numbers as [insetOverlayClearOfBars], added to all four margins of each, since only the margins on
 * an ornament's gravity side move it. **It has to be applied in the sample and not in the SDK**: the SDK does not
 * know this app floats a bar over the map, and drawing the map under the bars is this app's own choice. iOS
 * draws the same line: its SDK positions no ornaments and `CustomCreditsViewController` moves them itself.
 *
 * **Call it once the map has loaded**, since it reads `map.uiSettings`. Each pass adds only the change since the
 * last one, so a screen's own placement — set before or after, as `liftBottomOrnaments` and
 * `CustomCreditsFragment` do — survives a listener firing again, and nothing accumulates.
 */
internal fun WemapMapView.insetOrnamentsClearOfBars() {

    val uiSettings = map.uiSettings
    var applied = Insets.NONE

    ViewCompat.setOnApplyWindowInsetsListener(this) { _, insets ->
        val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
        val left = bars.left - applied.left
        val top = bars.top - applied.top
        val right = bars.right - applied.right
        val bottom = bars.bottom - applied.bottom
        with(uiSettings) {
            setCompassMargins(
                compassMarginLeft + left,
                compassMarginTop + top,
                compassMarginRight + right,
                compassMarginBottom + bottom
            )
            setAttributionMargins(
                attributionMarginLeft + left,
                attributionMarginTop + top,
                attributionMarginRight + right,
                attributionMarginBottom + bottom
            )
        }
        applied = bars
        insets
    }
    // The map finishes loading long after the window's first inset pass, so nothing would dispatch to the
    // listener just installed without asking.
    requestApplyInsets()
}

/** `?attr/actionBarSize` in pixels — the height the app bar has whether or not it is painted. */
internal val android.content.Context.actionBarSize: Int
    get() {
        val value = TypedValue()
        theme.resolveAttribute(androidx.appcompat.R.attr.actionBarSize, value, true)
        return TypedValue.complexToDimensionPixelSize(value.data, resources.displayMetrics)
    }
