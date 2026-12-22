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

package io.spine.testing.compiler

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.string.shouldContain
import io.spine.tools.compiler.Compilation
import java.io.File
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

@DisplayName("`assertCompilationError()` should")
internal class AssertionsSpec {

    private val file = File("Order.proto")
    private val line = 100
    private val column = 5
    private val message = "The ID field has an unsupported type."

    @Test
    fun `return the thrown compilation error`() {
        val (error, _) = assertCompilationError {
            Compilation.error(file, line, column, message)
        }
        error.message shouldContain message
    }

    @Test
    fun `capture the console output produced during compilation`() {
        val (_, output) = assertCompilationError {
            Compilation.error(file, line, column, message)
        }
        output shouldContain message
        output shouldContain "$line:$column"
    }

    @Test
    fun `fail when the action does not raise a compilation error`() {
        shouldThrow<AssertionError> {
            assertCompilationError {
                // Does nothing, so no `Compilation.Error` is raised.
            }
        }
    }
}
