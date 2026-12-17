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

package com.example.mapdemo.controllers;

import static com.google.common.truth.Truth.assertThat;

import android.app.Application;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.model.LatLng;
import com.google.maps.android.robolectric.GoogleMapShadowExtKt;
import com.google.maps.android.robolectric.MapTestHarnessKt;
import com.google.maps.android.robolectric.MapsRobolectricTestRunner;
import com.google.maps.android.robolectric.truth.Distance;
import com.google.maps.android.robolectric.truth.GoogleMapSubject;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;

@RunWith(MapsRobolectricTestRunner.class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(
        sdk = {34},
        application = Application.class)
public class CameraClampingMapControllerRobolectricTest {

    private GoogleMap googleMap;
    private CameraClampingMapController controller;

    @Before
    public void setUp() {
        googleMap = MapTestHarnessKt.createTestMap(400, 400);
        controller = new CameraClampingMapController();
        controller.attachMap(googleMap);
    }

    @Test
    public void clampToAdelaide_clampsUserGestureOutsideBounds() {
        controller.clampToAdelaide();

        GoogleMapSubject.assertThat(googleMap)
                .hasCameraTargetBounds(CameraClampingMapController.ADELAIDE_BOUNDS)
                .isCenteredOn(
                        CameraClampingMapController.ADELAIDE_CAMERA.target, new Distance(5.0));

        GoogleMapShadowExtKt.simulateUserCameraMove(googleMap, new LatLng(-30.0, 138.60), 20f);
        assertThat(googleMap.getCameraPosition().target.latitude).isAtMost(-34.9);

        controller.resetLatLngBounds();
        assertThat(GoogleMapShadowExtKt.getCameraTargetBounds(googleMap)).isNull();
    }

    @Test
    public void clampToPacific_handlesAntimeridianCrossingWithoutNaN() {
        controller.clampToPacific();

        GoogleMapSubject.assertThat(googleMap)
                .hasCameraTargetBounds(CameraClampingMapController.PACIFIC_BOUNDS);
        LatLng target = googleMap.getCameraPosition().target;
        assertThat(Double.isNaN(target.latitude)).isFalse();
        assertThat(Double.isNaN(target.longitude)).isFalse();

        GoogleMapShadowExtKt.simulateUserCameraMove(googleMap, new LatLng(5.0, 179.5), 4f);
        LatLng moved = googleMap.getCameraPosition().target;
        assertThat(moved.latitude).isAtLeast(-15.0);
        assertThat(moved.latitude).isAtMost(15.0);
        assertThat(Double.isNaN(moved.longitude)).isFalse();
    }

    @Test
    public void zoomPreference_clampsMinAndMaxZoomAndResetsCleanly() {
        controller.setZoomBounds(8.0f, 12.0f);
        assertThat(googleMap.getMinZoomLevel()).isEqualTo(8.0f);
        assertThat(googleMap.getMaxZoomLevel()).isEqualTo(12.0f);

        googleMap.moveCamera(CameraUpdateFactory.zoomBy(-10.0f));
        assertThat(googleMap.getCameraPosition().zoom).isAtLeast(8.0f);

        googleMap.moveCamera(CameraUpdateFactory.zoomBy(20.0f));
        assertThat(googleMap.getCameraPosition().zoom).isAtMost(12.0f);

        controller.resetZoomBounds();
        googleMap.moveCamera(CameraUpdateFactory.zoomTo(3.0f));
        GoogleMapSubject.assertThat(googleMap).hasZoom(3.0f);
    }

    @Test
    public void userGestureMove_distinguishesReasonGestureFromProgrammaticUpdate() {
        AtomicInteger gestureCount = new AtomicInteger(0);
        AtomicInteger developerCount = new AtomicInteger(0);
        googleMap.setOnCameraMoveStartedListener(reason -> {
            if (reason == GoogleMap.OnCameraMoveStartedListener.REASON_GESTURE) {
                gestureCount.incrementAndGet();
            } else if (reason == GoogleMap.OnCameraMoveStartedListener.REASON_DEVELOPER_ANIMATION) {
                developerCount.incrementAndGet();
            }
        });

        googleMap.moveCamera(
                CameraUpdateFactory.newLatLngZoom(new LatLng(-33.87365, 151.20689), 12f));
        GoogleMapShadowExtKt.simulateUserCameraMove(googleMap, new LatLng(-33.89, 151.27), 13f);

        assertThat(developerCount.get()).isEqualTo(1);
        assertThat(gestureCount.get()).isEqualTo(1);
    }
}
