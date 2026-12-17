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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.Circle
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapType
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.TileOverlay
import com.google.maps.android.compose.rememberCameraPositionState
import com.google.maps.android.compose.rememberUpdatedMarkerState
import com.google.maps.android.robolectric.MapsRobolectricTestRunner
import com.google.maps.android.robolectric.getMapBlocking
import com.google.maps.android.robolectric.requireMapView
import com.google.maps.android.testing.golden.GoldenTileStrategy
import com.google.maps.android.testing.golden.assertMatchesGoldenBlocking
import com.google.maps.android.testing.golden.rememberGoldenTileProvider
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowLooper
import java.io.File

@RunWith(MapsRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], application = Application::class, qualifiers = "w400dp-h600dp-mdpi")
class ComposeGoldenTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun composeSingaporeMarkerAndCircle_matchesGoldenBaseline() {
        val singapore = LatLng(1.35, 103.87)

        composeTestRule.setContent {
            val markerState = rememberUpdatedMarkerState(position = singapore)
            val cameraPositionState = rememberCameraPositionState {
                position = CameraPosition.fromLatLngZoom(singapore, 10f)
            }
            val tileProvider = rememberGoldenTileProvider(GoldenTileStrategy.CoordinateGrid())

            GoogleMap(
                modifier = Modifier.fillMaxSize(),
                cameraPositionState = cameraPositionState,
                properties = MapProperties(mapType = MapType.NONE),
            ) {
                TileOverlay(
                    tileProvider = tileProvider,
                    fadeIn = false,
                    zIndex = -1000f,
                )
                Circle(
                    center = singapore,
                    radius = 5000.0,
                    fillColor = Color.Blue.copy(alpha = 0.25f),
                    strokeColor = Color.Blue,
                    strokeWidth = 4f,
                )
                Marker(
                    state = markerState,
                    title = "Singapore",
                    snippet = "Marker in Singapore",
                )
            }
        }

        composeTestRule.waitForIdle()
        ShadowLooper.idleMainLooper()

        val map = composeTestRule.activity.window.decorView.requireMapView().getMapBlocking()
        map.assertMatchesGoldenBlocking(
            goldenFile = File("src/test/resources/goldens/compose_singapore_marker.png"),
            outputDir = File("build/reports/golden-diffs"),
        )
    }
}
