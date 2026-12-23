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

import android.app.Application
import android.view.View
import androidx.fragment.app.FragmentActivity
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.robolectric.MapsRobolectricTestRunner
import com.google.maps.android.robolectric.activeInfoWindowMarker
import com.google.maps.android.robolectric.cameraTarget
import com.google.maps.android.robolectric.cameraTargetBounds
import com.google.maps.android.robolectric.cameraZoom
import com.google.maps.android.robolectric.circles
import com.google.maps.android.robolectric.click
import com.google.maps.android.robolectric.clickMarker
import com.google.maps.android.robolectric.dragTo
import com.google.maps.android.robolectric.getMapBlocking
import com.google.maps.android.robolectric.markers
import com.google.maps.android.robolectric.polygons
import com.google.maps.android.robolectric.polylines
import com.google.maps.android.robolectric.powerassert.assertGeo
import com.google.maps.android.robolectric.powerassert.assertMap
import com.google.maps.android.robolectric.powerassert.assertMarker
import com.google.maps.android.robolectric.powerassert.distanceTo
import com.google.maps.android.robolectric.powerassert.hasVertexNear
import com.google.maps.android.robolectric.powerassert.isInfoWindowShownFor
import com.google.maps.android.robolectric.powerassert.meters
import com.google.maps.android.robolectric.requireMapView
import com.google.maps.android.robolectric.shadows.ShadowSupportMapFragment
import com.google.maps.android.robolectric.simulateUserCameraMove
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadow.api.Shadow
import org.robolectric.shadows.ShadowLooper
import org.robolectric.util.ReflectionHelpers

@RunWith(MapsRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], application = Application::class, qualifiers = "w400dp-h600dp-mdpi")
class ApiDemosMapIntegrationRobolectricTest {

    /**
     * Resolves the GoogleMap bound by an Activity. Layouts using FragmentContainerView inflate
     * SupportMapFragment after Activity.onCreate(), so getMapAsync() called during onCreate()
     * populates ShadowSupportMapFragment's own field rather than ShadowMapView.
     */
    private fun resolveAttachedGoogleMap(activity: FragmentActivity): GoogleMap {
        val mapView = activity.window.decorView.requireMapView()
        val fragment = activity.supportFragmentManager
            .findFragmentById(com.example.common_ui.R.id.map) as? SupportMapFragment
        if (fragment != null) {
            val shadowFragment = Shadow.extract<ShadowSupportMapFragment>(fragment)
            val fragmentMap = ReflectionHelpers.getField<GoogleMap?>(shadowFragment, "googleMap")
            if (fragmentMap != null) {
                return fragmentMap
            }
        }
        return mapView.getMapBlocking()
    }

    @Test
    fun cameraDemoActivity_hostsMapViewAndRespondsToControlsAndGestures() {
        val activity = Robolectric.buildActivity(CameraDemoActivity::class.java).setup().get()
        ShadowLooper.idleMainLooper()

        val map = resolveAttachedGoogleMap(activity)

        val sydney = LatLng(-33.87365, 151.20689)
        map.assertMap(
            (map.cameraTarget distanceTo sydney) <= 5.meters &&
                map.markers.size == 2,
        )

        activity.findViewById<View>(com.example.common_ui.R.id.bondi).performClick()
        ShadowLooper.idleMainLooper()
        val bondi = LatLng(-33.891614, 151.276417)
        map.assertMap(
            (map.cameraTarget distanceTo bondi) <= 5.meters &&
                map.cameraZoom == 15.5f,
        )

        map.simulateUserCameraMove(sydney, 12f)
        map.assertMap((map.cameraTarget distanceTo sydney) <= 5.meters)
    }

    @Test
    fun markerDemoActivity_enforcesSingleActiveInfoWindowAndDragging() {
        val activity = Robolectric.buildActivity(MarkerDemoActivity::class.java).setup().get()
        ShadowLooper.idleMainLooper()

        val map = resolveAttachedGoogleMap(activity)
        map.assertMap(map.markers.size >= 5)

        val brisbane = map.clickMarker("Brisbane")
        brisbane.assertMarker(brisbane.isInfoWindowShown)
        map.assertMap(map.isInfoWindowShownFor("Brisbane"))

        val sydney = map.clickMarker("Sydney")
        sydney.assertMarker(sydney.isInfoWindowShown)
        brisbane.assertMarker(!brisbane.isInfoWindowShown)
        assertGeo(map.activeInfoWindowMarker?.title == "Sydney")

        val melbourne = map.markers.first { it.title == "Melbourne" }
        val draggedTo = LatLng(-37.90, 145.10)
        melbourne.dragTo(draggedTo)
        melbourne.assertMarker((melbourne.position distanceTo draggedTo) <= 1.meters)
    }

