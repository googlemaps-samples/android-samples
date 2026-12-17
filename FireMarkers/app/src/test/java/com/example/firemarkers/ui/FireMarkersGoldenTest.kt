// Copyright 2026 Google LLC
//
// Licensed under the Apache License, Version 2.0 (the "License");
// you may not use this file except in compliance with the License.
// You may obtain a copy of the License at
//
//   http://www.apache.org/licenses/LICENSE-2.0
//
// Unless required by applicable law or agreed to in writing, software
// distributed under the License is distributed on an "AS IS" BASIS,
// WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
// See the License for the specific language governing permissions and
// limitations under the License.
package com.example.firemarkers.ui

import android.app.Application
import androidx.activity.ComponentActivity
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.remember
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import com.example.firemarkers.data.ShapeMorphInterpolator
import com.example.firemarkers.ui.theme.FireMarkersTheme
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapType
import com.google.maps.android.compose.TileOverlay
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
class FireMarkersGoldenTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun mapScreen_jackOLanternState_matchesGoldenBaseline() {
        var idx = 0
        val pumpkinMarkers = ShapeMorphInterpolator.createInitialMarkers { "pumpkin_${idx++}" }

        composeTestRule.setContent {
            FireMarkersTheme {
                MapScreenContent(
                    markers = pumpkinMarkers,
                    animationRunning = false,
                    hasMarkers = true,
                    isController = true,
                    snackbarHostState = remember { SnackbarHostState() },
                    onToggleAnimation = {},
                    onSeedDatabase = {},
                    onClearMarkers = {},
                    onTakeControl = {},
                    mapProperties = MapProperties(mapType = MapType.NONE),
                    overlayContent = {
                        val tileProvider = rememberGoldenTileProvider(GoldenTileStrategy.CoordinateGrid())
                        TileOverlay(
                            tileProvider = tileProvider,
                            fadeIn = false,
                            zIndex = -1000f,
                        )
                    },
                )
            }
        }

        composeTestRule.waitForIdle()
        ShadowLooper.idleMainLooper()

        val map = composeTestRule.activity.window.decorView.requireMapView().getMapBlocking()
        map.assertMatchesGoldenBlocking(
            goldenFile = File("src/test/resources/goldens/firemarkers_jack_o_lantern.png"),
            outputDir = File("build/reports/golden-diffs"),
        )
    }

    @Test
    fun mapScreen_christmasTreeState_matchesGoldenBaseline() {
        var idx = 0
        val initial = ShapeMorphInterpolator.createInitialMarkers { "tree_${idx++}" }
        val treeMarkers = ShapeMorphInterpolator.interpolate(initial, 1.0)

        composeTestRule.setContent {
            FireMarkersTheme {
                MapScreenContent(
                    markers = treeMarkers,
                    animationRunning = true,
                    hasMarkers = true,
                    isController = true,
                    snackbarHostState = remember { SnackbarHostState() },
                    onToggleAnimation = {},
                    onSeedDatabase = {},
                    onClearMarkers = {},
                    onTakeControl = {},
                    mapProperties = MapProperties(mapType = MapType.NONE),
                    overlayContent = {
                        val tileProvider = rememberGoldenTileProvider(GoldenTileStrategy.CoordinateGrid())
                        TileOverlay(
                            tileProvider = tileProvider,
                            fadeIn = false,
                            zIndex = -1000f,
                        )
                    },
                )
            }
        }

        composeTestRule.waitForIdle()
        ShadowLooper.idleMainLooper()

        val map = composeTestRule.activity.window.decorView.requireMapView().getMapBlocking()
        map.assertMatchesGoldenBlocking(
            goldenFile = File("src/test/resources/goldens/firemarkers_christmas_tree.png"),
            outputDir = File("build/reports/golden-diffs"),
        )
    }
}
