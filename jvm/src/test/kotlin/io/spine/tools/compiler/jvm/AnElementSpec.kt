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
import org.junit.jupiter.api.Test

import org.junit.jupiter.api.DisplayName

@DisplayName("`AnElement` should")
internal class AnElementSpec {

    private val mainCode = "public static void main(String[] args) { }"
    private val main = AnElement(mainCode)

    @Test
    fun `return the provided code`() {
        main.code shouldBe mainCode
    }

    @Test
    fun `return the code as string representation`() {
        "$main" shouldBe mainCode
    }

    @Test
    fun `compare two elements`() {
        val main2 = AnElement(mainCode)
        main shouldBe main2
        main.hashCode() shouldBe main2.hashCode()

        val anotherFunc = AnElement("public void printSum(int a, int b) { }")
        main shouldNotBe anotherFunc
        main.hashCode() shouldNotBe anotherFunc.hashCode()
    }
}
