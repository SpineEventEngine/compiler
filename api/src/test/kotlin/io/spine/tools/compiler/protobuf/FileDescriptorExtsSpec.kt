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

import com.google.protobuf.AnyProto
import com.google.protobuf.TimestampProto
import io.kotest.matchers.shouldBe
import io.spine.tools.compiler.test.ImportsTestProto
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

@DisplayName("`FileDescriptor` extensions should")
internal class FileDescriptorExtsSpec {

    /** The descriptor of `google/protobuf/any.proto`. */
    private val anyProto = AnyProto.getDescriptor()

    /** The descriptor of `imports_test.proto`. */
    private val importsTestProto = ImportsTestProto.getDescriptor()

    /** The descriptor of `google/protobuf/timestamp.proto`. */
    private val timestampProto = TimestampProto.getDescriptor()

    @Test
    fun `obtain a total number of imports of the file`() {
        anyProto.importCount shouldBe 0
        importsTestProto.importCount shouldBe 3
    }

    @Test
    fun `tell if a file is imported by another`() {
        anyProto.isImportedBy(importsTestProto) shouldBe true
        timestampProto.isImportedBy(importsTestProto) shouldBe true

        importsTestProto.run {
            isImportedBy(anyProto) shouldBe false
            isImportedBy(timestampProto) shouldBe false
        }
    }
}
