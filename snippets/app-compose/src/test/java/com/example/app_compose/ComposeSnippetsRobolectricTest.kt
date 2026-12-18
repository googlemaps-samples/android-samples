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
package com.example.app_compose

import android.app.Application
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.performClick
import com.google.android.gms.maps.GoogleMap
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
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowLooper

@RunWith(MapsRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], application = Application::class, qualifiers = "w400dp-h600dp-mdpi")
class ComposeSnippetsRobolectricTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun addAMap_mountsMapViewWithSingaporeMarkerAndCamera() {
        composeTestRule.setContent {
            AddAMap()
        }
        composeTestRule.waitForIdle()
        ShadowLooper.idleMainLooper()

        val map = composeTestRule.activity.window.decorView.requireMapView().getMapBlocking()
        val singapore = LatLng(1.35, 103.87)

        map.assertMap(
            map.markers.size == 1 &&
                (map.cameraTarget distanceTo singapore) <= 5.meters &&
                map.cameraZoom == 10f,
        )

        val marker = map.clickMarker("Singapore")
        marker.assertMarker(
            marker.title == "Singapore" &&
                marker.snippet == "Marker in Singapore" &&
                marker.isInfoWindowShown,
        )
        map.assertMap(map.isInfoWindowShownFor("Singapore"))
    }

    @Test
    fun properties_configuresSatelliteMapAndTogglesZoomControls() {
        composeTestRule.setContent {
            Properties()
        }
        composeTestRule.waitForIdle()
        ShadowLooper.idleMainLooper()

        val map = composeTestRule.activity.window.decorView.requireMapView().getMapBlocking()
        assertGeo(map.mapType == GoogleMap.MAP_TYPE_SATELLITE)
        assertGeo(map.uiSettings.isZoomControlsEnabled)

        composeTestRule.onNode(isToggleable()).performClick()
        composeTestRule.waitForIdle()
        ShadowLooper.idleMainLooper()

        assertGeo(!map.uiSettings.isZoomControlsEnabled)
    }
}
