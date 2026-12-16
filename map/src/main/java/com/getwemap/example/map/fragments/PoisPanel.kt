package com.getwemap.example.map.fragments

import android.annotation.SuppressLint
import android.content.res.ColorStateList
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import androidx.annotation.DrawableRes
import androidx.appcompat.widget.PopupMenu
import androidx.core.content.getSystemService
import androidx.core.widget.doAfterTextChanged
import androidx.recyclerview.widget.RecyclerView
import com.getwemap.example.map.R
import com.getwemap.example.map.databinding.FragmentPoisBinding
import com.getwemap.example.map.databinding.ItemPoiBinding
import com.getwemap.sdk.core.model.entities.Coordinate
import com.getwemap.sdk.core.model.entities.Levels
import com.getwemap.sdk.core.model.entities.PointOfInterest
import com.getwemap.sdk.core.model.services.ItineraryInfo
import com.getwemap.sdk.core.poi.PointOfInterestTagFilter
import com.getwemap.sdk.map.poi.MapPointOfInterestManager
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/**
 * The sheet over the map of the points of interest sample: the POIs the map shows, narrowed by a search, sorted by
 * name, distance or travel time, with what applies to one of them in its row and what applies to all the listed
 * ones below the list.
 *
 * The list is `getVisiblePois()` and follows `visibilityUpdates`, so a POI hidden or left out by the tag has no
 * row. It changes the POIs through [MapPointOfInterestManager] alone and keeps the POIs it hid, for their count:
 * no getter has them.
 *
 * Not a fragment: it holds the manager, which holds the map view, so it lives exactly as long as [PoisFragment]'s
 * view, and [scope] is that view's.
 *
 * @param origin gives where distances and travel times are counted from, `null` while the user has no location.
 * @param hiddenPoiIds the POIs a panel before this one had hidden, which the screen hid again when its view was
 * recreated.
 */
