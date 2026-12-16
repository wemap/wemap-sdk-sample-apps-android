# Wemap SDKs for Android — Change Log

This log covers the **Wemap SDKs for Android** the sample apps depend on. The samples' own changes are in
[`CHANGELOG.md`](CHANGELOG.md). It starts at 1.0.0-beta.1; earlier SDK versions have no public change log.

---

## 1.1.0

### Added

* Map: `MapPointOfInterestManager` highlights several POIs at once in the map style's highlighted layers, with
  `highlightPois`, `unhighlightPois`, `highlightPoisByIds`, `unhighlightPoisByIds`, `unhighlightAllPois()` and
  `getHighlightedPois()`
* Map: a collection of POIs gives its `coordinateBounds`, to frame them on the map
* Core+Map: `PackdataService.startPackdataDownload()` returns an `OperationHandle` that reports the bytes received
  and the size of a packdata download, gives the `Packdata` and cancels the download

### Changed

* Map: a downloaded packdata is at `<cache directory>/packdata-<map id>.zip`, where the next download of the map
  replaces it, instead of in a new temporary file each time; `Packdata.fileName` is the server's name without any
  directory
* Core: a map loads up to 2000 of its POIs instead of 1000
* SDKs: map widgets before 0.4.0 are refused — an app pairing `map-widgets` 0.3.0 with these SDKs fails dependency
  resolution, saying to move to `map-widgets` 0.4.0 or later, instead of risking a crash at run time
* SDKs: the base modules resolve to one version in an app — the newest one declared brings the others up to its
  release, unless the app pins one with `strictly`
* Pos(VPS Local): `com.getwemap.sdk.positioning:wemap-vps-local` is `1.0.0-alpha.7` — still on its own
  `-alpha.N` version, so update it by that version

### Fixed

* Map: a cancelled packdata download stops at once, and a cancelled or failed one leaves no file in the cache
  directory
* Map: the room of a POI is drawn as selected as soon as the POI is selected, not at the next level change
* Map: the room of a selected, hidden or filtered-out POI stays drawn after a level change

## 1.0.0

### Breaking changes

* Map: `MapSession.createPackdataService(mapId, environment)` is `createPackdataService(context, mapId,
  environment)`
* SDKs: the public enums are value classes with `PascalCase` constants — `ScanStatus.STARTED` is
  `ScanStatus.Started` — and have no `entries`, `valueOf` or `name`; a `when` over any of them, or over any public
  sealed type but `LoadPhase` and `Levels`, needs an `else` branch, since a 1.x minor release may add a case
* Core: `Incline.toStepDirection()` and `Incline.localizableId` are no longer public
* SDKs: a request a Wemap backend answers with a failed HTTP status throws the new
  `WemapError.RequestFailed(statusCode, reason)`, `reason` being the server's description when its body carries one,
  instead of Retrofit's `HttpException` — map data, POIs, buildings, POI images, routing graph and rules, directions,
  offline packdata and the VPS; a VPS failure still reaches you wrapped in `VpsARCoreLocationSourceError`
* Pos(VPS): `VpsARCoreLocationSourceError.TiltTooHigh` is gone from `errors`, where it was reported on every
  rejected camera frame; `scanIssue` / `scanIssues` report `ScanIssue.DevicePointedTooLow` while a foreground scan
  points too low, and `ScanIssue.None` once it no longer does. `errors` carries events only, one value per failure
* SDKs: implementing one of the SDK's manager, provider and service interfaces needs
  `@OptIn(InternalWemapApi::class)` and is no longer supported, since a 1.x minor release may add members to them;
  calling them needs no opt-in
* Core: a `LocationSource` of your own implements `onStart(listener)`, `onStop()` and `onRelease()`, which the SDK
  calls, reports to the `LocationSourceListener` passed to `onStart` instead of a `listener` property the SDK sets,
  and names the `coreSession` it reports to; what it reports is projected on the itinerary or the graph like the
  SDK's own sources, and the SDK keeps `isStarted`. Apps keep calling `start()`, `stop()` and `deinit()`, now
  extensions on `LocationSource` imported from `com.getwemap.sdk.core.location` with `coordinates`, `attitudes`
  and `errors`: `deinit()` stops the source and removes it from its session's views before `onRelease()`, the
  same way for every source
* SDKs: `Itinerary`, `Leg`, `Destination`, `CoordinateWithItineraryInfo`, `PointOfInterestWithItineraryInfo`,
  `Packdata`, `Segment`, `LegSegment`, `Heading` and `Step.Direction.fromAngle` can no longer be created or copied
  outside the SDK, and `Segment` can no longer be subclassed; build an itinerary from your own map with
  `Itinerary.fromSegments(origin, destination, segments)` and its segments with `LegSegment.fromCoordinates`
