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

import com.google.protobuf.Timestamp
import com.google.protobuf.TimestampProto
import io.kotest.matchers.shouldBe
import io.spine.tools.compiler.ast.FieldType
import io.spine.tools.compiler.ast.MessageType
import io.spine.tools.compiler.ast.field
import io.spine.tools.compiler.protobuf.ProtoFileList
import io.spine.tools.compiler.protobuf.toMessageType
import io.spine.tools.compiler.protobuf.toPbSourceFile
import io.spine.tools.compiler.type.TypeSystem
import io.spine.test.fields.FieldExamples
import io.spine.test.fields.FieldExtsSpecProto
import io.spine.test.fields.Flower
import java.io.File
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

@DisplayName("`FieldType` extensions should")
internal class FieldTypeExtsSpec {

    @Nested
    inner class
    `provide Java class name for` : FieldTypeTest() {

        @Test
        fun `a message field`() {
            typeOf("timestamp").javaClassName(typeSystem) shouldBe ClassName(Timestamp::class.java)
        }

        @Test
        fun `an enum field`() {
            typeOf("flower").javaClassName(typeSystem) shouldBe ClassName(Flower::class.java)
        }

        @Test
        @Suppress("PLATFORM_CLASS_MAPPED_TO_KOTLIN") // It's what we test here.
        fun `a primitive field`() {
            typeOf("total").javaClassName(typeSystem) shouldBe ClassName(Integer::class.java)
        }

        @Test
        fun `a repeated field`() {
            typeOf("note").javaClassName(typeSystem) shouldBe ClassName(List::class.java)
        }

        @Test
        fun `a map field`() {
            typeOf("count").javaClassName(typeSystem) shouldBe ClassName(Map::class.java)
        }
    }
}

abstract class FieldTypeTest(
    private val messageType: MessageType = FieldExamples.getDescriptor().toMessageType()
) {
    protected val typeSystem: TypeSystem by lazy {
        val descriptors = setOf(
            FieldExtsSpecProto.getDescriptor(),
            TimestampProto.getDescriptor()
        )
        val protoSources = descriptors.map { File(it.file.name) }
        val protoFiles = descriptors.map { it.toPbSourceFile() }.toSet()
        TypeSystem(ProtoFileList(protoSources), protoFiles)
    }
    protected fun typeOf(fieldName: String): FieldType = messageType.field(fieldName).type
}
