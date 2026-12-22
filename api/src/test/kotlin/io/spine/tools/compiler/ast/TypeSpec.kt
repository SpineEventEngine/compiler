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

import com.google.protobuf.Empty
import com.google.protobuf.Value
import io.kotest.matchers.shouldBe
import io.spine.base.ListOfAnys
import io.spine.tools.compiler.ast.PrimitiveType.TYPE_BOOL
import io.spine.tools.compiler.ast.PrimitiveType.TYPE_DOUBLE
import io.spine.tools.compiler.ast.PrimitiveType.TYPE_SFIXED64
import io.spine.tools.compiler.protobuf.field
import io.spine.tools.compiler.protobuf.toType
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

@DisplayName("`Type` should")
internal class TypeSpec {

    private val messageType: Type
    private val enumType: Type
    private val primitiveType: Type
    private val mapValueType: Type
    private val listItemType: Type

    init {
        val msg = io.spine.base.Error.getDescriptor()
        messageType = msg.field("details").toType()
        enumType = Value.getDescriptor().field("null_value").toType()
        primitiveType = msg.field("code").toType()
        mapValueType = msg.field("attributes").type.map.valueType
        listItemType = ListOfAnys.getDescriptor().field("value").type.list
    }

    @Nested inner class
    `obtain simple type name` {

        @Test
        fun `of 'Message' type`() {
            messageType.simpleName shouldBe "Any"
        }

        @Test
        fun `of enum type`() {
            enumType.simpleName shouldBe "NullValue"
        }

        @Test
        fun `rejecting for primitive types`() {
            assertThrows<IllegalStateException> {
                primitiveType.simpleName
            }
        }
    }

    @Nested inner class
    `obtain a type name of` {

        @Test
        fun message() {
            val msg = Empty.getDescriptor()
            msg.toType().name shouldBe msg.fullName
        }

        @Test
        fun enum() {
            val enum = PrimitiveType.getDescriptor()
            enum.toType().name shouldBe enum.fullName
        }

        @Test
        fun primitive() {
            TYPE_BOOL.toType().name shouldBe "bool"
            TYPE_DOUBLE.toType().name shouldBe "double"
            TYPE_SFIXED64.toType().name shouldBe "sfixed64"
        }
    }

    /**
     * This test checks the returned value supporting the reference in
     * the documentation of [TypeBase.primitive].
     */
    @Test
    fun `return 'PT_UNKNOWN' when is not primitive`() {
        val msg = com.google.protobuf.Any.getDescriptor()
        msg.toType().primitive shouldBe PrimitiveType.PT_UNKNOWN
    }
}
