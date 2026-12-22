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

package io.spine.tools.compiler.ast

import com.google.protobuf.AnyProto
import com.google.protobuf.DescriptorProtos
import com.google.protobuf.TimestampProto
import io.kotest.matchers.shouldBe
import io.spine.option.OptionsProto
import io.spine.tools.compiler.protobuf.FileDependencies
import io.spine.tools.compiler.test.ImportsTestProto
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

@DisplayName("`FileDependencies` should")
internal class FileDependenciesSpec {

    @Test
    fun `obtain a list with only the file if there are no dependencies`() {
        val anyProto = AnyProto.getDescriptor()
        val deps = FileDependencies(listOf(anyProto))
        deps.asList() shouldBe listOf(anyProto)
    }

    @Test
    fun `obtain imports and the file itself`() {
        val deps = FileDependencies(listOf(ImportsTestProto.getDescriptor()))

        deps.asList() shouldBe listOf(
            // Sorted by least dependencies, and names.
            AnyProto.getDescriptor(),
            DescriptorProtos.getDescriptor(),
            TimestampProto.getDescriptor(),
            OptionsProto.getDescriptor(),
            ImportsTestProto.getDescriptor()
        )
    }

    @Test
    fun `obtain dependencies of multiple files`() {
        val deps = FileDependencies(listOf(
            AnyProto.getDescriptor(),
            TimestampProto.getDescriptor(),
            ImportsTestProto.getDescriptor()
        ))

        deps.asList() shouldBe listOf(
            AnyProto.getDescriptor(),
            DescriptorProtos.getDescriptor(),
            TimestampProto.getDescriptor(),
            OptionsProto.getDescriptor(),
            ImportsTestProto.getDescriptor()
        )
    }
}
