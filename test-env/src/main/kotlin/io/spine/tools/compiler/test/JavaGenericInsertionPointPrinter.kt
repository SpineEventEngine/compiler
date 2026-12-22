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
import io.spine.tools.compiler.render.CoordinatesFactory.Companion.nowhere
import io.spine.tools.compiler.render.CoordinatesFactory.Companion.startOfFile
import io.spine.tools.compiler.render.InsertionPointPrinter
import io.spine.tools.compiler.render.NonRepeatingInsertionPoint
import io.spine.tools.compiler.render.TextCoordinates
import io.spine.tools.code.Java

public class JavaGenericInsertionPointPrinter :
    InsertionPointPrinter<Java>(Java, GenericInsertionPoint.entries.toSet())

public enum class GenericInsertionPoint : NonRepeatingInsertionPoint {

    FILE_START {
        override fun locateOccurrence(text: String): TextCoordinates = startOfFile
    },
    FILE_MIDDLE {
        override fun locateOccurrence(text: String): TextCoordinates = atLine(text.lines().size / 2)
    },
    FILE_END {
        override fun locateOccurrence(text: String): TextCoordinates = endOfFile
    },
    OUTSIDE_FILE {
        override fun locateOccurrence(text: String): TextCoordinates = nowhere
    };

    override val label: String
        get() = name.lowercase()
}
