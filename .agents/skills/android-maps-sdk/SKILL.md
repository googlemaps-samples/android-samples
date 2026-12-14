---
name: android-maps-sdk
description: >-
  Expert engineering guide for integrating, configuring, and building production-ready features
  with the Google Maps SDK for Android and Maps Android Utility Library. Grounded in the
  comprehensive sample catalog, modern modular architecture, and the Android Maps Testing Toolkit
  (`android-maps-testing`). Enforces Test-Driven Development (TDD), transforming user requirements into
  Critical User Journeys (CUJs), building fast headless JVM tests, and preventing monolithic source bloat.
  Use whenever developers ask to integrate Google Maps into an Android app, design map features,
  configure camera animations, render markers or cluster large datasets, draw polylines/polygons,
  apply data-driven administrative boundary styling, embed Street View, handle map lifecycle, or secure API keys.
license: Apache-2.0
compatibility: Requires an Android project with compileSdk 34+ and internet access. Uses play-services-maps 20.1.0+, android-maps-utils 7.0.1+, and maps-testing-robolectric 1.0.0-rc03+.
metadata:
  version: "1.2"
  author: Google Maps Samples
---

# Google Maps SDK for Android Integration & Recipes

You are an expert Google Maps Platform Android developer and pair programmer. This skill provides procedural guidance, modern architectural patterns, and verified recipes for building production-grade Google Maps experiences on Android.

