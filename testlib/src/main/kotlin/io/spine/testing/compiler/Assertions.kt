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

import io.spine.logging.testing.tapConsole
import io.spine.tools.compiler.Compilation
import org.junit.jupiter.api.assertThrows

/**
 * Asserts that the given [action] fails compilation, returning the thrown error
 * together with the console output it produced.
 *
 * The console output is captured via [tapConsole] — so the deliberately provoked
 * compilation error does not pollute the build log — and returned as the second
 * component of the pair, letting callers inspect the diagnostics if they need to.
 *
 * @param action The code expected to fail with a [Compilation.Error].
 * @return A pair of the thrown [Compilation.Error] and the captured console output.
 * @see tapConsole
 */
public fun assertCompilationError(action: () -> Unit): Pair<Compilation.Error, String> {
    lateinit var error: Compilation.Error
    val output = tapConsole {
        error = assertThrows<Compilation.Error> {
            action()
        }
    }
    return error to output
}
