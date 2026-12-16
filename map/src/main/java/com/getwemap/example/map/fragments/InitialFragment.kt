package com.getwemap.example.map.fragments

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView
import androidx.appcompat.widget.SwitchCompat
import androidx.core.view.MenuProvider
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.getwemap.example.common.Constants
import com.getwemap.example.common.map.PackdataStore
import com.getwemap.example.common.map.SessionViewModel
import com.getwemap.example.common.map.StoredPackdata
import com.getwemap.example.common.multiline
import com.getwemap.example.common.runSuspendCatching
import com.getwemap.example.map.Config
import com.getwemap.example.map.LocationSourceType
import com.getwemap.example.map.R
import com.getwemap.example.map.databinding.FragmentInitialBinding
import com.getwemap.sdk.core.OperationProgress
import com.getwemap.sdk.core.configs.Environment
import com.getwemap.sdk.core.location.simulation.SimulatorLocationSource
import com.getwemap.sdk.map.MapSession
import com.getwemap.sdk.positioning.fusedgms.GmsFusedLocationSource
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

class InitialFragment : Fragment(), MenuProvider {

    // region Packdata UI
    private val packdataLabel: TextView get() = binding.packdataLabel
    private val packdataLayout: LinearLayout get() = binding.packdataLayout
    private val checkAndDownloadButton: Button get() = binding.checkAndDownloadButton
    // endregion Packdata UI

    // region Common UI
    private var _binding: FragmentInitialBinding? = null
    private val binding: FragmentInitialBinding get() = _binding!!

    private val spinner: Spinner get() = binding.spinner
    private val onlineSwitch: SwitchCompat get() = binding.onlineSwitch
    private val mapIdTextView: EditText get() = binding.mapIdTextView
    private val loadMapButton: Button get() = binding.buttonLoadMap
    private val envSwitch: SwitchCompat get() = binding.envSwitch
    // endregion Common UI

    private val environment: Environment get() = if (envSwitch.isChecked) Environment.Prod else Environment.Dev

    private val sessionViewModel: SessionViewModel by activityViewModels()

    // Both run in the view's scope, so neither is active any more once the view is gone
    private var loadJob: Job? = null
    private var packdataJob: Job? = null

    /** Map id currently typed in [mapIdTextView], or `null` when it is empty / not a number. */
    private val enteredMapId: Int? get() = mapIdTextView.text.toString().toIntOrNull()

    /** The offline map stored for the map id in the field, on the selected backend. */
    private val packdata: StoredPackdata?
        get() = enteredMapId?.let { PackdataStore.stored(requireContext(), it, environment) }

    /** Set by an update check, so the next tap downloads the newer packdata instead of re-checking. */
    private var isPackdataUpdateAvailable = false

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentInitialBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        requireActivity().addMenuProvider(this, viewLifecycleOwner)

        mapIdTextView.setText("${Constants.MAP_ID}")

        ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, LocationSourceType.titles)
            .also { adapter ->
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                spinner.adapter = adapter
            }

        loadMapButton.setOnClickListener {
            showMap()
        }

        checkAndDownloadButton.setOnClickListener {
            if (packdata == null || isPackdataUpdateAvailable) {
                downloadPackdata()
            } else {
                checkForUpdates()
            }
        }

        // if you need to retrieve all points of interest for some map in advance
