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