* Core: two `Itinerary` instances are equal only when they are the same instance, so removing an itinerary from the
  map needs the instance you added; `Itinerary` and `NavigationInfo` are no longer data classes, so they cannot be
  destructured, and two `NavigationInfo` snapshots no longer compare by value
* SDKs: the models are no longer `@Serializable` and have no `serializer()`, and `GeoJsonItinerarySerializer`,
  `ItinerarySerializer`, `QuaternionSerializer` and `Step.Kind.Serializer` are removed
* Core: `PointOfInterest.externalData` is the raw JSON `String?` instead of a kotlinx `JsonElement`, and the SDKs no
  longer put kotlinx-serialization on your compile classpath
* Core: `PointSpan` is no longer public, nor are the `Point.bounds(span)`, `Point + span` and `Point - span`
  extensions over it
* GeoAR: `ARPointOfInterestManager.setScaleDistanceRatioForFixedSize` is removed; the ratio is fixed, as on iOS
* Core: `CoreSession.mapCenter` is a `Coordinate` instead of MapLibre's geojson `Point`, `Coordinate.copy` takes
  `latitude` and `longitude` instead of a `point`, and `Coordinate.point`, the `Coordinate(point, …)` constructor
  and the helpers on geojson and `Location` types — `Point.toCoordinate()`, `toLocation()`, `distanceTo`,
  `destination` and `bearing`, `BoundingBox.center`, `Location.toPoint()` and `Location.copy()` — are no longer
  public; `Coordinate`'s own `latitude`, `longitude`, `distanceTo`, `destination` and `bearingTo` replace them
* Core: the free functions over `Quaternion` and `Double3` — `normalize`, `inverse`, `cross`, `slerp` and the rest —
  are no longer public, as on iOS; the two types and their operators still are
* Map: `BoundingBox.toLatLngBounds()` is no longer public
* Pos(VPS): `TrackingState.isTracking` is no longer public; compare with `TrackingState.TRACKING`
* Core: `NavigationError.Unknown`, which the SDK never threw, is removed
* Core: recalculation and projection onto the itinerary are options of each navigation:
  `NavigationOptions.recalculation` (`RecalculationOptions.Disabled` turns it off) and `projection`
  replace the two `SessionConfig` flags, `userPositionThreshold` and `navigationRecalculationTimeInterval` are
  `RecalculationOptions.indoorOffRouteDistance` and `minimumInterval`, and a `minimumInterval` below 5 seconds is
  raised to 5 seconds
* Map: the automatic level switch and the stale timeout are settable `UserLocationManager` properties,
  `switchesLevelsAutomatically` and `staleStateTimeout`, applied from the next fix, so they can follow a location
  source swapped at runtime; `MapViewConfig` is no longer public, and `WemapMapView.configure` and `WemapMap` take
  no `config`
* GeoAR: how the AR view draws a navigation is an `ARNavigationStyle` set on `ARNavigationManager.style`, which can
  change at any time and applies to the navigation already shown; `navigationVisibilityDistance` is `visibilityDistance`,
  the arrow's `xPercentageOfView` and `yPercentageOfView` are `horizontalPosition` and `verticalPosition`,
  `GeoARViewConfig` is no longer public, and `GeoARView.configure` and `WemapGeoAR` take no `config`
* SDKs: renamed to the iOS names:
  * Core: `SelectionMode` → `PointOfInterestSelectionMode`
  * Map: `WemapMapView.locationManager` → `userLocationManager`
  * Map: `UserLocationViewStateStyle.bearingColor` → `headingColor`
* Core: `Step.getNavigationInstructions` takes the `locale` to use, before `includeStreetNames`, and
  `NavigationInstructionsHandler` is no longer public
* SDKs: `Heading.fromDeviceAttitude` (use `Attitude.toHeading()`), `Step.Direction.horizontalDirectionLocalizableId`
  and `turnSharpnessLocalizableId`, `Step.Kind.localizableKey`, `Itinerary.legsSegments`,
  `PointOfInterestSelectionMode.next()`, `ARPointOfInterestManager.looksAtCamera` and
  `MapPointOfInterestManager.defaultZoom` are no longer public
* Core: how the user's location is projected onto a route is a `ProjectionOptions` — `NavigationOptions.projection`
  for the itinerary, and `SessionConfig.graphProjection`, which replaces `isUserLocationProjectionOnGraphEnabled`,
  for the venue's graph
