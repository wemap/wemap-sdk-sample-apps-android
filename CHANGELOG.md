# Change Log

This log covers the **sample apps**, in the [Keep a Changelog](https://keepachangelog.com/en/1.1.0/) format.
From 2026.10.0 a release is named by date, with [CalVer](https://calver.org/) `YYYY.M.MICRO`; its `Dependencies`
names the Wemap SDKs and map widgets releases it is built with, whose own changes are in
[`SDK_CHANGELOG.md`](SDK_CHANGELOG.md) and [`WIDGETS_CHANGELOG.md`](WIDGETS_CHANGELOG.md). Earlier sections are
named after the SDK release they shipped with; those older than 1.0.0-beta.1 carry no link to the SDK changes.

---

## [Unreleased]

## [2026.12.1](https://github.com/wemap/wemap-sdk-sample-apps-android/releases/tag/2026.12.1)

### Changed

* Sample(Map): the points of interest screen is a searchable list in a sheet over the map that selects,
  highlights, hides and filters POIs by one of the map's own tags, with a chip per state to reset it, and keeps
  all of it across a rotation
* Sample(Map): the offline map's download button shows the percentage downloaded
* Sample(Map): several offline maps are kept side by side, and the one loaded offline is the map id typed in the
  field. An offline map downloaded by an earlier version has to be downloaded again, and its file is deleted at the
  next download
* Examples: the Compose samples build with Compose BOM 2026.09.00, the minimum the Wemap Compose modules
  document, instead of 2026.06.01
* README: the requirements name the Wemap SDKs' minimums (AGP 9.1, Kotlin 2.2, `compileSdk` 37), the JDK 21 that
  Gradle downloads, and the ARCore device the VPS and AR samples need

### Fixed

* Sample(Map): checking for an offline map's updates and downloading it use the map id typed in the field, not the
  first one used since the screen opened
* Sample(Map): the Prod/Dev switch selects the backend again, for sessions, itineraries and offline map downloads;
  it had done nothing since 1.0.0-beta.1. Dev starts with an empty map id, as the sample's own map is on Prod only
* Sample(Map): the offline map's button offers to check for updates right after a download, and the first screen's
  switches keep matching their labels when it is shown again
* Examples: leaving a screen no longer crashes the app while it waits for something: a map, an itinerary, a
  navigation's start, an offline map's download or update check
* Sample(Map)+Sample(MapPositioning): an offline map's update is offered only for the map id it was found for
* Sample(Map)+Sample(MapPositioning): Load map stays disabled while a map loads, and offline until the map typed in the
  field is downloaded
* Sample(Map+Pos, Pos): an answer about ARCore that comes after the first screen was left no longer loads a
  map when that screen is shown again
* Sample(Map, Map+Pos): a map opens with the location source selected when Load map was tapped, not one
  picked while it was loading
* Sample(Map)+Sample(MapPositioning): the first screen says that an offline map is being saved when it is shown again
  meanwhile
* Examples: a setting left empty or with an invalid number uses its default value instead of crashing the app
* Sample(Map+Pos, Pos, Pos+AR): Load map asks for a valid map id when the field has none, instead of doing
  nothing
* Sample(Map): a simulator deviation range that is negative uses the default too, instead of crashing the app when a
  navigation starts
* Sample(Pos+AR): a navigation that fails to start says why, and can be started again
* Sample(Pos+AR): Start navigation is enabled only with a POI selected and no navigation running or
  starting; on the VPS screen of Pos+AR, only with a VPS position too
* Sample(Pos+AR): refusing the camera permission on the VPS screen no longer crashes the app
* Examples: rotating while a permission dialog is open no longer counts as granting the permission
* Sample(Map+Pos): tapping the itinerary button twice no longer draws two itineraries
* Sample(Map+Pos): an offline VPS database download cancelled from its notification no longer shows as downloading
  for good
* Sample(Map+Pos): an offline VPS database still downloading is no longer offered as ready after the first screen was
  rotated or left; the screen shows the download's progress again
* Sample(Map, Map+Pos, Pos): a map or VPS screen releases its location source when it is left or rotated
* Sample(Pos+AR): Start scanning stays disabled while a scan is running
* Sample(Map+Pos): a question dismissed with Back counts as refused; after the one about a long scan, the scan stops
* Sample(Map+Pos): unselecting a POI while its itinerary is computed no longer crashes the app
* Sample(Map+Pos): with VPS Local selected, a typed map id that has no offline VPS database is no longer replaced when a
  download ends or the first screen is shown again
* Sample(Map)+Sample(MapPositioning): an offline map's update that cannot be saved leaves the stored map as it was
* Sample(Map)+Sample(MapPositioning): a downloaded offline map no longer leaves a second copy of its file in the
  app's cache
* Examples: an app reopens on its first screen, instead of crashing, after the system destroyed it in the
  background

### Dependencies

* [Wemap SDKs 1.1.0](https://github.com/wemap/wemap-sdk-sample-apps-android/blob/main/SDK_CHANGELOG.md#110), from 1.0.0
* [Map widgets 0.4.0](https://github.com/wemap/wemap-sdk-sample-apps-android/blob/main/WIDGETS_CHANGELOG.md#040),
  from 0.3.0

## [2026.12.0](https://github.com/wemap/wemap-sdk-sample-apps-android/releases/tag/2026.12.0)

### Added

* Examples: the settings open with a *Versions* section — the app, its build and the Wemap SDKs, plus the
  widgets and MapLibre in the map apps

### Changed

* Sample(Map+Pos): the VPS screens' "hold the phone straight" hint shows while `scanIssues` is
  `DevicePointedTooLow` and hides when it is not, instead of flashing for a second on every rejected frame
* Sample(Map): the Compose map screen animates a camera position with a follow and a "frame the map" button and
  reads the camera from `onCameraChange`; the Compose levels screen restores the camera through `onCameraChange`
* Examples: the samples use the SDKs' `PascalCase` constants (`ScanStatus.Started`), and every `when` over an SDK
  type that may grow keeps an `else` branch, as the SDKs now require for any type but `LoadPhase` and `Levels`
* Examples: the *Map* and *Map+Positioning* apps remember a downloaded offline map by its version, file name and
  ETag, and the unused GeoJSON itinerary loader is removed
* Examples: the recalculation and itinerary-projection switches are in the *Map* and *Map+Positioning* apps'
  *Navigation* settings and apply to each navigation, and the *Positioning* app's projection switch, which no
  navigation read, is gone
* Examples: the automatic level switch and stale timeout settings are applied to the map's user-location manager
  once the map has loaded, instead of to the map's config
* Examples: the AR navigation settings are applied as a style on the AR view's navigation manager once the view has
  loaded, instead of to the view's config
* Examples: the samples read the map centre as the `Coordinate` that `CoreSession.mapCenter` now is
* Examples: the *Map* and *Map+Positioning* apps' *Navigation* settings take the outdoor off-route distance, and the
  projection switches set the SDK's projection options

### Fixed

* Examples: the *Map+Positioning* app's levels switcher marks the level the user is on, as the *Map* app's does

### Dependencies

* [Wemap SDKs 1.0.0](https://github.com/wemap/wemap-sdk-sample-apps-android/blob/main/SDK_CHANGELOG.md#100),
  from 1.0.0-beta.2
* [Map widgets 0.3.0](https://github.com/wemap/wemap-sdk-sample-apps-android/blob/main/WIDGETS_CHANGELOG.md#030),
  from 0.2.0

## [2026.11.0](https://github.com/wemap/wemap-sdk-sample-apps-android/releases/tag/2026.11.0)

### Added

* Examples: a *Report usage analytics* switch in every app's settings, reading `SessionConfig.isAnalyticsEnabled`
  for the next map loaded
* Sample(Map): the *Itinerary planner* lists the map's points of interest in a sheet along the bottom
  * on Views, nearest first by route from the user; picking one with the form closed opens the form towards it
  * in Compose, by name — that screen has no location source; picking one makes it the form's destination
* Sample(Map): in both *Itinerary planner* screens, either end of the form can be filled by typing a point of
  interest's name

### Changed

* Examples: every sample app needs Android 7.0 (API 24), as the SDKs now do, and builds on AndroidX Navigation
  2.10.2
* Examples: the sample apps build on Android Gradle plugin 9.1.1, Gradle 9.3.1 and Kotlin 2.3.21, the SDKs'
  floors, and exclude MapLibre's `android-sdk` from the annotation plugin, which would otherwise duplicate the
  map's MapLibre
* Sample(Map): the map screens draw the map under the navigation bar and the side bars, as they already did under
  the status bar, with their controls, the compass and the attribution kept clear of them — on a tablet or an
  unfolded foldable the taskbar no longer leaves a bare band below the map
* Sample(Map+Pos[VPS Local]): an SDK error's text, on screen and in the recorded session, is its underlying
  cause's, now that the source wraps unexpected failures in `VpsLocalLocationSourceError.Unknown`

### Fixed

* Sample(Pos, Pos+AR): the session settings had no effect — both apps created their session from a default
  `SessionConfig()` instead of the settings screen's values
* Sample(Map): in both *Itinerary planner* screens, the itinerary form keeps its width when it would reach the
  levels rail, and is drawn over it — it used to narrow, which made it jump whenever a field's list of points of
  interest came up
* Sample(Map): in landscape, the *Itinerary planner (Compose)* levels rail no longer sits under the camera cutout
* Sample(Map): widgets at the bottom of a map screen kept a navigation bar's height of extra room above it — the
  activity padded its content clear of the bar and still told the screens below the bar was there, and after
  the keyboard had opened and closed it told them again
* Sample(Map): leaving the *POIs* sample leaked its map view — the POI manager was kept in an activity-scoped
  ViewModel

### Dependencies

* [Wemap SDKs 1.0.0-beta.2](https://github.com/wemap/wemap-sdk-sample-apps-android/blob/main/SDK_CHANGELOG.md#100-beta2),
  from 1.0.0-beta.1
* [Map widgets 0.2.0](https://github.com/wemap/wemap-sdk-sample-apps-android/blob/main/WIDGETS_CHANGELOG.md#020),
  from 0.1.0

## [2026.10.0](https://github.com/wemap/wemap-sdk-sample-apps-android/releases/tag/2026.10.0)

### Added

* Sample(Map): *Itinerary planner*, on Views and in Compose — plans a route with the map widgets' itinerary form,
  previews it, then navigates it
* Sample(Map+Pos[VPS Local]): run the offline VPS sample against an offline map, so the whole flow works with
  no network at all
  * an Online/Offline switch creates the session from a downloaded packdata instead of the backend, with
    download and update-check controls
  * one packdata is kept per map id, so a venue's offline map sits beside its offline VPS database and several
    venues coexist on the device
  * scan history resolves the venue of a recorded session the same way, so it is reviewable without a
    network — which is where it is needed, right after a walk

### Changed

* Sample(Map), Sample(Map+Pos): every map screen shows the map widgets' levels rail, which also marks the level
  the user is on, in place of the samples' own; the Levels sample hosts it in Compose

### Fixed

* Sample(Map+Pos[VPS Local]): opening a recorded session's trace crashed unless a map had been loaded earlier
  in the same process — the scan-history map inflated `WemapMapView` without initializing MapLibre first

### Dependencies

* [Wemap SDKs 1.0.0-beta.1](https://github.com/wemap/wemap-sdk-sample-apps-android/blob/main/SDK_CHANGELOG.md#100-beta1),
  unchanged
* [Map widgets 0.1.0](https://github.com/wemap/wemap-sdk-sample-apps-android/blob/main/WIDGETS_CHANGELOG.md#010), new

## [1.0.0-beta.1](https://github.com/wemap/wemap-sdk-sample-apps-android/releases/tag/1.0.0-beta.1)

SDK changes in this release: [Wemap SDKs 1.0.0-beta.1](SDK_CHANGELOG.md#100-beta1)

**1.0 is a breaking release.** Every sample in this repository is rewritten against the new API and is
the worked example for each change below. See [Upgrading to 1.0](README.md#upgrading-to-10).

### Breaking changes

* SDKs: static singletons replaced by per-instance sessions — `WemapCoreSDK.instance`,
  `WemapMapSDK.instance`, `WemapMapSDK.mapData`, `ServiceFactory` and `DependencyManager` are gone; every
  view and location source takes a `CoreSession` or `MapSession`, created by a suspending `create` and
  shared across a screen's map, AR view and location source
* SDKs: global mutable constants replaced by immutable configs — `CoreConstants`, `MapConstants`,
  `ARConstants`, `VPSControllerConstants` and `StateManagerConstants` are gone; each sample builds a config
  at creation time
* SDKs: every manager and location-source listener replaced by a `Flow` —
  `PointOfInterestManagerListener`, `LocationSourceListener` and `WemapVPSARCoreLocationSourceListener` are
  gone, and views report loading through `LoadPhase` in place of `getMapViewAsync` / `getARViewAsync` /
  `isLoaded`
* SDKs: the public API follows Kotlin idiom — acronyms are no longer all-caps (`addPOI` -> `addPoi`,
  `WemapVPSARCoreLocationSource` -> `VpsARCoreLocationSource`), interfaces dropped their `I` prefix, public
  `Float` scalars are `Double`, time values are `kotlin.time.Duration`, and errors are sealed hierarchies
* SDKs: `Coordinate` is an immutable value type around a GeoJSON `Point`, levels are a `Levels` value, and
  `Level` moved from the Core SDK to the Map SDK
* SDKs: map metadata is read from the session rather than from `MapData`
* GeoAR: no SceneView type is part of the public API — `GeoARView` holds a `SceneView` instead of extending
  one
* Core: a directions request the server rejects throws `DirectionsServiceError.RequestFailed(code, reason)`,
  and `NoItinerariesFound` carries the reason the server reported
* Samples: Kotlin 2.2 and `compileSdk` 37 to build; the Positioning, Map+Positioning and Positioning+AR apps
  need Android 7.0 (API 24), and Positioning+AR needs Java 17

### Added

* Map/GeoAR: native Jetpack Compose support — the map and the AR view can be used directly from Compose,
  through the new `map-compose` and `geo-ar-compose` artifacts
* Sample(Map): new `Map in Compose` sample — the map on its own in Compose, with camera state that survives
  rotation and the user's position read off the loaded map
* Sample(Positioning+AR): new `AR in Compose` sample — the AR view in Compose on the simulated location
  source
* Sample(Map): the Levels sample restores the camera and active level across screen recreation
* Map: `UserLocationManager.locationState` and `locationStates` report whether the position the map shows
  is still current
* Map/GeoAR: initial POI loading reports errors and times out instead of hanging
* SDKs: every public error type declares a non-null `message`

### Changed

* Pos(VPS Local): `com.getwemap.sdk.positioning:wemap-vps-local` is published to the public Wemap Maven
  repository, on a version of its own — `1.0.0-alpha.4`, not `1.0.0-beta.1`. Its whole API is
  `@AlphaVpsLocalApi` and does not follow semantic versioning
* Sample(Map): the Custom credits sample customizes the size, border and position of the credits button,
  and styles the screen's own controls to match
* Samples: every sample's description is rewritten, and location sources are chosen from a
  `LocationSourceType` enum instead of an index into a string array

### Fixed

* Sample(Map+Positioning): the user location never went stale — the stale-timeout preference was read in
  the wrong unit. It is now `STALE_TIMEOUT_SECONDS`, defaulting to `5`
* Sample(Map+Positioning): the VPS screens showed a black screen instead of the map on some devices, and
  the scan view ran at a few frames per second on mid-range ones

### Compatibility

* Android 6.0 (API 23) or newer — Android 7.0 (API 24) for the VPS and AR apps
* Kotlin 2.2 or newer
* Android Gradle Plugin 8.13 or newer

## [0.29.2](https://github.com/wemap/wemap-sdk-sample-apps-android/releases/tag/0.29.2)

### Fixed

* Map: Map stuck in loading state after repeated instantiation (Compose)

## [0.29.1](https://github.com/wemap/wemap-sdk-sample-apps-android/releases/tag/0.29.1)

### Fixed

* GeoAR: hideAllPOIs doesn't work if called on geoARViewLoaded callback
* Map: blue dot missing the very first coordinate received
* Map: blue dot is not updated after location source switch

## [0.29.0](https://github.com/wemap/wemap-sdk-sample-apps-android/releases/tag/0.29.0)

### Added

* Map: allow overriding (i) button + add a new CustomCredits sample
* GeoAR: add ability to disable navigation arrows
* Pos(VPS): Split inclination angle constant in two (background/foreground) for VPS scan

### Changed

* Map: make WemapMapView class open to allow subclassing
* Pos(VPS): Foreground scan minimum inclination angle changed from 80 to 65 degrees by default

### Dependencies

* Pos(VPS)
  * ARCore 1.53.0 -> 1.54.0
* GeoAR
  * Camera 1.5.3 -> 1.6.1

## [0.28.2](https://github.com/wemap/wemap-sdk-sample-apps-android/releases/tag/0.28.2)

### Fixed

* Pos(VPS): Conveyor detected multiple times in a row
* Core: map matching failed and recalculated itinerary
* Core: handle unknown Step.kind with generic instruction

## [0.28.1](https://github.com/wemap/wemap-sdk-sample-apps-android/releases/tag/0.28.1)

### Changed

* All: migrate to kotlin DSL from groovy
* GeoAR: improve navigation objects loading

### Fixed

* GeoAR: memory crash on long itinerary generation
* GeoAR: crash due to memory leak of a ViewNode on some devices

## [0.28.0](https://github.com/wemap/wemap-sdk-sample-apps-android/releases/tag/0.28.0)

### Breaking changes

* SDKs: due to RxJava -> Coroutines migration all the RxJava types were replaced by Coroutine alternatives
* Pos(VPS)
  * Removed deprecated `WemapVPSARCoreLocationSource.checkVPSAvailability`. Use `WemapVPSARCoreLocationSource.isVPSAvailableAt` instead.

### Added

* Core: Return POI.externalData as generic data

### Changed

* SDKs: replace RxJava by Coroutines

### Fixed

* SDKs: show/hide POIs works unstable
* Core(Offline): very long execution of sortPOIs by time or distance method
* Core: some internal class references left after exiting MapView and reused for another MapView

### Removed

* SDKs: remove PositioningSDK(Polestar)

### Dependencies

* Core
  * Removed RxJava
  * Removed RxAndroid
  * Removed Retrofit Adapter RxJava
  * Added Coroutines 1.10.2
* GeoAR
  * Camera 1.5.2 -> 1.5.3
* Pos(VPS)
  * ARCore 1.52.0 -> 1.53.0
* Pos(Adaptive)
  * PlayServices Base 18.9.0 -> 18.10.0
* Removed Pos(Polestar)
  * Removed NAOSDK

## [0.27.1](https://github.com/wemap/wemap-sdk-sample-apps-android/releases/tag/0.27.1)

### Changed

* GeoAR: improve navigation objects loading

### Fixed

* GeoAR: memory crash on long itinerary generation
* GeoAR: crash due to memory leak of a ViewNode on some devices

## [0.27.0](https://github.com/wemap/wemap-sdk-sample-apps-android/releases/tag/0.27.0)

### Breaking changes

* Pos(VPS)
  * Added background scan to improve general system stability. For more info please check our [VPS best practices guide][vps-best-practices]
* Core
  * `Coordinate`
    * `val accuracy: Float` changed to `val accuracy: Float?`. Null is returned if there is no accuracy.
    * `val bearing: Float` changed to `val bearing: Float?`. Null is returned if there is no bearing.
  * Removed `Step.Extras` data class.
  * Removed `LevelChange` data class. All related properties are now available in `Step` data class.
  * Removed `LevelChangeType` sealed class. Use `Step.Kind` instead.
  * `Direction` sealed class replaced by `Step.Direction`.
  * `ItinerarySearchOptions` data class replaced by `ItinerarySearchRules`. So `searchOptions` parameter replaced everywhere to `searchRules` accordingly.
* Map
  * Removed `OutOfActiveLevelStyle` data class. Now you can only specify opacity of the user indicator when user is not on the active level by `UserLocationViewStyles.outOfActiveLevelOpacity`.
  * `UserLocationViewStyle` data class replaced by `UserLocationViewStyles`.
  * `UserLocationManager.userLocationViewStyle: UserLocationViewStyle` changed to `UserLocationManager.userLocationViewStyles: UserLocationViewStyles`.
  * `WemapMapSDK.loadLocalMapData(fromZip zip: URL)` moved to `IPackdataManager.loadMapData(fromZip zip: File)`

### Added

* Core: add AND and OR logic for filter by tags
* Map: ability to download and check for available updates of offline packdata
* Core: add support for custom rules for itineraries
* Core: expose `extraMedias` of POI
* Map: add support for stale state and accuracy ring of user location indicator
* Pos(VPS): Add support for Conveying in elevators
* SampleApp(Map+Pos[VPS]): add haptic feedback on successful scan (success) and on positioning lost (error), also add it on background scan success when state is degraded.
* Pos(VPS): expose raw camera tracking state from ARCore
* Pos(VPS): Force a re-scan if user moves away itinerary
* Pos(VPS): add background scan to improve general system stability. Please check our [VPS best practices guide][vps-best-practices].
  Background scan will be started based on different conditions like:
  * distance traveled
  * time passed since last successful VPS scan
  * quality of relative positioning

### Fixed

* Map: Itinerary recalculation infinite loop
* Map+Pos(VPS): blue dot don't turn gray on notPositioning

### Dependencies

* Plugins
  * Gradle 8.13.0 -> 8.13.2
* Map
  * MapLibre 12.0.1 -> 12.2.2
* AR
  * Camera2 1.5.0 -> 1.5.2
* Pos(VPS)
  * ARCore 1.50.0 -> 1.52.0

## [0.26.3](https://github.com/wemap/wemap-sdk-sample-apps-android/releases/tag/0.26.3)

### Added

* SampleApp(Map+Pos[VPS]): add an example of slowConnectionDetected error
* Pos(VPS): allow to change slowConnectionDetected time interval

### Fixed

* Pos(Polestar): 16 KB Google Play incompatibility (by update NAOSDK to 4.12.2)

### Dependencies

* Pos(Polestar)
  * NAOSDK 4.11.16.1 -> 4.12.2

## [0.26.1](https://github.com/wemap/wemap-sdk-sample-apps-android/releases/tag/0.26.1)

### Fixed

* Map: levels on some styles are not well handled

## [0.26.0](https://github.com/wemap/wemap-sdk-sample-apps-android/releases/tag/0.26.0)

### Breaking changes

* SDKs: minimum Android SDK increased from 21 to 23

### Changed

* All: compile and target SDKs changed from 35 to 36

### Fixed

* Pos(VPS): fix orientation/position jump when location source is paused/resumed (i.e. when app is back from background)
* Samples(VPS): attempt to load the map without VPS will crash the app

### Removed

* support for android minimum SDKs 21 and 22

### Dependencies

* Core
  * RxJava 3.1.11 -> 3.1.12
* Map
  * MapLibre 11.13.5 -> 12.0.1

## [0.25.0](https://github.com/wemap/wemap-sdk-sample-apps-android/releases/tag/0.25.0)

### Added

* GeoAR: add functionality for dynamically adding/removing PoIs

### Dependencies

* Map
  * MapLibre 11.13.1 -> 11.13.5
* Pos(Adaptive)
  * PlayServices Base 18.8.0 -> 18.9.0
* Pos(Polestar)
  * NAOSDK 4.11.16 -> 4.11.16.1

## [0.24.2](https://github.com/wemap/wemap-sdk-sample-apps-android/releases/tag/0.24.2)

### Behavioral changes

* Pos(VPS): all `LocationSourceListener` methods as well as `WemapVPSARCoreLocationSourceListener` are now executed on a dedicated executor. On main executor if `listenerExecutor` is not specified.

### Added

* Pos(VPS): add ability to specify executor for location source listener updates and vps listener updates

### Changed

* Pos(VPS): rework VPS system threading
  * this limits random divergencies and drift of VPS relative positioning

### Dependencies

* Plugins
  * Gradle 8.12.0 -> 8.13.0
* Map
  * MapLibre 11.13.0 -> 11.13.1
* AR
  * Camera2 1.4.2 -> 1.5.0
* Pos(Adaptive)
  * PlayServices Base 18.7.2 -> 18.8.0

## [0.24.0](https://github.com/wemap/wemap-sdk-sample-apps-android/releases/tag/0.24.0)

### Added

* Samples(Pos+AR): add sample application to demo PosSDK + GeoAR
* Pos(Android-Fused-Adaptive): add Android-Fused-Adaptive GMS+GPS library
* GeoAR: add GeoAR library

### Changed

* SDKs: migrate to common dependency file

### Fixed

* Pos(Fused-GMS): fused-gms not stopping

### Dependencies

* Plugins
  * Gradle 8.9.1 -> 8.12.0
* Core
  * Retrofit 2.11.0 -> 3.0.0
  * Adapter RxJava 2.11.0 -> 3.0.0
* Map
  * MapLibre 11.8.8 -> 11.13.0
* VPS
  * ARCore 1.48.0 -> 1.50.0

## [0.23.1](https://github.com/wemap/wemap-sdk-sample-apps-android/releases/tag/0.23.1)

### Fixed

* MapSDK: remaining step distance is missing in NavigationInfo

## [0.23.0](https://github.com/wemap/wemap-sdk-sample-apps-android/releases/tag/0.23.0)

### Added

* PosSDK(VPS): Position extrapolation when conveyor is detected
* MapSDK: expose drawn itineraries of ItineraryManager
* Samples: new full-featured Map+Pos(VPS) sample app
* SDKs: logging the use of public API. Enabled by default. To disable `Logger.level = Log.WARNING`

### Changed

* MapSDK: various resource usage optimizations
* PosSDK(VPS): improve quality of VPS recognition and resource usage
* MapSDK: change default color of itinerary and user location (`#2F7DE1`)

### Fixed

* MapSDK: crash on destroy map view which is not loaded yet
* PosSDK(VPS): immediate startScan after LS.start() doesn't work
* MapSDK: limit infinite navigation recalculation issue
* Samples: fix UI overlapping on some devices

### Dependencies

* Map
  * MapLibre 11.8.6 -> 11.8.8
* Polestar
  * NAOSDK 4.11.15 -> 4.11.16

## [0.22.3](https://github.com/wemap/wemap-sdk-sample-apps-android/releases/tag/0.22.3)

### Fixed

* PosSDK(VPS): fix unnecessary request for rescan on exit from conveyor

## [0.22.2](https://github.com/wemap/wemap-sdk-sample-apps-android/releases/tag/0.22.2)

### Changed

* MapExample: rework Points of Interest sample

### Fixed

* MapSDK: filtered or hidden POIs are still clickable
* MapSDK: showAllPOIs method is not working as expected
* MapSDK: crash on unselect many POIs at the same time
* Samples: fix UI overlapping on Pixel 8 and devices with similar config

## [0.22.1](https://github.com/wemap/wemap-sdk-sample-apps-android/releases/tag/0.22.1)

### Added

* MapSDK: write to logs and throw exception if map property accessed when map is destroyed or not yet loaded

### Fixed

* SDKs: Kotlin incompatibility with versions 1.9.x

### Dependencies

* All
  * Core-ktx 1.15.0 -> 1.16.0
* Core
  * Serialization 1.8.0 -> 1.6.3 (to be backward compatible with Kotlin 1.9.23)

## [0.22.0](https://github.com/wemap/wemap-sdk-sample-apps-android/releases/tag/0.22.0)

### Added

* CoreSDK: Enhance offline graph calculation with more considerations
  * Added new option [`ItinerarySearchOption.isWheelchair`][5]

### Dependencies

* Map
  * MapLibre 11.8.4 -> 11.8.6

## [0.21.0](https://github.com/wemap/wemap-sdk-sample-apps-android/releases/tag/0.21.0)

### Added

* SDKs: any LocationSource can project user coordinate on the graph or itinerary
* PosSDK(VPS): Add ability to set itinerary from outside of SDK to VPSLocationSource
* MapSDK: accept already drawn itinerary as a new navigation

### Fixed

* PosSDK(VPS): level is changed few times in a row when scanned image from another level
* PosSDK(VPS): stability improvements

### Deprecated

* CoreSDK
  * `SimulatorLocationSource.constructor(options: SimulationOptions)` is replaced by `SimulatorLocationSource.constructor(mapData: MapData, options: SimulationOptions)`. If you continue to use deprecated method, user location projection on the graph will not work.
  * `LocationSourceListener.onError(error: Error)` is replaced by `LocationSourceListener.onError(error: Throwable)`.
* PosSDK(VPS)
  * `WemapVPSARCoreLocationSource.constructor(context: Context, serviceUrl: String)` is replaced by `VPSARKitLocationSource.constructor(context: Context, mapData: MapData)`. If you continue to use deprecated method, user location projection on the graph will not work.
  * `WemapVPSARCoreLocationSourceListener.onError(error: WemapVPSARCoreLocationSourceError)` will be removed. VPS Location Source errors are now forwarded to `LocationSourceListener.onError(error: Throwable)` if VPS is used on its own, or to `UserLocationManagerListener.onError(error: Throwable)` when used with the `MapSDK`.
* PosSDK(Polestar)
  * `PolestarLocationSource.constructor(context: Context, polestarApiKey: String)` is replaced by `PolestarLocationSource.constructor(context: Context, mapData: MapData, polestarApiKey: String)`. If you continue to use deprecated method, user location projection on the graph will not work.
* PosSDK(Fused-GMS)
  * `GmsFusedLocationSource.constructor(context: Context)` is replaced by `GmsFusedLocationSource.constructor(context: Context, mapData: MapData)`. If you continue to use deprecated method, user location projection on the graph will not work.

### Dependencies

* Plugins
  * Gradle 8.9.0 -> 8.9.1
* Map
  * MapLibre 11.8.2 -> 11.8.4

## [0.20.3](https://github.com/wemap/wemap-sdk-sample-apps-android/releases/tag/0.20.3)

### Added

* MapSDK: write to logs and throw exception if map property accessed when map is destroyed or not yet loaded

## [0.20.2](https://github.com/wemap/wemap-sdk-sample-apps-android/releases/tag/0.20.2)

### Changed

* PosSDK(VPS): send images in color by default for VPS

### Fixed

* MapSDK: sometimes level switches too early
* MapSDK: crash on destroy mapView before loading is finished
* Examples(VPS): map view overlapped by surface view even if visibility == INVISIBLE on some devices
* Examples(VPS): ARCore related crash on Samsung S8
* MapSDK: crash on attempt to add the same itinerary twice (as navigation and as itinerary)

### Dependencies

* Plugins
  * Gradle 8.8.0 -> 8.9.0
* Map
  * MapLibre 11.8.1 -> 11.8.2
* VPS
  * ARCore 1.47.0 -> 1.48.0

## [0.20.1](https://github.com/wemap/wemap-sdk-sample-apps-android/releases/tag/0.20.1)

### Fixed

* CoreSDK: arrived callback is triggered even if user is on another level

### Deprecated

* CoreSDK
  * `WemapCoreSDK.setEnvironment(environment: IEnvironment): Boolean` will be changed to `WemapCoreSDK.setEnvironment(environment: IEnvironment)`
  * `WemapCoreSDK.setItinerariesEnvironment(environment: IEnvironment): Boolean` will be changed to `WemapCoreSDK.setItinerariesEnvironment(environment: IEnvironment)`

### Dependencies

* Map
  * MapLibre 11.8.0 -> 11.8.1

## [0.20.0](https://github.com/wemap/wemap-sdk-sample-apps-android/releases/tag/0.20.0)

### Added

* PosSDK(VPS): ability to check distance to VPS coverage
  * [`WemapVPSARCoreLocationSource.distanceToVPSCoverageFrom(coordinate: Coordinate): Single<Double>`][1]
* CoreSDK: ability to project user position on the graph
  * Disabled by default. To enable use [`CoreConstants.USER_LOCATION_PROJECTION_ON_GRAPH_ENABLED = true`][2], before `WemapMapView` instance creation.

### Deprecated

* PosSDK(VPS)
  * [`WemapVPSARCoreLocationSource.checkVPSAvailability(location: Location)`][3] changed to [`WemapVPSARCoreLocationSource.isVPSAvailableAt(coordinate: Coordinate)`][4]

### Dependencies

* Plugins
  * Gradle 8.7.3 -> 8.8.0
* Core
  * Serialization 1.7.3 -> 1.8.0
  * KotlinMath 1.5.3 -> 1.6.0
* Map
  * MapLibre 11.7.1 -> 11.8.0
* VPS
  * ARCore 1.46.0 -> 1.47.0

## [0.19.2](https://github.com/wemap/wemap-sdk-sample-apps-android/releases/tag/0.19.2)

### Added

* Examples: add new sample app to demonstrate VPS LS without Map

### Fixed

* PosSDK(VPS): VPS scan doesn't work on some Xiaomi devices

### Removed

* CoreSDK: unused `ItineraryError` class

## [0.19.1](https://github.com/wemap/wemap-sdk-sample-apps-android/releases/tag/0.19.1)

### Added

* CoreSDK: add availability to specify the language for navigation instructions
* CoreSDK: add navigation instruction translations to Dutch, German, Portuguese and Russian

### Changed

* SDKs: improve logger and add category, type

### Dependencies

* Plugins
  * Kotlin 2.0.0 -> 2.0.20
* Map
  * MapLibre 11.6.1 -> 11.7.1

## [0.19.0](https://github.com/wemap/wemap-sdk-sample-apps-android/releases/tag/0.19.0)

### Breaking changes

* CoreSDK
  * Removed `NavigationOptions.StopOptions` data class
    * `NavigationOptions.StopOptions.stopWhenArrivedAtDestination: Boolean` moved to `NavigationOptions.stopWhenArrivedAtDestination: Boolean`
    * `NavigationOptions.StopOptions.stopDistanceThreshold: Float` moved to `NavigationOptions.arrivedDistanceThreshold: Float`
  * `NavigationOptions(stopNavigationOptions: StopOptions, userPositionThreshold: Float, navigationRecalculationTimeInterval: Long)` changed to `NavigationOptions(stopWhenArrivedAtDestination: Boolean, arrivedDistanceThreshold: Float, userPositionThreshold: Float, navigationRecalculationTimeInterval: Long)`

### Added

* CoreSDK: remaining/traveled distance is calculated according to the user's projection constant

### Changed

* PosSDK(VPS): Use jpg images for VPS by default
* PosSDK(VPS): minInclinationAngle default is 65 degrees

### Dependencies

* Plugins
  * Gradle 8.7.1 -> 8.7.3
* Core
  * RxJava 3.1.9 -> 3.1.10
* Map
  * MapLibre 11.5.2 -> 11.6.1

## [0.18.1](https://github.com/wemap/wemap-sdk-sample-apps-android/releases/tag/0.18.1)

### Fixed

* CoreSDK: handle level change type - incline plane

## [0.18.0](https://github.com/wemap/wemap-sdk-sample-apps-android/releases/tag/0.18.0)

### Breaking changes

* MapSDK
  * By default it is possible to select only one POI at a time. To enable multiple POIs selection, you have to change `selectionMode` to `MULTIPLE` in `PointOfInterestManager`.
  * `PointOfInterestManager.isSelectionEnabled` changed to `isUserSelectionEnabled`
    * Now this option applies only to the user actions on the map. Programmatically you're still able to select/unselect POIs
  * `MapConstants` properties moved to `CoreConstants`:
    * `ITINERARY_RECALCULATION_ENABLED`
    * `USER_LOCATION_PROJECTION_ON_ITINERARY_ENABLED`
  * `OnActiveLevelChangeListener` and `OnBuildingFocusChangeListener` merged into one `BuildingManagerListener`:
    * `OnActiveLevelChangeListener.onActiveLevelChange(building: Building, level: Level)` changed to `BuildingManagerListener.onActiveLevelChanged(building: Building, level: Level)`
    * `OnBuildingFocusChangeListener.onBuildingFocusChange(building: Building?)` changed to `BuildingManagerListener.onFocusedBuildingChanged(building: Building?)`
  * `WemapMapView` changed:
    * `fun getWemapMapAsync(callback: (mapView: WemapMapView, map: MapLibreMap, data: MapData) -> Unit)` changed to `fun getMapViewAsync(callback: (mapView: WemapMapView, map: MapLibreMap, style: Style, data: MapData) -> Unit)`
    * `val pointOfInterestManager` changed type from `PointOfInterestManager` to `MapPointOfInterestManager`
    * `val navigationManager` changed type from `NavigationManager` to `MapNavigationManager`
      * `isSelectionEnabled` changed to `isUserSelectionEnabled`. Also changed its logic. Previously this property was used to disable all ways to selecting POIs - programmatically and by user clicking on POI on the map.
        Now this property applies only to user actions - if `isUserSelectionEnabled = false` - user will not be able to select POI, but POI can still be selected programmatically.
      * `func startNavigation(origin: Coordinate?, destination: Coordinate, travelMode: TravelMode, options: NavigationOptions, searchOptions: ItinerarySearchOptions, timeout: DispatchTimeInterval) -> Single<Itinerary>` changed to `func startNavigation(origin: Coordinate?, destination: Coordinate, travelMode: TravelMode, options: NavigationOptions, searchOptions: ItinerarySearchOptions, timeout: DispatchTimeInterval) -> Single<Navigation>`
      * `func startNavigation(_ itinerary: Itinerary, options: NavigationOptions, searchOptions: ItinerarySearchOptions) -> Single<Itinerary>` changed to `func startNavigation(_ itinerary: Itinerary, options: NavigationOptions, searchOptions: ItinerarySearchOptions) -> Single<Navigation>`
      * `func stopNavigation() -> Result<Itinerary, NavigationError>` changed to `func stopNavigation() -> Result<Navigation, Error>`
  * `OnWemapMapReadyCallback.onMapLoaded(mapView: WemapMapView, map: MapLibreMap, data: MapData)` changed to `OnWemapMapReadyCallback.onMapViewReady(mapView: WemapMapView, map: MapLibreMap, style: Style, data: MapData)`
  * `BuildingManager` changed:
    * removed:
      * `fun addOnBuildingFocusChangeListener(listener: OnBuildingFocusChangeListener)`
      * `fun removeOnBuildingFocusChangeListener(listener: OnBuildingFocusChangeListener)`
      * `fun addOnActiveLevelChangeListener(listener: OnActiveLevelChangeListener)`
      * `fun removeOnActiveLevelChangeListener(listener: OnActiveLevelChangeListener)`
    * added:
      `fun addListener(listener: BuildingManagerListener): Boolean`
      `fun removeListener(listener: BuildingManagerListener): Boolean`
  * `LocationManager` renamed to `UserLocationManager`
    * `var source: LocationSource` renamed to `var locationSource: LocationSource`
  * Removed `BuildingData`
  * Moved from `WemapMapSDK` to `WemapCoreSDK`:
    * `Category`
    * `Tag`
    * `UseTags`
    * `SimulatorLocationSource`
    * `SimulationOptions`
    * `Extras` moved to `MapData.Extras`
    * `PointOfInterestManager` class changed to interface `IPointOfInterestManager`
      * `fun addPointOfInterestManagerListener(listener: PointOfInterestManagerListener)` changed to `fun addListener(listener: PointOfInterestManagerListener): Boolean`
      * `fun removePointOfInterestManagerListener(listener: PointOfInterestManagerListener)` changed to `fun removeListener(listener: PointOfInterestManagerListener): Boolean`
    * `PointOfInterestManagerListener`
    * `PointOfInterestWithInfo` changed from `Pair<PointOfInterest, ItineraryInfo>` to `Pair<PointOfInterest, ItineraryInfo?>`
    * `NavigationManager` class changed to interface `INavigationManager`
      * `fun addNavigationManagerListener(listener: NavigationManagerListener)` changed to `fun addListener(listener: NavigationManagerListener): Boolean`
      * `fun removeNavigationManagerListener(listener: NavigationManagerListener)` changed to `fun removeListener(listener: NavigationManagerListener): Boolean`
    * `NavigationManagerListener`
      * `fun onArrivedAtDestination(itinerary: Itinerary)` changed to `fun onArrivedAtDestination(navigation: Navigation)`
      * `fun onNavigationRecalculated(itinerary: Itinerary)` changed to `fun onNavigationRecalculated(navigation: Navigation)`
      * `fun onNavigationStarted(itinerary: Itinerary)` changed to `fun onNavigationStarted(navigation: Navigation)`
      * `fun onNavigationStopped(itinerary: Itinerary)` changed to `fun onNavigationStopped(navigation: Navigation)`
    * `NavigationError`
      * `failedToAddItineraryToMap` removed
      * `failedToRemoveItineraryFromMap` renamed to `failedToRemoveNavigation`
    * `NavigationOptions`
      * `val cameraMode: Int?` removed. You can use `mapView.locationManager.cameraMode` instead
      * `val itineraryOptions: ItineraryOptions` removed. Now it should be provided as independent parameter to `MapNavigationManager.startNavigation()`
      * `val renderMode: Int?` removed. You can use `mapView.locationManager.renderMode` instead
      * `val zoomWhileTracking: Double?` removed. You can use `mapView.zoomWhileTracking` instead
* CoreSDK
  * `ServiceFactory`
    * To obtain an instance implementing `IItineraryService` use `ServiceFactory.getItineraryService()` instead of `ServiceFactory.createService(IItineraryService::class.java)`
    * To obtain an instance implementing `IPointOfInterestService` use `ServiceFactory.getPointOfInterestService()` instead of `ServiceFactory.createService(IPointOfInterestService::class.java)`
  * `LocationSourceListener`
    * `fun onLocationChanged(location: Coordinate)` renamed to `fun onCoordinateChanged(coordinate: Coordinate)`
    * `fun onError(error: Error?)` changed to `fun onError(error: Error)`
* PosSDK(VPS)
  * `WemapVPSARCoreLocationSource` changed:
    * `val listeners: MutableSet<WemapVPSARCoreLocationSourceListener>` renamed to `val vpsListeners: MutableSet<WemapVPSARCoreLocationSourceListener>`
    * `fun bind(surfaceView: SurfaceView)` changed to `fun bind(context: Context, surfaceView: SurfaceView)`
    * `ScanReason` renamed to `NotPositioningReason`
    * `State` cases changed accordingly:
      * `SCAN_REQUIRED` renamed to `NOT_POSITIONING`
      * added `DEGRADED_POSITIONING`
      * `NORMAL` renamed to `ACCURATE_POSITIONING`
      * removed `NO_TRACKING`

### Added

* PosSDK(VPS): Enhancement of lifecycle
* CoreSDK: add single PoI selection mode and it is used by default (instead of multiple PoIs selection)
* MapSDK: make camera mode and render mode accessible directly from LocationManager
* MapSDK: make PoIs loaded before returning Map async
* MapSDK: Make the camera zoom when user tracking mode is changed to follow/tracking
* MapSDK: Set userTrackingMode to None when BuildingManager.setLevel is called
* PosSDK(VPS): Trigger the reason of rescan necessary. Ex.: because of conveying detected

### Changed

* CoreSDK: Remove maths duplicates in favour of dev.romainguy.kotlin.math

### Fixed

* CoreSDK: handle sorting by graph distance/duration error in BE response
* MapSDK: getting navigation failed error twice after disposing map view
* Samples: sometimes levels switcher doesn't show levels at startup
* Samples: memory leaks

### Dependencies

* Android SDK 34 -> 35
* Gradle-Wrapper 8.6 -> 8.9
* Plugins
  * Kotlin 1.9.0 -> 2.0.0
  * Gradle 8.4.1 -> 8.7.1
  * Serialization 1.8.20 -> 2.0.0
* Core
  * RxJava 3.1.8 -> 3.1.9
  * Turf 6.0.0 -> 6.0.1
  * Serialization 1.6.3 -> 1.7.3
  * GeoJSON 6.0.0 -> 6.0.1
  * KotlinMath 1.5.3
* Map
  * MapLibre 11.0.0 -> 11.5.2
* Fused-GMS
  * GMS 21.2.0 -> 21.3.0
* VPS
  * ARCore 1.43.0 -> 1.46.0

## [0.17.0](https://github.com/wemap/wemap-sdk-sample-apps-android/releases/tag/0.17.0)

### Breaking changes

* Due to migration from MapLibre 10.3.1 to [11.0.0][0] additional changes needed:
  * Change package of all classes from `com.mapbox.mapboxsdk` to `org.maplibre.android`. This means you will need to fix your imports.
    > To migrate:
    > In your imports in each of your project files, replace `com.mapbox.mapboxsdk.` with `org.maplibre.android.*`.
  * Rename several classes to no longer contain the word "Mapbox". You will need to migrate by renaming references.
    > To migrate:  
    > Each affected occurrence will be marked as an error during compilation. Replace each occurrence of "Mapbox" with "MapLibre" and let your IDE do the import.
    >
    > These are the most important classes that have been renamed:
    >
    > * `Mapbox` → `MapLibre`
    > * `MapboxMap` → `MapLibreMap`
  * Turf and GeoJson: Change package prefix from `com.mapbox.*` to `org.maplibre.*`.

### Added

* PosSDK: Add "isAvailable" method to LocationSource

### Fixed

* MapSDK: Multi-level itinerary segments are shown for all levels
* PosSDK(VPS): Switch to SCAN_REQUIRED state when user is static in an elevator or escalator in navigation mode

### Dependencies

* Core
  * Turf 5.9.0 -> 6.0.0
  * GeoJson 5.9.0 -> 6.0.0
* Map
  * MapLibre 10.3.1 -> [11.0.0][0]
* Examples
  * PluginAnnotation 2.0.2 -> 3.0.0

## [0.16.1](https://github.com/wemap/wemap-sdk-sample-apps-android/releases/tag/0.16.1)

### Fixed

* MapSDK: buildings that are not related to the current map have been loaded

## [0.16.0](https://github.com/wemap/wemap-sdk-sample-apps-android/releases/tag/0.16.0)

### Breaking changes

* `NavigationInstructions` class has been moved from `com.getwemap.sdk.map.navigation.instructions` to `com.getwemap.sdk.core.navigation.instructions`
* `Direction` class has been moved from `com.getwemap.sdk.map.navigation.instructions` to `com.getwemap.sdk.core.navigation.instructions`
* `Step.getNavigationInstructions` has been moved from `com.getwemap.sdk.map.extensions` to `com.getwemap.sdk.core.model.entities`

### Added

* CoreSDK: expose mediaUrl, mediaType of POI

### Changed

* CoreSDK: move Step.getNavigationInstructions to CoreSDK

### Dependencies

* Gradle 8.3.2 -> 8.4.1
* Core-ktx 1.12.0 -> 1.13.1
* Map
  * MapLibre 10.3.0 -> 10.3.1
* VPS
  * ARCore 1.42.0 -> 1.43.0

## [0.15.9](https://github.com/wemap/wemap-sdk-sample-apps-android/releases/tag/0.15.9)

### Fixed

* CoreSDK: sortPOIsByGraphDistance/Duration doesn't work in some cases

## [0.15.8](https://github.com/wemap/wemap-sdk-sample-apps-android/releases/tag/0.15.8)

### Added

* CoreSDK: navigation instruction translations to Dutch, German, Portuguese and Russian

## [0.15.7](https://github.com/wemap/wemap-sdk-sample-apps-android/releases/tag/0.15.7)

### Fixed

* CoreSDK: handle level change type - incline plane

## [0.15.4](https://github.com/wemap/wemap-sdk-sample-apps-android/releases/tag/0.15.4)

### Fixed

* PosSDK(VPS): Switch to SCAN_REQUIRED state when user is static in an elevator or escalator in navigation mode
* PosSDK(VPS): Change VPS request timeout to 20s

## [0.15.2](https://github.com/wemap/wemap-sdk-sample-apps-android/releases/tag/0.15.2)

### Fixed

* MapSDK: buildings that are not related to the current map have been loaded

## [0.15.1](https://github.com/wemap/wemap-sdk-sample-apps-android/releases/tag/0.15.1)

### Fixed

* MapSDK: hideAllPOIs() and showAllPOIs() does not work
* CoreSDK: accept VPS endpoint without '/' at the end

## [0.15.0](https://github.com/wemap/wemap-sdk-sample-apps-android/releases/tag/0.15.0)

### Breaking changes

* `WemapCoreSDK.name` has been renamed to `WemapCoreSDK.NAME`
* `MapConstants` has been moved from `com.getwemap.sdk.map` to `com.getwemap.sdk.map.helpers`
* `Coordinate.distanceTo(other: Coordinate): Float?` has been changed to `Coordinate.distanceTo(other: Coordinate): Double?`
* `Itinerary.distance: Float` has been changed to `Itinerary.distance: Double`
* `Leg.distance: Float` has been changed to `Leg.distance: Double`
* `LevelChange.direction: Direction` has been changed to `LevelChange.direction: Incline`
* `Projection.distance: Float` has been changed to `Projection.distance: Double`
* `Segment.distance: Float` has been changed to `Segment.distance: Double`
* `Step` has been changed:
  * `val angle: Double` has been changed to `val angle: Float`
  * `val previousBearing: Double` has been changed to `val previousBearing: Float`
  * `val nextBearing: Double` has been changed to `val nextBearing: Float`
  * `val isGate: Boolean` has been moved to `extras.isGate`
  * `val subwayEntranceName: String?` has been moved to `extras.subwayEntranceName`
* `ItinerariesParametersMultipleDestinations` has been renamed to `ItinerariesParametersMultiDestinations`
* `NavigationInfo` has been changed:
  * `val traveledDistance: Float` has been changed to `val traveledDistance: Double`
  * `val remainingDistance: Float` has been changed to `val remainingDistance: Double`
  * `val remainingStepDistance: Float?` has been changed to `val remainingStepDistance: Double?`
* `ItineraryInfo.distance: Float` has been changed to `ItineraryInfo.distance: Double`
* `Destination.coords: Coordinate` has been changed to `Destination.coordinate: Coordinate`
* `ItinerarySearchOptions` has been replaced everywhere from nullable parameter to parameter with a default value

### Added

* PosSDK(VPS): add checkVpsAvailability() method
* MapSDK: offline maps support

### Dependencies

* MapLibre 10.2.0 -> 10.3.0
* Gradle 8.3.1 -> 8.3.2
* Retrofit 2.10.0 -> 2.11.0
* Polestar
  * NAOSDK 4.11.14 -> 4.11.15
* VPS
  * ARCore 1.41.0 -> 1.42.0

## [0.14.4](https://github.com/wemap/wemap-sdk-sample-apps-android/releases/tag/0.14.4)

### Fixed

* CoreSDK: handle sorting by graph distance/duration error

## [0.14.2](https://github.com/wemap/wemap-sdk-sample-apps-android/releases/tag/0.14.2)

### Fixed

* MapSDK: centerToPOI fails if POI doesn't have level or there is no building in focus

## [0.14.1](https://github.com/wemap/wemap-sdk-sample-apps-android/releases/tag/0.14.1)

### Fixed

* MapSDK: allow POIs that are not attached to the building to be shown on the map

### Dependencies

* MapLibre 10.2.0 -> 10.3.0
* Retrofit 2.9.0 -> 2.10.0
* Gradle 8.3.0 -> 8.3.1
* Fused-GMS
  * GMS 21.1.0 -> 21.2.0

## [0.14.0](https://github.com/wemap/wemap-sdk-sample-apps-android/releases/tag/0.14.0)

### Breaking changes

* `NavigationInfo` and `NavigationInfoHandler` have been moved from `com.getwemap.sdk.map.navigation` to `com.getwemap.sdk.core.navigation`

### Added

* CoreSDK: add optional mapId parameter to ItineraryParameters

### Changed

* CoreSDK: Make NavigationInfoHandler usable without MapSDK

### Dependencies

* Serialization 1.6.2 -> 1.6.3
* Gradle 8.2.2 -> 8.3.0

## [0.13.0](https://github.com/wemap/wemap-sdk-sample-apps-android/releases/tag/0.13.0)

### Breaking changes

* `WemapVPSARCoreLocationSource.State.LIMITED_CORRECTION` has been removed
* `WemapMapView.onMapViewClickListener` property has been removed
  * `OnMapViewClickListener.onFeatureClick` method has been removed. Use `PointOfInterestManagerListener.onPointOfInterestSelected(poi: PointOfInterest)` or `PointOfInterestManagerListener.onPointOfInterestClicked(poi: PointOfInterest)` instead.
* `WemapMapSDK` has been changed:
  * `setEnvironment(environment: IEnvironment)` has been moved to `WemapCoreSDK.setEnvironment(environment: IEnvironment)`
  * `map(id: Int, token: String): Single<MapData>` has been renamed to `mapData(id: Int, token: String): Single<MapData>`
* `ItinerariesResponse` has been changed:
  * `val from: Coordinate` has been removed
  * `val to: Coordinate` has been removed
  * `val error: String?` has been replaced by `val status: Status`
* `Itinerary` has been changed:
  * `val from: Coordinate` has been renamed to `val origin: Coordinate`
  * `val to: Coordinate` has been renamed to `val destination: Coordinate`
  * `val mode: TravelMode` has been renamed to `val transitMode: TravelMode`
* `ItinerarySearchOptions` has been changed:
  * `val useStairs: Boolean` has been replaced by `val avoidStairs: Boolean`
  * `val useEscalators: Boolean` has been replaced by `val avoidEscalators: Boolean`
  * `val useElevators: Boolean` has been replaced by `val avoidElevators: Boolean`
* `Leg` has been changed:
  * `val from: Destination` has been renamed to `val start: Destination`
  * `val to: Destination` has been renamed to `val end: Destination`
  * `val mode: TravelMode` has been renamed to `val transitMode: TravelMode`
* `TravelMode` has been changed:
  * `WALK` has been changed to `Walk()`
  * `CAR` has been changed to `Car()`
  * `BIKE` has been changed to `Bike(preference: TravelMode.Preference)`
* `ItineraryParameters` has been changed:
  * `val waypoints: List<Coordinate>` has been replaced by `val origin: Coordinate` and `val destination: Coordinate`
  * `val mode: TravelMode` has been renamed to `val travelMode: TravelMode`
  * `val options: ItinerarySearchOptions` has been changed to `val searchOptions: ItinerarySearchOptions?`
* `ItinerariesParametersMultipleDestinations` has been changed:
  * `fromPOIs(origin: Coordinate, destinations: List<PointOfInterest>, mapID: Int, mode: TravelMode, searchOptions: ItinerarySearchOptions)` has been changed to `fromPOIs(origin: Coordinate, destinations: List<PointOfInterest>, mapID: Int, travelMode: TravelMode, searchOptions: ItinerarySearchOptions?)`
  * `fromCoordinates(origin: Coordinate, destinations: List<Coordinate>, mapID: Int?, mode: TravelMode, searchOptions: ItinerarySearchOptions)` has been changed to `fromCoordinates(origin: Coordinate, destinations: List<Coordinate>, mapID: Int?, travelMode: TravelMode, searchOptions: ItinerarySearchOptions?)`
* `ItineraryManager.getItineraries(from: Coordinate, to: Coordinate, mode: TravelMode, searchOptions: ItinerarySearchOptions)` has been changed to `ItineraryManager.getItineraries(origin: Coordinate, destination: Coordinate, travelMode: TravelMode, searchOptions: ItinerarySearchOptions?)`
* `NavigationManager` has been changed:
  * `startNavigation(from: Coordinate, to: Coordinate, options: NavigationOptions, timeout: Long, itinerarySearchOptions: ItinerarySearchOptions)` has been changed to `startNavigation(origin: Coordinate?, destination: Coordinate, travelMode: TravelMode, options: NavigationOptions, searchOptions: ItinerarySearchOptions?, timeout: Long)`
  * `startNavigation(itinerary: Itinerary, options: NavigationOptions, itinerarySearchOptions: ItinerarySearchOptions)` has been changed to  `startNavigation(itinerary: Itinerary, options: NavigationOptions, searchOptions: ItinerarySearchOptions?)`

### Added

* CoreSDK: Add FASTEST, SAFEST, TOURISM preferences for Bike travel mode
* MapSDK: expose pitch from the back office, take into account the initial value
* MapSDK: expose bearing from the back office, take into account the initial value

### Changed

* CoreSDK: migrate to Itineraries API v2
* MapSDK: replace onFeatureClick by onPOIClick

### Dependencies

* Itineraries API v1 -> v2
* Gradle 8.0.2 -> 8.2.2

## [0.12.0](https://github.com/wemap/wemap-sdk-sample-apps-android/releases/tag/0.12.0)

### Breaking changes

* `PointOfInterest` has been changed:
  * `latitude` has been moved to `coordinate.latitude`
  * `longitude` has been moved to `coordinate.longitude`
  * `levelID` has been moved to `coordinate.levels`
  * `latLng` has been moved to `coordinate.latLng`
* `ItineraryOptions` has been changed:
  * `width` has been moved to `indoorLine.width`
  * `opacity` has been moved to `indoorLine.opacity`
  * `color` has been moved to `ItineraryOptions.indoorLine.color`
  * `projectionOptions.width` has been moved by `projectionLine.width`
  * `projectionOptions.opacity` has been moved by `projectionLine.opacity`
  * `projectionOptions.color` has been moved by `projectionLine.color`
  * `projectionOptions.dashPattern` has been moved by `projectionLine.dashPattern`

### Added

* MapSDK: Add remaining distance to the step in Itinerary info of NavigationInfo
* MapSDK/CoreSDK: Let the possibility to sort PoIs by travel time/distance from UserPosition in a "batch" version
* MapSDK: Let the possibility to the developer to disable/enable PoI selection
* MapSDK: Add the possibility to change the user location icon dynamically
* MapSDK: ability to change color of outdoor part of itinerary

### Changed

* CoreSDK: use coordinate for POI instead of latitude, longitude and levelID

### Fixed

* MapSDK: filterByTag method do the opposite of the desired effect
* MapSDK: SDK version in the (i) button is not at the good version for Android
* MapSDK: building's active level is reset when viewport has significantly changed even if the building is still in focus
* MapSDK: outdoor part of itinerary is visible only when selected level 0
* MapSDK: blue dot greyed outdoor when camera is following the user

### Dependencies

* Polestar
  * NAOSDK 4.11.11 -> 4.11.14
* Fused-GMS
  * GMS 21.0.1 -> 21.1.0

## [0.11.0](https://github.com/wemap/wemap-sdk-sample-apps-android/releases/tag/0.11.0)

### Breaking changes

* `LocationSource` and `LocationSourceListener` have been moved from `com.getwemap.sdk.core` to `com.getwemap.sdk.core.location`
* `SimulatorLocationSource` has been moved from `com.getwemap.sdk.map.location` to `com.getwemap.sdk.map.location.simulation`
* `polestar`, `fused-gms` and `wemap-vps-arcore` libraries are moved from `com.getwemap.sdk.locationsources:` to `com.getwemap.sdk.positioning:`
  * `GmsFusedLocationSource` has been moved from `com.getwemap.sdk.locationsources` to `com.getwemap.sdk.positioning.fusedgms`
  * `PolestarLocationSource` has been moved from `com.getwemap.sdk.locationsources` to `com.getwemap.sdk.positioning.polestar`
  * `WemapVPSARCore*` classes have been moved from `com.getwemap.sdk.locationsources.vps.*` to `com.getwemap.sdk.positioning.wemapvpsarcore.*`

### Added

* MapSDK: have a method to startNavigation with itineraries as parameter
* Map+PosExample: sample app with WemapVPSARCoreLocationSource

### Changed

* Samples: update icons and names of sample apps
* MapSDK: Refactor (i) button popup

### Dependencies

* ARCore 1.40.0 -> 1.41.0
* LoggingInterceptor 4.11.0 -> 4.12.0
* Serialization 1.6.0 -> 1.6.2

## [0.10.0](https://github.com/wemap/wemap-sdk-sample-apps-android/releases/tag/0.10.0)

### Added

* PositioningExample: add an example app to demonstrate VPS functionality
* MapSDK: Create filter by tags
* MapSDK: Extend MapData with Extras

### Fixed

* MapSDK: fix automatic level change when CameraMode is not tracking
* MapSDK: automatic level switch on user movements freezes/lags the app

### Dependencies

* RxJava 3.1.7 -> 3.1.8
* ARCore 1.39.0 -> 1.40.0

## [0.9.0](https://github.com/wemap/wemap-sdk-sample-apps-android/releases/tag/0.9.0)

### Added

* MapSDK: Add helper method to translate step data into textual instructions
* CoreSDK: add itinerary search options for backend
* MapSDK: Take into account heading from LocationSource
* MapSDK: Add MapData.externalId
* MapSDK: Make MapData and its children Parcelable
* MapSDK: Add NavigationManager.isActive
* CoreSDK: Add PointOfInterest.coordinate
* MapSDK: Create a default GPS (fused) LocationSource

### Changed

* MapSDK: improve building selection implementation
* MapSDK: use Polestar recommendation to detect outdoor location
* MapSDK: revert back onFeatureClick listener method
* MapExample: simplify samples

### Fixed

* CoreSDK: fix CompressedCoordinateSerializer for indoor coordinates
* MapSDK: fix when an outdoor PoI is clicked, the event propagation is not stopped
* MapExample: Bluetooth permission is not asked in the sample app
* MapSDK: user position is not projected on stairs
* MapSDK: outdoors, the user's location annotation is displayed in gray

### Deprecated

* MapSDK: `OnMapViewClickListener.onFeatureClick` listener method has been deprecated and will be removed soon. Use `PointOfInterestManagerListener.onPointOfInterestSelected(poi: PointOfInterest)` instead.

### Dependencies

* Gradle 8.1.0 -> 8.0.2
* Core-ktx 1.10.1 -> 1.12.0
* RxJava 3.1.6 -> 3.1.7
* Serialization 1.5.1 -> 1.6.0

## [0.8.1](https://github.com/wemap/wemap-sdk-sample-apps-android/releases/tag/0.8.1)

### Fixed

* CoreSDK: Fix low frequency position updates (regression appeared in 0.8.0)

## [0.8.0](https://github.com/wemap/wemap-sdk-sample-apps-android/releases/tag/0.8.0)

We created a `PositioningSDK` to handle multiple sources of positioning. This corresponds to a new transitive dependency. Some positioning systems can be used on the shelf directly in v0.8 by

* `com.getwemap.sdk.locationsources:polestar:0.8.0`
* `com.getwemap.sdk.locationsources:fusedgms:0.8.0`

and used as:

``` kotlin
mapView.locationManager.apply {
    source = PolestarLocationSource(requireContext(), "emulator")
    // source = GmsFusedLocationSource(requireContext())
    isEnabled = true // To start the localization process
}
```

### Breaking changes

* `IndoorLocationProvider` has been renamed to `LocationSource` and moved from `com.getwemap.sdk.map.locationProviders` to `com.getwemap.sdk.core.LocationSource`
* `IndoorLocationProviderListener` has been renamed to `LocationSourceListener` and moved from `com.getwemap.sdk.map.locationProviders` to `com.getwemap.sdk.core.LocationSource`
* `Polestar` `onLocationChanged` should take into account `hasAltitude()` for proper calculation as shown below

    ``` kotlin
    override fun onLocationChanged(location: Location) {

        val coordinate = polestarLocationToCoordinate(location)
        listener?.onLocationChanged(coordinate)
    }

    fun polestarLocationToCoordinate(location: Location) : Coordinate {
        val standardLocation = Location("PoleStar")
        standardLocation.latitude = location.latitude
        standardLocation.longitude = location.longitude
        standardLocation.time = System.currentTimeMillis()

        val verticalAccuracy = location.extras?.getFloat("vertical_accuracy")
        val isOutdoor = !location.hasAltitude() || location.hasAltitude() && verticalAccuracy == -500f

        val altitude = location.altitude
        return Coordinate(standardLocation, if (isOutdoor) emptyList() else listOf((altitude / 5).toFloat()))
    }
    ```

* `OnMapViewClickListener.onFeatureClick(feature: Feature)` is removed in favor of `PointOfInterestManagerListener.onPointOfInterestSelected(poi: PointOfInterest)`.
  To receive events from `PointOfInterestManager` you have to implement interface `PointOfInterestManagerListener` and add it to manager by `mapView.pointOfInterestManager.addPointOfInterestManagerListener()`

### Added

* MapSDK: switch level automatically on selectPOI if shouldCenter is true
* MapSDK: add new events when a POI is selected/unselected

### Fixed

* MapSDK: Stop event did not reach even if remaining distance is less than threshold
* MapSDK: Navigation info is wrong when itinerary contains indoor and outdoor parts
* MapSDK: multi-level itinerary is shown for every levels at the initialization
* MapSDK: click on the PoI symbol (shape) does not select the PoI

### Dependencies

* Kotlin 1.8.21 -> 1.9.0
* Gradle 7.4.2 -> 8.1.0

## [0.7.2](https://github.com/wemap/wemap-sdk-sample-apps-android/releases/tag/0.7.2)

### Fixed

* CoreSDK: fix pointOfInterestManager.getPOIs()

## [0.7.1](https://github.com/wemap/wemap-sdk-sample-apps-android/releases/tag/0.7.1)

### Fixed

* MapSDK: user position is not projected on stairs
* MapSDK: outdoors, the user's location annotation is displayed in gray
* MapSDK: Stop event did not reach even if remaining distance is less than threshold
* MapSDK: Navigation info is wrong when itinerary contains indoor and outdoor parts
* MapSDK: multi-level itinerary is shown for every levels at the initialization
* MapSDK: it's possible to remove navigation itinerary using itinerary manager (it should not)

### Dependencies

* Kotlin 1.8.21 -> 1.9.0
* Gradle 7.4.2 -> 8.0.2

[0]: https://github.com/maplibre/maplibre-native/releases/tag/android-v11.0.0
[1]: https://developers.getwemap.com/android-native-sdk/positioning/wemap-vps-arcore/com.getwemap.sdk.positioning.wemapvpsarcore/-wemap-v-p-s-a-r-core-location-source/distance-to-v-p-s-coverage-from
[2]: https://developers.getwemap.com/android-native-sdk/core/com.getwemap.sdk.core/-core-constants/-u-s-e-r_-l-o-c-a-t-i-o-n_-p-r-o-j-e-c-t-i-o-n_-o-n_-g-r-a-p-h_-e-n-a-b-l-e-d
[3]: https://developers.getwemap.com/android-native-sdk/positioning/wemap-vps-arcore/com.getwemap.sdk.positioning.wemapvpsarcore/-wemap-v-p-s-a-r-core-location-source/check-v-p-s-availability
[4]: https://developers.getwemap.com/android-native-sdk/positioning/wemap-vps-arcore/com.getwemap.sdk.positioning.wemapvpsarcore/-wemap-v-p-s-a-r-core-location-source/is-v-p-s-available-at
[5]: https://developers.getwemap.com/android-native-sdk/core/com.getwemap.sdk.core.model.services.parameters/-itinerary-search-options/is-wheelchair
[vps-best-practices]: https://developers.getwemap.com/docs/guides/vps-best-practices