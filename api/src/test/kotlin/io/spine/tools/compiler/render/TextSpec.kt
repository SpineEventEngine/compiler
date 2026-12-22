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

import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.types.shouldBeSameInstanceAs
import io.spine.testing.UtilityClassTest
import io.spine.tools.compiler.render.TextFactory.createText
import io.spine.tools.compiler.render.TextFactory.text
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

@DisplayName("`TextFactory` should")
class TextFactoryTest: UtilityClassTest<TextFactory>(
    TextFactory::class.java) {

    private val nl = System.lineSeparator()

    @Test
    fun `find substring`() {
        val text = createText("abra", "ka", "dabra")

        assertThrows<IllegalArgumentException> { text.contains("abra${nl}ka") }

        text.contains("abra") shouldBe true
        text.contains("kada") shouldBe false
    }

    @Test
    fun `must not accept lines with separators`() {
        assertThrows<IllegalArgumentException> {  createText("un", "${nl}o") }
        assertThrows<IllegalArgumentException> {  text(listOf("dos", "tres${nl}")) }
    }

    @Test
    fun `always return the same value`() {
        val text = createText("donna", "be", "la", "mare")

        text.value shouldBeSameInstanceAs text.value
    }

    @Test
    fun `provide 'newLine()' shortcut method`() {
        TextFactory.newLine() shouldBeSameInstanceAs nl
    }
}
