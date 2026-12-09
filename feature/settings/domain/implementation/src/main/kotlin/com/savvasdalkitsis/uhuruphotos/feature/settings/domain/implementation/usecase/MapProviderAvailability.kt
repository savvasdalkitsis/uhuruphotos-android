/*
Copyright 2026 Savvas Dalkitsis

Licensed under the Apache License, Version 2.0 (the "License");
you may not use this file except in compliance with the License.
You may obtain a copy of the License at

    http://www.apache.org/licenses/LICENSE-2.0

Unless required by applicable law or agreed to in writing, software
distributed under the License is distributed on an "AS IS" BASIS,
WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
See the License for the specific language governing permissions and
limitations under the License.
 */
package com.savvasdalkitsis.uhuruphotos.feature.settings.domain.implementation.usecase

import com.savvasdalkitsis.uhuruphotos.foundation.map.api.model.MapProvider
import com.savvasdalkitsis.uhuruphotos.foundation.map.api.model.MapProvider.Google
import com.savvasdalkitsis.uhuruphotos.foundation.map.api.model.MapProvider.MapBox
import com.savvasdalkitsis.uhuruphotos.foundation.map.api.model.MapProvider.MapLibre
import javax.inject.Inject

internal class MapProviderAvailability @Inject constructor(
    private val capabilities: MapCapabilities,
) {

    fun resolve(requested: MapProvider): MapProvider =
        (listOf(requested) + FALLBACKS).firstOrNull { it.isUsable() } ?: MapLibre

    private fun MapProvider.isUsable(): Boolean = when (this) {
        Google -> capabilities.hasGooglePlayServices()
        MapBox, MapLibre -> capabilities.supportsOpenGlEs3() && capabilities.hasNativeMapLibraries()
    }
}

private val FALLBACKS = listOf(MapLibre, Google, MapBox)
