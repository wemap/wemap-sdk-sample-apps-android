package com.getwemap.example.map.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import androidx.core.graphics.Insets
import androidx.core.view.MenuProvider
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.core.view.updateLayoutParams
import androidx.core.view.updatePadding
import androidx.lifecycle.lifecycleScope
import com.getwemap.example.common.multiline
import com.getwemap.example.common.runSuspendCatching
import com.getwemap.example.map.R
import com.getwemap.example.map.databinding.FragmentPoisBinding
import com.getwemap.example.map.insetOverlayClearOfBars
import com.getwemap.example.map.liftBottomOrnaments
import com.getwemap.sdk.core.awaitLoaded
import com.getwemap.sdk.core.model.entities.Coordinate
import com.getwemap.sdk.core.model.entities.Levels
import com.getwemap.sdk.core.model.entities.PointOfInterest
import com.getwemap.sdk.core.poi.PointOfInterestSelectionMode
import com.getwemap.sdk.core.poi.PointOfInterestTagFilter
import com.getwemap.sdk.map.poi.coordinateBounds
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.chip.Chip
import com.google.android.material.snackbar.Snackbar
import com.google.gson.JsonObject
import com.google.gson.JsonPrimitive
import kotlinx.coroutines.launch
import org.maplibre.android.MapLibre
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.Style
import org.maplibre.android.plugins.annotation.Circle
import org.maplibre.android.plugins.annotation.CircleManager
import org.maplibre.android.plugins.annotation.CircleOptions

/**
 * The points of interest sample: what `MapPointOfInterestManager` does to the POIs of a map.
 *
 * A POI is in up to four states at once — selected, highlighted, hidden, filtered out by a tag — and the chips
 * over the map count each one and reset it. The sheet over the map ([PoisPanel]) is where a POI or a set of them
 * is chosen: highlighting what a search or a tag lists, then framing it, is what an app does to open its map on
 * several places at once.
 */
class PoisFragment : MapFragment(), MenuProvider {

    override val mapView get() = binding.mapView
    override val levelsSwitcher get() = binding.levelsSwitcher

    private var _binding: FragmentPoisBinding? = null
    private val binding get() = _binding!!

    private var _circleManager: CircleManager? = null
    private val circleManager get() = _circleManager!!

    private val sheet get() = BottomSheetBehavior.from(binding.panel)

    private var panel: PoisPanel? = null
    private var simulatedUserPosition: Circle? = null
    private var bars = Insets.NONE

    // What `onSaveInstanceState` gave back, kept until the map is loaded and can take it; saved again as it is
    // if the view is recreated before that.
    private var restoredState: Bundle? = null

