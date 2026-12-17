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
import android.graphics.Color
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.model.CircleOptions
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.PolygonOptions
import com.google.maps.android.robolectric.MapsRobolectricTestRunner
import com.google.maps.android.robolectric.createTestMap
import com.google.maps.android.testing.golden.GoldenTileStrategy
import com.google.maps.android.testing.golden.assertMatchesGoldenBlocking
import com.google.maps.android.testing.golden.enableGoldenTesting
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

@RunWith(MapsRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], application = Application::class)
class ApiDemosGoldenTest {

    private lateinit var googleMap: GoogleMap

    @Before
    fun setUp() {
        googleMap = createTestMap(width = 300, height = 300)
        googleMap.enableGoldenTesting(strategy = GoldenTileStrategy.CoordinateGrid())
    }

    @Test
    fun polygonWithHoles_matchesGoldenBaseline() {
        val center = LatLng(-20.0, 130.0)
        googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(center, 4f))
        googleMap.addPolygon(
            PolygonOptions()
                .addAll(rectangle(center, 5.0, 5.0))
                .addHole(rectangle(LatLng(-22.0, 128.0), 1.0, 1.0))
                .addHole(rectangle(LatLng(-18.0, 133.0), 0.5, 1.5))
                .fillColor(Color.argb(128, 0, 200, 100))
                .strokeColor(Color.BLACK)
                .strokeWidth(4f),
        )

        googleMap.assertMatchesGoldenBlocking(
            goldenFile = File("src/test/resources/goldens/apidemos_polygon_holes.png"),
            outputDir = File("build/reports/golden-diffs"),
        )
    }

    @Test
    fun sydneyCircle_matchesGoldenBaseline() {
        googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(CircleDemoActivity.SYDNEY, 4.0f))
        googleMap.addCircle(
            CircleOptions()
                .center(CircleDemoActivity.SYDNEY)
                .radius(1_000_000.0)
                .fillColor(Color.argb(100, 0, 120, 255))
                .strokeColor(Color.BLUE)
                .strokeWidth(4f),
        )

        googleMap.assertMatchesGoldenBlocking(
            goldenFile = File("src/test/resources/goldens/apidemos_circle_sydney.png"),
            outputDir = File("build/reports/golden-diffs"),
        )
    }

    private fun rectangle(center: LatLng, halfWidth: Double, halfHeight: Double): List<LatLng> = listOf(
        LatLng(center.latitude - halfHeight, center.longitude - halfWidth),
        LatLng(center.latitude - halfHeight, center.longitude + halfWidth),
        LatLng(center.latitude + halfHeight, center.longitude + halfWidth),
        LatLng(center.latitude + halfHeight, center.longitude - halfWidth),
        LatLng(center.latitude - halfHeight, center.longitude - halfWidth),
    )
}
