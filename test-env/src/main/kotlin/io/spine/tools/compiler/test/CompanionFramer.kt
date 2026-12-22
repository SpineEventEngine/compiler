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
import io.spine.tools.code.Kotlin

/**
 * An insertion point printer for the [CompanionFrame].
 */
public class CompanionFramer : InsertionPointPrinter<Kotlin>(Kotlin, setOf(CompanionFrame()))

private const val COMPANION_MARKER = " companion "

/**
 * An insertion point that frames the word `companion` in companion object declarations
 * from both sides.
 */
public class CompanionFrame : InsertionPoint {

    override val label: String
        get() = "CompanionFrame"

    override fun locate(text: String): Set<TextCoordinates> =
        text.lines()
            .asSequence()
            .mapIndexed { index, line -> index to line }
            .filter { it.second.contains(" companion object") }
            .flatMap { (index, line) ->
                val indexOfCompanion = line.indexOf(COMPANION_MARKER)
                listOf(
                    at(index, indexOfCompanion),
                    at(index, indexOfCompanion + COMPANION_MARKER.length)
                )
            }.toSet()
}
