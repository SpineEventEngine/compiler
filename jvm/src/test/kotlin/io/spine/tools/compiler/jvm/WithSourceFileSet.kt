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

package io.spine.tools.compiler.jvm

import io.spine.tools.compiler.render.SourceFileSet
import java.nio.file.Path
import java.nio.file.StandardOpenOption
import kotlin.io.path.writeText
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.io.TempDir

internal const val JAVA_FILE = "java/org/example/Test.java"

/**
 * A base for test cases that require a source file set with a Java file to run.
 */
internal open class WithSourceFileSet protected constructor() {

    protected lateinit var sources: List<SourceFileSet>
        private set

    @BeforeEach
    fun createSourceSet(@TempDir path: Path) {
        val sourceRoot = path.resolve("source")
        val targetRoot = path.resolve("target")
        val sourceFile = sourceRoot.resolve(JAVA_FILE)
        val contents = javaClass.classLoader.getResource(JAVA_FILE)!!.readText()
        sourceFile.parent.toFile().mkdirs()
        sourceFile.writeText(contents, options = arrayOf(StandardOpenOption.CREATE_NEW))
        sources = listOf(SourceFileSet.create(sourceRoot, targetRoot))
    }
}
