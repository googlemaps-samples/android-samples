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

package com.example.mapwithmarker;

import android.app.Application;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.maps.android.robolectric.GoogleMapShadowExtKt;
import com.google.maps.android.robolectric.MapTestHarnessKt;
import com.google.maps.android.robolectric.MapsRobolectricTestRunner;
import com.google.maps.android.robolectric.truth.Distance;
import com.google.maps.android.robolectric.truth.GoogleMapSubject;
import com.google.maps.android.robolectric.truth.MarkerSubject;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;
import org.robolectric.shadows.ShadowLooper;

@RunWith(MapsRobolectricTestRunner.class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(
        sdk = {34},
        application = Application.class,
        qualifiers = "w400dp-h600dp-mdpi")
public class MapsMarkerActivityRobolectricTest {

    @Test
    public void mapsMarkerActivity_placesSydneyMarkerAndOpensInfoWindowOnClick() {
        MapsMarkerActivity activity =
                Robolectric.buildActivity(MapsMarkerActivity.class).setup().get();
        ShadowLooper.idleMainLooper();

        GoogleMap map =
                MapTestHarnessKt.getMapBlocking(
                        MapTestHarnessKt.requireMapView(activity.getWindow().getDecorView()));
        LatLng sydney = new LatLng(-33.852, 151.211);

        GoogleMapSubject.assertThat(map).hasMarkerCount(1).isCenteredOn(sydney, new Distance(5.0));

        Marker marker = GoogleMapShadowExtKt.clickMarker(map, "Marker in Sydney");
        MarkerSubject.assertThat(marker).isAt(sydney, new Distance(1.0)).isInfoWindowShown();
        GoogleMapSubject.assertThat(map).hasActiveInfoWindowWithTitle("Marker in Sydney");
    }
}
