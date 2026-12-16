# Wemap map widgets for Android — Change Log

This log covers `com.getwemap.sdk:map-widgets`, on a `0.x` version line of its own: any release may change
its API. Each release names the Wemap SDKs release it is built against, whose changes are in
[`SDK_CHANGELOG.md`](SDK_CHANGELOG.md). The samples' own changes are in [`CHANGELOG.md`](CHANGELOG.md).

---

## 0.4.0

### Changed

* Widgets(Map): the widgets work with any `com.getwemap.sdk:map` release of the minor named under Dependencies, from
  the oldest one named there — any 1.1.x from 1.1.0 — instead of one release taken as a minimum, so a base SDK patch
  no longer waits for a widgets release; an app that declares only the widgets gets the default release named there,
  and a later minor — declared by the app or pulled by another library — fails dependency resolution instead of
  crashing at run time: move the widgets with it

### Dependencies

* Requires Wemap SDKs 1.1.0 (`com.getwemap.sdk:map`) or any later 1.1.x, 1.1.0 by default; checked against 1.1.0
* Compose BOM 2026.09.00

## 0.3.0

### Added

* Widgets(Map): `WemapMapWidgets.version`, the version of the map widgets running in the app

### Changed

* Widgets(Map): the `version_name` string resource is gone; read `WemapMapWidgets.version`

### Fixed

* Widgets(Map): *Map Widgets Getting Started* and the module's API reference page cover the points-of-interest sheet and
  its View hosts, typing either end of the itinerary form, and seeding it with `ItineraryEndpoint(poi)` — both
  still described 0.1.0

### Dependencies

* Wemap SDKs 1.0.0 (`com.getwemap.sdk:map`), built and tested against it
* Compose BOM 2026.09.00

## 0.2.0

### Added

* Widgets(Map): `PointOfInterestSheet` — the map's points of interest in a sheet along the bottom of the map,
  with a search field, and `PointOfInterestSheetView` for View-based screens
  * three heights — the bar alone, half the map, and the map up to just below its top — that follow a drag and a
    flick; tapping the bar opens it halfway or collapses it, and focusing the search field opens it fully
  * `rememberPointOfInterestListState(mapView, sorting)` follows the POIs the map shows, custom ones included,
    minus those hidden or filtered out; sorted by `GRAPH_DISTANCE`, it re-sorts by route distance from the user
    while the sheet is open, each time they have moved ten metres or changed floor
  * the search runs on the device: case and accents do not matter, every word has to appear in any order, and
    it reaches the name, the address, the description and the map's tag names, name matches first
  * a row tap highlights the row and reports the point of interest — it moves nothing on the map
  * `PointOfInterestSheetState` and `rememberPointOfInterestSheetState` move the sheet from code
* Widgets(Map): `PointOfInterestList`, the sheet's list on its own — for a screen of its own or a picker — with
  `PointOfInterestListView`
  * `PointOfInterestRowContent` chooses what a row shows under the name: the level, the address, the
    description, the map's tags in their own colours, the distance, and how long ago it was created
  * `PointOfInterestListStyle`, derived from `WidgetTheme` with no new token
* Widgets(Map): POIs list tag filter — a button in the sheet's bar opens the map's tags by category, and the
  featured ones are chips under the search field; the tags applied narrow the map and the list together, through
  Core's `PointOfInterestManager.tagFilter`
  * the panel is a full-screen dialog whose picks apply on *Apply*; its close button and Back leave the filter as
    it was, and *Clear Filters* unpicks every tag
  * `PointOfInterestListState.selectedTags`, which the sheet writes and an app can set; the filter is lifted while
    the sheet is out of composition and applied again when it returns, and a filter the app set while it was away
    becomes the selection
  * `PointOfInterestTagFilterSection` and `PointOfInterestTagFilterStyle` (`PointOfInterestListDefaults
    .tagFilterStyle()`); `tagFilterSections`, `selectedTags` and `onSelectedTagsChange` on the controlled
    `PointOfInterestSheet` and on `PointOfInterestSheetView`, and `tagFilterStyle` on both hosts
  * a tag colour too pale to read keeps its outline, and its text is darkened as little as reaches a 3:1 contrast
