# Changelog

## [2.3.1](https://github.com/googlemaps-samples/android-samples/compare/v2.3.0...v2.3.1) (2026-12-22)


### Bug Fixes

* **snippets:** set MapColorScheme.LIGHT for lite mode maps ([#2492](https://github.com/googlemaps-samples/android-samples/issues/2492)) ([24b2fb1](https://github.com/googlemaps-samples/android-samples/commit/24b2fb17b977661d10fd1bbef8dc221c5c325331))

## [2.3.0](https://github.com/googlemaps-samples/android-samples/compare/v2.2.0...v2.3.0) (2026-12-15)


### Features

* extract on-device review app and tools to :ApiDemos:reviewer module ([#2428](https://github.com/googlemaps-samples/android-samples/issues/2428)) ([1c91025](https://github.com/googlemaps-samples/android-samples/commit/1c91025d64a2a5a18f284c024943803c81026d0d))
* Integrate AttributionId Flow ([#2386](https://github.com/googlemaps-samples/android-samples/issues/2386)) ([c2c1c47](https://github.com/googlemaps-samples/android-samples/commit/c2c1c473ce3b3d3d25ae85f20a2766eb8005b8b3))
* modernize Java snippets module with capabilities test suite ([#2426](https://github.com/googlemaps-samples/android-samples/issues/2426)) ([e11f53d](https://github.com/googlemaps-samples/android-samples/commit/e11f53d9f9e0b870db95bc93070782723b93bbf1))
* modernize Kotlin snippets module with capabilities and visual test suites ([#2427](https://github.com/googlemaps-samples/android-samples/issues/2427)) ([ddae109](https://github.com/googlemaps-samples/android-samples/commit/ddae1098d0c6284b553520b1e96a66c2b37663b3))


### Bug Fixes

* crash on rotation in Kotlin BackgroundColorCustomizationProgrammaticDemoActivity ([f7f9020](https://github.com/googlemaps-samples/android-samples/commit/f7f90201a662373a9bb82dbe0ffc383d52004426))
* crash on rotation in Kotlin LayersDemoActivity ([f7f9020](https://github.com/googlemaps-samples/android-samples/commit/f7f90201a662373a9bb82dbe0ffc383d52004426))
* make the pre-commit API key check work on macOS and cover every staged file ([#2466](https://github.com/googlemaps-samples/android-samples/issues/2466)) ([4742355](https://github.com/googlemaps-samples/android-samples/commit/47423554f11a7c717b70b2bd65368232cb977333))
* **snippets:** clean up region tags, remove dummy getter blocks, and fix Kotlin/Java parity ([#2451](https://github.com/googlemaps-samples/android-samples/issues/2451)) ([1bcdae2](https://github.com/googlemaps-samples/android-samples/commit/1bcdae26dc00d00658c48db9d49b11cee59ae230))
* **tutorials:** include MapWithMarker in root build and update Gradle config ([#2458](https://github.com/googlemaps-samples/android-samples/issues/2458)) ([7772221](https://github.com/googlemaps-samples/android-samples/commit/77722211aa6281d37f9842e94ebc36292fcda911))
* **tutorials:** migrate CurrentPlaceDetailsOnMap to Places SDK 6 ([#2456](https://github.com/googlemaps-samples/android-samples/issues/2456)) ([6210c6d](https://github.com/googlemaps-samples/android-samples/commit/6210c6d108c6b4c7f2fc5d162c7609fee84a2c59))

## [2.2.0](https://github.com/googlemaps-samples/android-samples/compare/v2.1.0...v2.2.0) (2026-10-07)


### Features

* implement Java sample parity, animations, and interaction handlers ([#2423](https://github.com/googlemaps-samples/android-samples/issues/2423)) ([0757a57](https://github.com/googlemaps-samples/android-samples/commit/0757a570db190c7b5621c4ac1fe07d99c133807e))
* implement Jetpack Compose sample catalog ([#2422](https://github.com/googlemaps-samples/android-samples/issues/2422)) ([735ec94](https://github.com/googlemaps-samples/android-samples/commit/735ec94776a13328d85dd7dadced53414ba6d5d3))
* implement Kotlin sample parity, visual test suite, and autonomous QA automation ([#2424](https://github.com/googlemaps-samples/android-samples/issues/2424)) ([0c987c1](https://github.com/googlemaps-samples/android-samples/commit/0c987c148b648fe77355669418d7901c5f463a52))
* introduce snippets common library module and documentation tools ([#2425](https://github.com/googlemaps-samples/android-samples/issues/2425)) ([614ef71](https://github.com/googlemaps-samples/android-samples/commit/614ef71a52eca4ad106e0b578cd9208ff673fb30))

## [2.1.0](https://github.com/googlemaps-samples/android-samples/compare/v2.0.2...v2.1.0) (2026-09-08)


### Features

* **camera:** modernize CameraClamping and VisibleRegion demo activities ([8ab7d4b](https://github.com/googlemaps-samples/android-samples/commit/8ab7d4bcb5725fe240221c6b94477644b9d46f84))
* **demos:** polish Events, LocationSource, Marker, and Layers demo activities ([c23ae40](https://github.com/googlemaps-samples/android-samples/commit/c23ae40f534cbe022c9c64a2323792f40adf55b4))
* **litelist:** modernize LiteListDemoActivity with Material 3 cards and toolbar menu ([cf69cbc](https://github.com/googlemaps-samples/android-samples/commit/cf69cbc12af36ddaa38c63e201249b684fa1dad4))
* **markers,overlays:** add custom badge iconView and LatLngBounds camera framing ([4ad9c0f](https://github.com/googlemaps-samples/android-samples/commit/4ad9c0fae6f7a7c8a05f620de73ea63c8ad72b8e))
* **snapshot:** modernize SnapshotDemoActivity with Material 3 cards and Venice focal point ([4789c37](https://github.com/googlemaps-samples/android-samples/commit/4789c37fafec48d1b55976f38981afe91c3d1f01))
* **streetview:** modernize SplitStreetView demo with My Location FAB and bidirectional sync ([c628cac](https://github.com/googlemaps-samples/android-samples/commit/c628cac86d23ec0d0bd6353de2528de952d9dc4e))


### Bug Fixes

* **ApiDemos:** modernize window insets dispatch in SamplesBaseActivity and fix SaveStateDemo ([2e71a54](https://github.com/googlemaps-samples/android-samples/commit/2e71a5436e033abb82aca36c9fa045827966eb3b))
* **snippets,tutorials:** improve null safety, Compose animations, and update dependencies ([b9447b3](https://github.com/googlemaps-samples/android-samples/commit/b9447b3943e0b9ad322236b95e37f05bb9d3de64))
* **WearOS:** add safe ambient mode initialization and update copyright headers ([fdb374f](https://github.com/googlemaps-samples/android-samples/commit/fdb374f2fafbce4f269e3141a4e422acedc23c5d))

## [2.0.2](https://github.com/googlemaps-samples/android-samples/compare/v2.0.1...v2.0.2) (2026-03-26)


### Bug Fixes

* **idx:** remove incorrect default subdir causing build errors ([#2371](https://github.com/googlemaps-samples/android-samples/issues/2371)) ([aa1e320](https://github.com/googlemaps-samples/android-samples/commit/aa1e3208df01e59aabafb7d75ec6534a6520e0d3))

## [2.0.1](https://github.com/googlemaps-samples/android-samples/compare/v2.0.0...v2.0.1) (2026-02-03)


### Bug Fixes

* Resolve WearOS NoClassDefFoundError and add regression tests ([#2349](https://github.com/googlemaps-samples/android-samples/issues/2349)) ([e4f2883](https://github.com/googlemaps-samples/android-samples/commit/e4f288375a4b1bc9a2c03a3d051f740ff0726bcd))

## [2.0.0](https://github.com/googlemaps-samples/android-samples/compare/v1.20.1...v2.0.0) (2026-01-28)


### ⚠ BREAKING CHANGES

* This release upgrades the Maps SDK to v20.0.0, which may require code changes for the new renderer and other API adjustments.

### Features

* update to Maps SDK 2.0.0 ([#2346](https://github.com/googlemaps-samples/android-samples/issues/2346)) ([7e0db8c](https://github.com/googlemaps-samples/android-samples/commit/7e0db8ca3738f30915371ba2f890734f1ab849e7))

## [1.20.1](https://github.com/googlemaps-samples/android-samples/compare/v1.20.0...v1.20.1) (2026-01-07)


### Bug Fixes

* prevent clean task from deleting project sources ([#2342](https://github.com/googlemaps-samples/android-samples/issues/2342)) ([0d66da9](https://github.com/googlemaps-samples/android-samples/commit/0d66da9b2278b6ef25161d594d46e18dcb1c5538))

## [1.20.0](https://github.com/googlemaps-samples/android-samples/compare/v1.19.0...v1.20.0) (2025-12-23)


### Features

* ! increased versions ([#2340](https://github.com/googlemaps-samples/android-samples/issues/2340)) ([190581a](https://github.com/googlemaps-samples/android-samples/commit/190581a82092ef98d915c5af8e2ce232bb26941c))
