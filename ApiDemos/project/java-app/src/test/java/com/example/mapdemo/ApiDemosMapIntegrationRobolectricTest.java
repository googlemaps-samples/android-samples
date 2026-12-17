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

package com.example.mapdemo;

import static com.google.common.truth.Truth.assertThat;

import android.app.Application;
import androidx.fragment.app.FragmentActivity;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.MapView;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.Circle;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.Polygon;
import com.google.android.gms.maps.model.Polyline;
import com.google.maps.android.robolectric.GoogleMapShadowExtKt;
import com.google.maps.android.robolectric.MapTestHarnessKt;
import com.google.maps.android.robolectric.MapsRobolectricTestRunner;
import com.google.maps.android.robolectric.shadows.ShadowSupportMapFragment;
import com.google.maps.android.robolectric.truth.Distance;
import com.google.maps.android.robolectric.truth.GoogleMapSubject;
import com.google.maps.android.robolectric.truth.MarkerSubject;
import com.google.maps.android.robolectric.truth.PolygonSubject;
import java.util.List;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;
import org.robolectric.shadow.api.Shadow;
import org.robolectric.shadows.ShadowLooper;
import org.robolectric.util.ReflectionHelpers;

@RunWith(MapsRobolectricTestRunner.class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(
        sdk = {34},
        application = Application.class,
        qualifiers = "w400dp-h600dp-mdpi")
public class ApiDemosMapIntegrationRobolectricTest {

    /**
     * Resolves the GoogleMap bound by an Activity. Layouts using FragmentContainerView inflate
     * SupportMapFragment after Activity.onCreate(), so getMapAsync() called during onCreate()
     * populates ShadowSupportMapFragment's own field rather than ShadowMapView.
     */
    private static GoogleMap resolveAttachedGoogleMap(FragmentActivity activity) {
        MapView mapView = MapTestHarnessKt.requireMapView(activity.getWindow().getDecorView());
        SupportMapFragment fragment =
                (SupportMapFragment)
                        activity.getSupportFragmentManager()
                                .findFragmentById(com.example.common_ui.R.id.map);
        if (fragment != null) {
            ShadowSupportMapFragment shadowFragment = Shadow.extract(fragment);
            GoogleMap fragmentMap = ReflectionHelpers.getField(shadowFragment, "googleMap");
            if (fragmentMap != null) {
                return fragmentMap;
            }
        }
        return MapTestHarnessKt.getMapBlocking(mapView);
    }

    @Test
    public void cameraDemoActivity_hostsMapViewAndRespondsToControlsAndGestures() {
        CameraDemoActivity activity =
                Robolectric.buildActivity(CameraDemoActivity.class).setup().get();
        ShadowLooper.idleMainLooper();

        GoogleMap map = resolveAttachedGoogleMap(activity);

        LatLng sydney = new LatLng(-33.87365, 151.20689);
        GoogleMapSubject.assertThat(map).isCenteredOn(sydney, new Distance(5.0)).hasMarkerCount(2);

        activity.findViewById(com.example.common_ui.R.id.bondi).performClick();
        ShadowLooper.idleMainLooper();
        LatLng bondi = new LatLng(-33.891614, 151.276417);
        GoogleMapSubject.assertThat(map).isCenteredOn(bondi, new Distance(5.0)).hasZoom(15.5f);

        GoogleMapShadowExtKt.simulateUserCameraMove(map, sydney, 12f);
        GoogleMapSubject.assertThat(map).isCenteredOn(sydney, new Distance(5.0));
    }

    @Test
    public void markerDemoActivity_enforcesSingleActiveInfoWindowAndDragging() {
        MarkerDemoActivity activity =
                Robolectric.buildActivity(MarkerDemoActivity.class).setup().get();
        ShadowLooper.idleMainLooper();

        GoogleMap map = resolveAttachedGoogleMap(activity);
        assertThat(GoogleMapShadowExtKt.getMarkers(map).size()).isAtLeast(5);

        Marker brisbane = GoogleMapShadowExtKt.clickMarker(map, "Brisbane");
        MarkerSubject.assertThat(brisbane).isInfoWindowShown();
        GoogleMapSubject.assertThat(map).hasActiveInfoWindowWithTitle("Brisbane");

        Marker sydney = GoogleMapShadowExtKt.clickMarker(map, "Sydney");
        MarkerSubject.assertThat(sydney).isInfoWindowShown();
        MarkerSubject.assertThat(brisbane).isInfoWindowHidden();
        GoogleMapSubject.assertThat(map).hasActiveInfoWindowWithTitle("Sydney");

        Marker melbourne = GoogleMapShadowExtKt.markerWithTitle(map, "Melbourne");
        assertThat(melbourne).isNotNull();
        LatLng draggedTo = new LatLng(-37.90, 145.10);
        GoogleMapShadowExtKt.dragTo(melbourne, draggedTo);
        MarkerSubject.assertThat(melbourne).isAt(draggedTo, new Distance(1.0));
    }

    @Test
    public void circleDemoActivity_rendersCircleAndFlipsStrokeColorOnClick() {
        CircleDemoActivity activity =
                Robolectric.buildActivity(CircleDemoActivity.class).setup().get();
        ShadowLooper.idleMainLooper();

        GoogleMap map = resolveAttachedGoogleMap(activity);
        LatLng sydney = new LatLng(-33.87365, 151.20689);
        GoogleMapSubject.assertThat(map).hasCircleCount(1).hasMarkerCount(2);

        Circle circle = GoogleMapShadowExtKt.getCircles(map).get(0);
        assertThat(circle.getCenter()).isEqualTo(sydney);
        assertThat(circle.getRadius()).isGreaterThan(0.0);
        assertThat(circle.isClickable()).isTrue();
        int initialStroke = circle.getStrokeColor();
        GoogleMapShadowExtKt.click(circle);
        assertThat(circle.getStrokeColor()).isEqualTo(initialStroke ^ 0x00ffffff);
    }

    @Test
    public void polygonDemoActivity_rendersPolygonWithHolesAndHandlesClick() {
        PolygonDemoActivity activity =
                Robolectric.buildActivity(PolygonDemoActivity.class).setup().get();
        ShadowLooper.idleMainLooper();

        GoogleMap map = resolveAttachedGoogleMap(activity);
        GoogleMapSubject.assertThat(map).hasPolygonCount(1);

        Polygon polygon = GoogleMapShadowExtKt.getPolygons(map).get(0);
        PolygonSubject.assertThat(polygon)
                .hasHoleCount(2)
                .hasVertexNear(new LatLng(-25.0, 125.0), new Distance(1.0));

        assertThat(polygon.isClickable()).isTrue();
        int initialStroke = polygon.getStrokeColor();
        GoogleMapShadowExtKt.click(polygon);
        assertThat(polygon.getStrokeColor()).isEqualTo(initialStroke ^ 0x00ffffff);
    }

    @Test
    public void polylineDemoActivity_rendersGeodesicAndMutablePolylines() {
        PolylineDemoActivity activity =
                Robolectric.buildActivity(PolylineDemoActivity.class).setup().get();
        ShadowLooper.idleMainLooper();

        GoogleMap map = resolveAttachedGoogleMap(activity);
        GoogleMapSubject.assertThat(map).hasPolylineCount(2);

        List<Polyline> polylines = GoogleMapShadowExtKt.getPolylines(map);
        Polyline mutableLine = polylines.get(0).isGeodesic() ? polylines.get(1) : polylines.get(0);
        Polyline geodesicLine = polylines.get(0).isGeodesic() ? polylines.get(0) : polylines.get(1);
        assertThat(geodesicLine.getPoints()).hasSize(5);
        assertThat(mutableLine.getPoints()).hasSize(4);

        assertThat(mutableLine.isClickable()).isTrue();
        int initialColor = mutableLine.getColor();
        GoogleMapShadowExtKt.click(mutableLine);
        assertThat(mutableLine.getColor()).isEqualTo(initialColor ^ 0x00ffffff);
    }

    @Test
    public void cameraClampingDemoActivity_enforcesAndResetsBoundsAndPacificClamping() {
        CameraClampingDemoActivity activity =
                Robolectric.buildActivity(CameraClampingDemoActivity.class).setup().get();
        ShadowLooper.idleMainLooper();

        GoogleMap map = resolveAttachedGoogleMap(activity);
        activity.findViewById(com.example.common_ui.R.id.clamp_latlng_adelaide).performClick();
        ShadowLooper.idleMainLooper();

        GoogleMapSubject.assertThat(map)
                .hasCameraTargetBounds(CameraClampingDemoActivity.ADELAIDE_BOUNDS);
        GoogleMapShadowExtKt.simulateUserCameraMove(map, new LatLng(-25.0, 138.60), 20f);
        assertThat(map.getCameraPosition().target.latitude).isAtMost(-34.9);

        // Antimeridian-crossing Pacific bounds should clamp without producing NaN coordinates.
        activity.findViewById(com.example.common_ui.R.id.clamp_latlng_pacific).performClick();
        ShadowLooper.idleMainLooper();
        GoogleMapShadowExtKt.simulateUserCameraMove(map, new LatLng(5.0, 179.5), 4f);
        LatLng pacificTarget = map.getCameraPosition().target;
        assertThat(pacificTarget.latitude).isAtLeast(-15.0);
        assertThat(pacificTarget.latitude).isAtMost(15.0);
        assertThat(Double.isNaN(pacificTarget.longitude)).isFalse();

        activity.findViewById(com.example.common_ui.R.id.clamp_latlng_reset).performClick();
        ShadowLooper.idleMainLooper();
        assertThat(GoogleMapShadowExtKt.getCameraTargetBounds(map)).isNull();
    }
}
