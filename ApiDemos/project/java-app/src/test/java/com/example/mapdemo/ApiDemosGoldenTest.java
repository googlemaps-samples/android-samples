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
import androidx.fragment.app.FragmentActivity;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.maps.android.robolectric.MapTestHarnessKt;
import com.google.maps.android.robolectric.MapsRobolectricTestRunner;
import com.google.maps.android.robolectric.shadows.ShadowSupportMapFragment;
import com.google.maps.android.testing.golden.GoldenTileStrategy;
import com.google.maps.android.testing.golden.GoogleMapExtensionsKt;
import java.io.File;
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
public class ApiDemosGoldenTest {

    private static GoogleMap resolveGoldenMap(FragmentActivity activity) {
        SupportMapFragment fragment =
                (SupportMapFragment)
                        activity.getSupportFragmentManager()
                                .findFragmentById(com.example.common_ui.R.id.map);
        GoogleMap map = null;
        if (fragment != null) {
            ShadowSupportMapFragment shadowFragment = Shadow.extract(fragment);
            map = ReflectionHelpers.getField(shadowFragment, "googleMap");
        }
        if (map == null) {
            map =
                    MapTestHarnessKt.getMapBlocking(
                            MapTestHarnessKt.requireMapView(activity.getWindow().getDecorView()));
        }
        GoogleMapExtensionsKt.enableGoldenTesting(
                map, new GoldenTileStrategy.CoordinateGrid(), 256, false, -1000f);
        return map;
    }

    @Test
    public void polygonWithHoles_matchesGoldenBaseline() {
        PolygonDemoActivity activity =
                Robolectric.buildActivity(PolygonDemoActivity.class).setup().get();
        ShadowLooper.idleMainLooper();
        GoogleMap googleMap = resolveGoldenMap(activity);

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
        CircleDemoActivity activity =
                Robolectric.buildActivity(CircleDemoActivity.class).setup().get();
        ShadowLooper.idleMainLooper();
        GoogleMap googleMap = resolveGoldenMap(activity);

        GoogleMapExtensionsKt.assertMatchesGoldenBlocking(
                googleMap,
                new File("src/test/resources/goldens/apidemos_java_circle_sydney.png"),
                0.001,
                0,
                null,
                new File("build/reports/golden-diffs"),
                Boolean.getBoolean("maps.golden.record"));
    }
}
