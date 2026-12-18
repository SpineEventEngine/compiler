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

package io.spine.tools.compiler.test

import io.spine.tools.compiler.plugin.Plugin
import io.spine.tools.compiler.render.Renderer
import io.spine.tools.compiler.render.SourceFileSet
import io.spine.server.query.Querying
import io.spine.server.query.select
import io.spine.tools.code.Java

/**
 * A test [Renderer] that prepends an underscore before an [InternalType] in all source files.
 */
public class UnderscorePrefixRenderer : Renderer<Java>(Java) {

    override fun render(sources: SourceFileSet) {
        val internalTypes = (this as Querying).select<InternalType>().all()
        internalTypes.forEach { internalType ->
            val oldName = internalType.name.simpleName
            val newName = "_$oldName"
            sources.forEach {
                it.overwrite(it.code().replace(oldName, newName))
            }
        }
    }
}

public class UnderscorePrefixRendererPlugin : Plugin(renderers = listOf(UnderscorePrefixRenderer()))
