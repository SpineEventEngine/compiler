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

import io.spine.tools.compiler.render.CoordinatesFactory.Companion.endOfFile
import io.spine.tools.compiler.render.CoordinatesFactory.Companion.startOfFile
import io.spine.tools.compiler.render.InsertionPointPrinter
import io.spine.tools.compiler.render.NonRepeatingInsertionPoint
import io.spine.tools.compiler.render.TextCoordinates
import io.spine.tools.code.Kotlin

public class VariousKtInsertionPointsPrinter :
    InsertionPointPrinter<Kotlin>(Kotlin, KotlinInsertionPoint.entries.toSet())

public enum class KotlinInsertionPoint : NonRepeatingInsertionPoint {

    FILE_START {
        override fun locateOccurrence(text: String): TextCoordinates = startOfFile
    },
    FILE_END {
        override fun locateOccurrence(text: String): TextCoordinates = endOfFile
    },
    LINE_FOUR_COL_THIRTY_THREE {
        override fun locateOccurrence(text: String): TextCoordinates = at(3, 33)
    };

    override val label: String
        get() = name.lowercase()
}
