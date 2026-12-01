/*
 * Copyright 2026 CodeMatters, Lda.
 *
 * Licensed under the Apache License, Version 2.0 (the "License"); you may not use this file
 * except in compliance with the License. You may obtain a copy of the License at
 *
 * https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software distributed under
 * the License is distributed on an "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND,
 * either express or implied. See the License for the specific language governing permissions
 * and limitations under the License.
 */

package io.spine.tools.compiler.backend

import io.spine.core.Subscribe
import io.spine.tools.compiler.ast.nameWithoutExtension
import io.spine.tools.compiler.plugin.View
import io.spine.tools.compiler.settings.Settings
import io.spine.tools.compiler.settings.event.SettingsFileDiscovered
import io.spine.server.route.Route

/**
 * A view on the Compiler user configuration.
 *
 * Can contain either a configuration file path or a string value of the configuration.
 *
 * @see io.spine.tools.compiler.settings.WithSettings for fetching the value of the user configuration.
 */
internal class SettingsView : View<String, Settings, Settings.Builder>() {

    @Subscribe
    internal fun on(event: SettingsFileDiscovered) = alter {
        file = event.file
    }

    companion object {

        @Route
        @JvmStatic
        fun route(e: SettingsFileDiscovered): String = e.file.nameWithoutExtension
    }
}
