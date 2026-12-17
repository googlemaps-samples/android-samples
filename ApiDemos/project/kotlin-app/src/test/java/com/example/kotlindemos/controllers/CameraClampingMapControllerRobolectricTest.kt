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

import android.app.Application
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.robolectric.MapsRobolectricTestRunner
import com.google.maps.android.robolectric.cameraTarget
import com.google.maps.android.robolectric.cameraTargetBounds
import com.google.maps.android.robolectric.cameraZoom
import com.google.maps.android.robolectric.createTestMap
import com.google.maps.android.robolectric.powerassert.assertGeo
import com.google.maps.android.robolectric.powerassert.assertMap
import com.google.maps.android.robolectric.powerassert.distanceTo
import com.google.maps.android.robolectric.powerassert.meters
import com.google.maps.android.robolectric.simulateUserCameraMove
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(MapsRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], application = Application::class)
class CameraClampingMapControllerRobolectricTest {

    private lateinit var googleMap: GoogleMap
    private lateinit var controller: CameraClampingMapController

    @Before
    fun setUp() {
        googleMap = createTestMap(width = 400, height = 400)
        controller = CameraClampingMapController().apply { attachMap(googleMap) }
    }

    @Test
    fun clampToAdelaide_clampsUserGestureOutsideBounds() {
        controller.clampToAdelaide()

        googleMap.assertMap(
            googleMap.cameraTargetBounds == CameraClampingMapController.ADELAIDE_BOUNDS &&
                (googleMap.cameraTarget distanceTo CameraClampingMapController.ADELAIDE_CAMERA.target) <= 5.meters,
        )

        // Adversarial pan north of Adelaide: latitude must clamp at -34.9
        googleMap.simulateUserCameraMove(LatLng(-30.0, 138.60))
        googleMap.assertMap(googleMap.cameraTarget.latitude <= -34.9)

        controller.resetLatLngBounds()
        assertGeo(googleMap.cameraTargetBounds == null)
    }

    @Test
    fun clampToPacific_handlesAntimeridianCrossingWithoutNaN() {
        controller.clampToPacific()

        googleMap.assertMap(
            googleMap.cameraTargetBounds == CameraClampingMapController.PACIFIC_BOUNDS &&
                !googleMap.cameraTarget.latitude.isNaN() &&
                !googleMap.cameraTarget.longitude.isNaN(),
        )

        // Move near antimeridian and verify coordinates remain finite
        googleMap.simulateUserCameraMove(LatLng(5.0, 179.5))
        googleMap.assertMap(
            googleMap.cameraTarget.latitude in -15.0..15.0 &&
                !googleMap.cameraTarget.longitude.isNaN(),
        )
    }

    @Test
    fun zoomPreference_clampsMinAndMaxZoomAndResetsCleanly() {
        controller.setZoomBounds(8.0f, 12.0f)
        assertGeo(googleMap.minZoomLevel == 8.0f && googleMap.maxZoomLevel == 12.0f)

        googleMap.moveCamera(CameraUpdateFactory.zoomBy(-10.0f))
        googleMap.assertMap(googleMap.cameraZoom >= 8.0f)

        googleMap.moveCamera(CameraUpdateFactory.zoomBy(20.0f))
        googleMap.assertMap(googleMap.cameraZoom <= 12.0f)

        controller.resetZoomBounds()
        googleMap.moveCamera(CameraUpdateFactory.zoomTo(3.0f))
        googleMap.assertMap(googleMap.cameraZoom == 3.0f)
    }

    @Test
    fun userGestureMove_distinguishesReasonGestureFromProgrammaticUpdate() {
        var gestureCount = 0
        var developerCount = 0
        googleMap.setOnCameraMoveStartedListener { reason ->
            when (reason) {
                GoogleMap.OnCameraMoveStartedListener.REASON_GESTURE -> gestureCount++
                GoogleMap.OnCameraMoveStartedListener.REASON_DEVELOPER_ANIMATION -> developerCount++
            }
        }

        googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(LatLng(-33.87365, 151.20689), 12f))
        googleMap.simulateUserCameraMove(LatLng(-33.89, 151.27), 13f)

        assertGeo(developerCount == 1 && gestureCount == 1)
    }
}
