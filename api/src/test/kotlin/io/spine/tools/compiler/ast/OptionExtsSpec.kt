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

import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldBeEmpty
import io.kotest.matchers.string.shouldContain
import io.spine.option.OptionsProto
import io.spine.protobuf.field
import io.spine.tools.compiler.ast.given.Citizen
import io.spine.tools.compiler.ast.given.NotificationRequest
import io.spine.tools.compiler.ast.given.NotificationService
import io.spine.tools.compiler.ast.given.OptionExtsSpecProto
import io.spine.tools.compiler.ast.given.Selector
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

@DisplayName("Extensions for `Option` should")
internal class OptionExtsSpec {

    @Nested inner class
    `obtain options for`{

        @Test
        fun  `a file`() {
            val file = OptionExtsSpecProto.getDescriptor()
            val options = file.options()

            options.named("type_url_prefix").run {
                doc.leadingComment shouldContain "We use type URL prefix"
                span.run {
                    startLine shouldBe 22
                    startColumn shouldBe 1
                    endLine shouldBe 22
                    endColumn shouldBe 44
                }
            }

            options.named("java_package").run {
                doc.leadingComment shouldContain "The preferred package"
                span.run {
                    startLine shouldBe 25
                    startColumn shouldBe 1
                    endLine shouldBe 25
                    endColumn shouldBe 59
                }
            }
        }

        @Test
        fun `a message`() {
            val msg = Selector.getDescriptor()
            val options = msg.options()

            options.named("deprecated").run {
                doc.leadingComment shouldContain "This is a standard message option."
                doc.trailingComment shouldContain "A trailing comment for the option."

                span.run {
                    startLine shouldBe 43
                    startColumn shouldBe 5
                    endLine shouldBe 43
                    endColumn shouldBe 31
                }
            }

            options.named("entity").run {
                doc.leadingComment shouldContain "This is a custom Spine option."
                doc.trailingComment shouldContain "Another trailing comment."

                span.run {
                    startLine shouldBe 47
                    startColumn shouldBe 5
                    endLine shouldBe 50
                    endColumn shouldBe 7
                }
            }
        }

        @Test
        fun `a field`() {
            val field = Selector.getDescriptor().field("position")!!
            val options = field.options()

            options.named("required").run {
                doc.leadingComment.shouldBeEmpty()
                span .run {
                    startLine shouldBe 55
                    startColumn shouldBe 9
                    endLine shouldBe 55
                    endColumn shouldBe 26
                }
            }
        }

        @Test
        fun `a field group under oneof`() {
            val oneof = NotificationRequest.getDescriptor().oneofs.find { it.name == "channel" }!!
            val options = oneof.options()

            options.named("choice").run {
                doc.leadingComment shouldContain "A channel must be selected."
                doc.trailingComment shouldContain "The trailing comment for the `oneof` option."

                span.run {
                    startLine shouldBe 92
                    startColumn shouldBe 9
                    endLine shouldBe 92
                    endColumn shouldBe 46
                }
            }
        }

        @Test
        fun `an enum`() {
            val enum = Selector.Position.getDescriptor()
            val options = enum.options()

            options.named("deprecated").run {
                doc.leadingComment shouldContain "A standard enum option."
                span.run {
                    startLine shouldBe 62
                    endLine shouldBe 62
                    startColumn shouldBe 9
                    endColumn shouldBe 35
                }
            }
        }

        @Test
        fun `an enum item`() {
            val item = Selector.Position.POSITION_LEFT.valueDescriptor
            val options = item.options()

            options.named("deprecated").run {
                // Enum item docs are not available from descriptors.
                doc.leadingComment.shouldBeEmpty()
                span.run {
                    startLine shouldBe 69
                    endLine shouldBe 69
                    startColumn shouldBe 13
                    endColumn shouldBe 31
                }
            }
        }

        @Test
        fun `a service`() {
            val service = NotificationService.getDescriptor()
            val options = service.options()

            options.named("deprecated").run {
                doc.leadingComment shouldContain "A standard service option."
                doc.trailingComment shouldContain "Trailing comment for the standard option."

                span.run {
                    startLine shouldBe 110
                    startColumn shouldBe 5
                    endLine shouldBe 110
                    endColumn shouldBe 31
                }
            }
        }

        @Test
        fun `a service method`() {
            val method = NotificationService.getDescriptor().methods.find {
                it.name == "SendNotification"
            }!!
            val options = method.options()

            options.named("idempotency_level").run {
                doc.leadingComment shouldContain "Ensure retry-safe behavior."
                doc.trailingComment shouldContain "Trailing comment for the standard method option."

                span.run {
                    startLine shouldBe 120
                    startColumn shouldBe 9
                    endLine shouldBe 120
                    endColumn shouldBe 47
                }
            }
        }
    }

    @Test
    fun `return value of a boolean option`() {
        val option = Citizen.getDescriptor()
            .field(Citizen.TAX_CODE_FIELD_NUMBER)!!
            .options().first()
        option.name shouldBe OptionsProto.required.descriptor.name
        option.boolValue shouldBe true
    }
}

private fun List<Option>.named(name: String): Option = find { it.name == name }!!
