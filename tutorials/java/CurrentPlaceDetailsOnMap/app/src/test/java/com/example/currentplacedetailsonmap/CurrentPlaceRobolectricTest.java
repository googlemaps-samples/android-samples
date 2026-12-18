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

package com.example.currentplacedetailsonmap;

import static com.google.common.truth.Truth.assertThat;

import android.Manifest;
import android.app.Application;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.model.LatLng;
import com.google.maps.android.robolectric.MapTestHarnessKt;
import com.google.maps.android.robolectric.MapsRobolectricTestRunner;
import com.google.maps.android.robolectric.truth.Distance;
import com.google.maps.android.robolectric.truth.GoogleMapSubject;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;
import org.robolectric.shadows.ShadowLooper;

@RunWith(MapsRobolectricTestRunner.class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(
        sdk = {34},
        application = Application.class,
        qualifiers = "w400dp-h600dp-mdpi")
public class CurrentPlaceRobolectricTest {

    @Test
    public void mapsActivityCurrentPlace_mountsMapViewAndMovesCameraOnCustomLocation() {
        Shadows.shadowOf(RuntimeEnvironment.getApplication())
                .grantPermissions(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION);
        MapsActivityCurrentPlace activity =
                Robolectric.buildActivity(MapsActivityCurrentPlace.class).setup().get();
        ShadowLooper.idleMainLooper();

        GoogleMap map =
                MapTestHarnessKt.getMapBlocking(
                        MapTestHarnessKt.requireMapView(activity.getWindow().getDecorView()));
        LatLng boulder = new LatLng(40.0150, -105.2705);
        activity.setCustomLocation(boulder);
        ShadowLooper.idleMainLooper();

        assertThat(activity.lastKnownLocation).isNotNull();
        assertThat(activity.lastKnownLocation.getLatitude()).isEqualTo(boulder.latitude);
        assertThat(activity.lastKnownLocation.getLongitude()).isEqualTo(boulder.longitude);
        GoogleMapSubject.assertThat(map).isCenteredOn(boulder, new Distance(5.0));
    }
}
