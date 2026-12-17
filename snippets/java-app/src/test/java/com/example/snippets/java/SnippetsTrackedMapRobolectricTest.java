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
import androidx.test.core.app.ApplicationProvider;
import com.example.snippets.java.snippets.CameraControlSnippets;
import com.example.snippets.java.snippets.MarkerSnippets;
import com.example.snippets.java.snippets.ShapesSnippets;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.model.Circle;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.maps.android.robolectric.GoogleMapShadowExtKt;
import com.google.maps.android.robolectric.MapTestHarnessKt;
import com.google.maps.android.robolectric.MapsRobolectricTestRunner;
import com.google.maps.android.robolectric.truth.Distance;
import com.google.maps.android.robolectric.truth.GoogleMapSubject;
import com.google.maps.android.robolectric.truth.MarkerSubject;
import com.google.maps.android.robolectric.truth.PolygonSubject;
import java.util.ArrayList;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;

@RunWith(MapsRobolectricTestRunner.class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(
        sdk = {34},
        application = Application.class)
public class SnippetsTrackedMapRobolectricTest {

    private Context getContext() {
        return ApplicationProvider.getApplicationContext();
    }

    @Test
    public void cameraControlSnippets_enforcesZoomLimitsAndAdelaideClamping() {
        GoogleMap map = MapTestHarnessKt.createTestMap(400, 400);
        TrackedMap tracked = new TrackedMap(map, new ArrayList<>());
        CameraControlSnippets snippets = new CameraControlSnippets(tracked);

        snippets.zoomLevel();
        map.moveCamera(CameraUpdateFactory.zoomBy(-10f));
        assertThat(map.getCameraPosition().zoom).isAtLeast(6.0f);

        map.moveCamera(CameraUpdateFactory.zoomBy(10f));
        assertThat(map.getCameraPosition().zoom).isAtMost(14.0f);

        snippets.panningRestrictions();
        GoogleMapShadowExtKt.simulateUserCameraMove(map, new LatLng(51.5074, -0.1278), 10f);
        assertThat(GoogleMapShadowExtKt.getCameraTargetBounds(map)).isNotNull();
        LatLng target = map.getCameraPosition().target;
        assertThat(target.latitude).isAtLeast(-35.0);
        assertThat(target.latitude).isAtMost(-34.9);
        assertThat(target.longitude).isAtLeast(138.58);
        assertThat(target.longitude).isAtMost(138.61);
    }

    @Test
    public void markerSnippets_addsMarkersHandlesTagClicksAndInfoWindowLifecycle() {
        GoogleMap map = MapTestHarnessKt.createTestMap(400, 400);
        TrackedMap tracked = new TrackedMap(map, new ArrayList<>());
        MarkerSnippets snippets = new MarkerSnippets(getContext(), tracked);

        snippets.addMarker();
        LatLng sydney = new LatLng(-33.852, 151.211);
        GoogleMapSubject.assertThat(map)
                .hasMarkerCount(1)
                .isCenteredOn(sydney, new Distance(5.0))
                .hasMarkerWithTitle("Marker in Sydney");

        TrackedMap.resetMapToDefaults(map);
        tracked.getItems().clear();

        snippets.markerDraggable();
        GoogleMapSubject.assertThat(map).hasMarkerCount(1);
        MarkerSubject.assertThat(GoogleMapShadowExtKt.getMarkers(map).get(0)).isDraggable();

        TrackedMap.resetMapToDefaults(map);
        tracked.getItems().clear();

        snippets.markerClickAndTag();
        Marker perth = GoogleMapShadowExtKt.clickMarker(map, "Perth");
        assertThat(perth.getTag()).isEqualTo(1);
        GoogleMapSubject.assertThat(map).hasActiveInfoWindowWithTitle("Perth");

        GoogleMapShadowExtKt.clickMarker(map, "Sydney");
        GoogleMapSubject.assertThat(map).hasActiveInfoWindowWithTitle("Sydney");
        MarkerSubject.assertThat(perth).isInfoWindowHidden();
    }

    @Test
    public void shapesSnippets_tracksShapesAndHandlesCircleClick() {
        GoogleMap map = MapTestHarnessKt.createTestMap(400, 400);
        TrackedMap tracked = new TrackedMap(map, new ArrayList<>());
        ShapesSnippets snippets = new ShapesSnippets(tracked);

        snippets.polylines();
        snippets.polygonHollow();
        snippets.circlesEvents();

        GoogleMapSubject.assertThat(map).hasPolylineCount(1).hasPolygonCount(1).hasCircleCount(1);
        PolygonSubject.assertThat(GoogleMapShadowExtKt.getPolygons(map).get(0)).hasHoleCount(1);

        Circle circle = GoogleMapShadowExtKt.getCircles(map).get(0);
        int initialStroke = circle.getStrokeColor();
        GoogleMapShadowExtKt.click(circle);
        assertThat(circle.getStrokeColor()).isEqualTo(initialStroke ^ 0x00ffffff);

        TrackedMap.resetMapToDefaults(map);
        GoogleMapSubject.assertThat(map)
                .hasNoMarkers()
                .hasPolylineCount(0)
                .hasPolygonCount(0)
                .hasCircleCount(0);
    }
}
