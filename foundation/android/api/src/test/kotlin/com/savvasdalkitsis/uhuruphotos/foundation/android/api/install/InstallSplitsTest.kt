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
package com.savvasdalkitsis.uhuruphotos.foundation.android.api.install

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class InstallSplitsTest {

    private val phone = listOf("arm64-v8a", "armeabi-v7a", "armeabi")
    private val playInstall = listOf("split_config.arm64_v8a.apk", "split_config.xxhdpi.apk", "split_config.en.apk")

    @Test
    fun `is complete when installed with its abi and density splits`() {
        assertFalse(isMissingSplits(splitsRequired = true, installedSplits = playInstall, supportedAbis = phone))
    }

    @Test
    fun `is complete when the abi split is for a secondary abi of the device`() {
        val installed = listOf("split_config.armeabi_v7a.apk", "split_config.hdpi.apk")

        assertFalse(isMissingSplits(splitsRequired = true, installedSplits = installed, supportedAbis = phone))
    }

    @Test
    fun `is missing splits when only the base apk was installed`() {
        assertTrue(isMissingSplits(splitsRequired = true, installedSplits = emptyList(), supportedAbis = phone))
    }

    @Test
    fun `is missing splits without the abi split that holds the native libraries`() {
        val installed = listOf("split_config.xxhdpi.apk", "split_config.en.apk")

        assertTrue(isMissingSplits(splitsRequired = true, installedSplits = installed, supportedAbis = phone))
    }

    @Test
    fun `is missing splits with an abi split the device cannot run`() {
        val installed = listOf("split_config.x86_64.apk", "split_config.xxhdpi.apk")

        assertTrue(isMissingSplits(splitsRequired = true, installedSplits = installed, supportedAbis = phone))
    }

    @Test
    fun `is missing splits without the density split that holds the map drawables`() {
        val installed = listOf("split_config.arm64_v8a.apk", "split_config.en.apk")

        assertTrue(isMissingSplits(splitsRequired = true, installedSplits = installed, supportedAbis = phone))
    }

    @Test
    fun `is complete as a universal apk that needs no splits`() {
        assertFalse(isMissingSplits(splitsRequired = false, installedSplits = emptyList(), supportedAbis = phone))
    }

    @Test
    fun `reads a single apk install as complete`() {
        assertFalse(ApplicationProvider.getApplicationContext<Context>().isMissingSplits())
    }
}