* Map: `UserLocationManager.locationStates` is a `StateFlow` that starts with the current state
* Pos(VPS): `VpsARCoreLocationSource.cameraTrackingStates` is a `StateFlow` that starts with the current state,
  `STOPPED` before ARCore runs
* SDKs: no module publishes the `version_name` string resource any more; read `WemapSDKs.version`
* Core: `Coordinate`'s `equals` is exact, so a `HashSet` or `HashMap` of coordinates finds every one it holds;
  compare within a tolerance with `isApproximatelyEqual(other, tolerance, altitudeTolerance)`
* Map(Compose): `MapCameraPositionState` holds a `MapCameraPosition` instead of the camera, and `WemapMap`'s
  `initialCamera` and `cameraUpdateFrequency` are `initialCameraPosition` and `cameraChangeFrequency`
* Map: `MapCameraState` equality is exact rather than tolerant
* SDKs: calling the SDK off the main thread now fails immediately with an `IllegalStateException` saying so —
  creating a session, reading a view's managers, starting or stopping a location source or a navigation, selecting
  or unselecting a POI, and setting the POI selection mode
* Core: `PointOfInterestType.value` is `rawValue`, as on iOS
* Core: Turf, GeoJSON and kotlin-math no longer reach your compile classpath through `:core`; declare them if you
  use them. `:map` still brings GeoJSON, through MapLibre

### Added

* Core: `RecalculationOptions.outdoorOffRouteDistance`, the distance beyond which an outdoor user is off route,
  50 meters by default as before
* Map: `BuildingError`, emitted on `BuildingManager.errors` for a building with invalid data
* Core: `WemapSDKs.version`, the version of the Wemap SDKs running in the app
* Map(Compose): `MapCameraPosition` — `Automatic`, `Camera`, `Fit`, `FollowUser`, `Idle` — what the camera
  should do; `MapCameraPositionState.animate` animates one, and `WemapMap`'s `onCameraChange` delivers the camera
* Map: `MapCameraState` is `Parcelable`
* SDKs: the *What v1 covers* guide says what every 1.x release keeps, what a minor release may add, and which
  permissions each module merges into your manifest; *Declaring Data Safety* names the location permissions the map
  brings in

### Changed

* Pos(VPS Local): `com.getwemap.sdk.positioning:wemap-vps-local` is `1.0.0-alpha.6` — still on its own
  `-alpha.N` version, so update it by that version
* SDKs: a 1.x minor release may raise the minimum Kotlin and Android Gradle plugin, and its CHANGELOG says so; a patch
  release never does, and `minSdk` 24 and the JVM target stay the minimum until 2.0
* Core: the user's location is projected onto the itinerary or the graph only within a maximum distance, 15 meters
  indoors and 50 outdoors by default (`ProjectionOptions.indoorMaxDistance` and `outdoorMaxDistance`); beyond it the
  user indicator leaves the route, a location the itinerary does not project is tried on the graph, and the
  navigation info counts the distance between the user and the itinerary
* Core: `SimulationOptions.repeatDelay` defaults to 2 seconds instead of 5
* Pos(VPS): `VpsARCoreLocationSource.forceUpdatePosition` is no longer deprecated and stays supported
* SDKs: an app needs Kotlin 2.2 or later, down from 2.3
* SDKs: analytics stays on by default for the whole 1.x line; set `isAnalyticsEnabled` to `false` to turn it off
* Core: `LoadPhase` and `Levels` are closed for 1.x, so a `when` over either needs no `else`
* Core: a step with no direction but a level difference is instructed as going up or down rather than as a turn
* Pos(VPS): a minimum inclination angle below 50°, a `backgroundScanTimeInterval` below 10 s or a
  `backgroundScanFailureResetThreshold` above 20, from `VpsControllerConfig` or the map, is moved to that bound and
  logged
* Pos(VPS)+GeoAR: `cameraImageMaxSizeSmallerSide`, `jpgImageCompressionQuality`, the static detector's
  `windowDuration` and `visibilityDistance`, from the config or the map, are held to the range their documentation
  states, with a moved value logged. A JPEG quality
  outside 0–100, a `cameraImageMaxSizeSmallerSide` of 0 or a negative `windowDuration` no longer crashes the VPS
