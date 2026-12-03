/*
 * Copyright 2026, TeamDev. All rights reserved.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * https://www.apache.org/licenses/LICENSE-2.0
 *
 * Redistribution and use in source and/or binary forms, with or without
 * modification, must retain the above copyright notice and the following
 * disclaimer.
 *
 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS
 * "AS IS" AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT
 * LIMITED TO, THE IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR
 * A PARTICULAR PURPOSE ARE DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT
 * OWNER OR CONTRIBUTORS BE LIABLE FOR ANY DIRECT, INDIRECT, INCIDENTAL,
 * SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES (INCLUDING, BUT NOT
 * LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES; LOSS OF USE,
 * DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND ON ANY
 * THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT
 * (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE
 * OF THIS SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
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

@DisplayName("`ProtoFileHeader` extensions for Java should")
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
