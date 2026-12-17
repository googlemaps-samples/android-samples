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
import com.example.snippets.kotlin.snippets.UtilsSnippets
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.clustering.algo.NonHierarchicalDistanceBasedAlgorithm
import com.google.maps.android.robolectric.MapsRobolectricTestRunner
import com.google.maps.android.robolectric.cameraTarget
import com.google.maps.android.robolectric.cameraZoom
import com.google.maps.android.robolectric.polygons
import com.google.maps.android.robolectric.polylines
import com.google.maps.android.robolectric.powerassert.assertGeo
import com.google.maps.android.robolectric.powerassert.assertMap
import com.google.maps.android.robolectric.powerassert.distanceTo
import com.google.maps.android.robolectric.powerassert.meters
import com.google.maps.android.robolectric.shadow
import com.google.maps.android.robolectric.tileOverlays
import com.google.maps.android.robolectric.withTestMap
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(MapsRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], application = Application::class)
class UtilsClusteringJvmTest {

    private val context: Context
        get() = RuntimeEnvironment.getApplication()

    @Test
    fun nonHierarchicalAlgorithm_mergesNearbyItemsAtLowZoomAndSplitsAtHighZoom() {
        val algorithm = NonHierarchicalDistanceBasedAlgorithm<UtilsSnippets.MyItem>()
        val items = listOf(
            UtilsSnippets.MyItem(51.5145, -0.1270, "London 1", "Snippet 1"),
            UtilsSnippets.MyItem(51.5155, -0.1260, "London 2", "Snippet 2"),
            UtilsSnippets.MyItem(51.5165, -0.1250, "London 3", "Snippet 3"),
        )
        algorithm.addItems(items)

        val lowZoomClusters = algorithm.getClusters(8f)
        val highZoomClusters = algorithm.getClusters(18f)

        assertGeo(lowZoomClusters.size == 1 && lowZoomClusters.first().size == 3)
        assertGeo(highZoomClusters.size == 3)
    }

    @Test
    fun utilsSnippets_projectionAndLayersOperateDeterministicallyOnJvm() = withTestMap(1080, 1920) {
        shadow.setViewportSize(1080, 1920)
        val london = LatLng(51.503186, -0.126446)
        moveCamera(CameraUpdateFactory.newLatLngZoom(london, 10f))

        val centerPoint = projection.toScreenLocation(london)
        assertGeo(centerPoint.x in 539..541 && centerPoint.y in 959..961)

        val tracked = TrackedMap(this, mutableListOf())
        val utils = UtilsSnippets(context, tracked)

        utils.setUpClusterer()
        assertMap((cameraTarget distanceTo london) <= 5.meters && cameraZoom == 10f)

        utils.addGeoJsonLayerFile()
        assertMap(polygons.isNotEmpty() || polylines.isNotEmpty())

        utils.removeGeoJsonLayerFile()
        utils.addHeatMap()
        assertMap(tileOverlays.size == 1)

        utils.addCustomHeatmap()
        assertMap(tileOverlays.size == 2)

        utils.removeCustomHeatmap()
        assertMap(tileOverlays.size == 1)
    }
}