    private val sheetCallback = object : BottomSheetBehavior.BottomSheetCallback() {

        override fun onStateChanged(bottomSheet: View, newState: Int) {
            // The keyboard does not move the sheet, so a sheet lowered under it would be out of reach behind it.
            // It goes down as soon as the sheet leaves its full height, under a finger or not.
            if (newState != BottomSheetBehavior.STATE_EXPANDED && newState != BottomSheetBehavior.STATE_SETTLING)
                panel?.endTyping()
            // Not at each step of a drag: the map would follow it.
            if (newState == BottomSheetBehavior.STATE_COLLAPSED || newState == BottomSheetBehavior.STATE_HALF_EXPANDED)
                sheetMoved()
        }

        override fun onSlide(bottomSheet: View, slideOffset: Float) {
            fitPanelContents()
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        MapLibre.getInstance(requireContext())
        _binding = FragmentPoisBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        restoredState = savedInstanceState?.getBundle(STATE)

        // One call for the whole screen: the app bar floats over the map, and every control this screen
        // puts over it lives in `overlay`.
        binding.overlay.insetOverlayClearOfBars()
        installSheet()
        installChips()

        lifecycleScope.launch {
            runSuspendCatching {
                mapView.awaitLoaded()
            }.onSuccess {
                onMapViewReady(it.map, it.map.style!!)
            }.onFailure { error ->
                showMessage("Failed to load map with error - $error")
            }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBundle(STATE, panel?.let { saveState(it) } ?: restoredState)
    }

    override fun onDestroyView() {
        sheet.removeBottomSheetCallback(sheetCallback)
        simulatedUserPosition = null
        panel = null
        _circleManager?.onDestroy()
        super.onDestroyView()
        _binding = null
    }

    // region MenuProvider

    override fun onCreateMenu(menu: Menu, menuInflater: MenuInflater) {
        menuInflater.inflate(R.menu.pois_menu, menu)
    }

    override fun onPrepareMenu(menu: Menu) {
        val isSingle = pointOfInterestManager.selectionMode.isSingle
        // Only the current mode is set: in a single-choice group, `isChecked = false` checks the item all the same.
        val mode = if (isSingle) R.id.selectionModeSingle else R.id.selectionModeMultiple
        menu.findItem(mode).isChecked = true
        menu.findItem(R.id.selectOnTap).isChecked = pointOfInterestManager.isUserSelectionEnabled
    }

    override fun onMenuItemSelected(menuItem: MenuItem): Boolean {
        when (menuItem.itemId) {
            R.id.selectionModeSingle -> pointOfInterestManager.selectionMode = PointOfInterestSelectionMode.Single
            R.id.selectionModeMultiple -> pointOfInterestManager.selectionMode = PointOfInterestSelectionMode.Multiple
            R.id.selectOnTap ->
                pointOfInterestManager.isUserSelectionEnabled = !pointOfInterestManager.isUserSelectionEnabled
            else -> return false
        }
        updateChips()
        panel?.reload()
        return true
    }

    // endregion MenuProvider

    private fun onMapViewReady(map: MapLibreMap, style: Style) {
        // Before the panel, which starts from what the manager holds and whose sorting may need the location.
        _circleManager = CircleManager(mapView, map, style)
        val hiddenPoiIds = restoredState?.let { restoreState(it) }.orEmpty()
        restoredState = null
        val panel = PoisPanel(
            binding, pointOfInterestManager, viewLifecycleOwner.lifecycleScope, ::userCoordinate, hiddenPoiIds
        )
        panel.onStateChange = ::updateChips
        panel.onShowOnMap = ::lowerFullSheet
        panel.onFit = ::fit
        panel.onMessage = ::showMessage
        this.panel = panel
        binding.panel.isVisible = true
        // The focus a recreated window gave the search, taken back: nobody is typing yet.
        if (binding.search.hasFocus())
            binding.panel.requestFocus()
        // The settings read the manager, which the map has only once it is loaded.
        requireActivity().addMenuProvider(this, viewLifecycleOwner)

        // The credits stay in sight above the collapsed sheet, whatever the sheet does.
        mapView.liftBottomOrnaments(by = R.dimen.pois_sheet_peek_height)
        sheetMoved()
        updateChips()

        // A tap on the map changes the selection behind the panel's back; highlighting has no flow, since only
        // this screen changes it.
        viewLifecycleOwner.lifecycleScope.launch {
            pointOfInterestManager.touchedPois.collect { showMessage("Touched ${it.name}") }
        }
        viewLifecycleOwner.lifecycleScope.launch {
            pointOfInterestManager.selectionUpdates.collect {
                updateChips()
                panel.reload()
            }
        }

        map.addOnMapClickListener {
            unselectAll()
            true
        }

        map.addOnMapLongClickListener {
            val level = focusedBuilding?.takeIf { building -> building.boundingBox.contains(it) }?.activeLevel?.id
            simulateUserPosition(it, level?.toDouble())

            showMessage("Simulated the user location: the list can now sort by distance and time")
            true
        }
    }

    // region State across a recreation of the view

    /**
     * What a new view would not have: a map view's POI manager starts empty-handed — nothing selected, highlighted
     * or hidden, no tag filter — whatever its session went through, so an app that recreates its view gives the
     * manager its state back. The views keep the search and the sorting themselves.
     */
    private fun saveState(panel: PoisPanel): Bundle {
        val manager = pointOfInterestManager
        val selected = if (manager.selectionMode.isSingle)
            setOfNotNull(manager.getSelectedPoi())
        else
            manager.getSelectedPois()

        return Bundle().apply {
            putBoolean(IS_SINGLE_SELECTION, manager.selectionMode.isSingle)
            putBoolean(IS_USER_SELECTION_ENABLED, manager.isUserSelectionEnabled)
            putIntArray(SELECTED_POI_IDS, selected.map { it.id }.toIntArray())
            putIntArray(HIGHLIGHTED_POI_IDS, manager.getHighlightedPois().map { it.id }.toIntArray())
            putIntArray(HIDDEN_POI_IDS, panel.hiddenPois.map { it.id }.toIntArray())
            putString(TAG, panel.tag)
            simulatedUserPosition?.let {
                val level = it.data?.asJsonObject?.get("level")?.asDouble ?: Double.NaN
                putDoubleArray(SIMULATED_USER_POSITION, doubleArrayOf(it.latLng.latitude, it.latLng.longitude, level))
            }
        }
    }

    /** Gives the manager and the map what [saveState] kept, and returns the ids of the POIs hidden again. */
    private fun restoreState(state: Bundle): Set<Int> {
        val manager = pointOfInterestManager
        manager.selectionMode = if (state.getBoolean(IS_SINGLE_SELECTION))
            PointOfInterestSelectionMode.Single
        else
            PointOfInterestSelectionMode.Multiple
        manager.isUserSelectionEnabled = state.getBoolean(IS_USER_SELECTION_ENABLED)

        // The camera comes back with the map view: the selection moves it nowhere.
        state.getIntArray(SELECTED_POI_IDS)?.forEach { manager.selectPoi(it, shouldCenter = false) }
        state.getIntArray(HIGHLIGHTED_POI_IDS)?.takeIf { it.isNotEmpty() }
            ?.let { manager.highlightPoisByIds(it.toList()) }
        val hiddenPoiIds = state.getIntArray(HIDDEN_POI_IDS)?.toSet().orEmpty()
        if (hiddenPoiIds.isNotEmpty())
            manager.hidePois(manager.getPois().filterTo(mutableSetOf()) { it.id in hiddenPoiIds })
        manager.tagFilter = state.getString(TAG)?.let { PointOfInterestTagFilter.tag(it) }

        state.getDoubleArray(SIMULATED_USER_POSITION)?.let { (latitude, longitude, level) ->
            simulateUserPosition(LatLng(latitude, longitude), level.takeUnless { it.isNaN() })
        }
        return hiddenPoiIds
    }

    // endregion State across a recreation of the view

    private fun simulateUserPosition(latLng: LatLng, level: Double?) {
        if (simulatedUserPosition != null)
            circleManager.delete(simulatedUserPosition)

        // The level the position is on, kept where the annotation can carry it.
        val properties = JsonObject()
        if (level != null)
            properties.add("level", JsonPrimitive(level))
        simulatedUserPosition = circleManager.create(CircleOptions().withLatLng(latLng).withData(properties))
    }

    // region Sheet

    /**
     * The sheet has three stops as iOS's has: its header alone, half the screen, and all of it up to the app bar.
     * `BottomSheetBehavior` slides a view of one height between them where iOS resizes it, which is what
     * [fitPanelContents] makes up for.
     */
    private fun installSheet() {
        sheet.state = BottomSheetBehavior.STATE_HALF_EXPANDED
        sheet.addBottomSheetCallback(sheetCallback)

        // Opened in full to type in: the keyboard takes the half the list had.
        // Not before the panel shows: a recreated window hands its first focus to the search, which would open
        // in full a sheet that comes back at another stop.
        binding.search.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus && panel != null)
                sheet.state = BottomSheetBehavior.STATE_EXPANDED
        }

        // The sheet spans the bottom edge and stops under the app bar, so it takes the bars' insets apart from
        // `overlay`: the app bar is part of the top one (`InitialActivity`).
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { _, insets ->
            bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            sheet.expandedOffset = bars.top
            sheet.peekHeight = resources.getDimensionPixelSize(R.dimen.pois_sheet_peek_height) + bars.bottom
            binding.root.post { fitPanelHeight() }
            insets
        }
        binding.root.addOnLayoutChangeListener { _, _, top, _, bottom, _, oldTop, _, oldBottom ->
            if (bottom - top != oldBottom - oldTop)
                binding.root.post { fitPanelHeight() }
        }
    }

