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
package com.example.mapwithmarker

import android.app.Application
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.robolectric.MapsRobolectricTestRunner
import com.google.maps.android.robolectric.cameraTarget
import com.google.maps.android.robolectric.clickMarker
import com.google.maps.android.robolectric.getMapBlocking
import com.google.maps.android.robolectric.markers
import com.google.maps.android.robolectric.powerassert.assertMap
import com.google.maps.android.robolectric.powerassert.assertMarker
import com.google.maps.android.robolectric.powerassert.distanceTo
import com.google.maps.android.robolectric.powerassert.isInfoWindowShownFor
import com.google.maps.android.robolectric.powerassert.meters
import com.google.maps.android.robolectric.requireMapView
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowLooper

@RunWith(MapsRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], application = Application::class, qualifiers = "w400dp-h600dp-mdpi")
class MapsMarkerActivityRobolectricTest {

    @Test
    fun mapsMarkerActivity_placesSydneyMarkerAndOpensInfoWindowOnClick() {
        val activity = Robolectric.buildActivity(MapsMarkerActivity::class.java).setup().get()
        ShadowLooper.idleMainLooper()

        val map = activity.window.decorView.requireMapView().getMapBlocking()
        val sydney = LatLng(-33.852, 151.211)

        map.assertMap(
            map.markers.size == 1 &&
                (map.cameraTarget distanceTo sydney) <= 5.meters,
        )

        val marker = map.clickMarker("Marker in Sydney")
        marker.assertMarker(
            (marker.position distanceTo sydney) <= 1.meters &&
                marker.isInfoWindowShown,
        )
        map.assertMap(map.isInfoWindowShownFor("Marker in Sydney"))
    }
}
