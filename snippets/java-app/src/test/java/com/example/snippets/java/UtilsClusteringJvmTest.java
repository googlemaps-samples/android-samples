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

package com.example.snippets.java;

import static com.google.common.truth.Truth.assertThat;

import android.app.Application;
import android.content.Context;
import android.graphics.Point;
import com.example.snippets.java.snippets.UtilsSnippets;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.model.LatLng;
import com.google.maps.android.clustering.Cluster;
import com.google.maps.android.clustering.algo.NonHierarchicalDistanceBasedAlgorithm;
import com.google.maps.android.robolectric.GoogleMapShadowExtKt;
import com.google.maps.android.robolectric.MapTestHarnessKt;
import com.google.maps.android.robolectric.MapsRobolectricTestRunner;
import com.google.maps.android.robolectric.truth.Distance;
import com.google.maps.android.robolectric.truth.GoogleMapSubject;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import org.json.JSONException;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;

@RunWith(MapsRobolectricTestRunner.class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(
        sdk = {34},
        application = Application.class)
public class UtilsClusteringJvmTest {

    private Context getContext() {
        return RuntimeEnvironment.getApplication();
    }

    @Test
    public void nonHierarchicalAlgorithm_mergesNearbyItemsAtLowZoomAndSplitsAtHighZoom() {
        NonHierarchicalDistanceBasedAlgorithm<UtilsSnippets.MyItem> algorithm =
                new NonHierarchicalDistanceBasedAlgorithm<>();
        List<UtilsSnippets.MyItem> items =
                Arrays.asList(
                        new UtilsSnippets.MyItem(51.5145, -0.1270, "London 1", "Snippet 1"),
                        new UtilsSnippets.MyItem(51.5155, -0.1260, "London 2", "Snippet 2"),
                        new UtilsSnippets.MyItem(51.5165, -0.1250, "London 3", "Snippet 3"));
        algorithm.addItems(items);

        Set<? extends Cluster<UtilsSnippets.MyItem>> lowZoomClusters = algorithm.getClusters(8f);
        Set<? extends Cluster<UtilsSnippets.MyItem>> highZoomClusters = algorithm.getClusters(18f);

        assertThat(lowZoomClusters).hasSize(1);
        assertThat(lowZoomClusters.iterator().next().getSize()).isEqualTo(3);
        assertThat(highZoomClusters).hasSize(3);
    }

    @Test
    public void utilsSnippets_projectionAndLayersOperateDeterministicallyOnJvm()
            throws IOException, JSONException {
        GoogleMap map = MapTestHarnessKt.createTestMap(1080, 1920);
        GoogleMapShadowExtKt.getShadow(map).setViewportSize(1080, 1920);
        LatLng london = new LatLng(51.503186, -0.126446);
        map.moveCamera(CameraUpdateFactory.newLatLngZoom(london, 10f));

        Point centerPoint = map.getProjection().toScreenLocation(london);
        assertThat(centerPoint.x).isAtLeast(539);
        assertThat(centerPoint.x).isAtMost(541);
        assertThat(centerPoint.y).isAtLeast(959);
        assertThat(centerPoint.y).isAtMost(961);

        TrackedMap tracked = new TrackedMap(map, new ArrayList<>());
        UtilsSnippets utils = new UtilsSnippets(getContext(), tracked);

        utils.setUpClusterer();
        GoogleMapSubject.assertThat(map).isCenteredOn(london, new Distance(5.0)).hasZoom(10f);

        utils.addGeoJsonLayerFile();
        assertThat(
                        GoogleMapShadowExtKt.getPolygons(map).isEmpty()
                                && GoogleMapShadowExtKt.getPolylines(map).isEmpty())
                .isFalse();

        utils.removeGeoJsonLayerFile();
        utils.addHeatMap();
        GoogleMapSubject.assertThat(map).hasTileOverlayCount(1);

        utils.addCustomHeatmap();
        GoogleMapSubject.assertThat(map).hasTileOverlayCount(2);

        utils.removeCustomHeatmap();
        GoogleMapSubject.assertThat(map).hasTileOverlayCount(1);
    }
}
