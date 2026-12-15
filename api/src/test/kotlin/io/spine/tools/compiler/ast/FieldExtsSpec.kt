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

import com.google.protobuf.Any
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.string.shouldContain
import io.spine.tools.compiler.ast.PrimitiveType.TYPE_STRING
import io.spine.tools.compiler.ast.given.Driver
import io.spine.tools.compiler.ast.given.Tractor
import io.spine.tools.compiler.given.value.DiceRoll
import io.spine.tools.compiler.given.value.Student
import io.spine.tools.compiler.protobuf.toField
import io.spine.tools.compiler.protobuf.toMessageType
import io.spine.option.MinOption
import io.spine.option.OptionsProto
import io.spine.option.PatternOption
import io.spine.protobuf.field
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.TestInstance.Lifecycle.PER_CLASS

@TestInstance(PER_CLASS)
@DisplayName("`Field` extensions should")
internal class FieldExtsSpec {

    @Nested inner class
    `check if a field is` {

        @Test
        fun list() {
            val field = Field.newBuilder()
                .setType(fieldType {
                    list = TYPE_STRING.toType()
                })
                .buildPartial()

            field.isList shouldBe true
        }

        @Test
        fun map() {
            val field = Field.newBuilder()
                .setType(fieldType {
                    map = mapEntryType {
                        keyType = TYPE_STRING
                        valueType = TYPE_STRING.toType()
                    }
                })
                .buildPartial()

            field.isMap shouldBe true
        }

        @Suppress("DEPRECATION") // testing deprecated API.
        @Test
        fun `not repeated`() {
            val field = Field.newBuilder()
                .setType(fieldType { primitive = TYPE_STRING })
                .buildPartial()

            field.isRepeated shouldBe false
        }
    }

    @Test
    fun `add field documentation`() {
        val field = Tractor.getDescriptor().toMessageType().field("driver")
        val doc = field.doc
        doc.run {
            leadingComment shouldContain "This is the leading comment"
            trailingComment shouldContain "This is the trailing comment"
            detachedCommentList.find { it.contains("detached comment") } shouldNotBe null
        }
    }

    @Test
    fun `add field coordinates`() {
        val field = Driver.getDescriptor().toMessageType().field("license_number")
        val span = field.span
        span.run {
            startLine shouldBe 55
            startColumn shouldBe 5
            endLine shouldBe 55
            endColumn shouldBe 51
        }
    }

    @Test
    fun `find the option by its generated extension type`() {
        val field = Student.getDescriptor()
            .field(Student.ID_FIELD_NUMBER)!!
            .toField()
        field.findOption(OptionsProto.setOnce) shouldNotBe null
    }

    @Nested inner class
    `find the option by its type` {

        private val field = DiceRoll.getDescriptor().fields[0].toField()

        @Test
        fun `if it is applied`() {
            field.findOption<MinOption>() shouldBe
                    field.optionList.find("min").shouldNotBeNull().unpack<MinOption>()
            field.findOption<PatternOption>() shouldBe null
        }

        @Test
        fun `ignoring the type URL prefix`() {
            val prefix = "type.example.org"
            val minOption = field.option<MinOption>()
            val repacked = field.optionList.find("min").shouldNotBeNull().copy {
                type = type.copy { message = message.copy { typeUrlPrefix = prefix } }
                value = Any.pack(minOption, prefix)
            }
            val withRepacked = field.copy {
                option.clear()
                option.add(repacked)
            }
            withRepacked.findOption<MinOption>() shouldBe minOption
            withRepacked.optionList.find<MinOption>() shouldBe minOption
        }
    }
}
