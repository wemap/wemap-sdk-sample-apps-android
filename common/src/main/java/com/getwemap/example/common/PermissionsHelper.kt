package com.getwemap.example.common

import android.content.pm.PackageManager
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner

typealias PermissionCallback = (granted: List<String>, denied: List<String>) -> Unit

class PermissionHelper(
    private val fragment: Fragment,
    var defaultPermissions: List<String> = listOf()
) {
    private class Request(val permissions: List<String>, val onResult: PermissionCallback)

    private var pendingRequest: Request? = null

    /** Whether Android turned [pendingRequest] down because another one was still open. */
    private var isTurnedDown = false

    private val launcher = fragment.registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        // Empty when the dialog of an earlier request is still open, as it is after a rotation: no answer yet
        if (result.isEmpty())
            isTurnedDown = true
        else
            answerPendingRequest()
    }

    init {
        fragment.lifecycle.addObserver(object : DefaultLifecycleObserver {
            override fun onResume(owner: LifecycleOwner) {
                // The earlier dialog is closed now. Should it not be, this is turned down again
                if (isTurnedDown)
                    pendingRequest?.let { request(it.permissions, it.onResult) }
            }
        })
    }

    fun request(permissions: List<String> = defaultPermissions, onResult: PermissionCallback) {
        val notGranted = permissions.filter {
            !isPermissionGranted(it)
        }

        isTurnedDown = false
        if (notGranted.isEmpty()) {
            pendingRequest = null
            onResult(permissions, emptyList()) // already granted
        } else {
            pendingRequest = Request(permissions, onResult)
            launcher.launch(notGranted.toTypedArray())
        }
    }

    fun allGranted(permissions: List<String> = defaultPermissions): Boolean {
        return permissions.all {
            isPermissionGranted(it)
        }
    }

    private fun answerPendingRequest() {
        val request = pendingRequest
            ?: return

        pendingRequest = null
        isTurnedDown = false
        val (granted, denied) = request.permissions.partition { isPermissionGranted(it) }
        request.onResult(granted, denied)
    }

    private fun isPermissionGranted(permission: String): Boolean {
        return ContextCompat.checkSelfPermission(fragment.requireContext(), permission) == PackageManager.PERMISSION_GRANTED
    }
}