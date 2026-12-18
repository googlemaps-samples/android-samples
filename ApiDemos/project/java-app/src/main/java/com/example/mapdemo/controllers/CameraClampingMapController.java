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

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.model.CameraPosition;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.LatLngBounds;

/**
 * Dedicated map controller encapsulating camera target bounds clamping and zoom range limits so
 * clamping behavior can be verified directly on the JVM without an Activity.
 */
public class CameraClampingMapController {

    /** Minimum zoom preference restored when resetting zoom bounds. */
    public static final float DEFAULT_MIN_ZOOM = 2.0f;

    /** Maximum zoom preference restored when resetting zoom bounds. */
    public static final float DEFAULT_MAX_ZOOM = 21.0f;

    /** Camera target bounds restricting panning to Adelaide, Australia. */
    public static final LatLngBounds ADELAIDE_BOUNDS =
            new LatLngBounds(new LatLng(-35.0, 138.58), new LatLng(-34.9, 138.61));

    /** Initial camera position focused on Adelaide within {@link #ADELAIDE_BOUNDS}. */
    public static final CameraPosition ADELAIDE_CAMERA =
            new CameraPosition.Builder()
                    .target(new LatLng(-34.92873, 138.59995))
                    .zoom(20.0f)
                    .bearing(0)
                    .tilt(0)
                    .build();

    /** Bounds spanning the antimeridian (180 degrees longitude). */
    public static final LatLngBounds PACIFIC_BOUNDS =
            new LatLngBounds(new LatLng(-15.0, 165.0), new LatLng(15.0, -165.0));

    /** Initial camera position centered over the Pacific within {@link #PACIFIC_BOUNDS}. */
    public static final CameraPosition PACIFIC_CAMERA =
            new CameraPosition.Builder()
                    .target(new LatLng(0, -180))
                    .zoom(4.0f)
                    .bearing(0)
                    .tilt(0)
                    .build();

    private GoogleMap googleMap;

    /** Binds the {@link GoogleMap} controlled by this instance. */
    public void attachMap(GoogleMap map) {
        this.googleMap = map;
    }

    /** Returns {@code true} when a {@link GoogleMap} is currently attached. */
    public boolean isAttached() {
        return googleMap != null;
    }

    /**
     * Clamps camera panning to {@link #ADELAIDE_BOUNDS} and animates to {@link #ADELAIDE_CAMERA}.
     */
    public void clampToAdelaide() {
        if (googleMap == null) return;
        googleMap.setLatLngBoundsForCameraTarget(ADELAIDE_BOUNDS);
        googleMap.animateCamera(CameraUpdateFactory.newCameraPosition(ADELAIDE_CAMERA));
    }

    /** Clamps camera panning to {@link #PACIFIC_BOUNDS} and animates to {@link #PACIFIC_CAMERA}. */
    public void clampToPacific() {
        if (googleMap == null) return;
        googleMap.setLatLngBoundsForCameraTarget(PACIFIC_BOUNDS);
        googleMap.animateCamera(CameraUpdateFactory.newCameraPosition(PACIFIC_CAMERA));
    }

    /** Clears any active camera target latitude/longitude bounds restriction. */
    public void resetLatLngBounds() {
        if (googleMap != null) {
            googleMap.setLatLngBoundsForCameraTarget(null);
        }
    }

    /** Sets minimum and maximum zoom level constraints on the attached map. */
    public void setZoomBounds(float minZoom, float maxZoom) {
        if (googleMap == null) return;
        googleMap.setMinZoomPreference(minZoom);
        googleMap.setMaxZoomPreference(maxZoom);
    }

    /** Resets minimum and maximum zoom level preferences to the SDK defaults. */
    public void resetZoomBounds() {
        if (googleMap != null) {
            googleMap.resetMinMaxZoomPreference();
        }
    }
}