    /** As tall as what the app bar leaves: the behaviour lays a taller sheet out with its foot off the screen. */
    private fun fitPanelHeight() {
        val binding = _binding ?: return
        val height = binding.root.height - bars.top
        if (height <= 0)
            return
        if (binding.panel.layoutParams.height != height)
            binding.panel.updateLayoutParams { this.height = height }
        fitPanelContents()
    }

    /**
     * Keeps the foot of the sheet's contents at the bottom of the screen while the sheet stands between half
     * open and open, by padding the part of the sheet that is below the screen. Lower than half open the
     * contents keep their half-open layout and slide away with the sheet.
     */
    private fun fitPanelContents() {
        val binding = _binding ?: return
        val belowScreen = (binding.panel.top - bars.top).coerceIn(0, maxOf(0, halfOpenTop() - bars.top))
        if (binding.panel.paddingBottom != bars.bottom + belowScreen)
            binding.panel.updatePadding(bottom = bars.bottom + belowScreen)

        // Faded out towards the collapsed sheet, whose header alone is meant to show: what comes under the
        // header would show through a translucent navigation bar.
        val aboveCollapsed = binding.root.height - binding.panel.top - sheet.peekHeight
        val fadeDistance = resources.getDimension(R.dimen.pois_sheet_fade_distance)
        val alpha = (aboveCollapsed / fadeDistance).coerceIn(0f, 1f)
        with(binding) {
            listOf(search, sorting, list, panelFooter).forEach { it.alpha = alpha }
        }
    }

