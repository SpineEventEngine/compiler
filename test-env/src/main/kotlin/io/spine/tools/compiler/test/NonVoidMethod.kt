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

package io.spine.tools.compiler.test

import io.spine.tools.compiler.render.InsertionPoint
import io.spine.tools.compiler.render.InsertionPointPrinter
import io.spine.tools.compiler.render.TextCoordinates
import io.spine.tools.code.Java
import kotlin.text.RegexOption.DOT_MATCHES_ALL

/**
 * An insertion point marking a public non-void instance method.
 */
public class NonVoidMethod : InsertionPoint {

    private companion object {
        @Suppress("MaxLineLength")
        private val publicInstanceMethodPattern = Regex(
            "\\s*public\\s+((final)|(abstract)\\s+)?(synchronized)?(?!(class)|(@?interface)|(enum)|(void)).+\\s*",
            DOT_MATCHES_ALL
        )
    }

    override val label: String
        get() = "NonVoidMethod"

    override fun locate(text: String): Set<TextCoordinates> =
        text.lines()
            .asSequence()
            .mapIndexed { index, line -> index to line }
            .filter { publicInstanceMethodPattern.matches(it.second) }
            .map { atLine(it.first - 1) }
            .toSet()
}

/**
 * A printer for [NonVoidMethod].
 */
public class NonVoidMethodPrinter : InsertionPointPrinter<Java>(Java, setOf(NonVoidMethod()))
