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

import io.kotest.matchers.shouldBe
import io.spine.tools.compiler.ast.Option
import io.spine.tools.compiler.ast.ProtoFileHeader
import io.spine.tools.compiler.ast.file
import io.spine.tools.compiler.ast.protoFileHeader
import io.spine.tools.compiler.jvm.file.javaMultipleFiles
import io.spine.tools.compiler.jvm.file.javaOuterClassName
import io.spine.tools.compiler.jvm.file.javaPackage
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

@DisplayName("Java-specific `ProtoFileHeader` extensions should")
internal class ProtoFileHeaderExtsSpec {

    @Nested inner class
    `obtain the Java package` {

        @Test
        fun `from the option`() {
            val header = headerWith(javaPackage("org.example.delivery"))

            header.javaPackage() shouldBe "org.example.delivery"
        }

        @Test
        fun `from the Protobuf package if the option is not set`() {
            headerWith().javaPackage() shouldBe PROTO_PACKAGE
        }
    }

    @Nested inner class
    `tell that multiple Java files are` {

        @Test
        fun `generated if the option is set`() {
            headerWith(javaMultipleFiles).javaMultipleFiles() shouldBe true
        }

        @Test
        fun `not generated if the option is not set`() {
            headerWith().javaMultipleFiles() shouldBe false
        }
    }

    @Nested inner class
    `obtain the name of the outer class` {

        @Test
        fun `from the option`() {
            val header = headerWith(javaOuterClassName("DeliveryProto"))

            header.javaOuterClassName() shouldBe "DeliveryProto"
        }

        @Test
        fun `from the file name if the option is not set`() {
            headerWith().javaOuterClassName() shouldBe "ParcelEvents"
        }
    }
}

private const val PROTO_PACKAGE = "given.delivery"

/**
 * Creates a header of the `parcel_events.proto` file with the given options.
 */
private fun headerWith(vararg options: Option): ProtoFileHeader = protoFileHeader {
    file = file { path = "given/delivery/parcel_events.proto" }
    packageName = PROTO_PACKAGE
    option.addAll(options.asList())
}
