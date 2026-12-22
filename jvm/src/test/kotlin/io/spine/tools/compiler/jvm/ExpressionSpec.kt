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
import io.kotest.matchers.shouldNotBe
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

@DisplayName("`Expression` should")
internal class ExpressionSpec {

    private val eight = "4 + 4"

    @Test
    fun `return the provided code`() {
        Expression<Int>(eight).code shouldBe eight
    }

    @Test
    fun `return code as string representation`() {
        "${Expression<Int>(eight)}" shouldBe eight
    }

    @Test
    fun `compare two expressions`() {
        val expression = "2 + 2 * 2"
        val six = Expression<Int>(expression)
        val anotherSix = Expression<Int>(expression)
        six shouldBe anotherSix
        six.hashCode() shouldBe anotherSix.hashCode()

        val nine = Expression<Int>("9")
        six shouldNotBe nine
        six.hashCode() shouldNotBe nine.hashCode()
    }
}
