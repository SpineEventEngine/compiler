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

import com.google.protobuf.Descriptors
import io.kotest.matchers.shouldBe
import io.spine.tools.compiler.ast.CallCardinality.BIDIRECTIONAL_STREAMING
import io.spine.tools.compiler.ast.CallCardinality.CLIENT_STREAMING
import io.spine.tools.compiler.ast.CallCardinality.SERVER_STREAMING
import io.spine.tools.compiler.ast.CallCardinality.UNARY
import io.spine.tools.compiler.test.DoctorProto
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.TestInstance.Lifecycle.PER_CLASS

@TestInstance(PER_CLASS)
@DisplayName("`MethodDescriptor` extensions should")
internal class MethodDescriptorExtsSpec {

    @Nested
    inner class
    `Recognize RPC cardinality` {

        @Test
        fun unary() {
            val method = method("Who")
            method.cardinality shouldBe UNARY
        }

        @Test
        fun `server streaming`() {
            val method = method("WhereAreYou")
            method.cardinality shouldBe SERVER_STREAMING
        }

        @Test
        fun `client streaming`() {
            val method = method("RescueCall")
            method.cardinality shouldBe CLIENT_STREAMING
        }

        @Test
        fun `bidirectional streaming`() {
            val method = method("WhichActor")
            method.cardinality shouldBe BIDIRECTIONAL_STREAMING
        }

        private fun method(name: String): Descriptors.MethodDescriptor {
            val service = DoctorProto.getDescriptor().services[0]
            return service.methods.find { it.name == name }!!
        }
    }
}
