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

import io.kotest.matchers.shouldBe
import io.spine.protobuf.pack
import io.spine.protobuf.unpackKnownType
import java.util.UUID
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

@DisplayName("The Compiler Gradle Plugin should")
internal class DescriptorSetFileITest {

    /**
     * This test verifies that it is possible to unpack an instance of [com.google.protobuf.Any]
     * using the extension function [unpackKnownType].
     *
     * The extension indirectly calls [io.spine.type.KnownTypes] created using descriptor set files loaded
     * from the classpath. If the unpacking works, it means we have descriptor set files produced for in this module.
     */
    @Test
    fun `enable creation of descriptor set files`() {
        val taskId = taskId { uuid = UUID.randomUUID().toString() }
        val packed = taskId.pack()
        val unpacked = packed.unpackKnownType()
        unpacked shouldBe taskId
    }
}
