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

import io.spine.collect.theOnly
import io.spine.tools.compiler.render.InsertionPoint
import io.spine.tools.compiler.render.Renderer
import io.spine.tools.compiler.render.SourceFileSet
import io.spine.tools.compiler.test.GenericInsertionPoint.FILE_START
import io.spine.tools.code.Java
import kotlin.io.path.name

/**
 * A renderer that writes preset text into a given insertion point.
 */
public class PrependingRenderer(
    private val insertionPoint: InsertionPoint = FILE_START,
    private val inline: Boolean = false
) : Renderer<Java>(Java) {

    override fun render(sources: SourceFileSet) {
        val files = sources.filter {
            it.relativePath.name.endsWith("_.java")
        }
        require(files.size <= 1) {
            "Only expected one fitting file for test. Got: ${files.joinToString()}."
        }
        if (files.isNotEmpty()) {
            val file = files.theOnly()
            val content = "Hello from ${this.javaClass.name}"
            if (inline) {
                file.atInline(insertionPoint)
                    .add(content)
            } else {
                file.at(insertionPoint)
                    .add(content)
            }
        }
    }
}
