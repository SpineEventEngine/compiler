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

import com.google.protobuf.Empty
import io.kotest.matchers.shouldBe
import io.spine.tools.compiler.ast.file
import io.spine.tools.compiler.ast.findMessage
import io.spine.tools.compiler.ast.messageType
import io.spine.tools.compiler.ast.protoFileHeader
import io.spine.tools.compiler.ast.typeName
import io.spine.tools.compiler.jvm.file.javaOuterClassName
import io.spine.tools.compiler.jvm.file.javaPackage
import io.spine.tools.compiler.protobuf.toPbSourceFile
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

@DisplayName("`MessageType` extensions for Java should")
internal class MessageTypeExtsSpec {

    @Test
    fun `find its class, if it is present`() {
        val protoFile = Empty.getDescriptor().file.toPbSourceFile()
        val messageType = protoFile.findMessage("Empty")!!

        messageType.javaClass(protoFile.header) shouldBe Empty::class.java
    }

    @Test
    fun `return 'null', if the class is not available`() {
        val fileName = file {
            path = "given/types/synthetic.proto"
        }
        val type = messageType {
            name = typeName {
                packageName = "given.types"
                simpleName = "Synthetic"
            }
            file = fileName
        }
        val header = protoFileHeader {
            file = fileName
            option.apply {
                add(javaPackage("org.example.given.types"))
                add(javaOuterClassName("SyntheticProto"))
            }
        }

        type.javaClass(header) shouldBe null
    }
}
