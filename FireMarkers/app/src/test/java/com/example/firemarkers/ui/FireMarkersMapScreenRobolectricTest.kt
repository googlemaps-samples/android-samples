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
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.firemarkers.data.MarkersRepository
import com.example.firemarkers.data.ShapeMorphInterpolator
import com.example.firemarkers.model.AnimationState
import com.example.firemarkers.model.MarkerData
import com.example.firemarkers.ui.theme.FireMarkersTheme
import com.example.firemarkers.viewmodel.MarkersViewModel
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.robolectric.MapsRobolectricTestRunner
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
import java.io.Closeable

@RunWith(MapsRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], application = Application::class, qualifiers = "w400dp-h600dp-mdpi")
class FireMarkersMapScreenRobolectricTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun mapScreen_rendersGoogleMapWithSeededMarkersAndActions() {
        var seedClicked = false
        val seededMarkers = ShapeMorphInterpolator.createInitialMarkers { "seed_${itCounter()}" }.take(3)

        composeTestRule.setContent {
            FireMarkersTheme {
                MapScreenContent(
                    markers = seededMarkers,
                    animationRunning = false,
                    hasMarkers = true,
                    isController = true,
                    snackbarHostState = remember { SnackbarHostState() },
                    onToggleAnimation = {},
                    onSeedDatabase = { seedClicked = true },
                    onClearMarkers = {},
                    onTakeControl = {},
                )
            }
        }

        composeTestRule.waitForIdle()
        ShadowLooper.idleMainLooper()

        // Zero-Mock Reality Gap gate: production Compose GoogleMap exists and is displayed
        composeTestRule.onNodeWithTag("google_map").assertExists().assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Seed Database").performClick()
        assertGeo(seedClicked)

        val map = composeTestRule.activity.window.decorView.requireMapView().getMapBlocking()
        map.assertMap(
            map.markers.size == 3 &&
                (map.cameraPosition.target distanceTo ShapeMorphInterpolator.BOULDER_LAT_LNG) <= 10.meters,
        )

        val firstMarker = map.markers.first()
        map.clickMarker(firstMarker)
        firstMarker.assertMarker(
            firstMarker.title == "Pumpkin" &&
                firstMarker.isInfoWindowShown,
        )
        map.assertMap(map.isInfoWindowShownFor("Pumpkin"))
    }

    @Test
    fun mapScreen_agentModeDisplaysTakeControlAndTreeMarkers() {
        var tookControl = false
        val treeMarkers = ShapeMorphInterpolator.interpolate(
            ShapeMorphInterpolator.createInitialMarkers { "m_${itCounter()}" },
            1.0,
        ).take(2)

        composeTestRule.setContent {
            FireMarkersTheme {
                MapScreenContent(
                    markers = treeMarkers,
                    animationRunning = true,
                    hasMarkers = true,
                    isController = false,
                    snackbarHostState = remember { SnackbarHostState() },
                    onToggleAnimation = {},
                    onSeedDatabase = {},
                    onClearMarkers = {},
                    onTakeControl = { tookControl = true },
                )
            }
        }

        composeTestRule.waitForIdle()
        ShadowLooper.idleMainLooper()

        composeTestRule.onNodeWithTag("google_map").assertExists().assertIsDisplayed()
        composeTestRule.onNodeWithText("🎃").performClick()
        assertGeo(tookControl)

        val map = composeTestRule.activity.window.decorView.requireMapView().getMapBlocking()
        map.assertMap(
            map.markers.size == 2 &&
                map.markers.all { it.title == "Tree" },
        )

        val firstMarker = map.markers.first()
        val expectedFirst = LatLng(treeMarkers.first().latitude, treeMarkers.first().longitude)
        firstMarker.assertMarker(
            (firstMarker.position distanceTo expectedFirst) <= 1.meters,
        )
    }

    @Test
    fun mapScreen_wiresMarkersViewModelToGoogleMap() {
        var markersListener: ((List<MarkerData>) -> Unit)? = null
        var animListener: ((AnimationState) -> Unit)? = null
        var seeded = emptyList<MarkerData>()
        var counter = 0
        val fakeRepository = object : MarkersRepository {
            override fun observeMarkers(
                onMarkersChanged: (List<MarkerData>) -> Unit,
                onError: (String) -> Unit,
            ): Closeable {
                markersListener = onMarkersChanged
                return Closeable { markersListener = null }
            }

            override fun observeAnimationState(
                onStateChanged: (AnimationState) -> Unit,
                onError: (String) -> Unit,
            ): Closeable {
                animListener = onStateChanged
                return Closeable { animListener = null }
            }

            override fun updateAnimationState(state: AnimationState) {
                animListener?.invoke(state)
            }

            override fun seedMarkers(controllerId: String, markers: List<MarkerData>) {
                seeded = markers
                animListener?.invoke(AnimationState(controllerId = controllerId))
                markersListener?.invoke(markers)
            }

            override fun clearMarkers(controllerId: String) {
                seeded = emptyList()
                markersListener?.invoke(emptyList())
                animListener?.invoke(AnimationState(controllerId = controllerId))
            }

            override fun generateMarkerId(): String = "fake_${counter++}"
        }
        val viewModel = MarkersViewModel(fakeRepository)

        composeTestRule.setContent {
            FireMarkersTheme {
                MapScreen(viewModel = viewModel)
            }
        }

        composeTestRule.waitForIdle()
        ShadowLooper.idleMainLooper()

        composeTestRule.onNodeWithTag("google_map").assertExists().assertIsDisplayed()
        composeTestRule.onNodeWithText("🎃").performClick()
        composeTestRule.waitForIdle()
        ShadowLooper.idleMainLooper()

        composeTestRule.onNodeWithContentDescription("Seed Database").performClick()
        composeTestRule.waitForIdle()
        ShadowLooper.idleMainLooper()

        val map = composeTestRule.activity.window.decorView.requireMapView().getMapBlocking()
        assertGeo(seeded.isNotEmpty())
        map.assertMap(map.markers.size == seeded.size)
    }

    private companion object {
        private var counter = 0
        fun itCounter(): Int = counter++
    }
}