    @Test
    fun circleDemoActivity_rendersCircleAndFlipsStrokeColorOnClick() {
        val activity = Robolectric.buildActivity(CircleDemoActivity::class.java).setup().get()
        ShadowLooper.idleMainLooper()

        val map = resolveAttachedGoogleMap(activity)
        map.assertMap(
            map.circles.size == 1 &&
                map.markers.size == 2 &&
                map.circles.first().center == CircleDemoActivity.SYDNEY &&
                map.circles.first().radius > 0.0,
        )

        val circle = map.circles.first()
        assertGeo(circle.isClickable)
        val initialStroke = circle.strokeColor
        circle.click()
        assertGeo(circle.strokeColor == (initialStroke xor 0x00ffffff))
    }

    @Test
    fun polygonDemoActivity_rendersPolygonWithHolesAndHandlesClick() {
        val activity = Robolectric.buildActivity(PolygonDemoActivity::class.java).setup().get()
        ShadowLooper.idleMainLooper()

        val map = resolveAttachedGoogleMap(activity)
        map.assertMap(map.polygons.size == 1)

        val polygon = map.polygons.first()
        assertGeo(polygon.holes.size == 2)
        assertGeo(polygon.hasVertexNear(LatLng(-25.0, 125.0), tolerance = 1.meters))

        assertGeo(polygon.isClickable)
        val initialStroke = polygon.strokeColor
        polygon.click()
        assertGeo(polygon.strokeColor == (initialStroke xor 0x00ffffff))
    }

    @Test
    fun polylineDemoActivity_rendersGeodesicAndMutablePolylines() {
        val activity = Robolectric.buildActivity(PolylineDemoActivity::class.java).setup().get()
        ShadowLooper.idleMainLooper()

        val map = resolveAttachedGoogleMap(activity)
        map.assertMap(map.polylines.size == 2)

        val geodesicLine = map.polylines.first { it.isGeodesic }
        val mutableLine = map.polylines.first { !it.isGeodesic }
        assertGeo(geodesicLine.points.size == 5)
        assertGeo(mutableLine.points.size == 4)

        assertGeo(mutableLine.isClickable)
        val initialColor = mutableLine.color
        mutableLine.click()
        assertGeo(mutableLine.color == (initialColor xor 0x00ffffff))
    }

    @Test
    fun cameraClampingDemoActivity_enforcesAndResetsBoundsAndPacificClamping() {
        val activity = Robolectric.buildActivity(CameraClampingDemoActivity::class.java).setup().get()
        ShadowLooper.idleMainLooper()

        val map = resolveAttachedGoogleMap(activity)
        activity.findViewById<View>(com.example.common_ui.R.id.clamp_latlng_adelaide).performClick()
        ShadowLooper.idleMainLooper()

        map.assertMap(map.cameraTargetBounds == CameraClampingDemoActivity.ADELAIDE_BOUNDS)
        map.simulateUserCameraMove(LatLng(-25.0, 138.60))
        map.assertMap(map.cameraTarget.latitude <= -34.9)

        // Antimeridian-crossing Pacific bounds should clamp without producing NaN coordinates.
        activity.findViewById<View>(com.example.common_ui.R.id.clamp_latlng_pacific).performClick()
        ShadowLooper.idleMainLooper()
        map.simulateUserCameraMove(LatLng(5.0, 179.5))
        map.assertMap(map.cameraTarget.latitude in -15.0..15.0 && !map.cameraTarget.longitude.isNaN())

        activity.findViewById<View>(com.example.common_ui.R.id.clamp_latlng_reset).performClick()
        ShadowLooper.idleMainLooper()
        assertGeo(map.cameraTargetBounds == null)
    }
}
