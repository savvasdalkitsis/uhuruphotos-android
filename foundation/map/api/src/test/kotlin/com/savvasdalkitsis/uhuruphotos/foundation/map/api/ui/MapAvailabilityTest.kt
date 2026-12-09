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
import androidx.startup.StartupException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class MapAvailabilityTest {

    private val reported = mutableListOf<Throwable>()
    private val availability = MapAvailability(report = { reported += it })

    @Test
    fun `creates the map while the install is complete`() {
        assertEquals("map", availability.createOr({ "placeholder" }) { "map" })
        assertTrue(availability.isAvailable)
        assertEquals(emptyList<Throwable>(), reported)
    }

    @Test
    fun `falls back to the placeholder when the map native library is missing`() {
        val missing = UnsatisfiedLinkError("dlopen failed: library \"libmaplibre.so\" not found")

        assertEquals("placeholder", availability.createOr({ "placeholder" }) { throw missing })
        assertFalse(availability.isAvailable)
        assertEquals(listOf<Throwable>(missing), reported)
    }

    @Test
    fun `falls back to the placeholder when an initializer wraps the missing native library`() {
        val missing = StartupException(UnsatisfiedLinkError("dlopen failed: library \"libmapbox-common.so\" not found"))

        assertEquals("placeholder", availability.createOr({ "placeholder" }) { throw missing })
        assertFalse(availability.isAvailable)
    }

    @Test
    fun `falls back to the placeholder when a native class failed to initialise earlier`() {
        val missing = NoClassDefFoundError("org.maplibre.android.net.NativeConnectivityListener")

        assertEquals("placeholder", availability.createOr({ "placeholder" }) { throw missing })
    }

    @Test
    fun `falls back to the placeholder when the map drawables are missing from the install`() {
        val missing = Resources.NotFoundException("Resource ID #0x7f08013a")

        assertEquals("placeholder", availability.createOr({ "placeholder" }) { throw missing })
        assertFalse(availability.isAvailable)
    }

    @Test(expected = IllegalStateException::class)
    fun `lets other failures through`() {
        availability.createOr({ "placeholder" }) { error("not an install problem") }
    }

    @Test
    fun `stays available after other failures`() {
        runCatching { availability.createOr({ "placeholder" }) { error("not an install problem") } }

        assertTrue(availability.isAvailable)
        assertEquals(emptyList<Throwable>(), reported)
    }
}
