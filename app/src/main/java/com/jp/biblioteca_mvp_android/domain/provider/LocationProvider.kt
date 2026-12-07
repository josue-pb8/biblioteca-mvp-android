package com.jp.biblioteca_mvp_android.domain.provider

import com.jp.biblioteca_mvp_android.domain.model.GeoPoint

interface LocationProvider {
    suspend fun currentLocation(): GeoPoint?
}