* SDKs: `pointsOfInterestLoadingTimeout`, `staleStateTimeout`, `slowConnectionTimeout`, the conveying detector's
  `duration` and `navigationInfoUpdatesInterval`, `Duration.INFINITE` included, are held to the range their
  documentation states, with a moved value logged. A zero timeout no longer fails every map load or greys the user
  location at once, and a conveying `duration` that is not a whole number of seconds is no longer truncated when
  the ride is extrapolated
* SDKs: an out-of-range VPS distance threshold, location accuracy, conveyor buffer or exclusion, static geofence
  radius or AR arrow placement is held to the range its documentation states, and a
  `notPositioningDistanceThreshold` below `degradedDistanceThreshold` is raised to it; a moved value is logged
* Map: tapping a POI recenters on it without changing the zoom, and `selectPoi` or `centerToPoi` without a `zoom`
  zooms in to 18 only when the map is further out, never out; `zoom` is now `Double?`, `null` by default
* SDKs: every public stream follows one contract, described in *Getting started* §
  Collecting the SDK's streams:
  * a `Flow` completes when its owner ends — its view is destroyed, the last view sharing its manager is destroyed,
    its location source is deinitialized, or for `coordinates`, `attitudes` and `errors`, its session; a `StateFlow`
    never completes
  * `PointOfInterestManager.visibilityUpdates` no longer replays the current set; read `getVisiblePois()`
  * `coordinates` and `attitudes` no longer replay a fix once the location source stops or is replaced
  * an event stream drops its oldest value for a collector 8 values behind, not its newest, and
    `NavigationManager.navigationInfoUpdates` is one, so it no longer skips an update for a slow collector
* Core: `ItineraryProvider.itineraries` throws `DirectionsServiceError.NoItinerariesFound` instead of returning an
  empty list
* Map+GeoAR: reading a view's manager before it has a session, before it loaded or after it was destroyed, or
  `WemapMapView.isOffline` before it has a session, throws an `IllegalStateException` worded as on iOS,
  `"<property> accessed <reason>. <hint>"`
* Map: a POI filter change or a level switch takes about half the main-thread time it took

### Fixed

* GeoAR: the AR navigation's directional arrow sometimes did not show, or sat off its place on the screen, when
  the AR view opened on a navigation already started
* GeoAR: without VPS, points of interest and the navigation sat off what they mark in the camera image, the more so
  toward the screen's edges; the camera image there is no longer stabilized
* GeoAR: after switching from VPS to another location source, points of interest and the navigation sat off what
  they mark
* GeoAR: switching from a location source without a camera of its own to VPS right after the AR view opened could
  leave the camera in use, and VPS then showed no camera image
* SDKs: an itinerary request no longer fails after about 10 seconds whatever `startNavigation(timeout:)` says. The
  itinerary request now has `timeout` to finish, 30 seconds by default, and 30 seconds for `computeItineraries`,
  `PointOfInterestManager.sortPoisByGraphDistance` and `sortPoisByDuration`, and the `ItineraryProvider` calls; past
  it they throw a `java.net.SocketTimeoutException`, which is also the cause of a
  `NavigationError.FailedToRecalculateNavigation` whose recalculation timed out. An offline map's computation cannot
  be interrupted, so it reports the timeout once it ends. `timeout` no longer counts the wait for the user's
  location. Every other request now waits up to 20 seconds without data, up from 10, so a VPS request with no
  answer is reported as `ConnectionTimeout` after 20 seconds
* SDKs: cancelling a `startNavigation` that waits for the user's location no longer throws a
  `NavigationError.FailedToRetrieveUserLocation`, which could crash the app from a cancelled coroutine
* Core: stopping a navigation while it is being recalculated no longer emits a
  `NavigationError.FailedToRecalculateNavigation` on `errors`
* Pos(VPS): `VpsARCoreLocationSource.checkAvailability` and `checkAvailabilityAsync` no longer answer
  `UNSUPPORTED_DEVICE_NOT_CAPABLE` when the device's step detector is missing or not yet usable — from API 29 it
  needs `ACTIVITY_RECOGNITION` — since the VPS runs without dead reckoning; they answer ARCore's availability
* Pos(GPS): `GpsLocationSource` no longer reads as started when its location request fails, for instance before
  the location permission is granted, so starting it again after the grant works
* Pos(Fused GMS): `GmsFusedLocationSource` no longer reads as started when started before the location permission
  is granted, so starting it again after the grant works
* Pos(VPS): `SlowConnectionDetected` was also reported during the background rescans the user never started; it is
  now reported only during a scan started with `startScan()`
* Pos(VPS): stopping a scan while a VPS request was in flight reported `VpsARCoreLocationSourceError.Unknown`; it
  reports nothing
