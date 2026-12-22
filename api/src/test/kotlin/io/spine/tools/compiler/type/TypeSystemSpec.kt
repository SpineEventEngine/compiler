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

package io.spine.tools.compiler.type

import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.types.shouldBeInstanceOf
import io.spine.tools.compiler.ast.EnumType
import io.spine.tools.compiler.ast.MessageType
import io.spine.tools.compiler.ast.Service
import io.spine.tools.compiler.ast.serviceName
import io.spine.tools.compiler.ast.typeName
import io.spine.tools.compiler.test.TypesTestEnv.enumTypeName
import io.spine.tools.compiler.test.TypesTestEnv.messageTypeName
import io.spine.tools.compiler.test.TypesTestEnv.multipleFilesHeader
import io.spine.tools.compiler.test.TypesTestEnv.serviceNameMultiple
import io.spine.tools.compiler.test.TypesTestEnv.typeSystem
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

@DisplayName("`TypeSystem` should")
class TypeSystemSpec {

    @Nested inner class
    find {
        @Test
        fun `message by name`() {
            val (messageType, file) = typeSystem.findMessage(messageTypeName)!!
            messageType shouldNotBe null
            file shouldNotBe null

            messageType.name shouldBe messageTypeName
            file shouldBe multipleFilesHeader
        }

        @Test
        fun `enum by name`() {
            val (enumType, file) = typeSystem.findEnum(enumTypeName)!!
            enumType shouldNotBe null
            file shouldNotBe null

            enumType.name shouldBe enumTypeName
            file shouldBe multipleFilesHeader
        }

        @Test
        fun `enum or message type by name`() {
            val (enumType, _) = typeSystem.findMessageOrEnum(enumTypeName)!!
            enumType.shouldBeInstanceOf<EnumType>()

            val (messageType, _) = typeSystem.findMessageOrEnum(messageTypeName)!!
            messageType.shouldBeInstanceOf<MessageType>()
        }

        @Test
        fun `service by name`() {
            val (service, _) = typeSystem.findService(serviceNameMultiple)!!
            service.shouldBeInstanceOf<Service>()
        }
    }

    @Nested inner class
    `not find` {

        @Test
        fun `message type by enum name`() {
            val declaration = typeSystem.findMessage(enumTypeName)
            declaration shouldBe null
        }

        @Test
        fun `enum type by message name`() {
            val declaration = typeSystem.findEnum(messageTypeName)
            declaration shouldBe null
        }

        @Test
        fun `unknown type`() {
            val declaration = typeSystem.findMessageOrEnum(typeName {
                simpleName = "ThisTypeIsUnknown"
                packageName = "com.acme"
            })
            declaration shouldBe null
        }

        @Test
        fun `service by unknown name`() {
            val service = typeSystem.findService(serviceName {
                simpleName = "ThisServiceIsUnknown"
                packageName = "com.acme"
            })
            service shouldBe null
        }
    }
}
