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
import io.spine.tools.compiler.ast.event.TypeDiscovered
import io.spine.tools.compiler.ast.event.TypeEntered
import io.spine.tools.compiler.protobuf.ProtoFileList
import io.spine.tools.compiler.type.TypeSystem
import io.spine.server.event.Just
import io.spine.server.event.NoReaction
import io.spine.server.event.React
import io.spine.server.tuple.EitherOf2
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

@DisplayName("`Reaction` should")
internal class ReactionSpec {

    @Test
    fun `obtain 'TypeSystem' after injected`() {
        val reaction = StubReaction()
        assertThrows<IllegalStateException> {
            reaction.typeSystem()
        }

        val typeSystem = TypeSystem(
            ProtoFileList(emptyList()),
            emptySet()
        )

        reaction.use(typeSystem)
        reaction.typeSystem() shouldBe typeSystem
    }

    /**
     * This test merely makes the [Reaction.ignore] method used without making any
     * meaningful assertions.
     *
     * It creates a [Reaction] that calls the `protected` method of the companion object
     * showing the usage scenario.
     *
     * @see ReactionJavaApiSpec.allowIgnoring the test for Java API.
     */
    @Test
    @JvmName("allowIgnoring")
    fun `have a shortcut for ignoring incoming events`() {
        val reaction = object : Reaction<TypeEntered>() {
            @React
            override fun whenever(
                event: TypeEntered
            ): EitherOf2<TypeEntered, NoReaction> = ignore()
        }
        reaction shouldNotBe null
    }
}

private class StubReaction : TsStubReaction<TypeDiscovered>() {
    @React
    override fun whenever(event: TypeDiscovered): Just<NoReaction> = Just.noReaction
}