    /**
     * Reads how much of the map's bottom the sheet covers and tells the map, so that everything that centers —
     * `centerToPoi`, a selection, the user's location — centers in the part still visible. A sheet opened past
     * its half leaves no map to center in, so the half-open measure is kept: the callback skips that stop, and
     * a sheet that comes back open in full from a recreation is measured as half open here.
     */
    private fun sheetMoved() {
        coverMap(upTo = maxOf(binding.panel.top, halfOpenTop()))
    }

    /**
     * Brings a fully open sheet down to its half, where the map it is about to move shows. The map is told now
     * and not once the sheet has settled: the camera moves at once, and the measure it has is the one of the
     * stop the sheet was opened from.
     */
    private fun lowerFullSheet() {
        if (sheet.state != BottomSheetBehavior.STATE_EXPANDED)
            return
        sheet.state = BottomSheetBehavior.STATE_HALF_EXPANDED
        coverMap(upTo = halfOpenTop())
    }

    private fun coverMap(upTo: Int) {
        val map = mapView.takeIf { panel != null }?.map ?: return
        map.setPadding(0, bars.top, 0, maxOf(binding.root.height - upTo, bars.bottom))
    }

    /** Where the top of the half-open sheet stands, from the top of the screen. */
    private fun halfOpenTop(): Int {
        return (binding.root.height * (1 - sheet.halfExpandedRatio)).toInt()
    }

    // endregion Sheet

    // region Chips

