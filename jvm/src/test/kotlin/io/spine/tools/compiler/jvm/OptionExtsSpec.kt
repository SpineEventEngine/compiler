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
import io.spine.option.EveryIsOption
import io.spine.option.IsOption
import io.spine.tools.compiler.ast.find
import io.spine.tools.compiler.protobuf.toHeader
import io.spine.tools.compiler.protobuf.toMessageType
import life.earth.Elephant
import life.earth.MultipleFiles
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

@DisplayName("Extensions of option classes should")
internal class OptionExtsSpec {

    @Nested inner class
    `provide qualified Java type name for ` {

        private val fileHeader = MultipleFiles.getDescriptor().toHeader()

        @Test
        fun `'every_is' option`() {
            val isOption = fileHeader.optionList.find<EveryIsOption>()

            isOption!!.qualifiedJavaType(fileHeader) shouldBe "life.earth.Animal"
        }

        @Test
        fun `'is' option`() {
            val isOption = Elephant.getDescriptor().toMessageType().optionList.find<IsOption>()

            isOption!!.qualifiedJavaType(fileHeader) shouldBe isOption.javaType
        }
    }
}
