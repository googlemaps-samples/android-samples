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
package com.example.wearosmap

import android.app.Application
import android.os.Bundle
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.robolectric.MapsRobolectricTestRunner
import com.google.maps.android.robolectric.cameraTarget
import com.google.maps.android.robolectric.cameraZoom
import com.google.maps.android.robolectric.clickMarker
import com.google.maps.android.robolectric.getMapBlocking
import com.google.maps.android.robolectric.markers
import com.google.maps.android.robolectric.powerassert.assertGeo
import com.google.maps.android.robolectric.powerassert.assertMap
import com.google.maps.android.robolectric.powerassert.assertMarker
import com.google.maps.android.robolectric.powerassert.distanceTo
import com.google.maps.android.robolectric.powerassert.isInfoWindowShownFor
import com.google.maps.android.robolectric.powerassert.meters
import com.google.maps.android.robolectric.requireMapView
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.annotation.Implementation
import org.robolectric.annotation.Implements
import org.robolectric.shadows.ShadowLooper
import com.example.wearosmap.kt.MainActivity as KotlinWearMainActivity

/**
 * Robolectric shadow for `androidx.wear.ambient.AmbientDelegate` that no-ops GMS wearable
 * ambient controller bindings on host JVM while recording lifecycle invocations for verification.
 */
@Implements(className = "androidx.wear.ambient.AmbientDelegate")
class ShadowAmbientDelegate {
    @Implementation
    fun onCreate() {
        createCalls++
    }

    @Implementation
    fun onResume() {
        resumeCalls++
    }

    @Implementation
    fun onPause() {}

    @Implementation
    fun onStop() {}

    @Implementation
    fun onDestroy() {}

    @Implementation
    fun onEnterAmbient(ambientDetails: Bundle?) {}

    @Implementation
    fun onUpdateAmbient() {}

    @Implementation
    fun onExitAmbient() {}

    companion object {
        var createCalls: Int = 0
        var resumeCalls: Int = 0

        fun resetCounts() {
            createCalls = 0
            resumeCalls = 0
        }
    }
}

@RunWith(MapsRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(
    sdk = [34],
    application = Application::class,
    qualifiers = "w240dp-h240dp-round-mdpi",
    shadows = [ShadowAmbientDelegate::class],
)
class WearMapActivityRobolectricTest {

    private val sydneyOperaHouse = LatLng(-33.85704, 151.21522)

    @Before
    fun setUp() {
        ShadowAmbientDelegate.resetCounts()
    }

    @Test
    fun kotlinWearMainActivity_mountsMapViewCentersOnSydneyAndSupportsAmbientLifecycle() {
        val activity = Robolectric.buildActivity(KotlinWearMainActivity::class.java).setup().get()
        ShadowLooper.idleMainLooper()

        assertGeo(ShadowAmbientDelegate.createCalls == 1)
        assertGeo(ShadowAmbientDelegate.resumeCalls == 1)

        val map = activity.window.decorView.requireMapView().getMapBlocking()
        map.assertMap(
            map.markers.size == 1 &&
                (map.cameraTarget distanceTo sydneyOperaHouse) <= 5.meters &&
                map.cameraZoom == 10f,
        )

        val marker = map.clickMarker("Sydney Opera House")
        marker.assertMarker(
            (marker.position distanceTo sydneyOperaHouse) <= 1.meters &&
                marker.isInfoWindowShown,
        )
        map.assertMap(map.isInfoWindowShownFor("Sydney Opera House"))

        activity.ambientCallback.onEnterAmbient(Bundle())
        activity.ambientCallback.onExitAmbient()
    }

    @Test
    fun javaWearMainActivity_mountsMapViewAndAddsSydneyOperaHouseMarker() {
        val activity = Robolectric.buildActivity(MainActivity::class.java).setup().get()
        ShadowLooper.idleMainLooper()

        val map = activity.window.decorView.requireMapView().getMapBlocking()
        map.assertMap(
            map.markers.size == 1 &&
                (map.cameraTarget distanceTo sydneyOperaHouse) <= 5.meters &&
                map.cameraZoom == 10f,
        )
        map.clickMarker("Sydney Opera House")
        map.assertMap(map.isInfoWindowShownFor("Sydney Opera House"))
    }
}
