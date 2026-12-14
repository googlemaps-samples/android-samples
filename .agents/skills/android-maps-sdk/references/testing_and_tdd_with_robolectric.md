# Test-Driven Development (TDD) & Android Maps Testing Toolkit

This guide details the testing philosophy, Test-Driven Development (TDD) workflow, and verified integration recipes using the [**Android Maps Testing Toolkit (`android-maps-testing`)**](https://github.com/googlemaps/android-maps-testing) for fast, headless JVM testing, deterministic offline golden screenshot tests, and multimodal AI visual testing.

---

## 1. Core Software Development Tenets: Test All Code

1. **Every Feature Requires Tests**: No code should be shipped or accepted without accompanying unit and integration tests verifying its correctness.
2. **Adopt Test-Driven Development (TDD)**:
   - **Red**: Write a failing test first that specifies the expected behavior, constraints, and edge cases.
   - **Green**: Write the minimal, cleanest production code required to satisfy the test.
   - **Refactor**: Clean up the implementation, improve modularity, and eliminate duplication while keeping all tests passing.
3. **Solid Coverage on Every Function**: Test nominal flows, boundary conditions (empty collections, invalid coordinates, network timeouts, null state, orientation changes), and error paths.

---

## 2. Requirements &rarr; Critical User Journeys (CUJs) &rarr; Implementation Tests

```mermaid
flowchart LR
    Req["1. Requirements\n(User Needs & Invariants)"] --> CUJ["2. Critical User Journeys (CUJs)\n(User Action -> Expected Map State)"]
    CUJ --> Tests["3. Implementation Tests\n(Fast JVM Robolectric Tests)"]
    Tests --> Code["4. Modular Production Code\n(Passes All Tests)"]
```

1. **Solicit Requirements**: Clarify map entities, camera interactions, dark mode/edge-to-edge layout, and error states.
2. **Formalize CUJs**: Translate requirements into falsifiable journeys (e.g., *CUJ-1: Map initializes centered on San Francisco @ zoom 12; CUJ-2: Store locations render with titles and snippets; CUJ-3: Tapping a marker opens its info window and centers the camera*).
3. **Build Tests First (TDD)**: Implement host-side tests for each CUJ using `android-maps-testing` before writing production UI.

---

## 3. Headless JVM Unit Testing (`maps-testing-robolectric`)

The [`googlemaps/android-maps-testing`](https://github.com/googlemaps/android-maps-testing) library provides high-fidelity Robolectric shadows for the Google Maps SDK (and `maps-testing-robolectric-maps3d` for the Maps 3D SDK) without Google Play Services or OpenGL hardware.

### Setup
In `build.gradle.kts`:
```kotlin
dependencies {
    testImplementation("com.google.maps.android:maps-testing-robolectric:1.0.0-rc03")
    testImplementation("org.robolectric:robolectric:4.18.1")
    // Optional if using Google Truth domain subjects instead of Kotlin Power-Assert:
    testImplementation("com.google.truth:truth:1.4.5")
    testImplementation("androidx.test:core:1.6.1")
    testImplementation("androidx.test.ext:junit:1.3.0")
}
```

### Runner Configuration (`MapsRobolectricTestRunner`)
Annotate every Maps Robolectric test class with `MapsRobolectricTestRunner`:
```kotlin
@RunWith(MapsRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34])
class MyMapTest
```

> [!NOTE]
> `MapsRobolectricTestRunner` automatically registers all Google Maps shadows—do **not** manually list `@Config(shadows = [...])` or use the deprecated `@EnableMapsShadows` annotation. If a test must use `@RunWith(AndroidJUnit4::class)`, either switch it to `MapsRobolectricTestRunner` or list shadows explicitly in `@Config`.

---

## 4. TDD Recipes with `maps-testing-robolectric`

### Recipe 1: 1-Liner KTX Harness (`withTestMap`) & Unified Google Truth (`assertThat(map)`)
```kotlin
@RunWith(MapsRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34])
class MapDemoTest {

    @Test
    fun `CUJ-1 and CUJ-2 camera, markers, polygons, and click interaction`() =
        withTestMap(width = 200, height = 200) {
            val boulder = LatLng(40.0150, -105.2705)
            moveCamera(CameraUpdateFactory.newLatLngZoom(boulder, 14f))

            addMarker(
                MarkerOptions()
                    .position(boulder)
                    .title("Boulder, CO")
                    .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_AZURE))
            )

            val northBoulderPark = LatLng(40.0185, -105.2705)
            addPolygon(
                PolygonOptions()
                    .add(
                        LatLng(40.0100, -105.2800),
                        LatLng(40.0100, -105.2600),
                        LatLng(40.0200, -105.2600),
                        LatLng(40.0200, -105.2800),
                    )
                    .fillColor(Color.GREEN)
                    .strokeColor(Color.DKGRAY)
                    .strokeWidth(2f)
            )

            // Simulate tapping the marker by title (opens InfoWindow by default)
            clickMarker("Boulder, CO")

            // Assert geodesic camera position, active InfoWindow, and rendered canvas pixel
            assertThat(this)
                .isCenteredOn(boulder, tolerance = 5.meters)
                .hasZoom(14f)
                .hasActiveInfoWindowWithTitle("Boulder, CO")
                .hasPixelColorAt(northBoulderPark, Color.GREEN)
        }
}
```

### Recipe 2: Testing a Production `MapController` (`createTestMap`)
```kotlin
@RunWith(MapsRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34])
class StoreMapControllerTest {

    private lateinit var googleMap: GoogleMap
    private val selectedStores = mutableListOf<Store>()
    private lateinit var controller: StoreMapController

    private val flagshipStore = Store(
        id = "store_sf",
        name = "Downtown Store",
        location = LatLng(37.7749, -122.4194),
    )

    @Before
    fun setUp() {
        googleMap = createTestMap(width = 200, height = 200)
        controller = StoreMapController(
            map = googleMap,
            onStoreSelected = { selectedStores.add(it) },
        )
    }

    @Test
    fun `CUJ-2 displays stores as markers with metadata and tags`() {
        controller.renderStores(listOf(flagshipStore))

        assertThat(googleMap).hasMarkerCount(1)
        assertThat(googleMap)
            .hasMarkerWithTitle("Downtown Store")
            .isAt(flagshipStore.location, tolerance = 1.meters)
            .hasTag(flagshipStore)
    }

    @Test
    fun `CUJ-3 clicking store marker notifies listener and opens info window`() {
        controller.renderStores(listOf(flagshipStore))

        googleMap.clickMarker("Downtown Store")

        assertThat(selectedStores).containsExactly(flagshipStore)
        assertThat(googleMap).hasActiveInfoWindowWithTitle("Downtown Store")
    }
}
```

### Recipe 3: Kotlin Power-Assert Style (Zero Google Truth Dependency)
Import `assertMap`, `assertMarker`, `assertGeo`, `distanceTo`, and `meters` from `com.google.maps.android.robolectric.powerassert`:
```kotlin
@Test
fun `camera and marker assertions with Kotlin Power-Assert`() = withTestMap {
    val target = LatLng(37.7749, -122.4194)
    moveCamera(CameraUpdateFactory.newLatLngZoom(target, 14f))

    val marker = addMarker(
        MarkerOptions().position(target).title("Downtown Store").snippet("Open")
    )!!.apply { showInfoWindow() }

    assertMap(
        (cameraTarget distanceTo target) <= 5.meters &&
            cameraZoom == 14f &&
            target in visibleBounds &&
            markers.size == 1 &&
            isInfoWindowShownFor("Downtown Store")
    )

    marker.assertMarker(
        (marker.position distanceTo target) <= 1.meters &&
            marker.title == "Downtown Store" &&
            marker.isInfoWindowShown
    )
}
```

### Recipe 4: Activity & Compose View Hierarchy Lookup (`findMapView` / `requireMapView`)
When testing an `Activity` or Jetpack Compose host, retrieve the `MapView` directly from the view hierarchy without reflection:
```kotlin
val activity = Robolectric.buildActivity(MapActivity::class.java).setup().get()
val mapView = activity.requireMapView()
```

---

## 5. Deterministic Offline Golden Screenshot Testing (`maps-testing-golden`)

Live map tiles flake due to network latency, cartography updates, and API quotas. The `maps-testing-golden` module sets `MAP_TYPE_NONE` and injects deterministic synthetic tiles (`GoldenTileProvider`).

### Setup
```kotlin
dependencies {
    testImplementation("com.google.maps.android:maps-testing-golden:1.0.0-rc03")
    testImplementation("com.google.maps.android:maps-testing-robolectric:1.0.0-rc03")
    androidTestImplementation("com.google.maps.android:maps-testing-golden:1.0.0-rc03")
}
```

### Synthetic Tile Strategies
- `GoldenTileStrategy.CoordinateGrid`: Grid lines with tile boundaries and `(z, x, y)` labels.
- `GoldenTileStrategy.SolidColorHash`: Deterministic pastel solid color per `(x, y, zoom)` tile.
- `GoldenTileStrategy.Checkerboard`: High-contrast alternating checkerboard tiles.

### Golden Comparison & Baseline Recording (`-Dmaps.golden.record=true`)
`googleMap.awaitMapLoaded()` and `googleMap.captureSnapshot()` automatically idle Robolectric's main looper, so they run directly inside `runTest`:
```kotlin
@RunWith(MapsRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34])
class StoreMapGoldenTest {

    @Test
    fun `overlay rendering matches recorded golden baseline`() = runTest {
        val googleMap = createTestMap(width = 200, height = 200)
        googleMap.enableGoldenTesting(strategy = GoldenTileStrategy.SolidColorHash())

        val center = LatLng(37.7749, -122.4194)
        googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(center, 10f))
        googleMap.addCircle(
            CircleOptions()
                .center(center)
                .radius(5000.0)
                .fillColor(Color.RED)
                .strokeWidth(0f)
        )

        val actual = googleMap.captureSnapshot()
        val goldenFile = File("src/test/resources/goldens/store_map_baseline.png")

        // Pass -Dmaps.golden.record=true to record/update baseline PNGs.
        // On regression, <name>_actual.png and <name>_diff.png (red diff) are written automatically.
        GoldenImageDiff.assertMatches(
            goldenFile = goldenFile,
            actual = actual,
            maxDiffPercentage = 0.0,
        )
    }
}
```

### Jetpack Compose Golden Integration (`rememberGoldenTileProvider`)
```kotlin
val goldenTileProvider = rememberGoldenTileProvider(GoldenTileStrategy.CoordinateGrid())
GoogleMap(
    properties = MapProperties(mapType = MapType.NONE)
) {
    TileOverlay(tileProvider = goldenTileProvider, fadeIn = false, zIndex = -1000f)
    Marker(state = rememberUpdatedMarkerState(position = targetLocation))
}
```

---

## 6. Multimodal AI Visual Testing & Hybrid Fallback (`maps-testing-visual`)

For connected-device instrumentation tests where rigid pixel comparisons are brittle (GPU antialiasing, dynamic cartography, or semantic UI checks), subclass `BaseVisualTest`:

### Setup
```kotlin
dependencies {
    androidTestImplementation("com.google.maps.android:maps-testing-visual:1.0.0-rc03")
}
```

Provide `GEMINI_API_KEY` via `secrets.properties`, instrumentation arguments, or environment variable when recording or evaluating semantic fallbacks:
```bash
export GEMINI_API_KEY="AIzaSy...YOUR_KEY"
```

### Hybrid Golden Fallback Workflow (`verifyScreenshotWithGoldenFallback`)

```mermaid
flowchart TD
    Capture["1. Capture Map Screenshot"] --> Diff["2. Fast Local Pixel Diff (against src/androidTest/assets/goldens/)"]
    Diff -->|Matches| Pass["Test PASSED (Zero Network / Zero Quota)"]
    Diff -->|Diverges or Missing| AI["3. Gemini Vision Semantic Evaluation"]
    AI -->|Valid Semantic Change| Approve["Test PASSED (Existing Golden Preserved; Flag for Manual Review)"]
    AI -->|Visual Regression Detected| Fail["Test FAILED (Regression Reported)"]
```

> [!NOTE]
> Existing diverged baselines are **never** silently overwritten on AI approval—`BaseVisualTest` logs a warning and preserves the committed golden so a misjudged visual regression cannot overwrite ground truth.

```kotlin
@RunWith(AndroidJUnit4::class)
class VisualMapSampleTest : BaseVisualTest() {

    @Test
    fun verifyStoreLocatorMapRendering() = runBlocking {
        val intent = Intent(context, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        }
        context.startActivity(intent)

        uiDevice.wait(Until.hasObject(By.pkg(context.packageName).depth(0)), 10_000)
        waitForMapRendering(timeoutSeconds = 5)

        val screenshotBitmap = captureScreenshot("store_locator_screenshot.png")
        val prompt = """
            Verify the following criteria on this Android Google Maps screenshot:
            1. A real, populated map is rendered with visible streets, terrain, or water features.
            2. REJECT IMMEDIATELY if the map area is a blank solid beige or grey canvas with only a Google watermark.
            3. Expected store location markers are visibly rendered on the map surface.
            4. UI controls and headers render cleanly without overlapping or crash dialogs.
            Reply "PASSED" only if all criteria are met.
        """.trimIndent()

        // Checks src/androidTest/assets/goldens/store_locator_initial_state.png first;
        // falls back to Gemini Vision only if missing or beyond tolerancePercent.
        verifyScreenshotWithGoldenFallback(
            testName = "store_locator_initial_state",
            screenshotBitmap = screenshotBitmap,
            prompt = prompt,
        )
    }
}
```

---

## 7. Visual Verification Rigor: Detecting Blank Map & Tile Regressions

> [!CAUTION]
> **The "Empty Watermark" Failure Mode**:
> When the Google Maps SDK encounters an API key authorization failure (unauthorized package name, mismatched SHA-1, or quota exhaustion), it **does not crash**. Instead, it renders an **empty beige or grey canvas with only the Google logo watermark**.
> View hierarchy checks (`uiautomator dump`, `findViewById`) will **falsely pass** because UI widgets still exist.

To prevent false positives:
1. **Explicit Non-Blank Canvas Invariant**: Live visual tests must confirm visible roads, labels, water, or terrain (rejecting >90% uniform canvas with only a watermark). Offline golden tests use synthetic tiles so an uninitialized map triggers >80% pixel divergence.
2. **Visual Entity Presence**: Verify markers, polylines, and info windows appear on the rendered map canvas—not just in ViewModel memory.
3. **CI Emulator Tip**: On older Google Play Services emulators, include `<uses-library android:name="org.apache.http.legacy" android:required="false" />` inside `<application>` and avoid workstation-specific SHA-1 locks on your CI `MAPS_API_KEY`.

---

## 8. Summary of Testing Capabilities Matrix

| Capability | `maps-testing-robolectric` | `maps-testing-golden` | `maps-testing-visual` |
| :--- | :---: | :---: | :---: |
| **Primary Goal** | Fast Behavioral / Functional Unit Tests | Deterministic Pixel Regression | Semantic UI / Resilient Visual QA |
| **Execution Environment** | Headless Local JVM | Local JVM & Android Device | Android Device / Emulator |
| **Network & Quota Required** | ❌ None | ❌ None (Synthetic Tiles) | ⚠️ Only on Gemini fallback |
| **Catches Blank Map Failures** | ⚠️ In-memory / canvas pixels | ✅ Strict Pixel Diff (>80% failure) | ✅ Multimodal Semantic Rejection |
| **Camera & Viewport Testing** | ✅ Full Simulation | ✅ Synthetic Raster | ✅ Full Visual Inspection |
| **Marker & Shape Interactions** | ✅ `clickMarker`, Drags, Info Windows | ⚠️ Indirect | ✅ UiAutomator AI Actions |
| **Assertions** | ✅ Truth `assertThat(map)` & Power-Assert | ✅ `GoldenImageDiff.assertMatches` | ✅ Hybrid Pixel Diff + Gemini |
| **Jetpack Compose Integration** | ✅ `findMapView` / `requireMapView` | ✅ `rememberGoldenTileProvider` | ✅ Supported |