class PoisPanel(
    private val binding: FragmentPoisBinding,
    private val pointOfInterestManager: MapPointOfInterestManager,
    private val scope: CoroutineScope,
    private val origin: () -> Coordinate?,
    hiddenPoiIds: Set<Int> = emptySet()
) {

    /** Called after the panel changed the selected, highlighted, hidden or filtered POIs. */
    var onStateChange: () -> Unit = {}

    /** Called with POIs the map should frame; one POI is centered on. */
    var onFit: (Set<PointOfInterest>) -> Unit = {}

    /** Called before the panel selects a POI, which the map centers on: the screen makes the map show. */
    var onShowOnMap: () -> Unit = {}

    /** Called with something to tell the user. */
    var onMessage: (String) -> Unit = {}

    /** The POIs this screen hid. None has a row: `showAllPois()` brings them all back. */
    var hiddenPois: Set<PointOfInterest> = emptySet()
        private set

    /** The tag the map, and so the list, is narrowed to; `null` for none. */
    var tag: String? = null
        private set

    private var rows: List<Row> = emptyList()
    private var query = ""
    private var sorting = Sorting.NAME
    private var sortingJob: Job? = null

    private val adapter = RowsAdapter()

    init {
        binding.list.adapter = adapter

        // A recreated view comes back with its search and its sorting, and the screen has given the manager its
        // tag filter and its hidden POIs back: the panel starts from them.
        query = binding.search.text?.toString().orEmpty().trim()
        sorting = Sorting.entries.firstOrNull { it.buttonId == binding.sorting.checkedButtonId } ?: Sorting.NAME
        tag = pointOfInterestManager.tagFilter?.tags?.singleOrNull()
        if (hiddenPoiIds.isNotEmpty()) {
            val visible = pointOfInterestManager.getVisiblePois()
            hiddenPois = pointOfInterestManager.getPois().filterTo(mutableSetOf()) {
                it.id in hiddenPoiIds && it !in visible
            }
        }

        binding.search.doAfterTextChanged {
            query = it?.toString().orEmpty().trim()
            updateRows()
        }
        binding.search.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH)
                endTyping()
            actionId == EditorInfo.IME_ACTION_SEARCH
        }

        binding.sorting.addOnButtonCheckedListener { _, checkedId, isChecked ->
            val checked = Sorting.entries.first { it.buttonId == checkedId }
            // Also called when `updateRows()` falls back to the name, with nothing left to do.
            if (isChecked && checked != sorting) {
                sorting = checked
                updateRows()
            }
        }

        binding.tagButton.setOnClickListener { showTagMenu() }
        binding.highlightListed.setOnClickListener { highlightListed() }
        binding.fitHighlighted.setOnClickListener { onFit(pointOfInterestManager.getHighlightedPois()) }
        binding.unhighlightAll.setOnClickListener {
            pointOfInterestManager.unhighlightAllPois()
            stateChanged()
        }

        updateTagButton()
        // The collection first, then the starting value in `updateRows()`: a change between the two is not
        // missed. `scope` dispatches immediately on the main thread, so the collection has started by then.
        scope.launch {
            pointOfInterestManager.visibilityUpdates.collect { updateRowsIfListedPoisChanged() }
        }
        updateRows()
    }

    /** Redraws the rows after the POIs' state changed outside the panel: a tap on the map, a chip. */
    @SuppressLint("NotifyDataSetChanged")
    fun reload() {
        adapter.notifyDataSetChanged()
    }

    /**
     * Takes the keyboard down and the focus off the search. The focus goes to the sheet: cleared in touch mode,
     * it would come straight back to the search, the first view that can take it.
     */
    fun endTyping() {
        val search = binding.search
        if (!search.hasFocus())
            return
        binding.panel.requestFocus()
        search.context.getSystemService<InputMethodManager>()?.hideSoftInputFromWindow(search.windowToken, 0)
    }

    fun showAllPois() {
        pointOfInterestManager.showAllPois()
        hiddenPois = emptySet()
        updateRows()
        onStateChange()
    }

    /** Narrows the map to [tag] through the manager's tag filter, and the list follows it; `null` lifts it. */
    fun setTag(tag: String?) {
        this.tag = tag
        pointOfInterestManager.tagFilter = tag?.let { PointOfInterestTagFilter.tag(it) }
        updateTagButton()
        onStateChange()
    }

    private fun stateChanged() {
        reload()
        onStateChange()
    }

    private fun updateTagButton() {
        binding.tagButton.text = tag?.let { "Tag: $it" } ?: "All tags"
    }

    /** The most used tags of the map's POIs, each with how many POIs carry it. */
    private fun showTagMenu() {
        val counts = pointOfInterestManager.getPois().flatMap { it.tags }.groupingBy { it }.eachCount()
        val tags = counts.entries
            .sortedWith(compareByDescending<Map.Entry<String, Int>> { it.value }.thenBy { it.key })
            .take(LISTED_TAGS_COUNT)

        val popup = PopupMenu(binding.tagButton.context, binding.tagButton)
        popup.menu.add("All tags").apply {
            isCheckable = true
            isChecked = tag == null
            setOnMenuItemClickListener {
                setTag(null)
                true
            }
        }
        for ((listedTag, count) in tags) {
            popup.menu.add("$listedTag ($count)").apply {
                isCheckable = true
                isChecked = listedTag == tag
                setOnMenuItemClickListener {
                    setTag(listedTag)
                    true
                }
            }
        }
        popup.show()
    }

    /**
     * The POIs the map shows that the search leaves. A selected or highlighted POI the tag would leave out is
     * among them: the map still draws it.
     */
    private fun listedPois(): List<PointOfInterest> {
        return pointOfInterestManager.getVisiblePois().filter {
            query.isEmpty() || it.name.contains(query, ignoreCase = true)
        }
    }

    /** [updateRows] for a visibility change the list does not show yet; the panel's own hide is listed at once. */
    private fun updateRowsIfListedPoisChanged() {
        if (listedPois().toSet() != rows.map { it.poi }.toSet())
            updateRows()
    }

    private fun updateRows() {
        sortingJob?.cancel()
        val listed = listedPois()
        val byName = listed.sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.name })

        if (sorting == Sorting.NAME) {
            show(byName.map { Row(it, null) })
            return
        }
        val origin = origin()
        if (origin == null) {
            sorting = Sorting.NAME
            binding.sorting.check(sorting.buttonId)
            show(byName.map { Row(it, null) })
            onMessage("No user location yet. Long-press the map to simulate one")
            return
        }

        // Until the routes are computed the rows keep their order, the POIs new to the list last: showing them by
        // name meanwhile made a sorted list jump twice at each change.
        val listedSet = listed.toSet()
        val keptRows = rows.filter { it.poi in listedSet }
        val keptPois = keptRows.map { it.poi }.toSet()
        show(keptRows + byName.filter { it !in keptPois }.map { Row(it, null) })

        val sorting = sorting
        sortingJob = scope.launch {
            try {
                val sorted = if (sorting == Sorting.DISTANCE)
                    pointOfInterestManager.sortPoisByGraphDistance(origin, listed)
                else
                    pointOfInterestManager.sortPoisByDuration(origin, listed)
                show(sorted.map { Row(it.pointOfInterest, it.itineraryInfo) })
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                onMessage("Failed to sort the POIs - $error")
            }
        }
    }

    private fun show(rows: List<Row>) {
        this.rows = rows
        binding.panelTitle.text = "${rows.size} of ${pointOfInterestManager.getPois().size} POIs"
        reload()
    }

    // region The listed POIs

    private fun highlightListed() {
        val listed = rows.map { it.poi }.toSet()
        // `false` also when every one of them is highlighted already, which is no failure here.
        pointOfInterestManager.highlightPois(listed)
        val highlighted = pointOfInterestManager.getHighlightedPois()
        if (listed.isNotEmpty() && highlighted.containsAll(listed))
            onFit(highlighted)
        else
            onMessage(NOTHING_HIGHLIGHTED)
        stateChanged()
    }

    // endregion The listed POIs

    // region One POI

    private fun isSelected(poi: PointOfInterest): Boolean {
        return if (pointOfInterestManager.selectionMode.isSingle)
            pointOfInterestManager.getSelectedPoi() == poi
        else
            poi in pointOfInterestManager.getSelectedPois()
    }

    private fun toggleSelection(poi: PointOfInterest) {
        if (isSelected(poi)) {
            pointOfInterestManager.unselectPoi(poi)
        } else {
            onShowOnMap()
            // A refused POI can still be in the selected set: the manager adds it before asking the map to draw it.
            if (!pointOfInterestManager.selectPoi(poi)) {
                val outcome = if (isSelected(poi)) "is selected, but the map did not draw it" else "was not selected"
                onMessage("${poi.name} $outcome: the SDK's log says why")
            }
        }
        stateChanged()
    }

    private fun toggleHighlight(poi: PointOfInterest) {
        if (poi in pointOfInterestManager.getHighlightedPois())
            pointOfInterestManager.unhighlightPois(setOf(poi))
        else if (!pointOfInterestManager.highlightPois(setOf(poi)))
            onMessage(NOTHING_HIGHLIGHTED)
        stateChanged()
    }

    private fun hide(poi: PointOfInterest) {
        if (pointOfInterestManager.hidePoi(poi))
            hiddenPois = hiddenPois + poi
        updateRows()
        onStateChange()
    }

    private fun showMenu(poi: PointOfInterest, anchor: View) {
        val isHighlighted = poi in pointOfInterestManager.getHighlightedPois()
        val popup = PopupMenu(anchor.context, anchor)
        popup.menu.add(if (isHighlighted) "Unhighlight" else "Highlight").setOnMenuItemClickListener {
            toggleHighlight(poi)
            true
        }
        popup.menu.add("Hide").setOnMenuItemClickListener {
            hide(poi)
            true
        }
        popup.menu.add("Center").setOnMenuItemClickListener {
            onFit(setOf(poi))
            true
        }
        popup.show()
    }

    /** Where a POI is, as a row shows it: "level 1", "levels [0, 1]" or "outdoor". */
    private fun levelText(poi: PointOfInterest): String {
        // Drops the fraction of a whole level and keeps a mezzanine's: 1, 0.5.
        fun text(level: Float) = if (level % 1 == 0f) level.toInt().toString() else level.toString()
        return when (val levels = poi.coordinate.levels) {
            is Levels.Outdoor -> "outdoor"
            is Levels.Single -> "level ${text(levels.level)}"
            is Levels.Range -> "levels [${text(levels.range.start)}, ${text(levels.range.endInclusive)}]"
        }
    }

    /** The states of a POI, in words and as one icon: the state the map draws it in comes first. */
    private fun states(poi: PointOfInterest): States {
        val names = buildList {
            if (isSelected(poi))
                add("selected")
            if (poi in pointOfInterestManager.getHighlightedPois())
                add("highlighted")
        }
        return when (names.firstOrNull()) {
            "selected" -> States(names, R.drawable.ic_poi_selected, SELECTED_COLOR)
            "highlighted" -> States(names, R.drawable.ic_poi_highlighted, HIGHLIGHTED_COLOR)
            else -> States(names, R.drawable.ic_poi_plain, PLAIN_COLOR)
        }
    }

    // endregion One POI

    private enum class Sorting(val buttonId: Int) {
        NAME(R.id.sortByName), DISTANCE(R.id.sortByDistance), TIME(R.id.sortByTime)
    }

    /** A row of the list: a POI, with its itinerary information once a sorting has computed it. */
    private class Row(val poi: PointOfInterest, val info: ItineraryInfo?)

    private class States(val names: List<String>, @DrawableRes val icon: Int, val color: Int)

    private inner class RowsAdapter : RecyclerView.Adapter<RowViewHolder>() {

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RowViewHolder {
            val holder = RowViewHolder(ItemPoiBinding.inflate(LayoutInflater.from(parent.context), parent, false))
            holder.binding.root.setOnClickListener { holder.row?.let { toggleSelection(it.poi) } }
            holder.binding.more.setOnClickListener { view -> holder.row?.let { showMenu(it.poi, view) } }
            return holder
        }

        override fun onBindViewHolder(holder: RowViewHolder, position: Int) {
            val row = rows[position]
            val states = states(row.poi)

            val details = buildList {
                add(levelText(row.poi))
                row.info?.let { add("${it.distance.toInt()} m, ${(it.duration / 60).toInt()} min") }
                addAll(states.names)
            }

            holder.row = row
            with(holder.binding) {
                name.text = row.poi.name
                this.details.text = details.joinToString(" · ")
                state.setImageResource(states.icon)
                state.imageTintList = ColorStateList.valueOf(states.color)
            }
        }

        override fun getItemCount(): Int = rows.size
    }

    private class RowViewHolder(val binding: ItemPoiBinding) : RecyclerView.ViewHolder(binding.root) {
        var row: Row? = null
    }

    private companion object {
        const val LISTED_TAGS_COUNT = 30
        const val NOTHING_HIGHLIGHTED = "Nothing was highlighted: the SDK's log says why"
        val SELECTED_COLOR = Color.rgb(0x1A, 0x73, 0xE8)
        val HIGHLIGHTED_COLOR = Color.rgb(0xF2, 0x99, 0x00)
        val PLAIN_COLOR = Color.rgb(0xB0, 0xB0, 0xB0)
    }
}
