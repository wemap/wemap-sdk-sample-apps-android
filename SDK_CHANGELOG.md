# Wemap SDKs for Android — Change Log

This log covers the **Wemap SDKs for Android** the sample apps depend on. The samples' own changes are in
[`CHANGELOG.md`](CHANGELOG.md). It starts at 1.0.0-beta.1; earlier SDK versions have no public change log.

---

## 1.0.0-beta.2

### Breaking changes

**Coming from `1.0.0-beta.1`, these stop your project compiling; the
[migration guide](https://developers.getwemap.com/docs/android-native/1.x/migration-v1) covers each one.**

* SDKs: every public `Boolean` reads as a statement about what owns it, see *Migrating to v1*
  * Core: `SessionConfig`'s `itineraryRecalculationEnabled`, `userLocationProjectionOnItineraryEnabled` and
    `userLocationProjectionOnGraphEnabled` → `isItineraryRecalculationEnabled`,
    `isUserLocationProjectionOnItineraryEnabled` and `isUserLocationProjectionOnGraphEnabled`
  * Core: `NavigationOptions.stopWhenArrivedAtDestination` → `stopsWhenArrivedAtDestination`
  * Core: `SimulationOptions.inLoop` → `repeats`, `restartDelay` → `repeatDelay`, `simulateAttitude` →
    `simulatesAttitude`
  * Core: `UseTags.active` → `isActive`, `clickable` → `isClickable`
  * Map: `MapViewConfig.switchLevelsAutomaticallyOnUserMovements` → `switchesLevelsAutomaticallyOnUserMovements`
  * Map: `UserLocationViewStyles.pulseEnabled` → `isPulseEnabled`
  * GeoAR: `ARPointOfInterestManager.lookAtCamera` → `looksAtCamera`
  * Pos(VPS): `VpsControllerConfig.useGrayscaleImageForVps` → `usesGrayscaleImageForVps`, `useJpgImageForVps` →
    `usesJpgImageForVps`
  * Pos(VPS): `UserLocalizationUpdate.backgroundScan` → `isFromBackgroundScan`
* Core: `Tag`, `UseTags`, `Category`, `ItineraryInfo` and `NavigationInstructions` are built by the SDK only —
  their constructors and `copy()` are no longer public, see *Migrating to v1*
* Core: `PointOfInterestManager.filterByTag`, `filterByTags`, `removeFilters()` and `TagMatchMode` removed — use
  `tagFilter`, see *Migrating to v1*
* SDKs: every module needs `minSdk` 24 (Android 7.0) — only GeoAR, GeoAR(Compose), Pos(VPS) and Pos(VPS Local)
  did before
* SDKs: an app needs Kotlin 2.3 or newer to compile against the SDKs, instead of 2.2
* SDKs: an app needs Android Gradle plugin 9.1 or newer to build with the SDKs, instead of 8.13
* Map+GeoAR: `addPoi`, `addPois`, `removePoi` and `removePois` are on `ARPointOfInterestManager` only — the map
  never drew custom POIs, and reported success anyway

### Added

* SDKs: the SDKs send usage analytics to Wemap — opt out with `SessionConfig.isAnalyticsEnabled`
* Core: `PointOfInterestManager.tagFilter`, one `PointOfInterestTagFilter` combining tags with nested `all` and
  `any`, which replaces the previous one and also applies to POIs added later; a selected POI stays drawn whatever
  the filter
* Core: `Tag.isFeatured`, whether the map's editor features the tag
* Docs: *Declaring Data Safety*, what to declare in Google Play's Data safety form for the data the SDKs send to
  Wemap
* Core: `PointOfInterest.creationDate` and `PointOfInterest.modificationDate`, when the POI was created and last
  edited on the Wemap platform, in Unix epoch milliseconds
* Core: `PointOfInterestManager.visibilityUpdates` and `getVisiblePois()` — the POIs shown, minus those hidden or
  filtered out, each time that set changes
* Pos(VPS): `VpsARCoreLocationSourceError.CameraAccessDenied`, reported on `errors` when `start()` is called
  without camera access — the source stays stopped, and `start()` works once the user grants access
* Pos(VPS Local): `VpsLocalLocationSourceError`, with `CameraAccessDenied`, reported on `errors` when `start()` is
  called without camera access — the source stays stopped, and `start()` works once the user grants access

### Changed

* Pos(VPS Local): `com.getwemap.sdk.positioning:wemap-vps-local` is `1.0.0-alpha.5` — still on its own
  `-alpha.N` version, so update it by that version
* Core: itineraries are requested from `routing.getwemap.com`, the routing service's canonical hostname — an app
  that restricts outgoing hosts must allow it
* Core+Pos(VPS): VPS requires an HTTPS endpoint — on a map without one, `isVpsEnabled` is `false` and
  `VpsARCoreLocationSource` throws its no-endpoint `IllegalArgumentException`
* SDKs: the AARs are minified with R8 — internal classes and members are renamed, so a stack trace through the
  SDK's internals reads as obfuscated names; send it to Wemap as your crash reporter shows it, with the SDK
  version, and it is decoded on our side
* Pos(VPS Local): `errors` emits only `VpsLocalLocationSourceError` — a failure emitted as-is before arrives
  wrapped in `VpsLocalLocationSourceError.Unknown`, as its `cause`

### Fixed

* Docs: *Migrating to v1*'s list of what changed since `1.0.0-beta.1` missed three things that stop a project
  compiling — the Kotlin 2.3, AGP 9.1 and `minSdk` 24 floors, excluding MapLibre's `android-sdk` from its plugins,
  and custom POIs moving to `ARPointOfInterestManager`
* Core: network requests were written to Logcat in release builds, map access token and user position included —
  they are now logged only at `Logger.level = Log.VERBOSE`, with the token redacted
* Core: `GeoJsonItinerarySerializer` encoded an itinerary as a JSON string instead of a GeoJSON
  `FeatureCollection`, which it could not decode back
* Core: navigating a very long itinerary froze the app for tens of seconds at the first location update after
  navigation started, and blocked it for most of every second after that
* GeoAR: on a very long itinerary, starting AR navigation blocked the app for several seconds, and walking blocked it
  for most of every second — the route is now prepared off the main thread and the arrows near the user found
  without measuring the whole route
* Map: apps were hidden on Google Play from every device without Vulkan, API 23 included, and the map crashed on
  them — the map now renders with OpenGL ES there, and with Vulkan where the device supports it
* Map: a building that lists one level id twice offered that level twice in `Building.levels`, so stepping
  `activeLevelIndex` could land on the same floor — each id now appears once
* GeoAR(Compose): removing `WemapGeoAR` from composition while the screen stayed resumed left an invisible window
  on the Activity until it was destroyed
* Pos(VPS): `distanceToVpsCoverageFrom(coordinate)` no longer reports a point inside the VPS coverage as outside
  it when the coverage has overlapping areas
* Pos(VPS): on an escalator, with conveyor positions extrapolation on, the user's position slowed down along the
  ride and stopped short of its end — it now moves at a steady pace and arrives at the escalator's exit
* Pos(VPS): when ARCore could not start its session — no camera access, ARCore missing or the device unsupported
  — `start()` or `bind()` threw and crashed an app that did not catch it; the failure now arrives on `errors`
* Pos(VPS Local): started without camera access, the source retried the camera every few seconds for as long as
  it ran, and reported nothing on `errors`
* Pos(VPS Local): an app built with R8 minification crashed at launch as soon as it packaged the module, in
  WorkManager's start-up

### Security

* Pos(VPS Local): Guava (brought in by LiteRT and CameraX) 33.5.0-android -> 33.7.2-android, past a
  Java-deserialization memory exhaustion (CVE-2026-102554) that the module never reaches

### Dependencies

* All
  * Kotlin 2.4.20 -> 2.4.21, and `kotlin-stdlib` 2.2.21 -> 2.3.21
  * AndroidX Core `core-ktx` 1.18.0 -> `core` 1.19.1, which now carries the Kotlin extensions
* Core
  * kotlinx-serialization 1.11.0 -> 1.12.0
* Core, GeoAR
  * OkHttp 5.5.0 -> 5.5.1
* Map
  * AndroidX Lifecycle 2.10.0 -> 2.11.0
  * MapLibre `android-sdk` 13.6.0 -> `android-sdk-vulkan-opengl` 13.7.1. A MapLibre plugin that depends on
    `android-sdk` (`android-plugin-annotation-v9` does) now needs it excluded — see
    [Choosing a renderer](https://developers.getwemap.com/docs/android-native/1.x/mapsdk-getting-started#choosing-a-renderer).
    13.7.1 also extends MapLibre's Vulkan workaround for `VK_ERROR_DEVICE_LOST` on Adreno 600 series GPUs to all
    textures
* Map(Compose), GeoAR(Compose)
  * Compose BOM 2026.06.01 -> 2026.09.00 (Compose 1.12.1)
* Pos(VPS)
  * ARCore 1.56.0 -> 1.57.0
* Pos(VPS Local)
  * WorkManager (`androidx.work:work-runtime`, brought in by LiteRT) 2.9.1 -> 2.12.0, and with it Room 2.5.0 -> 2.7.0
  * LiteRT 2.1.5 -> 2.3.2, which now arrives as two artifacts, `litert` and `litert-api`; its GPU accelerator
    library, which the module never used, is no longer packaged

## 1.0.0-beta.1

**This is a pre-release.** Depend on it by its exact version, `1.0.0-beta.1`. The offline VPS module
`wemap-vps-local` keeps a version of its own, `1.0.0-alpha.4` — see § Changed.

### Breaking changes

**v1 is a breaking release.** The migration guide is ordered so that each step leaves your project compiling
— see the [Wemap SDKs for Android documentation](https://developers.getwemap.com/docs/android-native/getting-started).

* SDKs: static singletons replaced by per-instance sessions — `WemapCoreSDK.instance`, `WemapMapSDK.instance`,
  `WemapMapSDK.mapData`, `ServiceFactory` and `DependencyManager` are gone; every view and location source takes
  a `CoreSession` or `MapSession`, created by a suspending `create` and shared across a screen's map, AR view and
  location source
* SDKs: global mutable constants replaced by immutable configs — `CoreConstants`, `MapConstants`, `ARConstants`,
  `VPSControllerConstants` and `StateManagerConstants` are gone, and the `Environment` sealed class with
  `IEnvironment` is replaced by an enum
* SDKs: `Coordinate` is an immutable value type built around a GeoJSON `Point`, levels are a `Levels` value, and
  `Level` moved from the Core SDK to the Map SDK
* SDKs: every manager and location-source listener replaced by a `Flow` — `PointOfInterestManagerListener`,
  `LocationSourceListener`, `WemapVPSARCoreLocationSourceListener` and the `…Observer` interfaces are gone, and
  views report loading through `LoadPhase` in place of `getMapViewAsync` / `getARViewAsync` / `isLoaded`
* SDKs: the public API follows Kotlin idiom
  * acronyms are no longer all-caps — `addPOI` -> `addPoi`, `WemapVPSARCoreLocationSource` ->
    `VpsARCoreLocationSource`, `imageURL` -> `imageUrl`
  * interfaces dropped their `I` prefix — `INavigationManager` -> `NavigationManager`,
    `IPointOfInterestManager` -> `PointOfInterestManager`, `IUserLocationProvider` -> `UserLocationProvider`, and
    so on for every interface
  * every public `Float` scalar is a `Double`, time-valued members are `kotlin.time.Duration`, and errors are
    sealed hierarchies matched with `is`
* SDKs: services and managers no longer take ids per call, and several were renamed — `ItineraryServiceError` ->
  `DirectionsServiceError`, `IPackdataManager` -> `PackdataService`, `PointOfInterestWithInfo` ->
  `PointOfInterestWithItineraryInfo`, `ItineraryManager.getItineraries` -> `computeItineraries`,
  `IStringConvertibleCompact` -> `CompactStringConvertible` and `NavigationInfo.shortDescription` ->
  `toCompactString()`
* SDKs: map metadata is read from the session — `MapData`, and the symbols that were public only for
  cross-module needs, are no longer part of the public API. A declaration left in an `*.internal.*` package
  requires an opt-in and is not for use by apps
* GeoAR: no SceneView type is part of the public API — `GeoARView` holds a `SceneView` instead of extending one,
  so its inherited `SceneView` members are gone, and `GeoNode` and `GeoCameraNode` are internal
* Pos(VPS): `VpsARCoreLocationSource.bind(context, surfaceView)` and `unbind()` are the public surface; the GL
  plumbing and the navigation-interceptor callbacks are internal
* Core: `DirectionsServiceError.NoItinerariesFound` carries the reason reported by the server, and a request the
  server rejects for any other cause throws the new `RequestFailed(code, reason)`
* SDKs: the consumer build contract changed — Kotlin 2.2, `jvmTarget` 11 (17 for GeoAR), `compileSdk` 37, and
  `minSdk` 24 for `wemap-vps-arcore` and `wemap-vps-local` (every other module stays at 23)
* SDKs: Retrofit, the Retrofit serialization converter, Coroutines Android, the OkHttp logging interceptor and
  Play Services Base are no longer exposed transitively — declare them yourself if your app uses them

### Added

* Map/GeoAR: native Jetpack Compose support, in two new artifacts
  * `com.getwemap.sdk:map-compose` — `WemapMap`, with two-way camera state through
    `rememberMapCameraPositionState`
  * `com.getwemap.sdk:geo-ar-compose` — `WemapGeoAR`. `minSdk` 24 and Java 17, matching `geo-ar`
* Map/GeoAR: location and attitude updates are exposed to the integrator
* Map/GeoAR: initial point-of-interest loading reports errors and times out instead of hanging
* Core: `LoadPhase` (`Loading` / `Ready` / `Failed(error)`) and `LoadPhaseProvider`, with the `awaitLoaded()`
  extension, implemented by both `WemapMapView` and `GeoARView`
* Map: `UserLocationManager.locationState` and `locationStates` report whether the position the map is showing
  is still current
* Map: camera reading and observation — `MapCameraState`, `WemapMapView.cameraStates(frequency)`, the read-only
  `WemapMapView.proxy`, and `WemapMapView.initialCamera` for the camera the map opens at
* Map: `WemapMapView.touchedPoints` reports taps on the map that selected no point of interest
* Map: `MapError.FailedToLoadMap`, reported through `loadPhases` when the map or its style fails to load
* Map: the lifecycle of `WemapMapView` is driven by a lifecycle observer
* Core: double-precision `Quaternion` and `Double3` are public in `com.getwemap.sdk.core.math`, so
  `Attitude.quaternion` can be read without an opt-in
* SDKs: every public error type declares a non-null `message`
* SDKs: every public config and options type can be constructed with no arguments from Java as well as Kotlin
* Pos(VPS Local): the offline visual positioning source `VpsLocalLocationSource` — see § Changed for how it is
  versioned
  * pedestrian dead reckoning between visual fixes, and movement-aware scan cadence
  * texture and blur gates that skip unusable frames, and a pause while the phone is held flat
  * opt-in automatic back/front camera switching, and opt-in background scanning through a foreground service

### Changed

* Pos(VPS Local): `com.getwemap.sdk.positioning:wemap-vps-local` is published to the public Wemap Maven
  repository alongside every other module, on a version of its own — `1.0.0-alpha.4`, not `1.0.0-beta.1`. Its
  whole public API is `@AlphaVpsLocalApi` and **does not follow semantic versioning**: any declaration may change
  or disappear in any release, patches included. It needs a map database for your venue, which Wemap builds
* Core: `LocationSource.deinit()` unregisters the source from the session that holds it, so a screen no longer
  has to clear the location manager's source before releasing it
* Core: `TravelMode` compares by value
* Core: `itinerariesInfoToMultipleDestinations` and `itinerariesInfoToMultiplePois` throw when the server rejects
  the request, instead of returning every itinerary information as `null`
* Map: `itineraryOptions` is nullable in `MapNavigationManager` functions — `null` keeps the current options (or
  the defaults when there is no itinerary yet), a value replaces them
* Map: the camera mode switches to `TRACKING_COMPASS` when navigation starts

### Fixed

* Map: the user location indicator stayed blue for about 5 seconds after tracking was lost; it greys
  immediately now, and VPS no longer reports a position on the frame where it declares tracking lost
* Map: the user location indicator stayed grey with fixes still arriving, on a location source slower than the
  stale-state timeout
* Map: coming back from the background left the user location indicator blue on a position from before the app
  was backgrounded
* Map: itinerary options were ignored on `startNavigation`
* Map: no building was focused until the first pan or zoom, so a map that opened over one showed no levels and
  no level-based point-of-interest filtering
* Map: a tap on a point of interest before the map had loaded crashed instead of being ignored
* Map/GeoAR: every map or AR view after the first in a Jetpack Compose host never got a render surface — the map
  stayed loading and the AR view rendered nothing
* Map/GeoAR: a `WemapMapView` and a `GeoARView` sharing one session could stop each other's positioning; the
  shared location source is reference-counted now
* Core: replacing a `WemapMapView` or a `GeoARView` with another of the same kind on a shared session left the
  new view with no points of interest and no navigation route
* Core: a location source the app started itself could be stopped by a view releasing its own request
* Core: a superseded navigation's arrival check could stop a newer navigation
* Core: a navigation started while the user already stood at its destination could report `Arrived` before
  `Started`
* Core: an itinerary request the server rejected reported an unusable `HTTP 400` failure instead of the reason it
  gave, such as a search rule unavailable for the map
* Core: a coordinate's `time` was encoded in milliseconds on Android and in Unix seconds on iOS; both now use
  Unix seconds
* Core: printing a `NavigationInfo`, `Itinerary` or `Leg` dumped the whole itinerary geometry, freezing the app
  on a long route, and printing an outdoor `Coordinate` or a `TravelMode` showed an identity hash
* GeoAR: a `NullPointerException` when the AR view was displayed with the map already loaded
* GeoAR: AR content floated instead of sticking to the world when the app rendered the location source's camera
  preview into a view of its own
* GeoAR: leaving an AR screen stopped the camera and positioning of a location source whose preview the app
  renders itself
* GeoAR: replacing the location source of a live `GeoARView` stopped the camera of the incoming source instead
  of the outgoing one
* GeoAR: calling `GeoARView.destroy()` twice threw `IllegalStateException`
* Pos(VPS): a black screen when the map was loaded with the VPS location source
* Pos(VPS): the camera preview lagged during a scan, and dropped to a few frames per second with the phone
  tilted towards the floor
* Pos(VPS): `VpsARCoreLocationSource` never started when a `GeoARView` was the one binding its camera
* Pos(VPS): coming back from the background resumed positioning from the fix taken before the app stopped,
  instead of staying lost until the next scan
* SDKs: the published `-javadoc` and `-html-docs` artifacts had each other's contents

### Removed

* Core
  * `PointOfInterest.customerID`
  * `NavigationInstructions.direction` — read the direction from `Step.direction`
  * `Coordinate.ecefToEnuRot` and `Coordinate.enuToEcefRot`
* Map: `MapPointOfInterestManager.defaultZoom` can no longer be changed
* Pos(VPS): `CameraTrackingState.copy()` and `UserLocalizationUpdate.copy()`

### Dependencies

* All
  * Kotlin 2.4.20, with `kotlin-stdlib` pinned at 2.2.21
* Core
  * OkHttp 5.4.0 -> 5.5.0
  * Serialization 1.6.3 -> 1.11.0
  * Coroutines 1.10.2 -> 1.11.0
* Map
  * MapLibre 12.2.2 -> 13.6.0
* GeoAR
  * CameraX 1.6.1 -> 1.6.2
* Pos(Adaptive)
  * Play Services Location 21.3.0 -> 21.4.0
* Pos(VPS)
  * ARCore 1.54.0 -> 1.56.0
* Pos(VPS Local)
  * CameraX 1.6.1 -> 1.6.2

### Compatibility

* Android 6.0 (API 23) or newer — Android 7.0 (API 24) for `geo-ar`, `geo-ar-compose`, `wemap-vps-arcore` and
  `wemap-vps-local`
* Kotlin 2.2 or newer
* `compileSdk` 37
* Compose BOM 2026.06.01 or newer for `map-compose` and `geo-ar-compose`
