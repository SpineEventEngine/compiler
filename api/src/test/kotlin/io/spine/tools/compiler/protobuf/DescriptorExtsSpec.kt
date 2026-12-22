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

package io.spine.tools.compiler.protobuf

import io.kotest.matchers.shouldBe
import io.spine.tools.compiler.test.TopLevelEnum
import io.spine.tools.compiler.test.TopLevelMessage
import io.spine.tools.compiler.test.TopLevelMessage.NestedEnum
import io.spine.tools.compiler.test.TopLevelMessage.NestedMessage
import io.spine.tools.compiler.test.packageless.GlobalMessage
import io.spine.tools.compiler.test.packageless.GlobalMessage.LocalMessage
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.TestInstance.Lifecycle.PER_CLASS


@TestInstance(PER_CLASS)
@DisplayName("`Descriptor` extensions should")
internal class DescriptorExtsSpec {

    /**
     * The name of the proto package of the stub types.
     */
    private val protoPackage = "spine.compiler.test"

    @Nested
    inner class
    `Obtain 'TypeName'` {

        @Test
        fun `for a top-level message`() {
            val name = TopLevelMessage.getDescriptor().name()
            name.qualifiedName shouldBe "$protoPackage.TopLevelMessage"
        }

        @Test
        fun `for a top-level enum`() {
            val name = TopLevelEnum.getDescriptor().name()
            name.qualifiedName shouldBe "$protoPackage.TopLevelEnum"
        }

        @Test
        fun `for a nested message`() {
            val name = NestedMessage.VeryNestedMessage.getDescriptor().name()
            name.qualifiedName shouldBe
                    "$protoPackage.TopLevelMessage.NestedMessage.VeryNestedMessage"
        }

        @Test
        fun `for a nested enum`() {
            val name = NestedEnum.getDescriptor().name()
            name.qualifiedName shouldBe "$protoPackage.TopLevelMessage.NestedEnum"
        }

        @Test
        fun `for a top-level message without a package`() {
            val name = GlobalMessage.getDescriptor().name()
            name.qualifiedName shouldBe "GlobalMessage"
        }

        @Test
        fun `for a nested message without a package`() {
            val name = LocalMessage.getDescriptor().name()
            name.qualifiedName shouldBe "GlobalMessage.LocalMessage"
        }
    }
}
