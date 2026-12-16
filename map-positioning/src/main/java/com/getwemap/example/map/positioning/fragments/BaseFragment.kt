package com.getwemap.example.map.positioning.fragments

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import com.getwemap.example.common.PermissionHelper
import com.getwemap.example.common.map.SessionViewModel
import com.getwemap.example.common.multiline
import com.getwemap.example.common.runSuspendCatching
import com.getwemap.example.map.positioning.Config
import com.getwemap.sdk.core.awaitLoaded
import com.getwemap.sdk.map.MapSession
import com.getwemap.sdk.map.WemapMapView
import com.getwemap.sdk.map.widgets.levels.LevelsSwitcherView
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch

abstract class BaseFragment : Fragment() {

    protected abstract val mapView: WemapMapView
    protected abstract val levelsSwitcher: LevelsSwitcherView

    private val sessionViewModel: SessionViewModel by activityViewModels()

    protected lateinit var session: MapSession

    protected val focusedBuilding get() = buildingManager.focusedBuilding

    private val buildingManager get() = mapView.buildingManager

    /** The permissions the location source needs, empty when it needs none. */
    protected abstract val requiredPermissions: List<String>

    private val permissionHelper = PermissionHelper(this)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        session = sessionViewModel.session!!
        Config.configureMapView(mapView, session, requireContext())

        lifecycleScope.launch {
            runSuspendCatching {
                mapView.awaitLoaded()
            }.onSuccess {
                Config.applyUserLocationSettings(requireContext(), mapView.userLocationManager)
                checkPermissionsAndSetupLocationSource()
                levelsSwitcher.buildingManager = mapView.buildingManager
                levelsSwitcher.userLocationManager = mapView.userLocationManager
            }.onFailure {
                println("Failed to load MapView with error - $it")
            }
        }
    }

    private fun checkPermissionsAndSetupLocationSource() {
        permissionHelper
            .request(requiredPermissions) { _, denied ->
                if (denied.isEmpty()) {
                    setupLocationSource()
                } else {
                    val text = "In order to make sample app work properly you have to accept required permission"
                    Snackbar.make(mapView, text, Snackbar.LENGTH_LONG).multiline().show()
                }
            }
    }

    @SuppressLint("MissingPermission")
    protected abstract fun setupLocationSource()
}