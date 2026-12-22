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
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.spine.tools.compiler.given.type.DeeplyNestedProto
import io.spine.tools.compiler.protobuf.toPbSourceFile
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

@DisplayName("`ProtobufSourceFile` extensions should")
internal class ProtobufSourceFileExtsSpec {

    @Test
    fun `find a top level message type by its simple name`() {
        val protoFile = Empty.getDescriptor().file.toPbSourceFile()
        val simpleName = "Empty"
        val messageType = protoFile.findMessage(simpleName)

        messageType shouldNotBe null
        messageType!!.name.simpleName shouldBe simpleName
    }

    @Test
    fun `find a nested message by its nesting path`() {
        val protoFile = DeeplyNestedProto.getDescriptor().toPbSourceFile()

        val outer = "Outer"
        val inner = "Inner"
        val yetInner = "YetInner"

        // Positive cases.
        protoFile.findMessage(outer)!!.name.simpleName shouldBe outer
        protoFile.findMessage(inner, outer)!!.name.simpleName shouldBe inner
        protoFile.findMessage(yetInner, outer, inner)!!.name.simpleName shouldBe yetInner

        // Negative cases.

        // The nested message does not have a full path to it.
        protoFile.findMessage(yetInner) shouldBe null

        // Not a full path given.
        protoFile.findMessage(yetInner, outer) shouldBe null

        // Wrong order of enclosing types.
        protoFile.findMessage(yetInner, inner, outer) shouldBe null
    }
}
