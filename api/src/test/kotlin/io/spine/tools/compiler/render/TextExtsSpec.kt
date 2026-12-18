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

package io.spine.tools.compiler.render

import io.spine.string.containsNonSystemLineSeparator
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeSameInstanceAs
import io.spine.string.Separator
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

@DisplayName("Extension functions for `Text` should")
internal class TextExtsSpec {

    private lateinit var text: Text

    @BeforeEach
    fun createText() {
        val str = """
            1
            2
        """.withNonSystemSeparators()

        text = text { value = str }
    }

    @Test
    fun `trim indentations preserving system line separators`() {
        text.trimIndent().value.containsNonSystemLineSeparator() shouldBe false
    }

    @Test
    fun `prepend indentation preserving line separators`() {
        text.prependIndent().value.containsNonSystemLineSeparator() shouldBe false
    }

    @Test
    fun `ensure system line separators`() {
        text.ensureSystemLineSeparators().value.containsNonSystemLineSeparator() shouldBe false
    }

    @Test
    fun `return the same instance if separators are system`() {
        val goodSeparators = text.ensureSystemLineSeparators().value

        val withGoodSeparators = text { value = goodSeparators }

        withGoodSeparators.ensureSystemLineSeparators() shouldBeSameInstanceAs withGoodSeparators
    }
}

private fun String.withNonSystemSeparators(): String {
    return replace(Separator.nl(), Separator.nonSystem().last().value)
}
