package com.getwemap.example.map.fragments

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.lifecycle.ViewModel
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.getwemap.example.map.R
import com.getwemap.example.map.databinding.FragmentItemBinding
import com.getwemap.sdk.core.model.entities.Coordinate
import com.getwemap.sdk.core.model.entities.PointOfInterest
import com.getwemap.sdk.core.model.services.ItineraryInfo
import com.getwemap.sdk.core.poi.PointOfInterestWithItineraryInfo
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import kotlinx.coroutines.launch

enum class SortingType {
    DISTANCE, TIME
}

class PoisViewModel: ViewModel() {
    lateinit var sortingType: SortingType
    lateinit var userCoordinate: Coordinate
}

class PoisListFragment : BottomSheetDialogFragment() {

    private val viewModel: PoisViewModel by viewModels(ownerProducer = { requireParentFragment() })

    private var _poisAdapter: PoisRecyclerViewAdapter? = null
    private val poisAdapter get() = _poisAdapter!!
    private val poiManager get() = (requireParentFragment() as PoisFragment).poiManager

    private val listener by lazy {
        OnRecyclerViewClickListener { _, position ->
            val item = poisAdapter.pois[position]
            poiManager.selectPoi(item.pointOfInterest)
            dismiss()
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        val view = inflater.inflate(R.layout.fragment_item_list, container, false) as RecyclerView
        val poisWithDistance = poiManager.getPois().map { PoiRow(it) }
        _poisAdapter = PoisRecyclerViewAdapter(listener, poisWithDistance)
        with(view) {
            layoutManager = LinearLayoutManager(context)
            adapter = poisAdapter
        }
        return view
    }

    @SuppressLint("NotifyDataSetChanged")
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        lifecycleScope.launch {
            runCatching {
                when (viewModel.sortingType) {
                    SortingType.DISTANCE -> poiManager.sortPoisByGraphDistance(viewModel.userCoordinate)
                    SortingType.TIME -> poiManager.sortPoisByDuration(viewModel.userCoordinate)
                }
            }.onSuccess {
                poisAdapter.pois = it.map(::PoiRow)
                poisAdapter.notifyDataSetChanged()
            }.onFailure {
                println("Failed to sort POIs with error - $it")
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _poisAdapter = null
    }
}

/** A row of the list: a POI, with its itinerary information once sorting has computed it. */
data class PoiRow(val pointOfInterest: PointOfInterest, val itineraryInfo: ItineraryInfo? = null) {
    constructor(poiWithInfo: PointOfInterestWithItineraryInfo) :
            this(poiWithInfo.pointOfInterest, poiWithInfo.itineraryInfo)
}

class PoisRecyclerViewAdapter(
    private val listener: OnRecyclerViewClickListener,
    var pois: List<PoiRow>
) : RecyclerView.Adapter<PoisRecyclerViewAdapter.ViewHolder>() {

    private val items: List<SamplesItem> get() {
        return pois.map {
            val poi = it.pointOfInterest
            val info = it.itineraryInfo
            SamplesItem(
                poi.name,
                "id - ${poi.id}\nlevel - ${poi.coordinate.levels.single ?: "ground"}\n" +
                        "address - ${poi.address}\ndistance - ${info?.distance ?: Double.MAX_VALUE}\n" +
                        "duration - ${info?.duration ?: Float.MAX_VALUE}"
            )
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = FragmentItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        val holder = ViewHolder(binding)
        binding.root.setOnClickListener { listener.onClick(it, holder.id) }
        return holder
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        holder.contentView.text = item.content
        holder.detailedView.text = item.details
        holder.id = position
    }

    override fun getItemCount(): Int = items.size

    class ViewHolder(binding: FragmentItemBinding) : RecyclerView.ViewHolder(binding.root) {
        val contentView = binding.content
        val detailedView = binding.detailed
        var id = -1
    }

    data class SamplesItem(val content: String, val details: String)
}