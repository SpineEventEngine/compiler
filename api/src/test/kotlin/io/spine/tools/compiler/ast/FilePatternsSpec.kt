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
import com.google.protobuf.BytesValue
import com.google.protobuf.Empty
import com.google.protobuf.Timestamp
import io.kotest.matchers.shouldBe
import io.spine.tools.compiler.ast.FilePatternFactory.infix
import io.spine.tools.compiler.ast.FilePatternFactory.prefix
import io.spine.tools.compiler.ast.FilePatternFactory.regex
import io.spine.tools.compiler.ast.FilePatternFactory.suffix
import io.spine.validation.ValidationError
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

@DisplayName("`FilePattern` extensions should")
internal class FilePatternsSpec {

    @Nested inner class
    `Prohibit empty or blank`{

        @Test
        fun suffix() {
            assertThrowing { suffix("") }
            assertThrowing { suffix(" ") }
        }

        @Test
        fun infix() {
            assertThrowing { infix("") }
            assertThrowing { infix(" ") }
        }

        @Suppress("DEPRECATION") // Supporting for backward compatibility.
        @Test
        fun prefix() {
            assertThrowing { prefix("") }
            assertThrowing { prefix(" ") }
        }

        @Test
        fun regex() {
            assertThrowing { regex("") }
            assertThrowing { regex(" ") }
        }

        private fun assertThrowing(call: () -> FilePattern) {
            assertThrows<IllegalArgumentException> {
                call.invoke()
            }
        }
    }

    @Nested inner class
    `Match a 'MessageType' file by` {

        @Test
        fun prefix() {
            @Suppress("DEPRECATION") // Supporting for backward compatibility.
            prefix("google/protobuf/any").run {
                matches(messageTypeOf<Any>()) shouldBe true
                matches(messageTypeOf<Timestamp>()) shouldBe false
            }
        }

        @Test
        fun infix() {
            infix("compiler/file").run {
                matches(messageTypeOf<FilePattern>()) shouldBe true
                matches(messageTypeOf<File>()) shouldBe true
                matches(messageTypeOf<Directory>()) shouldBe false
            }
        }

        @Test
        fun suffix() {
            suffix("y.proto").run {
                matches(messageTypeOf<Any>()) shouldBe true
                matches(messageTypeOf<Empty>()) shouldBe true
                matches(messageTypeOf<BytesValue>()) shouldBe false
            }
        }

        @Test
        fun regex() {
            val protobufFile = "google/protobuf/([a-z0-9_-]+)\\.proto\$"
            // Smoke test for the regex itself.
            val regex = Regex(protobufFile)
            regex.matches("google/protobuf/any.proto") shouldBe true

            regex(protobufFile).run {
                matches(messageTypeOf<Any>()) shouldBe true
                matches(messageTypeOf<Empty>()) shouldBe true
                matches(messageTypeOf<BytesValue>()) shouldBe true
                matches(messageTypeOf<ValidationError>()) shouldBe false
            }
        }
    }

    @Nested inner class
    `Match a file by` {

        @Suppress("DEPRECATION") // Still support for backward compatibility.
        @Test
        fun prefix() {
            prefix("C:/").run {
                matches(file { path = "C:/"}) shouldBe true
                matches(file { path = "C:/autoexec.bat" }) shouldBe true
                matches(file { path = "custom.proto" }) shouldBe false
            }
        }

        @Test
        fun suffix() {
            suffix("y.proto").run {
                matches(file { path = "any.proto" }) shouldBe true
                matches(file { path = "protobuf/empty.proto" }) shouldBe true
                matches(file { path = "api.proto" }) shouldBe false
            }
        }
    }
}
