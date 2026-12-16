package com.getwemap.example.positioning.ar.fragments

import android.Manifest.permission
import android.annotation.SuppressLint
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.getwemap.example.common.PermissionHelper
import com.getwemap.example.common.multiline
import com.getwemap.example.common.runSuspendCatching
import com.getwemap.example.positioning.ar.databinding.FragmentVpsLsBinding
import com.getwemap.sdk.core.location.deinit
import com.getwemap.sdk.core.navigation.manager.NavigationEvent
import com.getwemap.sdk.geoar.GeoARView
import com.getwemap.sdk.geoar.managers.ARPointOfInterestManager
import com.getwemap.sdk.positioning.wemapvpsarcore.VpsARCoreLocationSource
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

class VpsLSFragment : ARFragment() {

    override val geoARView get() = binding.geoSceneView

    private var _binding: FragmentVpsLsBinding? = null
    private val binding get() = _binding!!

    private val startScanningButton get() = binding.startScanning
    private val stopScanningButton get() = binding.stopScanning

    private val startNavigationButton get() = binding.startNavigation
    private val stopNavigationButton get() = binding.stopNavigation

    /** `null` until the permissions are granted. */
    private var vpsLocationSource: VpsARCoreLocationSource? = null

    private val pointOfInterestManager: ARPointOfInterestManager
        get() = geoARView.pointOfInterestManager

    private var navigationStart: Job? = null

    private lateinit var permissionHelper: PermissionHelper

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentVpsLsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {

        createPermissionsHelper()

        super.onViewCreated(view, savedInstanceState)

        startNavigationButton.setOnClickListener { startNavigation() }
        stopNavigationButton.setOnClickListener { stopNavigation() }

        startScanningButton.setOnClickListener { vpsLocationSource?.startScan() }
        stopScanningButton.setOnClickListener { vpsLocationSource?.stopScan() }
    }

    override fun onARViewLoaded(arView: GeoARView) {
        checkPermissionsAndSetupLocationSource()
        observePointOfInterestManager()
        observeNavigationManager()
        observeLocationManager()
    }

    @SuppressLint("MissingPermission")
    private fun setupLocationSource() {
        val source = VpsARCoreLocationSource(requireContext(), session)
        vpsLocationSource = source
        locationManager.locationSource = source
        observeVps(source)
    }

    private fun startNavigation() {
        val selectedPoi = pointOfInterestManager.getSelectedPoi()
            ?: return

        navigationStart = lifecycleScope.launch {
            runSuspendCatching {
                navigationManager.startNavigation(destination = selectedPoi.coordinate)
            }.onFailure {
                val text = "Failed to start navigation with error - $it"
                Snackbar.make(geoARView, text, Snackbar.LENGTH_LONG).multiline().show()
            }
            // Not reached once cancelled: the view is gone then
            navigationStart = null
            updateNavigationButtons()
        }
        updateNavigationButtons()
    }

    /** Start needs a selected POI, a VPS position, and no navigation that runs or is being started. */
    private fun updateNavigationButtons() {
        val source = vpsLocationSource
        val isPositioned = source != null && !source.state.isLost && !source.scanStatus.isStarted
        val hasActiveNavigation = navigationManager.hasActiveNavigation
        startNavigationButton.isEnabled = isPositioned && pointOfInterestManager.getSelectedPoi() != null &&
                !hasActiveNavigation && navigationStart?.isActive != true
        stopNavigationButton.isEnabled = hasActiveNavigation
    }

    private fun stopNavigation() {
        navigationManager.stopNavigation()
            .onSuccess {
                updateNavigationButtons()
            }.onFailure {
                println("failed to stop navigation with error - $it")
            }
    }

    /** Start needs a position that is not accurate, and no scan running. */
    private fun updateScanningButtons(source: VpsARCoreLocationSource) {
        val isScanning = source.scanStatus.isStarted
        startScanningButton.isEnabled = !isScanning && !source.state.isAccurate
        stopScanningButton.isEnabled = isScanning
    }

    private fun observeVps(source: VpsARCoreLocationSource) {
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    source.scanStatuses.collect { status ->
                        println("scan status - $status")
                        updateScanningButtons(source)
                        updateNavigationButtons()
                    }
                }
                launch {
                    source.states.collect { state ->
                        println("state - $state")
                        updateScanningButtons(source)
                        updateNavigationButtons()
                    }
                }
            }
        }
    }

    private fun observePointOfInterestManager() {
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                pointOfInterestManager.selectionUpdates.collect { updateNavigationButtons() }
            }
        }
    }

    private fun observeNavigationManager() {
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                navigationManager.navigationEvents.collect { event ->
                    if (event is NavigationEvent.Stopped)
                        updateNavigationButtons()
                }
            }
        }
    }

    private fun observeLocationManager() {
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                locationManager.errors.collect { error ->
                    println("LocationManager failed with error - $error")
                }
            }
        }
    }

    // region Lifecycle
    override fun onDestroyView() {
        super.onDestroyView()
        // The session outlives this view, and would keep the source
        vpsLocationSource?.deinit()
        vpsLocationSource = null
        _binding = null
    }
    // endregion Lifecycle

    // region Permissions
    private fun createPermissionsHelper() {
        val requiredPermissions = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q)
            listOf(permission.CAMERA, permission.ACTIVITY_RECOGNITION)
        else
            listOf(permission.CAMERA)

        permissionHelper = PermissionHelper(this, requiredPermissions)
    }

    private fun checkPermissionsAndSetupLocationSource() {
        permissionHelper
            .request { _, denied ->
                if (denied.isEmpty()) {
                    setupLocationSource()
                } else {
                    val text = "In order to make sample app work properly you have to accept required permission"
                    Snackbar.make(requireView(), text, Snackbar.LENGTH_LONG).multiline().show()
                }
            }
    }
    // endregion Permissions
}