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
import com.google.protobuf.Timestamp
import io.kotest.matchers.shouldBe
import io.spine.tools.compiler.api.given.Project
import io.spine.tools.compiler.protobuf.toMessageType
import io.spine.tools.compiler.test.packageless.GlobalMessage
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import com.google.protobuf.Any as ProtoAny

@DisplayName("`MessageType` extensions should")
internal class MessageTypeExtsSpec {

    @Test
    fun `obtain qualified name of the type`() {
        val type = ProtoAny.getDescriptor().toMessageType()
        type.qualifiedName shouldBe "google.protobuf.Any"
    }

    @Test
    fun `obtain entity columns`() {
        val type = Project.getDescriptor().toMessageType()
        val columns = type.columns

        columns.size shouldBe 2
        columns[0].name.value shouldBe "name"
        columns[1].name.value shouldBe "status"
    }

    @Test
    fun `obtain the first field`() {
        val type = Timestamp.getDescriptor().toMessageType()

        type.firstField.name.value shouldBe "seconds"

        assertThrows<IllegalStateException> {
            val empty = Empty.getDescriptor().toMessageType()
            empty.firstField
        }
    }

    @Test
    fun `tell if the message is top-level`() {
        val any = ProtoAny.getDescriptor().toMessageType()
        any.isTopLevel shouldBe true

        val nested = GlobalMessage.LocalMessage.getDescriptor().toMessageType()
        nested.isTopLevel shouldBe false
    }

    @Test
    fun `obtain a field by a short name`() {
        val type = Timestamp.getDescriptor().toMessageType()
        val fieldName = "seconds"
        val field = type.field(fieldName)
        field.name.value shouldBe fieldName

        assertThrows<IllegalStateException> {
            type.field("minutes")
        }
    }
}
