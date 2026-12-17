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
package com.example.firemarkers.data

import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.robolectric.powerassert.assertGeo
import com.google.maps.android.robolectric.powerassert.distanceTo
import com.google.maps.android.robolectric.powerassert.meters
import org.junit.Test

class ShapeMorphInterpolatorTest {

    @Test
    fun createInitialMarkers_creates56JackOLanternMarkersAroundBoulder() {
        var counter = 0
        val markers = ShapeMorphInterpolator.createInitialMarkers { "marker_${counter++}" }

        assertGeo(markers.size == ShapeData.jackOLanternShape.size)
        assertGeo(markers.first().id == "marker_0")
        assertGeo(markers.all { it.label == "Pumpkin" })
        assertGeo(markers.all { it.style == "jack-o-lantern" })

        val firstPos = LatLng(markers.first().latitude, markers.first().longitude)
        val expectedPos = LatLng(
            ShapeMorphInterpolator.BOULDER_LAT_LNG.latitude + ShapeData.jackOLanternShape.first().latOffset,
            ShapeMorphInterpolator.BOULDER_LAT_LNG.longitude + ShapeData.jackOLanternShape.first().lonOffset,
        )
        assertGeo((firstPos distanceTo expectedPos) <= 1.meters)
    }

    @Test
    fun interpolate_atZeroMatchesJackOLanternAndAtOneMatchesTree() {
        val initial = ShapeMorphInterpolator.createInitialMarkers { "id" }

        val atStart = ShapeMorphInterpolator.interpolate(initial, 0.0)
        assertGeo(atStart.all { it.label == "Pumpkin" })
        assertGeo(atStart.first().color == ShapeData.jackOLanternShape.first().color)

        val atEnd = ShapeMorphInterpolator.interpolate(initial, 1.0)
        assertGeo(atEnd.all { it.label == "Tree" })
        assertGeo(atEnd.first().color == ShapeData.christmasTreeShape.first().color)

        val endPos = LatLng(atEnd.first().latitude, atEnd.first().longitude)
        val expectedTreePos = LatLng(
            ShapeMorphInterpolator.BOULDER_LAT_LNG.latitude + ShapeData.christmasTreeShape.first().latOffset,
            ShapeMorphInterpolator.BOULDER_LAT_LNG.longitude + ShapeData.christmasTreeShape.first().lonOffset,
        )
        assertGeo((endPos distanceTo expectedTreePos) <= 1.meters)
    }

    @Test
    fun interpolate_atMidpointClampsAndInterpolatesColorAndPosition() {
        val initial = ShapeMorphInterpolator.createInitialMarkers { "id" }
        val midpoint = ShapeMorphInterpolator.interpolate(initial, 0.5)

        assertGeo(midpoint.all { it.label == "Pumpkin" })
        val expectedColor = (
            ShapeData.jackOLanternShape.first().color + ShapeData.christmasTreeShape.first().color
            ) / 2f
        assertGeo(midpoint.first().color == expectedColor)

        val clamped = ShapeMorphInterpolator.interpolate(initial, 2.5)
        assertGeo(clamped.all { it.label == "Tree" })
    }

    @Test
    fun interpolate_emptyListReturnsEmpty() {
        assertGeo(ShapeMorphInterpolator.interpolate(emptyList(), 0.5).isEmpty())
    }
}
