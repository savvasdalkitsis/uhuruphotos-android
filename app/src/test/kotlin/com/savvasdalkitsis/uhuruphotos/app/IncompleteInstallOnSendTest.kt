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

import com.bugsnag.android.Configuration
import com.bugsnag.android.Event
import io.mockk.mockk
import io.mockk.verify
import org.junit.Assert.assertTrue
import org.junit.Test

class IncompleteInstallOnSendTest {

    private val configuration = mockk<Configuration>(relaxed = true)

    @Test
    fun `tags reports from installs missing their splits`() {
        configuration.tagIncompleteInstalls(isMissingSplits = true)

        verify { configuration.addOnSend(IncompleteInstallOnSend) }
    }

    @Test
    fun `leaves reports from complete installs untagged`() {
        configuration.tagIncompleteInstalls(isMissingSplits = false)

        verify(exactly = 0) { configuration.addOnSend(IncompleteInstallOnSend) }
    }

    @Test
    fun `marks the report as coming from an incomplete install and still sends it`() {
        val event = mockk<Event>(relaxed = true)

        assertTrue(IncompleteInstallOnSend.onSend(event))
        verify { event.addMetadata("app", "incompleteInstall", true) }
    }
}
