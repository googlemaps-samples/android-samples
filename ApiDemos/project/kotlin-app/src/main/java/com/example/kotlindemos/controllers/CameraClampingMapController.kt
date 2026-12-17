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
package com.example.kotlindemos.controllers

import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds

/**
 * Dedicated map controller encapsulating camera target bounds clamping and zoom range limits
 * so clamping behavior can be verified directly on the JVM without an Activity.
 */
class CameraClampingMapController {

    private var googleMap: GoogleMap? = null

    fun attachMap(map: GoogleMap) {
        googleMap = map
    }

    fun isAttached(): Boolean = googleMap != null

    fun clampToAdelaide() {
        val map = googleMap ?: return
        map.setLatLngBoundsForCameraTarget(ADELAIDE_BOUNDS)
        map.animateCamera(CameraUpdateFactory.newCameraPosition(ADELAIDE_CAMERA))
    }

    fun clampToPacific() {
        val map = googleMap ?: return
        map.setLatLngBoundsForCameraTarget(PACIFIC_BOUNDS)
        map.animateCamera(CameraUpdateFactory.newCameraPosition(PACIFIC_CAMERA))
    }

    fun resetLatLngBounds() {
        googleMap?.setLatLngBoundsForCameraTarget(null)
    }

    fun setZoomBounds(minZoom: Float, maxZoom: Float) {
        val map = googleMap ?: return
        map.setMinZoomPreference(minZoom)
        map.setMaxZoomPreference(maxZoom)
    }

    fun resetZoomBounds() {
        googleMap?.resetMinMaxZoomPreference()
    }

    companion object {
        const val DEFAULT_MIN_ZOOM = 2.0f
        const val DEFAULT_MAX_ZOOM = 21.0f

        val ADELAIDE_BOUNDS = LatLngBounds(LatLng(-35.0, 138.58), LatLng(-34.9, 138.61))
        val ADELAIDE_CAMERA: CameraPosition = CameraPosition.Builder()
            .target(LatLng(-34.92873, 138.59995))
            .zoom(20.0f)
            .bearing(0f)
            .tilt(0f)
            .build()

        // Bounds spanning the antimeridian (180 degrees longitude)
        val PACIFIC_BOUNDS = LatLngBounds(LatLng(-15.0, 165.0), LatLng(15.0, -165.0))
        val PACIFIC_CAMERA: CameraPosition = CameraPosition.Builder()
            .target(LatLng(0.0, -180.0))
            .zoom(4.0f)
            .bearing(0f)
            .tilt(0f)
            .build()
    }
}