* Pos(VPS): a VPS request that timed out reported `Unknown` instead of `ConnectionTimeout`
* Pos(VPS Local): where the step detector is listed but `ACTIVITY_RECOGNITION` is not granted, the warning that
  dead reckoning is off names the missing permission
* Core: two itineraries built with `Itinerary.fromSegments` are equal only when their segments are, so assigning
  `VpsARCoreLocationSource.itinerary` one that differs only in a segment's step kind or level difference is no
  longer ignored
* Core: offline routing no longer fails to load its rules when a rule matches a value of `false`
* Map: `PackdataService.downloadPackdata()` no longer reports a failed HTTP status as a `SerializationException`,
  and `isNewPackdataAvailable(eTag)` no longer answers `true` when the server fails — both throw
  `WemapError.RequestFailed`
* Core: a response naming a step direction, incline, travel mode, routing preference or POI type the SDK does not
  know no longer fails; the value reads as one this release does not know, a travel mode as the new
  `TravelMode.Unknown`;
  an unknown direction is instructed and drawn in AR from the step's level difference or angle, and an unknown
  incline counts as none
* Core: offline routing no longer fails when its rules file holds a rule action the SDK does not know; that rule is
  skipped
* Map: one building with invalid data no longer hides every building around it; it is shown on its level closest
  to 0, or left out when it has no levels, and reported on `BuildingManager.errors`
* Pos(VPS): a `VpsStaticPositionDetectorConfig.windowDuration` that is not a whole number of seconds is no
  longer truncated — 500 ms no longer reports the user as static on every frame — and the static-position detector
  no longer loses track of time on a device that has been running for days
* Map: `MapSession.create(context, offlineZip)` no longer depends on the order of the zip's entries — a file at
  its root broke it — and loads a zip with or without a top-level folder; each map's pack is extracted into a
  folder of its own that a newer pack of the same map replaces, rather than overlaying the previous one's files,
  and a zip entry whose path leads outside that folder is rejected
* GeoAR: `ARLocationManager.errors` no longer loses the errors reported while the location source is swapped
* Map: `UserLocationManager.errors` no longer misses an error reported while the map finishes loading
* Map: `cameraStates(MapUpdateFrequency.Continuous)` delivers the camera the map settles on
* Map+GeoAR: with a `WemapMapView` and a `GeoARView` on one session, destroying one no longer stops the other's
  navigation info updates, arrival and recalculation, nor its points of interest from downloading
* Map: a map opened after its location source stopped showed the user's last position while its levels switcher
  marked that position's level as current; it now shows that last position stale, with
  `UserLocationManager.locationState` `Stale`, until the next fix
* Map: the attribution dialog's title shows the Map SDK's own version, not another Wemap module's
* Core: points of interest, tags, map data and itineraries missing an optional field no longer fail to load
* Core: starting or recalculating a navigation that the itinerary service answered with no itinerary failed with a
  `NoSuchElementException`
* Map: a building whose bounding box also gives altitudes got a wrong extent
* Pos(VPS): some frames the VPS rejected were reported on `errors` instead of being retried silently, and a VPS level
  without a coverage geometry no longer fails to load
* Pos(VPS): a VPS answer without a rotation no longer places the user with a wrong orientation; it is reported as
  `VpsARCoreLocationSourceError.Unknown` on `errors`
* Core: a malformed itinerary or graph response from the backend could crash the app;
  `itinerariesInfoToMultipleDestinations` and `itinerariesInfoToMultiplePois` now return one entry per destination,
  in the order given
* GeoAR: reading a `GeoARView` manager after `destroy()` reported an SDK bug instead of the destroyed view
* SDKs: an offline map whose files the SDK could not locate could crash the app when its map loaded, and quietly
  loaded its directions and points of interest online; creating its session now throws
* Map: opening the same offline map a second time while its first session was still alive deleted the files that
  session was reading
* Map: an offline map whose extraction was interrupted left its unzipped files on the device; a later extraction
  deletes them

### Dependencies

* Core
  * kotlinx-serialization 1.12.0 -> 1.13.0
* Map
  * MapLibre 13.7.1 -> 13.8.0, with Vulkan fixes: layers drawn at the wrong depth, symbol opacity and feature-state
    changes that could fail to show, and the three fixes MapLibre had shipped only on its 13.5 line
  * AndroidX Lifecycle 2.11.0 -> 2.11.1
  * AndroidX Core is an `api` dependency, for the `Insets` of `MapCameraPosition.Fit`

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
