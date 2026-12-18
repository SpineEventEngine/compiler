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

package io.spine.tools.compiler.cli.given

import io.spine.tools.compiler.cli.test.DefaultOptionsCounter
import io.spine.tools.compiler.plugin.Plugin
import io.spine.tools.compiler.render.SourceFileSet
import io.spine.tools.compiler.test.StubSoloRenderer
import io.spine.server.query.Querying
import io.spine.server.query.select
import kotlin.io.path.Path

class DefaultOptionsCounterRenderer : StubSoloRenderer() {

    companion object {
        const val FILE_NAME = "default_opts_counted.txt"
    }

    override fun render(sources: SourceFileSet) {
        val counters = (this as Querying).select<DefaultOptionsCounter>().all()
        sources.createFile(
            Path(FILE_NAME),
            counters.joinToString(separator = ",") {
                it.timestampInFutureEncountered.toString() + ", " +
                        it.requiredFieldForTestEncountered.toString()
            }
        )
    }
}
class DefaultOptionsCounterRendererPlugin : Plugin(
    renderers = listOf(DefaultOptionsCounterRenderer())
)
