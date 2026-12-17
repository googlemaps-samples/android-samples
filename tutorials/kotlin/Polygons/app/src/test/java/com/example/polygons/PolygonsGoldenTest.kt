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
import android.graphics.Color
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.PolygonOptions
import com.google.android.gms.maps.model.PolylineOptions
import com.google.maps.android.robolectric.MapsRobolectricTestRunner
import com.google.maps.android.robolectric.createTestMap
import com.google.maps.android.testing.golden.GoldenTileStrategy
import com.google.maps.android.testing.golden.assertMatchesGoldenBlocking
import com.google.maps.android.testing.golden.enableGoldenTesting
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

@RunWith(MapsRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], application = Application::class)
class PolygonsGoldenTest {

    @Test
    fun australiaPolygonsAndPolylines_matchesGoldenBaseline() {
        val map = createTestMap(width = 300, height = 300)
        map.enableGoldenTesting(strategy = GoldenTileStrategy.SolidColorHash())
        map.moveCamera(CameraUpdateFactory.newLatLngZoom(LatLng(-23.684, 133.903), 4f))

        map.addPolyline(
            PolylineOptions()
                .color(Color.BLACK)
                .width(6f)
                .add(
                    LatLng(-35.016, 143.321),
                    LatLng(-34.747, 145.592),
                    LatLng(-33.501, 150.217),
                ),
        )
        map.addPolygon(
            PolygonOptions()
                .fillColor(Color.argb(140, 129, 199, 132))
                .strokeColor(Color.rgb(56, 142, 60))
                .strokeWidth(4f)
                .add(
                    LatLng(-27.457, 153.040),
                    LatLng(-33.852, 151.211),
                    LatLng(-37.813, 144.962),
                    LatLng(-34.928, 138.599),
                ),
        )

        map.assertMatchesGoldenBlocking(
            goldenFile = File("src/test/resources/goldens/tutorials_polygons_australia.png"),
            outputDir = File("build/reports/golden-diffs"),
        )
    }
}
