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

import android.app.Application;
import android.graphics.Color;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.model.CircleOptions;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.PolygonOptions;
import com.google.maps.android.robolectric.MapTestHarnessKt;
import com.google.maps.android.robolectric.MapsRobolectricTestRunner;
import com.google.maps.android.testing.golden.GoldenTileStrategy;
import com.google.maps.android.testing.golden.GoogleMapExtensionsKt;
import java.io.File;
import java.util.Arrays;
import java.util.List;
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
public class ApiDemosGoldenTest {

    private static final LatLng SYDNEY = new LatLng(-33.87365, 151.20689);
    private GoogleMap googleMap;

    @Before
    public void setUp() {
        googleMap = MapTestHarnessKt.createTestMap(300, 300);
        GoogleMapExtensionsKt.enableGoldenTesting(
                googleMap, new GoldenTileStrategy.CoordinateGrid(), 256, false, -1000f);
    }

    @Test
    public void polygonWithHoles_matchesGoldenBaseline() {
        LatLng center = new LatLng(-20.0, 130.0);
        googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(center, 4f));
        googleMap.addPolygon(
                new PolygonOptions()
                        .addAll(rectangle(center, 5.0, 5.0))
                        .addHole(rectangle(new LatLng(-22.0, 128.0), 1.0, 1.0))
                        .addHole(rectangle(new LatLng(-18.0, 133.0), 0.5, 1.5))
                        .fillColor(Color.argb(128, 0, 200, 100))
                        .strokeColor(Color.BLACK)
                        .strokeWidth(4f));

        GoogleMapExtensionsKt.assertMatchesGoldenBlocking(
                googleMap,
                new File("src/test/resources/goldens/apidemos_java_polygon_holes.png"),
                0.001,
                0,
                null,
                new File("build/reports/golden-diffs"),
                Boolean.getBoolean("maps.golden.record"));
    }

    @Test
    public void sydneyCircle_matchesGoldenBaseline() {
        googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(SYDNEY, 4.0f));
        googleMap.addCircle(
                new CircleOptions()
                        .center(SYDNEY)
                        .radius(1_000_000.0)
                        .fillColor(Color.argb(100, 0, 120, 255))
                        .strokeColor(Color.BLUE)
                        .strokeWidth(4f));

        GoogleMapExtensionsKt.assertMatchesGoldenBlocking(
                googleMap,
                new File("src/test/resources/goldens/apidemos_java_circle_sydney.png"),
                0.001,
                0,
                null,
                new File("build/reports/golden-diffs"),
                Boolean.getBoolean("maps.golden.record"));
    }

    private List<LatLng> rectangle(LatLng center, double halfWidth, double halfHeight) {
        return Arrays.asList(
                new LatLng(center.latitude - halfHeight, center.longitude - halfWidth),
                new LatLng(center.latitude - halfHeight, center.longitude + halfWidth),
                new LatLng(center.latitude + halfHeight, center.longitude + halfWidth),
                new LatLng(center.latitude + halfHeight, center.longitude - halfWidth),
                new LatLng(center.latitude - halfHeight, center.longitude - halfWidth));
    }
}
