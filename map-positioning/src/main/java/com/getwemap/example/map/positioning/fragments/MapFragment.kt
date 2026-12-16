package com.getwemap.example.map.positioning.fragments

import android.Manifest.permission.ACCESS_FINE_LOCATION
import android.annotation.SuppressLint
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.getwemap.example.map.positioning.LocationSourceType
import com.getwemap.example.map.positioning.databinding.FragmentMapBinding
import com.getwemap.sdk.core.location.LocationSource
import com.getwemap.sdk.core.location.deinit
import com.getwemap.sdk.core.location.simulation.SimulationOptions
import com.getwemap.sdk.core.location.simulation.SimulatorLocationSource
import com.getwemap.sdk.positioning.fusedgms.GmsFusedLocationSource
import com.getwemap.sdk.positioning.gps.GpsLocationSource
import org.maplibre.android.MapLibre
import org.maplibre.android.location.modes.CameraMode
import org.maplibre.android.location.modes.RenderMode

class MapFragment : BaseFragment() {

    override val mapView get() = binding.mapView
    override val levelsSwitcher get() = binding.levelsSwitcher

    override val requiredPermissions: List<String>
        get() = if (locationSource == LocationSourceType.SIMULATOR) listOf() else listOf(ACCESS_FINE_LOCATION)

    private lateinit var locationSource: LocationSourceType
    private var installedSource: LocationSource? = null

    private var _binding: FragmentMapBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        MapLibre.getInstance(requireContext())
        _binding = FragmentMapBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        locationSource = LocationSourceType.from(requireArguments())
    }

    @SuppressLint("MissingPermission")
    override fun setupLocationSource() {
        val source = when (locationSource) {
            LocationSourceType.SIMULATOR ->
                SimulatorLocationSource(session, SimulationOptions(deviationRange = -20.0..20.0)).apply {
                    setCoordinates(listOf(session.mapCenter), sample = false)
                }
            // The platform's own fused provider, which the SDK uses when no source is set.
            LocationSourceType.SYSTEM_DEFAULT -> null
            LocationSourceType.GPS -> GpsLocationSource(requireContext(), session)
            LocationSourceType.FUSED_GMS -> GmsFusedLocationSource(requireContext(), session)
            else -> throw IllegalArgumentException("$locationSource has its own screen")
        }
        installedSource = source
        mapView.userLocationManager.apply {
            this.locationSource = source
            isEnabled = true
            cameraMode = CameraMode.TRACKING_COMPASS
            renderMode = RenderMode.COMPASS
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        // The session outlives this view and would keep the source
        installedSource?.deinit()
        installedSource = null
        _binding = null
    }
}