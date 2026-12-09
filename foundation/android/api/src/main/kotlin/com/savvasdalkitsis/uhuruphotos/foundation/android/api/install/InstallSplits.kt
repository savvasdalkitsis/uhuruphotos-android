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
import android.content.pm.PackageManager
import android.os.Build
import java.io.File

private const val SPLITS_REQUIRED = "com.android.vending.splits.required"
private val DENSITIES = setOf("ldpi", "mdpi", "tvdpi", "hdpi", "xhdpi", "xxhdpi", "xxxhdpi")

fun Context.isMissingSplits(): Boolean {
    val info = packageManager.getApplicationInfo(packageName, PackageManager.GET_META_DATA)
    return isMissingSplits(
        splitsRequired = info.metaData?.getBoolean(SPLITS_REQUIRED) == true,
        installedSplits = info.splitSourceDirs.orEmpty().map { File(it).name },
        supportedAbis = Build.SUPPORTED_ABIS.toList(),
    )
}

internal fun isMissingSplits(
    splitsRequired: Boolean,
    installedSplits: List<String>,
    supportedAbis: List<String>,
): Boolean {
    val configs = installedSplits.map { it.removePrefix("split_config.").removeSuffix(".apk") }
    val hasAbi = supportedAbis.any { it.replace('-', '_') in configs }
    val hasDensity = configs.any { it in DENSITIES }
    return splitsRequired && !(hasAbi && hasDensity)
}
