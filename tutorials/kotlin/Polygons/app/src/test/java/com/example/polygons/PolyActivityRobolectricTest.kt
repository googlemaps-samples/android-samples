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
package com.example.polygons

import android.app.Application
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.robolectric.MapsRobolectricTestRunner
import com.google.maps.android.robolectric.cameraTarget
import com.google.maps.android.robolectric.cameraZoom
import com.google.maps.android.robolectric.click
import com.google.maps.android.robolectric.getMapBlocking
import com.google.maps.android.robolectric.polygons
import com.google.maps.android.robolectric.polylines
import com.google.maps.android.robolectric.powerassert.assertGeo
import com.google.maps.android.robolectric.powerassert.assertMap
import com.google.maps.android.robolectric.powerassert.distanceTo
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
class PolyActivityRobolectricTest {

    @Test
    fun polyActivity_rendersPolylinesAndPolygonsInAustraliaAndHandlesClicks() {
        val activity = Robolectric.buildActivity(PolyActivity::class.java).setup().get()
        ShadowLooper.idleMainLooper()

        val map = activity.window.decorView.requireMapView().getMapBlocking()
        val aliceSprings = LatLng(-23.684, 133.903)

        map.assertMap(
            (map.cameraTarget distanceTo aliceSprings) <= 5.meters &&
                map.cameraZoom == 4f &&
                map.polylines.size == 2 &&
                map.polygons.size == 2,
        )

        val polylineA = map.polylines.first { it.tag == "A" }
        assertGeo(polylineA.pattern == null)
        polylineA.click()
        assertGeo(polylineA.pattern != null)
        polylineA.click()
        assertGeo(polylineA.pattern == null)

        val polygonAlpha = map.polygons.first { it.tag == "alpha" }
        val initialStroke = polygonAlpha.strokeColor
        val initialFill = polygonAlpha.fillColor
        polygonAlpha.click()
        assertGeo(
            polygonAlpha.strokeColor == (initialStroke xor 0x00ffffff) &&
                polygonAlpha.fillColor == (initialFill xor 0x00ffffff),
        )
    }
}
