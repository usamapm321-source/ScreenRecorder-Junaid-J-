package com.example.screenrecorder.Fragments.Home

import android.app.Activity.RESULT_OK
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.projection.MediaProjectionManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import com.example.screenrecorder.Utils.Dialogs.CountdownFragment
import com.example.screenrecorder.Utils.Extension.setDebouncedClickListenerWithDisable
import com.example.screenrecorder.Utils.Services.ScreenRecordService
import com.example.screenrecorder.Utils.Services.VideoResolution
import com.example.screenrecorder.databinding.FragmentHomeBinding

class HomeFragment : Fragment() {
    private val TAG = "HomeFragmentDebugging"
    private val binding by lazy { FragmentHomeBinding.inflate(layoutInflater) }

    private val mediaProjectionManager by lazy {
        requireActivity().getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
    }

    private val overlayPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        Log.d(TAG, "Overlay permission result received")
        if (canDrawOverlays()) {
            Log.d(TAG, "Overlay permission granted, proceeding to screen capture")
            requestScreenCapture()
        } else {
            Log.e(TAG, "Overlay permission denied")
            Toast.makeText(
                requireContext(),
                "Overlay permission is required for floating timer",
                Toast.LENGTH_SHORT
            ).show()
            // Still allow recording without overlay
            requestScreenCapture()
        }
    }

    private val screenCaptureLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        Log.d(TAG, "Screen capture result received - Result code: ${result.resultCode}")

        if (result.resultCode == RESULT_OK) {
            result.data?.let { data ->
                Log.d(TAG, "Starting screen recording with valid data")
                val dialog = CountdownFragment.newInstance(2000L)
                dialog.onCountdownFinished = {
                    startScreenRecording(result.resultCode, data, VideoResolution.P720)
                    Log.d("Countdown", "Timer ended")
                }
                dialog.show(childFragmentManager, "countdown")
            } ?: run {
                Log.e(TAG, "Screen capture intent data is null!")
                Toast.makeText(requireContext(), "Screen capture failed", Toast.LENGTH_SHORT)
                    .show()
            }
        } else {
            Log.e(TAG, "Screen capture permission denied or cancelled")
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        Log.d(TAG, "onCreateView called")
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.screenRecordingLayout.setDebouncedClickListenerWithDisable(500) {
            Log.d(TAG, "Screen recording layout clicked")
            requestRequiredPermissions()
        }
    }

    private fun requestRequiredPermissions() {
        Log.d(TAG, "Checking all required permissions...")
        val permissions = mutableListOf<String>()

        if (requireActivity().checkSelfPermission(android.Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            permissions.add(android.Manifest.permission.RECORD_AUDIO)
        }

        // Check POST_NOTIFICATIONS permission (Android 13+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (requireActivity().checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                permissions.add(android.Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        if (permissions.isNotEmpty()) {
            Log.d(TAG, "Requesting runtime permissions: $permissions")
            requestPermissions(permissions.toTypedArray(), 100)
        } else {
            // Check overlay permission
            checkOverlayPermission()
        }
    }

    private fun checkOverlayPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (!canDrawOverlays()) {
                Log.d(TAG, "Overlay permission not granted, requesting...")
                requestOverlayPermission()
            } else {
                Log.d(TAG, "Overlay permission already granted")
                requestScreenCapture()
            }
        } else {
            // No overlay permission needed for older Android versions
            requestScreenCapture()
        }
    }

    private fun canDrawOverlays(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            android.provider.Settings.canDrawOverlays(requireContext())
        } else {
            true
        }
    }

    private fun requestOverlayPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val intent = Intent(
                android.provider.Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                android.net.Uri.parse("package:${requireContext().packageName}")
            )
            overlayPermissionLauncher.launch(intent)
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int, permissions: Array<out String>, grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        Log.d(TAG, "onRequestPermissionsResult - Request code: $requestCode")

        if (requestCode == 100) {
            if (grantResults.all { it == PackageManager.PERMISSION_GRANTED }) {
                Log.d(TAG, "All runtime permissions granted")
                checkOverlayPermission()
            } else {
                Log.e(TAG, "One or more runtime permissions denied")
                Toast.makeText(
                    requireContext(),
                    "Permissions required for screen recording",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun requestScreenCapture() {
        Log.d(TAG, "Requesting screen capture...")
        try {
            val captureIntent = mediaProjectionManager.createScreenCaptureIntent()
            screenCaptureLauncher.launch(captureIntent)
        } catch (e: Exception) {
            Log.e(TAG, "Error requesting screen capture: ${e.message}", e)
            Toast.makeText(requireContext(), "Failed to start screen capture", Toast.LENGTH_SHORT)
                .show()
        }
    }

    private fun startScreenRecording(resultCode: Int, data: Intent, resolution: VideoResolution) {
        Log.d(TAG, "Starting screen recording service...")

        val intent = Intent(requireActivity(), ScreenRecordService::class.java).apply {
            putExtra(ScreenRecordService.EXTRA_RESULT_CODE, resultCode)
            putExtra(ScreenRecordService.EXTRA_DATA, data)
            putExtra(ScreenRecordService.EXTRA_RESOLUTION, resolution.height)
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            requireActivity().startForegroundService(intent)
        } else {
            requireActivity().startService(intent)
        }

        Toast.makeText(requireContext(), "Screen recording started", Toast.LENGTH_SHORT).show()
    }
}
