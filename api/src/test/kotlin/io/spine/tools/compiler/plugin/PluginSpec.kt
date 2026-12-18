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

package io.spine.tools.compiler.plugin

import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.string.shouldStartWith
import io.spine.tools.compiler.ast.event.FieldEntered
import io.spine.tools.compiler.ast.event.FieldExited
import io.spine.tools.compiler.backend.CodeGenerationContext
import io.spine.tools.compiler.backend.Pipeline
import io.spine.tools.compiler.protobuf.ProtoFileList
import io.spine.testing.compiler.pipelineParams
import io.spine.testing.compiler.withRoots
import io.spine.tools.compiler.type.TypeSystem
import io.spine.server.BoundedContext
import io.spine.server.BoundedContextBuilder
import io.spine.server.event.Just
import io.spine.server.event.NoReaction
import io.spine.server.event.React
import java.nio.file.Path
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

@DisplayName("`Plugin` should")
internal class PluginSpec {

    private lateinit var re1: StubReaction1
    private lateinit var re2: StubReaction2
    private lateinit var plugin: Plugin

    @BeforeEach
    fun createStubs() {
        re1 = StubReaction1()
        re2 = StubReaction2()
        plugin = StubPlugin(re1, re2)
    }

    @Test
    fun `propagate 'TypeSystem' into its reactions`() {
        val ctx = BoundedContext.singleTenant("Stubs")
        val typeSystem = TypeSystem(ProtoFileList(emptyList()), emptySet())
        plugin.applyTo(ctx, typeSystem)
        re1.typeSystem() shouldBe typeSystem
        re2.typeSystem() shouldBe typeSystem
    }

    @Test
    fun `register policies with a 'CodegenContext'`(
        @TempDir src: Path,
        @TempDir target: Path
    ) {
        runPipeline(src, target)

        re1.context() shouldNotBe null
        re1.context().name().value shouldStartWith CodeGenerationContext.NAME_PREFIX
        re2.context() shouldBe re1.context()
    }

    @Test
    fun `extend a given context via its builder`(
        @TempDir src: Path,
        @TempDir target: Path
    ) {
        runPipeline(src, target)
        (plugin as StubPlugin).contextBuilder shouldNotBe null
    }

    private fun runPipeline(src: Path, target: Path) {
        val params = pipelineParams {
            withRoots(src, target)
        }
        val pipeline = Pipeline(
            params,
            plugin,
        )
        pipeline()
    }
}

private class StubPlugin(vararg policies: Reaction<*>) : Plugin(reactions = policies.toSet()) {

    lateinit var contextBuilder: BoundedContextBuilder

    override fun extend(context: BoundedContextBuilder) {
        super.extend(context)
        contextBuilder = context
    }
}

private class StubReaction1 : TsStubReaction<FieldEntered>() {
    @React
    override fun whenever(event: FieldEntered): Just<NoReaction> = Just.noReaction
}

private class StubReaction2 : TsStubReaction<FieldExited>() {
    @React
    override fun whenever(event: FieldExited): Just<NoReaction> = Just.noReaction
}
