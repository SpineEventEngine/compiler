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

import assertCode
import com.google.protobuf.ByteString
import com.google.protobuf.Message
import io.spine.protobuf.TypeConverter
import io.spine.tools.compiler.ast.FieldName
import io.spine.tools.compiler.ast.PrimitiveType
import io.spine.tools.compiler.ast.TypeInstances
import io.spine.tools.compiler.ast.TypeName
import io.spine.tools.compiler.ast.field
import io.spine.tools.compiler.ast.fieldName
import io.spine.tools.compiler.ast.fieldType
import io.spine.tools.compiler.ast.mapEntryType
import io.spine.tools.compiler.ast.toFieldType
import io.spine.tools.compiler.ast.typeName
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

@DisplayName("`ProtobufExpressions` should")
internal class ProtobufExpressionsSpec {

    private val message = ReadVar<Message>("messageVar")

    @Test
    fun `pack value into 'Any'`() {
        val packed = message.packToAny()
        assertCode(packed, "${TypeConverter::class.qualifiedName}.toAny(messageVar)")
    }

    @Test
    fun `yield the given 'ByteString' using 'copyFrom()'`() {
        val bytes = "foobar".toByteArray()
        val expression = CopyByteString(ByteString.copyFrom(bytes))
        assertCode(
            expression,
            "${ByteString::class.qualifiedName}.copyFrom(new byte[]{${bytes.joinToString()}})"
        )
    }

    @Nested inner class
    `for message expressions` {

        private val fieldName: FieldName = fieldName { value = "baz" }
        private val typeName: TypeName = typeName {
            simpleName = "StubType"
            packageName = "given.message"
        }

        @Test
        fun `access a singular field`() {
            val field = field {
                name = fieldName
                type = TypeInstances.string.toFieldType()
                declaringType = typeName
            }
            val fieldAccess = message.field(field)
            assertCode(fieldAccess.getter<Any>(), "$message.getBaz()")
        }

        @Test
        fun `access a list field`() {
            val field = field {
                name = fieldName
                type = fieldType { list = TypeInstances.string }
                declaringType = typeName
            }
            val fieldAccess = message.field(field)
            assertCode(fieldAccess.getter<Any>(), "$message.getBazList()")
        }

        @Test
        fun `access a map field`() {
            val field = field {
                name = fieldName
                type = fieldType {
                    map = mapEntryType {
                        keyType = PrimitiveType.TYPE_STRING
                        valueType = TypeInstances.string
                    }
                }
                declaringType = typeName
            }
            val fieldAccess = message.field(field)
            assertCode(fieldAccess.getter<Any>(), "$message.getBazMap()")
        }
    }
}
