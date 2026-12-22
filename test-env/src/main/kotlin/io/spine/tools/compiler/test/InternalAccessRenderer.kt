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

import io.spine.tools.compiler.render.Renderer
import io.spine.tools.compiler.render.SourceFileSet
import io.spine.server.query.Querying
import io.spine.server.query.select
import io.spine.tools.code.Java
import java.io.File
import java.nio.file.Path
import kotlin.io.path.Path

/**
 * Creates a new package-private class for each [InternalType].
 */
public class InternalAccessRenderer : Renderer<Java>(Java) {

    override fun render(sources: SourceFileSet) {
        val internalTypes = (this as Querying).select<InternalType>().all()
        internalTypes.forEach { internalType ->
            val path = internalType.toPath()
            sources.createFile(
                path,
                """
                class ${internalType.name.simpleName}Internal {
                    // Here goes case specific code.
                }
                """.trimIndent()
            )
        }
    }
}

private fun InternalType.toPath(): Path {
    val path = qualifiedName.replace('.', File.separatorChar)
    return Path("${path}Internal.java")
}

private val InternalType.qualifiedName: String
    get() = name.qualifiedName
