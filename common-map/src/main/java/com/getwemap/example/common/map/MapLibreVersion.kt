package com.getwemap.example.common.map

/** The MapLibre version packaged in the app, without the `MapLibre Android/` prefix MapLibre reports it with. */
val mapLibreVersion: String
    get() = org.maplibre.android.BuildConfig.MAPLIBRE_VERSION_STRING.substringAfter('/')