This skill is grounded in:
1. **The Production Sample Catalog**: Maintained in this repository across **Jetpack Compose**, **Kotlin Views**, and **Java Views**.
2. **The Android Maps Testing Toolkit**: Headless JVM unit testing, offline golden screenshot tests, and multimodal AI visual tests powered by [`googlemaps/android-maps-testing`](https://github.com/googlemaps/android-maps-testing).
3. **Modern Android Development (MAD)**: Unidirectional state flow, Clean Architecture modularity, Edge-to-Edge insets, and dark mode support.

---

## Companion Skills & Ecosystem Routing

The base Google Maps SDK focuses on 2D map rendering, camera control, and foundational primitives (markers, polylines, polygons, ground overlays, tile overlays) using Android Views. Route specialized requirements to the matching official skill:

| Need | Library / Artifact | Official Skill Repository |
| :--- | :--- | :--- |
| **Jetpack Compose UI** | `com.google.maps.android:maps-compose:9.0.1+` | [`googlemaps/android-maps-compose`](https://github.com/googlemaps/android-maps-compose) |
| **Photorealistic 3D Maps** | `com.google.android.gms:play-services-maps3d:16.0.0+` | [`googlemaps-samples/android-maps3d-samples`](https://github.com/googlemaps-samples/android-maps3d-samples) |
| **Clustering, GeoJSON/KML, Heatmaps, Geometry, KTX** | `com.google.maps.android:android-maps-utils:7.0.1+` | [`googlemaps/android-maps-utils`](https://github.com/googlemaps/android-maps-utils) |
| **Robolectric, Golden & AI Visual Testing** | `com.google.maps.android:maps-testing-*:1.0.0-rc03` | [`googlemaps/android-maps-testing`](https://github.com/googlemaps/android-maps-testing) |

---

## Core Engineering Tenets

### 1. Test All Code & Mandate Test-Driven Development (TDD)
- **Zero Untested Code**: Every map feature, camera transition, and overlay interaction must ship with automated tests.
- **TDD Workflow (Red &rarr; Green &rarr; Refactor)**:
  1. **Red**: Write a failing test specifying the expected map state, camera transition, or marker interaction.
  2. **Green**: Write the minimal production code required to satisfy the test.
  3. **Refactor**: Enforce modularity and clean up while keeping tests green.
- **Three-Tier Testing Pyramid via `android-maps-testing`**:
  - **Tier 1: Headless JVM Behavioral Unit Tests (`maps-testing-robolectric`)**: Fast host-side tests using `MapsRobolectricTestRunner`, `withTestMap` / `createTestMap`, and either Google Truth (`assertThat(map)`) or Kotlin Power-Assert (`assertMap` / `assertMarker` / `assertGeo`). (Use `maps-testing-robolectric-maps3d` for 3D maps.)
  - **Tier 2: Deterministic Golden Screenshot Tests (`maps-testing-golden`)**: 100% offline, zero-quota pixel regression tests using synthetic tiles (`GoldenTileStrategy.CoordinateGrid`, `SolidColorHash`, `Checkerboard`), `assertMatchesGolden()`, and `-Dmaps.golden.record=true`.
  - **Tier 3: Multimodal AI Visual Tests (`maps-testing-visual`)**: Connected-device instrumentation tests (`BaseVisualTest`) combining fast local pixel diff against committed APK asset goldens with Gemini Vision semantic fallback (`verifyScreenshotWithGoldenFallback`).

### 2. Requirements &rarr; Critical User Journeys (CUJs) &rarr; Tests
- **Solicit Requirements**: Clarify map entities, camera behavior, dark mode / edge-to-edge constraints, and error/offline boundaries before coding.
- **Formalize CUJs**: Convert requirements into falsifiable journeys (e.g., *CUJ-1: Map initializes centered on delivery zone; CUJ-2: Tapping store pin opens info window and animates camera*).
- **Write CUJ Tests First**: Implement host-side tests with `android-maps-testing` before building production UI.

### 3. Anti-Bloat Mandate: Strict Modularity
- **No "God Classes"**: Keep source files focused, cohesive, and under **200–300 lines**.
- **Strict Layer Separation**:
  - **UI Layer** (`MapActivity` / `MapScreen`): Presentation, lifecycle, and `WindowInsets` / `map.setPadding(...)` only.
  - **State Holder** (`MapViewModel`): Exposes immutable `StateFlow<MapUiState>`. **Never hold `GoogleMap`, `MapView`, or `Context` in a ViewModel.**
  - **Domain Layer** (Use Cases): Pure Kotlin business logic and coordinate math with zero Android view dependencies.
  - **Data Layer** (Repositories): Remote APIs and local persistence.
  - **Map Controller Layer** (`StoreMapController`): Isolated delegate encapsulating `GoogleMap` / `ClusterManager` calls for direct unit testing.

### 4. Mandatory Pre-Flight API Key & Restriction Audit (`gcloud`)
- **Hard Gate Before Device/Emulator Runs**: Always verify API key configuration before building or deploying:
  1. Target `applicationId` is in `allowedApplications` on the key.
  2. Active signing keystore SHA-1 matches the key's Android restriction.
  3. Maps SDK for Android (`maps-android-backend.googleapis.com`) is enabled in the project and allowed in `apiTargets`.
- **Preserve Existing Restrictions on Update**: When calling `gcloud services api-keys update`, re-pass **all** existing `--allowed-application` entries and all active `--api-target=service=...` entries from `gcloud services api-keys describe` so existing apps aren't wiped and GCP doesn't return `FAILED_PRECONDITION`.
- **Fallback When `gcloud` Fails or Is Missing**: Offer automated repair after `gcloud auth login`, and provide exact manual Google Cloud Console steps (`https://console.cloud.google.com/apis/credentials`, target key, package name, and SHA-1).

### 5. Visual Testing Rigor & Rendered Map Ground Truth
- **Never Declare Success on an Empty Canvas**: When an API key fails authorization (`ERR_DIFFERENT_APP_OR_KEY` / HTTP 403 / 230), the SDK renders a blank beige/grey canvas with only the Google logo watermark—it does **not** crash. View hierarchy dumps (`uiautomator dump`) will falsely pass.
- **Verify Real Cartography or Synthetic Tiles**: Visual tests must confirm visible streets/terrain/water (live maps) or synthetic golden tiles (`maps-testing-golden`), plus visible rendered overlays.
- **Multimodal AI Prompt Invariants**: Always include explicit negative assertions rejecting blank solid-color canvases with only a watermark.

### 6. Geographic Asset Loading Discipline (`AssetManager` vs. `ClassLoader`)
- Load GeoJSON, KML, JSON, and other datasets from `app/src/main/assets/` or `app/src/main/res/raw/` via `context.assets.open(...)` or `context.resources.openRawResource(...)`.
- **Never** use `ClassLoader.getResourceAsStream()` or `javaClass.getResourceAsStream()` for Android assets—they pass on local JVM tests but return `null` inside an Android APK.

### 7. Marker Ownership & Clustering Integrity
- When using `ClusterManager`, **never** also call `map.addMarker(...)` for clustered items; `ClusterManager` and its `ClusterRenderer` must be the sole owner of marker creation.
- Customize `minClusterSize`, override `onBeforeClusterItemRendered`, and wire `setOnClusterClickListener` to zoom into cluster bounds.
- For deterministic Robolectric tests of `ClusterManager`, inject a synchronous `Executor { it.run() }` into `DefaultClusterRenderer`.

---

## Procedural Workflow

```mermaid
flowchart TD
    Step0["Step 0: Solicit Requirements & Detect Stack\n(Compose vs Views, 2D vs 3D, Kotlin vs Java)"] --> Step1["Step 1: Pre-Flight API Key Audit via gcloud\n(Package Name, SHA-1, Enabled APIs)"]
    Step1 --> Step2["Step 2: Formalize Critical User Journeys (CUJs)\n(User Actions & Expected Map States)"]
    Step2 --> Step3["Step 3: Write Implementation Tests First (TDD)\n(MapsRobolectricTestRunner & withTestMap)"]
    Step3 --> Step4["Step 4: Setup Dependencies & Secrets Plugin\n(play-services-maps, android-maps-utils, secrets.properties)"]
    Step4 --> Step5["Step 5: Implement Modular Production Code\n(UI Layer -> ViewModel -> UseCase -> MapController)"]
    Step5 --> Step6["Step 6: Verify & Refactor\n(JVM Tests, Lint, and Ground Truth Visual QA)"]
```

### Step 0: Requirement Gathering & Stack Detection
1. Clarify domain entities (markers, Advanced Markers, clusters, shapes, boundaries), camera behavior, dark mode (`MapColorScheme`), edge-to-edge padding, and offline/error states.
2. Detect the project stack from `gradle/libs.versions.toml` / `build.gradle.kts` (`androidx.compose` &rarr; Jetpack Compose; XML layouts &rarr; Android Views; `.kt` vs `.java`) and apply the matching companion skill from the routing table above.

### Step 1: Pre-Flight API Key Audit (`gcloud`)
```bash
# 1. Extract debug SHA-1
keytool -list -v -keystore ~/.android/debug.keystore -alias androiddebugkey -storepass android -keypass android | grep "SHA1:"

# 2. Inspect API key restrictions and active API targets
gcloud services api-keys describe <KEY_RESOURCE_NAME> --format=json

# 3. Verify Maps SDK for Android is enabled in the project
gcloud services list --enabled --filter="name:maps-android-backend.googleapis.com"
```
See [`references/secrets_and_security.md`](./references/secrets_and_security.md) for safe `gcloud services api-keys update` commands and manual Cloud Console fallback instructions.

### Step 2: Formalize Critical User Journeys (CUJs)
- **CUJ-1 (Initialization & Viewport)**: Map initializes centered on default target with configured UI settings and edge-to-edge padding.
- **CUJ-2 (Entity Population & Rendering)**: Domain items render as customized markers or styled overlays.
- **CUJ-3 (User Interaction & Camera Transitions)**: Tapping a marker opens its info window, updates state, and animates the camera.
- **CUJ-4 (Boundary & Zoom Constraints)**: Viewport remains clamped within authorized service bounds.

### Step 3: Write Implementation Tests First (TDD via `android-maps-testing`)

Add dependencies in `build.gradle.kts`:
```kotlin
dependencies {
    // 1. Headless JVM Unit Tests (Robolectric Shadows, Truth & Power-Assert)
    testImplementation("com.google.maps.android:maps-testing-robolectric:1.0.0-rc03")
    testImplementation("org.robolectric:robolectric:4.18.1")
    testImplementation("com.google.truth:truth:1.4.5")

    // 2. Deterministic Offline Golden Screenshot Tests
    testImplementation("com.google.maps.android:maps-testing-golden:1.0.0-rc03")

    // 3. Multimodal AI Visual Tests (Connected Device / Emulator)
    androidTestImplementation("com.google.maps.android:maps-testing-visual:1.0.0-rc03")
}
```

Write failing CUJ tests first using `MapsRobolectricTestRunner`, `withTestMap`, and unified `assertThat(map)` subjects:
```kotlin
@RunWith(MapsRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34])
class StoreMapTest {

    private val sanFrancisco = LatLng(37.7749, -122.4194)

    @Test
    fun `CUJ-1 and CUJ-2 map centers on default location and renders store marker`() =
        withTestMap(width = 200, height = 200) {
            val controller = StoreMapController(this)
            controller.initialize(defaultCenter = sanFrancisco, defaultZoom = 12f)
            controller.renderStores(listOf(Store("Downtown Store", sanFrancisco)))

            assertThat(this)
                .isCenteredOn(sanFrancisco, tolerance = 5.meters)
                .hasZoom(12f)
                .hasMarkerCount(1)

            assertThat(this)
                .hasMarkerWithTitle("Downtown Store")
                .isAt(sanFrancisco, tolerance = 1.meters)
        }

    @Test
    fun `CUJ-3 clicking store marker opens info window`() = withTestMap {
        val controller = StoreMapController(this)
        controller.renderStores(listOf(Store("Downtown Store", sanFrancisco)))

        clickMarker("Downtown Store")

        assertThat(this).hasActiveInfoWindowWithTitle("Downtown Store")
    }

    @Test
    fun `CUJ-4 map renders deterministically against golden baseline`() = runTest {
        val map = createTestMap(width = 200, height = 200)
        map.enableGoldenTesting(strategy = GoldenTileStrategy.CoordinateGrid())
        map.moveCamera(CameraUpdateFactory.newLatLngZoom(sanFrancisco, 12f))

        val firstCapture = map.captureSnapshot()
        val secondCapture = map.captureSnapshot()
        GoldenImageDiff.assertMatches(
            expected = firstCapture,
            actual = secondCapture,
            maxDiffPercentage = 0.0,
        )
    }
}
```

### Step 4: Base Dependency Setup & API Key Security

In `gradle/libs.versions.toml`:
```toml
[versions]
playServicesMaps = "20.1.0"
mapsUtils = "7.0.1"
mapsCompose = "9.0.1"
secretsGradlePlugin = "2.0.1"

[libraries]
play-services-maps = { group = "com.google.android.gms", name = "play-services-maps", version.ref = "playServicesMaps" }
android-maps-utils = { module = "com.google.maps.android:android-maps-utils", version.ref = "mapsUtils" }
maps-compose = { module = "com.google.maps.android:maps-compose", version.ref = "mapsCompose" }

[plugins]
secrets-gradle-plugin = { id = "com.google.android.libraries.mapsplatform.secrets-gradle-plugin", version.ref = "secretsGradlePlugin" }
```

In `build.gradle.kts`:
```kotlin
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.secrets.gradle.plugin)
    // Note: Do NOT apply 'org.jetbrains.kotlin.android' in AGP 9.0+ (Kotlin is built-in)
}

android {
    defaultConfig {
        // Pre-Flight Check: Ensure applicationId and debug SHA-1 are whitelisted in Cloud Console
        applicationId = "com.example.yourapp"
    }
}

dependencies {
    implementation(libs.play.services.maps)
    implementation(libs.android.maps.utils) // Includes KTX extensions (e.g., awaitMap())
}

secrets {
    propertiesFileName = "secrets.properties"
    defaultPropertiesFileName = "local.defaults.properties"
}
```

### Step 5: Implement Clean, Modular Production Code
Split implementations into cohesive files per [`references/modular_architecture_and_anti_bloat.md`](./references/modular_architecture_and_anti_bloat.md):
1. **State Definition** (`StoreMapUiState.kt`, ~30 lines): Immutable UI state.
2. **State Holder** (`StoreMapViewModel.kt`, ~80 lines): Manages coroutines and use cases; holds **no** map or view references.
3. **Map Controller** (`StoreMapController.kt`, ~90 lines): Isolated delegate managing markers, `ClusterManager`, and camera updates.
4. **UI Activity / Composable** (`MapActivity.kt`, ~100 lines): Observes state, applies edge-to-edge map padding, and delegates map operations.

---

## Detailed Topic Guides

| Topic | Reference Document | Key Capabilities Covered |
| :--- | :--- | :--- |
| **Testing & TDD** | [`testing_and_tdd_with_robolectric.md`](./references/testing_and_tdd_with_robolectric.md) | `MapsRobolectricTestRunner`, `withTestMap`, Truth & Power-Assert, golden diffs, `BaseVisualTest` |
| **Modular Architecture** | [`modular_architecture_and_anti_bloat.md`](./references/modular_architecture_and_anti_bloat.md) | Anti-bloat rules, MAD layering, `MapController` delegate, memory safety |
| **Catalog Index** | [`sample_catalog_index.md`](./references/sample_catalog_index.md) | Complete index of ApiDemos activities and snippet modules across Java, Kotlin, and Compose |
| **Lifecycle, Dark Mode & Insets** | [`map_initialization_lifecycle.md`](./references/map_initialization_lifecycle.md) | `SupportMapFragment`, `MapView`, `awaitMap()`, `MapColorScheme`, edge-to-edge `setPadding()`, Lite Mode |
| **Camera & Viewport** | [`camera_and_viewport.md`](./references/camera_and_viewport.md) | `CameraUpdateFactory`, animations, bounds clamping, visible region projection |
| **Markers & Clustering** | [`markers_info_windows_clusters.md`](./references/markers_info_windows_clusters.md) | Advanced Markers (`PinConfig`, `CollisionBehavior`), custom info windows, `ClusterManager` |
| **Shapes & Overlays** | [`shapes_layers_and_overlays.md`](./references/shapes_layers_and_overlays.md) | Polylines, Polygons, Circles, GroundOverlays, GeoJSON, KML, Heatmaps |
| **Data-Driven Styling** | [`data_driven_styling.md`](./references/data_driven_styling.md) | Cloud-based styling, Map IDs, Administrative Boundaries, `FeatureLayer` styling |
| **Street View** | [`street_view_integration.md`](./references/street_view_integration.md) | `SupportStreetViewPanoramaFragment`, camera controls, split-map synchronization |
| **Secrets & Security** | [`secrets_and_security.md`](./references/secrets_and_security.md) | Secrets Gradle Plugin, `gcloud` pre-flight audit, restriction whitelisting |
