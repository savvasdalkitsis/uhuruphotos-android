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
package com.savvasdalkitsis.uhuruphotos.app

import android.app.Application
import android.content.ComponentName
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.PreviewContextConfigurationEffect
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class)
class IncompleteInstallNoticeTest {

    @get:Rule
    val composeRule = createEmptyComposeRule()

    private lateinit var scenario: ActivityScenario<ComponentActivity>

    @Before
    fun registerTheHostActivity() {
        val application = ApplicationProvider.getApplicationContext<Application>()
        shadowOf(application.packageManager)
            .addActivityIfNotPresent(ComponentName(application, ComponentActivity::class.java))
    }

    @After
    fun closeTheHostActivity() {
        scenario.close()
    }

    @Test
    fun `tells the user to reinstall when the install is missing splits`() {
        show(isMissingSplits = true)

        composeRule.onNodeWithText("Incomplete installation").assertIsDisplayed()
        composeRule.onNodeWithText(REINSTALL_MESSAGE).assertIsDisplayed()
    }

    @Test
    fun `goes away once the user acknowledges it`() {
        show(isMissingSplits = true)

        composeRule.onNodeWithText("OK").performClick()

        composeRule.onNodeWithText("Incomplete installation").assertDoesNotExist()
    }

    @Test
    fun `stays hidden on a complete install`() {
        show(isMissingSplits = false)

        composeRule.onNodeWithText("Incomplete installation").assertDoesNotExist()
    }

    private fun show(isMissingSplits: Boolean) {
        scenario = ActivityScenario.launch(ComponentActivity::class.java)
        scenario.onActivity {
            it.setContent {
                ComposeResourcesContext()
                IncompleteInstallNotice(isMissingSplits)
            }
        }
        composeRule.waitForIdle()
    }

    @OptIn(ExperimentalResourceApi::class)
    @Composable
    private fun ComposeResourcesContext() {
        CompositionLocalProvider(LocalInspectionMode provides true) {
            PreviewContextConfigurationEffect()
        }
    }
}

private const val REINSTALL_MESSAGE = "Parts of UhuruPhotos are missing from this installation, so maps and some crash " +
    "reporting will not work. Please reinstall the app from Google Play, or install the APK from the GitHub releases page."
