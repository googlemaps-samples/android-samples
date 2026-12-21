# Map Initialization & Lifecycle Management

This guide covers map instantiation, lifecycle synchronization, and memory safety across Jetpack Compose, Kotlin Views, and Java Views.

---

## 1. Instantiation Strategies Compared

| Strategy | Best For | Lifecycle Handling | Configuration Changes |
| :--- | :--- | :--- | :--- |
| **`SupportMapFragment`** | Standard XML-based activities/fragments | **Automatic** (delegated to Fragment lifecycle) | Handled by Android FragmentManager |
| **`MapView`** | Custom view hierarchies, dialogs, lists, or custom composite views | **Manual** (must forward all lifecycle methods) | Must be preserved via `onSaveInstanceState` |
| **Compose `GoogleMap`** | Jetpack Compose applications | **Automatic** (bound to Composable lifecycle) | Preserved via `rememberCameraPositionState` |
| **Lite Mode `MapView`** | Lists (`RecyclerView`), cards, low-power devices | **Minimal** (read-only snapshot, no GL thread) | Rebindable per ViewHolder |

---

## 2. Kotlin Coroutine Map Initialization (`awaitMap()`)

In modern Kotlin Android apps, avoid nesting asynchronous callbacks inside `onCreate`. Use the suspending `awaitMap()` extension function provided by `android-maps-utils` (`com.google.maps.android.awaitMap`):

```kotlin
class BasicMapDemoActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.basic_map_demo)

        val mapFragment = supportFragmentManager
            .findFragmentById(R.id.map) as SupportMapFragment

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.CREATED) {
                val googleMap = mapFragment.awaitMap()
                onMapReady(googleMap)
            }
        }
    }

    private fun onMapReady(map: GoogleMap) {
        val sydney = LatLng(-34.0, 151.0)
        map.addMarker(MarkerOptions().position(sydney).title("Marker in Sydney"))
        map.moveCamera(CameraUpdateFactory.newLatLngZoom(sydney, 10f))
    }
}
```

---

## 3. Raw `MapView` Lifecycle Contract

When using `MapView` directly in an XML layout or programmatically, you **must** forward all lifecycle events. Failure to do so causes black viewports, unrendered tiles, or memory leaks:

```kotlin
class RawMapViewDemoActivity : AppCompatActivity() {

    private lateinit var mapView: MapView
    private var googleMap: GoogleMap? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.raw_mapview_demo)

        mapView = findViewById(R.id.map)
        mapView.onCreate(savedInstanceState)

        mapView.getMapAsync { map ->
            googleMap = map
            map.addMarker(MarkerOptions().position(LatLng(-34.0, 151.0)).title("Marker in Sydney"))
            map.moveCamera(CameraUpdateFactory.newLatLngZoom(LatLng(-34.0, 151.0), 10f))
        }
    }

    override fun onStart() {
        super.onStart()
        mapView.onStart()
    }

    override fun onResume() {
        super.onResume()
        mapView.onResume()
    }

    override fun onPause() {
        mapView.onPause()
        super.onPause()
    }

    override fun onStop() {
        mapView.onStop()
        super.onStop()
    }

    override fun onDestroy() {
        mapView.onDestroy()
        super.onDestroy()
    }

    override fun onLowMemory() {
        super.onLowMemory()
        mapView.onLowMemory()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        mapView.onSaveInstanceState(outState)
    }
}
```

### Clean Architecture: `MapViewLifecycleObserver`

To avoid polluting your Activity with boilerplate, wrap `MapView` lifecycle forwarding into a reusable `DefaultLifecycleObserver`:

```kotlin
class MapViewLifecycleObserver(
    private val mapView: MapView
) : DefaultLifecycleObserver {

    override fun onStart(owner: LifecycleOwner) = mapView.onStart()
    override fun onResume(owner: LifecycleOwner) = mapView.onResume()
    override fun onPause(owner: LifecycleOwner) = mapView.onPause()
    override fun onStop(owner: LifecycleOwner) = mapView.onStop()
    override fun onDestroy(owner: LifecycleOwner) = mapView.onDestroy()
}

// In Activity/Fragment:
lifecycle.addObserver(MapViewLifecycleObserver(mapView))
```

---

## 4. Programmatic Map Fragment Transactions

When adding a `SupportMapFragment` dynamically with custom `GoogleMapOptions`:

```kotlin
val options = GoogleMapOptions()
    .mapType(GoogleMap.MAP_TYPE_NORMAL)
    .compassEnabled(true)
    .rotateGesturesEnabled(true)
    .tiltGesturesEnabled(true)
    .zoomControlsEnabled(false)

val mapFragment = SupportMapFragment.newInstance(options)
supportFragmentManager.beginTransaction()
    .replace(R.id.map_container, mapFragment)
    .commit()
```

> [!WARNING]
> **View Hierarchy Occlusion Pitfall**: If switching between a `MapView` and a dynamically added `SupportMapFragment` in the same container, remove any existing Fragment before rendering the `MapView` to prevent invisible overlapping fragments from consuming touch events and blocking GL surface rendering.

---

## 5. Dark Mode (`MapColorScheme`) & Edge-to-Edge Insets

### Supporting Dark Mode (`MapColorScheme`)
Maps SDK `19.0.0+` supports native light/dark map themes via `GoogleMap.setMapColorScheme(...)` (or `GoogleMapOptions.mapColorScheme(...)`):
```kotlin
// Follow the device's system light/dark mode automatically
map.mapColorScheme = MapColorScheme.FOLLOW_SYSTEM
// Or force a specific scheme: MapColorScheme.DARK / MapColorScheme.LIGHT
```

### Edge-to-Edge `WindowInsets` & `map.setPadding(...)`
On Android 15+ (`targetSdk 35+`), activities draw edge-to-edge behind system bars. Apply system bar insets via `map.setPadding(...)` so the Google logo, compass, zoom controls, and My Location button remain visible and tappable:
```kotlin
ViewCompat.setOnApplyWindowInsetsListener(mapContainer) { _, insets ->
    val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
    googleMap?.setPadding(bars.left, bars.top, bars.right, bars.bottom)
    insets
}
```

---

## 6. Lite Mode for Performance & RecyclerView

Lite Mode displays an image representation of the map at specified coordinates. It eliminates the overhead of OpenGL rendering and camera threads:

```kotlin
val options = GoogleMapOptions()
    .liteMode(true)
    .mapColorScheme(MapColorScheme.LIGHT)
val liteMapView = MapView(context, options)
liteMapView.onCreate(null)
liteMapView.getMapAsync { map ->
    map.moveCamera(CameraUpdateFactory.newLatLngZoom(location, 14f))
    map.addMarker(MarkerOptions().position(location))
}
```
