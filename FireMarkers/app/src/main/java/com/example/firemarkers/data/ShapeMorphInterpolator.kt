// Copyright 2026 Google LLC
//
// Licensed under the Apache License, Version 2.0 (the "License");
// you may not use this file except in compliance with the License.
// You may obtain a copy of the License at
//
//   http://www.apache.org/licenses/LICENSE-2.0
//
// Unless required by applicable law or agreed to in writing, software
// distributed under the License is distributed on an "AS IS" BASIS,
// WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
// See the License for the specific language governing permissions and
// limitations under the License.
package com.example.firemarkers.data

import com.example.firemarkers.model.MarkerData
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.withSphericalLinearInterpolation

/**
 * Pure domain interpolator that morphs marker coordinates and hue values between the Jack-o'-lantern
 * and Christmas Tree shapes around [BOULDER_LAT_LNG].
 */
object ShapeMorphInterpolator {

    /** Center coordinate in Boulder, Colorado around which all shape markers are arranged. */
    val BOULDER_LAT_LNG: LatLng = LatLng(40.0150, -105.2705)
    private const val LABEL_JACK_O_LANTERN = "Pumpkin"
    private const val LABEL_TREE = "Tree"
    private const val STYLE_JACK_O_LANTERN = "jack-o-lantern"

    private val jackOLanternLocations: List<LatLng> by lazy {
        ShapeData.jackOLanternShape.map { BOULDER_LAT_LNG + it }
    }

    private val treeLocations: List<LatLng> by lazy {
        ShapeData.christmasTreeShape.map { BOULDER_LAT_LNG + it }
    }

    private val locationPairs: List<Pair<LatLng, LatLng>> by lazy {
        jackOLanternLocations.zip(treeLocations)
    }

    private val colorPairs: List<Pair<Float, Float>> by lazy {
        ShapeData.jackOLanternShape.map { it.color }.zip(ShapeData.christmasTreeShape.map { it.color })
    }

    /** Creates the initial Jack-o'-lantern markers seeded into the database. */
    fun createInitialMarkers(idGenerator: () -> String): List<MarkerData> =
        ShapeData.jackOLanternShape.map { shapePoint ->
            MarkerData(
                id = idGenerator(),
                latitude = BOULDER_LAT_LNG.latitude + shapePoint.latOffset,
                longitude = BOULDER_LAT_LNG.longitude + shapePoint.lonOffset,
                label = LABEL_JACK_O_LANTERN,
                style = STYLE_JACK_O_LANTERN,
                color = shapePoint.color,
            )
        }

    /**
     * Interpolates [markers] along the geodesic path between Jack-o'-lantern (`0.0`) and Tree
     * (`1.0`) at the clamped [fraction].
     */
    fun interpolate(markers: List<MarkerData>, fraction: Double): List<MarkerData> {
        if (markers.isEmpty()) return emptyList()
        val clamped = fraction.coerceIn(0.0, 1.0)
        val label = if (clamped > 0.5) LABEL_TREE else LABEL_JACK_O_LANTERN

        return markers.mapIndexed { index, marker ->
            if (index >= locationPairs.size) {
                marker
            } else {
                val (startPoint, endPoint) = locationPairs[index]
                val (startColor, endColor) = colorPairs[index]
                val position = startPoint.withSphericalLinearInterpolation(endPoint, clamped)
                val color = startColor + (endColor - startColor) * clamped
                marker.copy(
                    latitude = position.latitude,
                    longitude = position.longitude,
                    label = label,
                    color = color.toFloat(),
                )
            }
        }
    }
}

private operator fun LatLng.plus(other: ShapePoint): LatLng = LatLng(
    other.latOffset + latitude,
    other.lonOffset + longitude,
)