    private fun installChips() {
        fun Chip.resets(reset: () -> Unit) {
            val listener = View.OnClickListener {
                reset()
                updateChips()
                panel?.reload()
            }
            setOnClickListener(listener)
            setOnCloseIconClickListener(listener)
        }
        binding.chipSelected.resets { unselectAll() }
        binding.chipHighlighted.resets { pointOfInterestManager.unhighlightAllPois() }
        binding.chipHidden.resets { panel?.showAllPois() }
        binding.chipTag.resets { panel?.setTag(null) }
    }

    private fun updateChips() {
        val selected = if (pointOfInterestManager.selectionMode.isSingle)
            (if (pointOfInterestManager.getSelectedPoi() == null) 0 else 1)
        else
            pointOfInterestManager.getSelectedPois().size
        binding.chipSelected.show(if (selected > 0) "$selected selected" else null)

        val highlighted = pointOfInterestManager.getHighlightedPois().size
        binding.chipHighlighted.show(if (highlighted > 0) "$highlighted highlighted" else null)

        val hidden = panel?.hiddenPois?.size ?: 0
        binding.chipHidden.show(if (hidden > 0) "$hidden hidden" else null)

        binding.chipTag.show(panel?.tag?.let { "Tag: $it" })
    }

    private fun Chip.show(title: String?) {
        isVisible = title != null
        text = title
    }

    // endregion Chips

    private fun unselectAll() {
        if (pointOfInterestManager.selectionMode.isSingle)
            pointOfInterestManager.unselectPoi()
        else
            pointOfInterestManager.unselectAllPois()
    }

    /**
     * Frames [pois] in what the chips and the sheet leave of the map. Highlighting moves no camera: the insets
     * are the screen's to know, so the screen does the framing. The padding adds to the map's own, which
     * already leaves the sheet out.
     */
    private fun fit(pois: Set<PointOfInterest>) {
        val bounds = pois.coordinateBounds
        if (bounds == null) {
            showMessage("No POI is highlighted")
            return
        }
        lowerFullSheet()
        // The bounds of one POI are a point, which would be framed at the map's maximum zoom.
        if (pois.size == 1) {
            pointOfInterestManager.centerToPoi(pois.first())
            return
        }
        val padding = resources.getDimensionPixelSize(R.dimen.pois_fit_padding)
        val update = CameraUpdateFactory.newLatLngBounds(
            bounds, padding, binding.chips.bottom - bars.top + padding, padding, padding
        )
        mapView.map.animateCamera(update)
    }

    /** Tells the user something, above the sheet wherever it stands; over it once it is open in full. */
    private fun showMessage(message: String) {
        val binding = _binding ?: return
        val snackbar = Snackbar.make(binding.root, message, Snackbar.LENGTH_LONG).multiline()
        if (binding.panel.isVisible && sheet.state != BottomSheetBehavior.STATE_EXPANDED)
            snackbar.anchorView = binding.panel
        snackbar.show()
    }

    // region User location

    /** The user's last location, or the one a long press simulated; `null` with neither. */
    private fun userCoordinate(): Coordinate? {
        mapView.userLocationManager.lastCoordinate?.let {
            return it
        }
        val simulated = simulatedUserPosition
            ?: return null
        val level = simulated.data?.asJsonObject?.get("level")?.asFloat
        val latLng = simulated.latLng
        return Coordinate(latLng.latitude, latLng.longitude, level?.let { Levels.Single(it) } ?: Levels.Outdoor)
    }

    // endregion User location

    private companion object {
        const val STATE = "poisState"
        const val IS_SINGLE_SELECTION = "isSingleSelection"
        const val IS_USER_SELECTION_ENABLED = "isUserSelectionEnabled"
        const val SELECTED_POI_IDS = "selectedPoiIds"
        const val HIGHLIGHTED_POI_IDS = "highlightedPoiIds"
        const val HIDDEN_POI_IDS = "hiddenPoiIds"
        const val TAG = "tag"
        const val SIMULATED_USER_POSITION = "simulatedUserPosition"
    }
}
