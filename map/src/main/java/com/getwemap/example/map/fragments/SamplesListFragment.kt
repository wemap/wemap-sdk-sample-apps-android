package com.getwemap.example.map.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.getwemap.example.map.R
import com.getwemap.example.map.databinding.FragmentItemBinding

class SamplesListFragment : Fragment() {

    private val listener by lazy {
        OnRecyclerViewClickListener { _, position ->
            val navId = when (position) {
                0 -> R.id.action_SamplesListFragment_to_LevelsFragment
                1 -> R.id.action_SamplesListFragment_to_PoisFragment
                2 -> R.id.action_SamplesListFragment_to_NavigationFragment
                3 -> R.id.action_SamplesListFragment_to_ItineraryPlannerFragment
                4 -> R.id.action_SamplesListFragment_to_ComposeItineraryPlannerFragment
                5 -> R.id.action_SamplesListFragment_to_ComposeMapFragment
                6 -> R.id.action_SamplesListFragment_to_CustomCreditsFragment
                else -> throw Exception("Unsupported transition")
            }
            findNavController().navigate(navId, requireArguments())
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        val view = inflater.inflate(R.layout.fragment_item_list, container, false) as RecyclerView

        with(view) {
            layoutManager = LinearLayoutManager(context)
            adapter = SamplesRecyclerViewAdapter(listener)
        }
        return view
    }
}

class SamplesRecyclerViewAdapter(
    private val listener: OnRecyclerViewClickListener
) : RecyclerView.Adapter<SamplesRecyclerViewAdapter.ViewHolder>() {

    private val items by lazy {
        listOf(
            Pair(
                "Levels",
                "Switches indoor levels with the SDK's levels rail, outlines a 100 m radius with a style " +
                    "layer, and restores map state across recreation"
            ),
            Pair(
                "Points of interest",
                "Lists the map's POIs in a sheet to search and sort by distance or travel time; selects, " +
                    "highlights, hides and filters them by tag, and frames the highlighted ones"
            ),
            Pair(
                "Navigation",
                "Navigates between two points long-pressed on the map, reporting progress along the way"
            ),
            Pair(
                "Itinerary planner",
                "Plans an itinerary with the SDK's itinerary form, then navigates the previewed route; the map's " +
                    "points of interest, nearest first, open the form towards one"
            ),
            Pair(
                "Itinerary planner (Compose)",
                "Plans an itinerary on a map with no location source, so both ends are picked on the map, or " +
                    "the destination in the list of its points of interest"
            ),
            Pair(
                "Map in Compose",
                "The map on its own in Compose — camera state that survives rotation, and the user's position " +
                    "read off the loaded view. The only sample that needs no other Wemap module"
            ),
            Pair(
                "Custom credits",
                "Overrides the credits bottom sheet, restyles the credits button, and sets up accessibility"
            )
        ).map {
            SamplesItem(it.first, it.second)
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

fun interface OnRecyclerViewClickListener {
    fun onClick(view: View, position: Int)
}
