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

package io.spine.tools.compiler.render

import io.kotest.matchers.shouldBe
import io.spine.tools.compiler.backend.CodeGenerationContext
import io.spine.tools.compiler.context.CodegenContext
import io.spine.tools.compiler.type.TypeSystem
import io.spine.tools.code.AnyLanguage
import io.spine.tools.code.Java
import java.nio.file.Path
import kotlin.io.path.createParentDirectories
import kotlin.io.path.div
import kotlin.io.path.writeText
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertDoesNotThrow
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.io.TempDir

@DisplayName("`Renderer` should")
internal class RendererSpec {

    /**
     * A stub instance of `"Code Generation"` context to be used when needed in parameters.
     *
     * We do not pass any custom entity classes or repositories to the context builder,
     * as we do not need them in tests.
     */
    private lateinit var context: CodegenContext

    private lateinit var renderer: StubRenderer
    private lateinit var typeSystem: TypeSystem

    @BeforeEach
    fun initEnvironment() {
        context = CodeGenerationContext.newInstance()
        typeSystem = context.typeSystem
        renderer = StubRenderer()
        renderer.registerWith(context)
    }

    @AfterEach
    fun closeContext() {
        context.close()
    }

    @Test
    fun `inject type system`() {
        renderer.typeSystem() shouldBe typeSystem
    }

    @Test
    fun `allow repeated injection of the same type system`() {
        assertDoesNotThrow {
            renderer.registerWith(context)
        }
    }

    @Test
    fun `prevent injecting another type system`() {
        val anotherContext = CodeGenerationContext.newInstance()
        anotherContext.use {
            assertThrows<IllegalStateException> {
                renderer.registerWith(it)
            }
        }
    }

    @Test
    fun `render a source set written in its language`(
        @TempDir input: Path,
        @TempDir output: Path
    ) {
        val javaRenderer = RecordingJavaRenderer()
        val sourceSet = sourceSetWith("corp/acme/Hello.java", input = input, output = output)
        javaRenderer.renderSources(sourceSet)
        javaRenderer.invoked shouldBe true
    }

    @Test
    fun `skip a source set written in another language`(
        @TempDir input: Path,
        @TempDir output: Path
    ) {
        val javaRenderer = RecordingJavaRenderer()
        val sourceSet = sourceSetWith("corp/acme/Hello.kt", input = input, output = output)
        javaRenderer.renderSources(sourceSet)
        javaRenderer.invoked shouldBe false
    }

    @Test
    fun `render an empty source set so that new files can be created`(
        @TempDir input: Path,
        @TempDir output: Path
    ) {
        val javaRenderer = RecordingJavaRenderer()
        javaRenderer.renderSources(SourceFileSet.create(input, output))
        javaRenderer.invoked shouldBe true
    }
}

/**
 * Creates a source set with a single file under the given [input] root,
 * placing the processed file into the [output] root.
 */
private fun sourceSetWith(relativePath: String, input: Path, output: Path): SourceFileSet {
    val file = (input / relativePath).apply { createParentDirectories() }
    file.writeText("// A stub file for testing.")
    return SourceFileSet.create(input, output)
}

private class StubRenderer : Renderer<AnyLanguage>(AnyLanguage) {

    /**
     * Opens the access to [typeSystem] property for being checked in tests.
     */
    fun typeSystem(): TypeSystem = typeSystem

    override fun render(sources: SourceFileSet) = Unit
}

/**
 * A [Java] renderer that records whether its [render] method was invoked.
 */
private class RecordingJavaRenderer : Renderer<Java>(Java) {

    var invoked: Boolean = false
        private set

    override fun render(sources: SourceFileSet) {
        invoked = true
    }
}
