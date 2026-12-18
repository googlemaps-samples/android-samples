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
import androidx.fragment.app.FragmentActivity
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.SupportMapFragment
import com.google.maps.android.robolectric.MapsRobolectricTestRunner
import com.google.maps.android.robolectric.getMapBlocking
import com.google.maps.android.robolectric.requireMapView
import com.google.maps.android.robolectric.shadows.ShadowSupportMapFragment
import com.google.maps.android.testing.golden.GoldenTileStrategy
import com.google.maps.android.testing.golden.assertMatchesGoldenBlocking
import com.google.maps.android.testing.golden.enableGoldenTesting
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadow.api.Shadow
import org.robolectric.shadows.ShadowLooper
import org.robolectric.util.ReflectionHelpers
import java.io.File

@RunWith(MapsRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], application = Application::class, qualifiers = "w400dp-h600dp-mdpi")
class ApiDemosGoldenTest {

    private fun resolveGoldenMap(activity: FragmentActivity): GoogleMap {
        val fragment = activity.supportFragmentManager
            .findFragmentById(com.example.common_ui.R.id.map) as? SupportMapFragment
        val map = if (fragment != null) {
            val shadowFragment = Shadow.extract<ShadowSupportMapFragment>(fragment)
            ReflectionHelpers.getField<GoogleMap?>(shadowFragment, "googleMap")
        } else {
            null
        } ?: activity.window.decorView.requireMapView().getMapBlocking()
        map.enableGoldenTesting(strategy = GoldenTileStrategy.CoordinateGrid())
        return map
    }

    @Test
    fun polygonWithHoles_matchesGoldenBaseline() {
        val activity = Robolectric.buildActivity(PolygonDemoActivity::class.java).setup().get()
        ShadowLooper.idleMainLooper()
        val googleMap = resolveGoldenMap(activity)

        googleMap.assertMatchesGoldenBlocking(
            goldenFile = File("src/test/resources/goldens/apidemos_polygon_holes.png"),
            outputDir = File("build/reports/golden-diffs"),
        )
    }

    @Test
    fun sydneyCircle_matchesGoldenBaseline() {
        val activity = Robolectric.buildActivity(CircleDemoActivity::class.java).setup().get()
        ShadowLooper.idleMainLooper()
        val googleMap = resolveGoldenMap(activity)

        googleMap.assertMatchesGoldenBlocking(
            goldenFile = File("src/test/resources/goldens/apidemos_circle_sydney.png"),
            outputDir = File("build/reports/golden-diffs"),
        )
    }
}
