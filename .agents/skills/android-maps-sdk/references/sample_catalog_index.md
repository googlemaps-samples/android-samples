# Google Maps Android Sample Catalog Index

This document provides a complete mapping of the production samples and documentation snippet modules in this repository. Ground your recommendations and implementations in these verified sample architectures.

---

## 1. ApiDemos Samples Index

Located in:
- Common Catalog UI: `:ApiDemos:common-ui` (`ApiDemos/project/common-ui/src/main/java/com/example/common_ui/catalog/`)
- Java View Implementations: `:ApiDemos:java-app` (`ApiDemos/project/java-app/src/main/java/com/example/mapdemo/`)
- Kotlin View Implementations: `:ApiDemos:kotlin-app` (`ApiDemos/project/kotlin-app/src/main/java/com/example/kotlindemos/`)
- Reviewer Module: `:ApiDemos:reviewer` (`ApiDemos/project/reviewer/src/main/java/com/example/reviewer/`)

| Sample ID | Title | Key API Calls | Java Activity | Kotlin Activity |
| :--- | :--- | :--- | :--- | :--- |
| `advanced_markers` | Advanced Markers | `AdvancedMarkerOptions`, `PinConfig`, `CollisionBehavior`, custom `View` icons | `AdvancedMarkersDemoActivity.java` | `AdvancedMarkersDemoActivity.kt` |
| `background_color` | Background Color (XML) | `map:backgroundColor` custom map canvas background color | `BackgroundColorCustomizationDemoActivity.java` | `BackgroundColorCustomizationDemoActivity.kt` |
| `background_color_programmatic` | Background Color (Programmatic) | `GoogleMapOptions.backgroundColor()` | `BackgroundColorCustomizationProgrammaticDemoActivity.java` | `BackgroundColorCustomizationProgrammaticDemoActivity.kt` |
| `basic_map` | Basic Map | `SupportMapFragment`, `getMapAsync()`, `awaitMap()`, `addMarker()` | `BasicMapDemoActivity.java` | `BasicMapDemoActivity.kt` |
| `camera_clamping` | Camera Clamping | `setLatLngBoundsForCameraTarget()`, `setMinZoomPreference()`, `setMaxZoomPreference()` | `CameraClampingDemoActivity.java` | `CameraClampingDemoActivity.kt` |
| `camera_demo` | Camera Controls | `animateCamera()`, `moveCamera()`, `CameraUpdateFactory`, `stopAnimation()` | `CameraDemoActivity.java` | `CameraDemoActivity.kt` |
| `circle_demo` | Circle Overlays | `addCircle()`, `CircleOptions`, `fillColor()`, `strokeColor()`, `radius()` | `CircleDemoActivity.java` | `CircleDemoActivity.kt` |
| `cloud_based_styling` | Cloud-Based Map Styling | `GoogleMapOptions.mapId()`, cloud-configured Map IDs | `CloudBasedMapStylingDemoActivity.java` | `CloudBasedMapStylingDemoActivity.kt` |
| `data_driven_boundaries` | Data-Driven Boundaries | `getFeatureLayer()`, `FeatureType.ADMINISTRATIVE_AREA_LEVEL_1`, `FeatureLayer.setFeatureStyle()` | `DataDrivenBoundariesActivity.java` | `DataDrivenBoundariesActivity.kt` |
| `data_driven_dataset` | Data-Driven Dataset Styling | `getDatasetFeatureLayer()`, `DatasetFeature`, `FeatureStyle` | `DataDrivenDatasetStylingActivity.java` | `DataDrivenDatasetStylingActivity.kt` |
| `events_demo` | Map & Gesture Events | `setOnMapClickListener()`, `setOnMapLongClickListener()`, `setOnCameraMoveListener()` | `EventsDemoActivity.java` | `EventsDemoActivity.kt` |
| `ground_overlay` | Ground Overlays | `addGroundOverlay()`, `GroundOverlayOptions`, `image()`, `position()` | `GroundOverlayDemoActivity.java` | `GroundOverlayDemoActivity.kt` |
| `indoor_demo` | Indoor Maps | `setIndoorEnabled()`, `getFocusedBuilding()`, `OnIndoorStateChangeListener` | `IndoorDemoActivity.java` | `IndoorDemoActivity.kt` |
| `layers_demo` | Map Layers & Types | `setMapType()`, `setTrafficEnabled()`, `setBuildingsEnabled()`, `setMyLocationEnabled()` | `LayersDemoActivity.java` | `LayersDemoActivity.kt` |
| `lite_demo` | Lite Mode Map | `GoogleMapOptions.liteMode(true)`, `MapView`, snapshot interaction | `LiteDemoActivity.java` | `LiteDemoActivity.kt` |
| `lite_list_demo` | Lite Maps in List | `RecyclerView`, `MapView` recycled in ViewHolders, `setMapLocation()` | `LiteListDemoActivity.java` | `LiteListDemoActivity.kt` |
| `location_source_demo` | Custom Location Source | `setLocationSource()`, `LocationSource.OnLocationChangedListener` | `LocationSourceDemoActivity.java` | `LocationSourceDemoActivity.kt` |
| `map_color_scheme` | Map Color Scheme (Dark Mode) | `setMapColorScheme()`, `MapColorScheme.FOLLOW_SYSTEM`, `DARK`, `LIGHT` | `MapColorSchemeActivity.java` | `MapColorSchemeActivity.kt` |
| `map_in_pager` | Map in ViewPager | `SupportMapFragment` inside a swipeable pager container | `MapInPagerDemoActivity.java` | `MapInPagerDemoActivity.kt` |
| `marker_close_on_click` | Marker Click Behavior | `setOnMarkerClickListener()`, consuming click events, popup handling | `MarkerCloseInfoWindowOnRetapDemoActivity.java` | `MarkerCloseInfoWindowOnRetapDemoActivity.kt` |
| `marker_demo` | Markers & Info Windows | `MarkerOptions`, `icon(BitmapDescriptor)`, `anchor()`, `draggable()`, `InfoWindowAdapter` | `MarkerDemoActivity.java` | `MarkerDemoActivity.kt` |
| `multi_map` | Multi-Map Viewport | Multiple `SupportMapFragment` instances in a single Activity | `MultiMapDemoActivity.java` | `MultiMapDemoActivity.kt` |
| `my_location` | Device Location Layer | `setMyLocationEnabled()`, location runtime permissions, `MyLocationButton` | `MyLocationDemoActivity.java` | `MyLocationDemoActivity.kt` |
| `options_demo` | XML Map Options | `GoogleMapOptions` XML attributes (`map:cameraTargetLat`, `map:uiZoomControls`, etc.) | `OptionsDemoActivity.java` | `OptionsDemoActivity.kt` |
| `polygon_demo` | Polygon Shapes | `addPolygon()`, `PolygonOptions`, `strokeJointType()`, `strokePattern()` | `PolygonDemoActivity.java` | `PolygonDemoActivity.kt` |
| `polyline_demo` | Polyline Paths | `addPolyline()`, `PolylineOptions`, `startCap()`, `endCap()`, `jointType()` | `PolylineDemoActivity.java` | `PolylineDemoActivity.kt` |
| `programmatic` | Programmatic Map Creation | Creating `SupportMapFragment.newInstance(GoogleMapOptions)` via FragmentTransaction | `ProgrammaticDemoActivity.java` | `ProgrammaticDemoActivity.kt` |
| `raw_mapview` | Raw MapView Lifecycle | `MapView`, forwarding `onCreate()`, `onStart()`, `onResume()`, `onPause()`, `onDestroy()` | `RawMapViewDemoActivity.java` | `RawMapViewDemoActivity.kt` |
| `retain_map` | Retained Map Fragment | Retaining map fragment across Activity configuration changes | `RetainMapDemoActivity.java` | `RetainMapDemoActivity.kt` |
| `save_state` | State Persistence | `onSaveInstanceState()`, restoring camera target and marker selections | `SaveStateDemoActivity.java` | `SaveStateDemoActivity.kt` |
| `snapshot_demo` | Map Snapshot & Bitmap | `snapshot(SnapshotReadyCallback)`, `awaitSnapshot()`, Bitmap post-processing | `SnapshotDemoActivity.java` | `SnapshotDemoActivity.kt` |
| `split_street_view_map` | Split Map & Street View | Coordinating `GoogleMap` marker position with `StreetViewPanorama` camera orientation | `SplitStreetViewPanoramaAndMapDemoActivity.java` | `SplitStreetViewPanoramaAndMapDemoActivity.kt` |
| `street_view_basic` | Street View Panorama | `SupportStreetViewPanoramaFragment`, `getStreetViewPanoramaAsync()`, `setPosition()` | `StreetViewPanoramaBasicDemoActivity.java` | `StreetViewPanoramaBasicDemoActivity.kt` |
| `street_view_events` | Street View Events | `OnStreetViewPanoramaChangeListener`, `OnStreetViewPanoramaCameraChangeListener` | `StreetViewPanoramaEventsDemoActivity.java` | `StreetViewPanoramaEventsDemoActivity.kt` |
| `street_view_navigation` | Street View Navigation | `StreetViewPanoramaLink`, panning, navigating between connected panoramas | `StreetViewPanoramaNavigationDemoActivity.java` | `StreetViewPanoramaNavigationDemoActivity.kt` |
| `street_view_options` | Street View Options | `StreetViewPanoramaOptions`, street names enabled, user navigation enabled | `StreetViewPanoramaOptionsDemoActivity.java` | `StreetViewPanoramaOptionsDemoActivity.kt` |
| `street_view_view` | Raw StreetViewPanoramaView | `StreetViewPanoramaView` lifecycle forwarding and view embedding | `StreetViewPanoramaViewDemoActivity.java` | `StreetViewPanoramaViewDemoActivity.kt` |
| `styled_map` | JSON Styled Map | `MapStyleOptions.loadRawResourceStyle()`, custom JSON styling | `StyledMapDemoActivity.java` | `StyledMapDemoActivity.kt` |
| `tags_demo` | Object Tag Metadata | `Marker.setTag()`, `Polyline.setTag()`, `Polygon.setTag()`, click telemetry | `TagsDemoActivity.java` | `TagsDemoActivity.kt` |
| `tile_coordinate` | Custom Coordinate Tiles | Custom `TileProvider`, drawing grid and tile coordinate bitmaps dynamically | `TileCoordinateDemoActivity.java` | `TileCoordinateDemoActivity.kt` |
| `tile_overlay` | Tile Overlays | `addTileOverlay()`, `TileOverlayOptions`, `UrlTileProvider`, tile caching | `TileOverlayDemoActivity.java` | `TileOverlayDemoActivity.kt` |
| `ui_settings` | UI Settings & Gestures | `UiSettings` controls (zoom buttons, compass, scroll/tilt/rotate/zoom gestures) | `UiSettingsDemoActivity.java` | `UiSettingsDemoActivity.kt` |
| `visible_region` | Visible Region Telemetry | `Projection.getVisibleRegion()`, `LatLngBounds`, `farLeft`, `nearRight`, Camera actions | `VisibleRegionDemoActivity.java` | `VisibleRegionDemoActivity.kt` |

---

## 2. Documentation Snippets Index

Located across the `:snippets` subprojects:
- `:snippets:app` — Core Maps SDK Java snippets
- `:snippets:app-ktx` — Core Maps SDK Kotlin + KTX snippets
- `:snippets:app-utils` & `:snippets:app-utils-ktx` — Maps Android Utility Library Java/Kotlin snippets
- `:snippets:app-compose` — Jetpack Compose Maps snippets
- `:snippets:app-places-ktx` — Places SDK Kotlin snippets

For the authoritative, up-to-date list of all documentation snippets and their exact region tags, consult [`snippets/CATALOG.md`](../../../../snippets/CATALOG.md).
