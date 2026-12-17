// Copyright 2026 Google LLC
//
// Licensed under the Apache License, Version 2.0 (the "License");
// you may not use this file except in compliance with the License.
// You may obtain a copy of the License at
//
//      http://www.apache.org/licenses/LICENSE-2.0
//
// Unless required by applicable law or agreed to in writing, software
// distributed under the License is distributed on an "AS IS" BASIS,
// WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
// See the License for the specific language governing permissions and
// limitations under the License.
package com.example.kotlindemos

import android.os.Bundle
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import com.example.common_ui.R
import com.example.common_ui.catalog.Complexity
import com.example.common_ui.catalog.Framework
import com.example.common_ui.catalog.Sample
import com.example.common_ui.databinding.CameraClampingDemoBinding
import com.example.kotlindemos.controllers.CameraClampingMapController
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLngBounds
import com.google.maps.android.awaitMap
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch

/**
 * This shows how to constrain the camera to specific boundaries and zoom levels.
 */
@Sample(
    id = "com.example.kotlindemos.CameraClampingDemoActivity",
    title = "Camera Clamping & Bounds",
    description = "Constraining camera viewport to LatLngBounds and dynamic min/max zoom limits.",
    category = "Camera Controls",
    complexity = Complexity.SIMPLE,
    tags = ["#camera", "#clamping", "#bounds", "#zoomlimits", "#latlngbounds"],
    purpose = "Demonstrates restricting camera panning to a specific bounding box (Adelaide/Pacific) and zoom slider " +
        "limits.",
    successCriteria = "User cannot pan the camera outside the clamped region; zoom sliders enforce min/max bounds " +
        "immediately.",
    failureIndicators = "Camera pans outside bounding box or resetting bounds fails when selecting 'Reset Bounds'.",
    framework = Framework.KOTLIN_VIEWS,
)
class CameraClampingDemoActivity : SamplesBaseActivity() {

    internal lateinit var map: GoogleMap
    private val mapController = CameraClampingMapController()
    private lateinit var binding: CameraClampingDemoBinding

    private var minZoom = CameraClampingMapController.DEFAULT_MIN_ZOOM
    private var maxZoom = CameraClampingMapController.DEFAULT_MAX_ZOOM

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = CameraClampingDemoBinding.inflate(layoutInflater)
        setContentView(binding.root)
        updateZoomLabel(minZoom, maxZoom)
        val mapFragment = supportFragmentManager.findFragmentById(R.id.map) as SupportMapFragment
        lifecycleScope.launch {
            map = mapFragment.awaitMap()
            mapController.attachMap(map)
            updateCameraPosition()
            map.setOnCameraMoveListener {
                updateCameraPosition()
            }
            map.setOnCameraIdleListener {
                updateCameraPosition()
            }
            setControls()
        }
    }

    private fun setControls() {
        binding.zoomRangeSlider.addOnChangeListener { slider, _, fromUser ->
            val values = slider.values
            minZoom = values[0]
            maxZoom = values[1]
            updateZoomLabel(minZoom, maxZoom)
            if (fromUser && mapController.isAttached()) {
                mapController.setZoomBounds(minZoom, maxZoom)
            }
        }

        binding.clampZoomReset.setOnClickListener {
            resetMinMaxZoom()
            binding.zoomRangeSlider.setValues(
                CameraClampingMapController.DEFAULT_MIN_ZOOM,
                CameraClampingMapController.DEFAULT_MAX_ZOOM,
            )
            updateZoomLabel(
                CameraClampingMapController.DEFAULT_MIN_ZOOM,
                CameraClampingMapController.DEFAULT_MAX_ZOOM,
            )
            mapController.resetZoomBounds()
            toast("Min/Max zoom preferences reset.")
        }

        binding.clampLatlngAdelaide.setOnClickListener {
            binding.latlngClampToggleGroup.check(R.id.clamp_latlng_adelaide)
            mapController.clampToAdelaide()
            binding.clampStatusText.text = getString(R.string.latlng_clamp_status_adelaide)
        }

        binding.clampLatlngPacific.setOnClickListener {
            binding.latlngClampToggleGroup.check(R.id.clamp_latlng_pacific)
            mapController.clampToPacific()
            binding.clampStatusText.text = getString(R.string.latlng_clamp_status_pacific)
        }

        binding.clampLatlngReset.setOnClickListener {
            binding.latlngClampToggleGroup.clearChecked()
            mapController.resetLatLngBounds()
            binding.clampStatusText.text = getString(R.string.latlng_clamp_status_none)
            toast("LatLngBounds clamp reset.")
        }
    }

    private fun updateZoomLabel(min: Float, max: Float) {
        binding.zoomLabel.text = getString(R.string.zoom_bounds_label, min, max)
    }

    private fun updateCameraPosition() {
        if (!::map.isInitialized) return
        val pos = map.cameraPosition
        binding.cameraText.text = getString(
            R.string.camera_position_format,
            pos.target.latitude,
            pos.target.longitude,
            pos.zoom,
            pos.tilt,
            pos.bearing,
        )
    }

    private fun toast(msg: String) {
        Toast.makeText(baseContext, msg, Toast.LENGTH_SHORT).show()
    }

    private fun resetMinMaxZoom() {
        minZoom = CameraClampingMapController.DEFAULT_MIN_ZOOM
        maxZoom = CameraClampingMapController.DEFAULT_MAX_ZOOM
    }

    companion object {
        val ADELAIDE_BOUNDS: LatLngBounds = CameraClampingMapController.ADELAIDE_BOUNDS
    }
}
