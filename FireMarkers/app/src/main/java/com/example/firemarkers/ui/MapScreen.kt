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
package com.example.firemarkers.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddLocation
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.firemarkers.data.ShapeMorphInterpolator
import com.example.firemarkers.model.MarkerData
import com.example.firemarkers.viewmodel.MarkersViewModel
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.GoogleMapComposable
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.rememberCameraPositionState
import com.google.maps.android.compose.rememberUpdatedMarkerState
import kotlinx.coroutines.flow.collectLatest

/**
 * Main screen displaying the synchronized Google Map and controller/agent toolbar actions.
 *
 * @param modifier Modifier applied to the root layout.
 * @param viewModel State holder driving synchronized marker coordinates and animation controls.
 * @param mapProperties Properties passed directly to the underlying [GoogleMap].
 * @param mapTestTag Compose test tag applied to the [GoogleMap] node.
 * @param overlayContent Additional map overlays composed inside [GoogleMap].
 */
@Composable
fun MapScreen(
    modifier: Modifier = Modifier,
    viewModel: MarkersViewModel = hiltViewModel(),
    mapProperties: MapProperties = MapProperties(),
    mapTestTag: String = "google_map",
    overlayContent:
    @Composable @GoogleMapComposable
    () -> Unit = {},
) {
    val markers by viewModel.markers.collectAsState()
    val animationRunning by viewModel.animationRunning.collectAsState()
    val hasMarkers by viewModel.hasMarkers.collectAsState()
    val isController by viewModel.isController.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.errorEvents.collectLatest { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    MapScreenContent(
        markers = markers,
        animationRunning = animationRunning,
        hasMarkers = hasMarkers,
        isController = isController,
        snackbarHostState = snackbarHostState,
        onToggleAnimation = viewModel::toggleAnimation,
        onSeedDatabase = viewModel::seedDatabase,
        onClearMarkers = viewModel::clearMarkers,
        onTakeControl = viewModel::takeControl,
        modifier = modifier,
        mapProperties = mapProperties,
        mapTestTag = mapTestTag,
        overlayContent = overlayContent,
    )
}

/**
 * Stateless presentation component for [MapScreen], exposing [mapProperties], [mapTestTag], and
 * [overlayContent] seams for deterministic Robolectric and golden screenshot testing.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapScreenContent(
    markers: List<MarkerData>,
    animationRunning: Boolean,
    hasMarkers: Boolean,
    isController: Boolean,
    snackbarHostState: SnackbarHostState,
    onToggleAnimation: () -> Unit,
    onSeedDatabase: () -> Unit,
    onClearMarkers: () -> Unit,
    onTakeControl: () -> Unit,
    modifier: Modifier = Modifier,
    mapProperties: MapProperties = MapProperties(),
    mapTestTag: String = "google_map",
    overlayContent:
    @Composable @GoogleMapComposable
    () -> Unit = {},
) {
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(ShapeMorphInterpolator.BOULDER_LAT_LNG, 10f)
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("FireMarkers", fontSize = 20.sp) },
                actions = {
                    if (isController) {
                        Text("🎄")
                        IconButton(onClick = onToggleAnimation, enabled = hasMarkers) {
                            Icon(
                                imageVector = if (animationRunning) Icons.Default.Stop else Icons.Default.PlayArrow,
                                contentDescription = "Animate Shape",
                            )
                        }
                        IconButton(onClick = onSeedDatabase) {
                            Icon(imageVector = Icons.Default.AddLocation, contentDescription = "Seed Database")
                        }
                        IconButton(onClick = onClearMarkers) {
                            Icon(imageVector = Icons.Default.Delete, contentDescription = "Clear Markers")
                        }
                    } else {
                        IconButton(onClick = onTakeControl) {
                            Text("🎃")
                        }
                    }
                },
            )
        },
        modifier = modifier,
    ) { innerPadding ->
        GoogleMap(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .testTag(mapTestTag),
            cameraPositionState = cameraPositionState,
            properties = mapProperties,
        ) {
            overlayContent()
            markers.forEach { markerData ->
                key(markerData.id) {
                    val markerState = rememberUpdatedMarkerState(
                        position = LatLng(markerData.latitude, markerData.longitude),
                    )
                    Marker(
                        state = markerState,
                        title = markerData.label,
                        icon = BitmapDescriptorFactory.defaultMarker(markerData.color),
                    )
                }
            }
        }
    }
}
