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

import com.google.protobuf.BoolValue
import com.google.protobuf.StringValue
import io.kotest.matchers.shouldBe
import io.spine.test.fields.FieldExtsSpecProto
import io.spine.tools.compiler.ast.find
import io.spine.tools.compiler.jvm.JavaFileOptionNames.JAVA_MULTIPLE_FILES
import io.spine.tools.compiler.jvm.JavaFileOptionNames.JAVA_OUTER_CLASSNAME
import io.spine.tools.compiler.jvm.JavaFileOptionNames.JAVA_PACKAGE
import io.spine.tools.compiler.protobuf.toHeader
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

@DisplayName("`JavaFileOptionNames` should")
internal class JavaFileOptionNamesSpec {

    /**
     * Finds each option by its name in the header of `field_exts_spec.proto`,
     * which sets all three options.
     */
    @Nested inner class
    `name the option` {

        private val options = FieldExtsSpecProto.getDescriptor().toHeader().optionList

        @Test
        fun `'java_package'`() {
            val option = options.find(JAVA_PACKAGE, StringValue::class.java)

            option?.value shouldBe "io.spine.test.fields"
        }

        @Test
        fun `'java_multiple_files'`() {
            val option = options.find(JAVA_MULTIPLE_FILES, BoolValue::class.java)

            option?.value shouldBe true
        }

        @Test
        fun `'java_outer_classname'`() {
            val option = options.find(JAVA_OUTER_CLASSNAME, StringValue::class.java)

            option?.value shouldBe "FieldExtsSpecProto"
        }
    }
}