//        lifecycleScope.launch {
//            runCatching {
//                MapSession.create(requireContext(), Constants.MAP_ID, Constants.TOKEN)
//                    .pointOfInterestService
//                    .pointsOfInterest()
//            }.onSuccess {
//                println("received pois - $it")
//            }.onFailure {
//                println("failed to receive pois with error - $it")
//            }
//        }

        isPackdataUpdateAvailable = false
    }

    override fun onViewStateRestored(savedInstanceState: Bundle?) {
        super.onViewStateRestored(savedInstanceState)
        updateOnlineUi()
        updateEnvironmentText()

        // Here, not in onViewCreated: the switches get their saved state back in between, and a listener set before
        // that would take it for a tap and replace the restored map id
        onlineSwitch.setOnCheckedChangeListener { _, _ -> updateOnlineUi() }
        envSwitch.setOnCheckedChangeListener { _, isProd ->
            updateEnvironmentText()
            // Each environment has maps of its own, and MAP_ID is on Prod only
            mapIdTextView.setText(if (isProd) "${Constants.MAP_ID}" else "")
        }
        mapIdTextView.doAfterTextChanged {
            isPackdataUpdateAvailable = false
            updatePackdataUi()
        }

        awaitPackdataSave()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    override fun onCreateMenu(menu: Menu, menuInflater: MenuInflater) {
        menuInflater.inflate(R.menu.settings_menu, menu)
    }

    override fun onMenuItemSelected(menuItem: MenuItem): Boolean {
        return when (menuItem.itemId) {
            R.id.preferences -> {
                findNavController().navigate(R.id.action_Anywhere_to_SettingsFragment)
                true
            }
            else -> false
        }
    }

    // region Private
    private fun updateOnlineUi() {
        onlineSwitch.text = if (onlineSwitch.isChecked) "Online" else "Offline"
        packdataLayout.isVisible = !onlineSwitch.isChecked
        loadMapButton.isEnabled = loadJob?.isActive != true && (onlineSwitch.isChecked || packdata != null)
    }

    private fun updateEnvironmentText() {
        envSwitch.text = if (envSwitch.isChecked) "Prod" else "Dev"
    }

    private fun showMap() {
        val message = "Desired location source is unavailable on this device"
        val source = LocationSourceType.entries[spinner.selectedItemPosition]
        when (source) {
            LocationSourceType.SIMULATOR ->
                if (SimulatorLocationSource.isAvailable) loadMap(source) else showAlert(message)
            LocationSourceType.SYSTEM_DEFAULT -> loadMap(source)
            LocationSourceType.FUSED_GMS ->
                if (GmsFusedLocationSource.isAvailable(requireContext())) loadMap(source) else showAlert(message)
        }
    }

    private fun showAlert(message: String) {
        AlertDialog.Builder(context)
            .setMessage(message)
            .setNegativeButton("Cancel") { dialog, _ -> dialog.dismiss() }
            .show()
    }

    private fun getMapId(): Int? {
        return enteredMapId ?: run {
            Snackbar.make(binding.root, "Enter a valid map id", Snackbar.LENGTH_LONG).multiline().show()
            null
        }
    }

    /** @param source The source checked at the tap: the spinner can be on another one once the map is ready. */
    private fun loadMap(source: LocationSourceType) {
        val id = getMapId()
            ?: return

        // The view's scope: what follows draws on the view, or navigates away from it
        loadJob = viewLifecycleOwner.lifecycleScope.launch {
            runSuspendCatching {
                val config = Config.makeSessionConfig(requireContext(), environment)
                val session = if (onlineSwitch.isChecked)
                    MapSession.create(requireContext(), id, Constants.TOKEN, config)
                else
                    PackdataStore.createSession(requireContext(), id, config)
                showMap(session, source)
            }.onFailure {
                val text = "Failed to load map with error - $it"
                Snackbar.make(binding.root, text, Snackbar.LENGTH_LONG).multiline().show()
            }
            // Not reached once cancelled: the view is gone then, and the job may already be a newer one
            loadJob = null
            updateOnlineUi()
        }
        updateOnlineUi()
    }

    private fun showMap(session: MapSession, source: LocationSourceType) {

        // A session is not serializable, so hand it to the view fragments via the activity-scoped ViewModel.
        // replace(), not a bare assignment: coming back here and loading again would otherwise drop the previous
        // session without deiniting it.
        sessionViewModel.replace(session)

        val bundle = source.putInto(Bundle())

        Config.applyAppOptions(requireContext())
        findNavController().navigate(R.id.action_InitialFragment_to_SamplesListFragment, bundle)
    }
    // endregion Private

    // region Packdata
    /** Waits for a save left running by this screen's previous view: until it ends, what is stored is out of date. */
    private fun awaitPackdataSave() {
        checkAndDownloadButton.isEnabled = false
        checkAndDownloadButton.text = "Saving…"

        // With no save under way this ends before launch() returns, so "Saving…" is never drawn
        packdataJob = viewLifecycleOwner.lifecycleScope.launch {
            PackdataStore.awaitSave()
            packdataJob = null
            updatePackdataUi()
        }
    }

    private fun downloadPackdata() {
        val id = getMapId()
            ?: return

        startPackdataWork("Failed to download packdata with error") {
            PackdataStore.download(requireContext(), id, environment) { showDownloadProgress(it) }
            isPackdataUpdateAvailable = false
        }
    }

    private fun checkForUpdates() {
        val id = getMapId()
            ?: return

        startPackdataWork("Failed to check for packdata updates with error") {
            isPackdataUpdateAvailable = PackdataStore.isUpdateAvailable(requireContext(), id, environment)
            if (!isPackdataUpdateAvailable) {
                showAlert("No new packdata available yet")
            }
        }
    }

    /** Runs [work] with the map id and the backend locked: what it ends with is about that map only. */
    private fun startPackdataWork(failureMessage: String, work: suspend () -> Unit) {
        checkAndDownloadButton.isEnabled = false
        setMapChoiceEnabled(false)

        // The view's scope: the outcome is drawn on the view, and so is the progress of a download
        packdataJob = viewLifecycleOwner.lifecycleScope.launch {
            runSuspendCatching { work() }.onFailure {
                Snackbar.make(binding.root, "$failureMessage: $it", Snackbar.LENGTH_LONG).multiline().show()
            }
            // Not reached once cancelled, as in loadMap()
            packdataJob = null
            setMapChoiceEnabled(true)
            updatePackdataUi()
        }
    }

    /** Reflects the offline map of the map id in the field, which is what can be loaded offline. */
    private fun updatePackdataUi() {
        updateOnlineUi()
        // The button shows the progress, or the save, meanwhile
        if (packdataJob?.isActive == true)
            return

        val packdata = packdata
        packdataLabel.text = packdata?.let { "Offline packdata (v${it.version})" } ?: "Offline packdata"
        checkAndDownloadButton.text = when {
            packdata == null -> "Download"
            isPackdataUpdateAvailable -> "Download new packdata"
            else -> "Check for updates"
        }
        checkAndDownloadButton.isEnabled = true
    }

    private fun showDownloadProgress(progress: OperationProgress) {
        val fraction = progress.fraction
        checkAndDownloadButton.text =
            if (fraction != null) "Downloading ${(fraction * 100).toInt()} %" else "Downloading…"
    }

    private fun setMapChoiceEnabled(isEnabled: Boolean) {
        mapIdTextView.isEnabled = isEnabled
        envSwitch.isEnabled = isEnabled
    }
    // endregion Packdata

}
