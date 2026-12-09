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
package com.savvasdalkitsis.uhuruphotos.foundation.map.api.ui

import android.content.res.Resources
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.savvasdalkitsis.uhuruphotos.foundation.log.api.reportError

class MapAvailability(
    private val report: (Throwable) -> Unit = ::reportError,
) {

    var isAvailable by mutableStateOf(true)
        private set

    fun <V> createOr(placeholder: () -> V, create: () -> V): V = try {
        create()
    } catch (error: Throwable) {
        if (!error.isMissingFromInstall()) throw error
        report(error)
        isAvailable = false
        placeholder()
    }
}

private fun Throwable.isMissingFromInstall(): Boolean =
    generateSequence(this) { it.cause }.any { it is LinkageError || it is Resources.NotFoundException }