* Widgets(Map): either end of the itinerary form can be filled by typing — the map's POIs it finds are listed in
  the card, and a tap fills that end
  * on by default in `rememberItineraryFormState` and `ItineraryFormView`; `searchesPointsOfInterest = false`
    keeps the fields tap-only
  * dragging the list, or touching the map, puts the keyboard down and keeps the field and its list
  * `ItineraryForm(pointOfInterestQuery, onPointOfInterestQueryChange, pointsOfInterest, onSelectPointOfInterest)`
    for a form driven by hand, and `pointOfInterestListStyle` on both overloads and on `ItineraryFormView`
  * a form driven by hand may answer `onPointOfInterestQueryChange` a frame late — from an `AndroidView` or a
    collected `StateFlow` — and the typing stays in order, the cursor after it
  * `ItineraryEndpoint(pointOfInterest)`, keeping its `pointOfInterestId`
* Widgets(Map): the POIs list's search narrows the map too — while a query is typed, the map draws only the POIs
  the list shows and the selected one, also with the sheet collapsed, whose bar then shows the query with a ✕ to
  clear it

### Changed

* Widgets(Map): `ItineraryForm`'s `onFocusField` and `ItineraryFormView.onFocusField` take a nullable role — the
  form now ends editing itself, after a pick or the return key — so a callback typed `(Role) -> Unit` has to take
  `Role?`
* Widgets(Map): `WidgetTheme`'s default `secondaryColor` is darker — #757575 instead of #9E9E9E — so subdued text,
  a POI's address and level among it, can be read against the default surface. A theme that sets its own is
  unchanged
* Widgets(Map): an app needs `minSdk` 24 (Android 7.0), Kotlin 2.3 and Android Gradle plugin 9.1 or newer, as the
  base SDKs now do, instead of 23, 2.2 and 8.13

### Fixed

* Widgets(Map): passing `rememberItineraryFormState` another `destination` while the form was up emptied the
  form, the origin the user had chosen included — `destination` now only seeds the form as it appears, as
  `ItineraryFormView.seededDestination` already said; set an end on the state to move it
* Widgets(Map): the levels switcher showed for a building with a single level — it is now hidden

### Dependencies

* Wemap SDKs 1.0.0-beta.2 (`com.getwemap.sdk:map`), built and tested against it
* Compose BOM 2026.06.01 -> 2026.09.00 (Compose 1.12.1)

## 0.1.0

The first release of the Wemap map widgets for Android: `com.getwemap.sdk:map-widgets:0.1.0`, ready-made map
controls for Jetpack Compose, each with a `View` host for View-based screens. The widgets are on a `0.x` version
line of their own, so any release may change their API — declare the exact version.

### Added

* Widgets(Map): `LevelsSwitcher`, the levels rail, with `LevelsSwitcherView` for View-based screens
  * `rememberLevelsSwitcherState` drives it from a map's `BuildingManager`
  * it marks the level the user is on with a dot, pulsing while their position is being updated and a static
    ring once it goes stale, and says both to TalkBack; pass `null` as `userLocationManager` to leave it unmarked
  * its scroll chevrons appear only when more levels exist than fit, and follow right-to-left layouts
  * `LevelsSwitcherStyle`, including `userIndicatorColor` and `selectedUserIndicatorColor`
* Widgets(Map): `ItineraryForm`, a card that defines an itinerary, computes it and draws it as its two ends
  change, with `ItineraryFormView` for View-based screens
  * `rememberItineraryFormState(mapView, …)` wires the form to a map: it fills the origin from the user's
    position, resolves the level of a point picked on the map, and computes, draws and frames the itinerary —
    on the floor the route starts from
  * `MapPointPicker` and `MapPointPickerPin` pick a point on the map from either end of the form; each chosen
    end stays marked on the map while the form is open, and fades to
    `MapPointPickerStyle.outOfActiveLevelOpacity` while it sits on another level
  * `ItineraryEndpoint` with its `Role`, and a conversion from a computed leg's `Destination`
  * `onFailure` reports an `ItineraryFormFailure` — the error, plus the `retry` that asks the same itinerary
    again when the form can
  * the form works on a map with no location source at all: both ends are picked on the map, and
    *My position* is not offered until the map has reported a fix
  * `ItineraryFormStyle`, `MapPointPickerStyle` and `WidgetTheme.surfaceVariantColor`
* Widgets(Map): `WidgetTheme`, which styles every widget from Wemap design tokens rather than `MaterialTheme`
* Widgets(Map): the widgets ship all eight of the Core SDK's languages — en, fr, de, es, it, nl, pt, ru
* Widgets(Map): getting started and the API reference cover the widgets

### Dependencies

* Wemap SDKs 1.0.0-beta.1 (`com.getwemap.sdk:map`), built and tested against it. The POM requires it as a
  minimum: an app that also declares a newer Wemap SDKs release gets that one, untested with these widgets.
* Compose BOM 2026.06.01
