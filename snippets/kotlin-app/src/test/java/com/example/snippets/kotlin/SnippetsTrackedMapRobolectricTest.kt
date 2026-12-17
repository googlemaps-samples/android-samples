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
package com.example.snippets.kotlin

import android.app.Application
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.snippets.kotlin.snippets.CameraControlSnippets
import com.example.snippets.kotlin.snippets.MarkerSnippets
import com.example.snippets.kotlin.snippets.ShapesSnippets
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.robolectric.MapsRobolectricTestRunner
import com.google.maps.android.robolectric.cameraTarget
import com.google.maps.android.robolectric.cameraTargetBounds
import com.google.maps.android.robolectric.cameraZoom
import com.google.maps.android.robolectric.circles
import com.google.maps.android.robolectric.click
import com.google.maps.android.robolectric.clickMarker
import com.google.maps.android.robolectric.markers
import com.google.maps.android.robolectric.polygons
import com.google.maps.android.robolectric.polylines
import com.google.maps.android.robolectric.powerassert.assertGeo
import com.google.maps.android.robolectric.powerassert.assertMap
import com.google.maps.android.robolectric.powerassert.assertMarker
import com.google.maps.android.robolectric.powerassert.distanceTo
import com.google.maps.android.robolectric.powerassert.isInfoWindowShownFor
import com.google.maps.android.robolectric.powerassert.meters
import com.google.maps.android.robolectric.simulateUserCameraMove
import com.google.maps.android.robolectric.withTestMap
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(MapsRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], application = Application::class)
class SnippetsTrackedMapRobolectricTest {

    private val context: Context
        get() = ApplicationProvider.getApplicationContext()

    @Test
    fun cameraControlSnippets_enforcesZoomLimitsAndAdelaideClamping() = withTestMap(400, 400) {
        val tracked = TrackedMap(this, mutableListOf())
        val snippets = CameraControlSnippets(tracked)

        snippets.zoomLevel()
        moveCamera(CameraUpdateFactory.zoomBy(-10f))
        assertMap(cameraZoom >= 6.0f)

        moveCamera(CameraUpdateFactory.zoomBy(10f))
        assertMap(cameraZoom <= 14.0f)

        snippets.panningRestrictions()
        simulateUserCameraMove(LatLng(51.5074, -0.1278))
        assertMap(
            cameraTargetBounds != null &&
                cameraTarget.latitude in -35.0..-34.9 &&
                cameraTarget.longitude in 138.58..138.61,
        )
    }

    @Test
    fun markerSnippets_addsMarkersHandlesTagClicksAndInfoWindowLifecycle() = withTestMap(400, 400) {
        val tracked = TrackedMap(this, mutableListOf())
        val snippets = MarkerSnippets(context, tracked)

        snippets.addMarker()
        val sydney = LatLng(-33.852, 151.211)
        assertMap(
            markers.size == 1 &&
                (cameraTarget distanceTo sydney) <= 5.meters,
        )
        val addedMarker = markers.first()
        addedMarker.assertMarker(addedMarker.title == "Marker in Sydney")

        TrackedMap.resetMapToDefaults(this)
        tracked.items.clear()

        snippets.markerDraggable()
        assertMap(markers.size == 1)
        val draggableMarker = markers.first()
        draggableMarker.assertMarker(draggableMarker.isDraggable)

        TrackedMap.resetMapToDefaults(this)
        tracked.items.clear()

        snippets.markerClickAndTag()
        val perth = clickMarker("Perth")
        assertGeo(perth.tag == 1)
        assertMap(isInfoWindowShownFor("Perth"))
        clickMarker("Sydney")
        assertMap(isInfoWindowShownFor("Sydney"))
        perth.assertMarker(!perth.isInfoWindowShown)
    }

    @Test
    fun shapesSnippets_tracksShapesAndHandlesCircleClick() = withTestMap(400, 400) {
        val tracked = TrackedMap(this, mutableListOf())
        val snippets = ShapesSnippets(tracked)

        snippets.polylines()
        snippets.polygonHollow()
        snippets.circlesEvents()

        assertMap(
            polylines.size == 1 &&
                polygons.size == 1 &&
                circles.size == 1,
        )
        assertGeo(polygons.first().holes.size == 1)

        val circle = circles.first()
        val initialStroke = circle.strokeColor
        circle.click()
        assertGeo(circle.strokeColor == (initialStroke xor 0x00ffffff))

        TrackedMap.resetMapToDefaults(this)
        assertMap(markers.isEmpty() && polylines.isEmpty() && polygons.isEmpty() && circles.isEmpty())
    }
}
