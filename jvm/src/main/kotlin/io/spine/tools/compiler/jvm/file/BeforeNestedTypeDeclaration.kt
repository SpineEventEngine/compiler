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

package io.spine.tools.compiler.jvm.file

import io.spine.tools.compiler.jvm.ClassName
import io.spine.tools.compiler.render.CoordinatesFactory.Companion.nowhere
import io.spine.tools.compiler.render.NonRepeatingInsertionPoint
import io.spine.string.ti
import io.spine.tools.compiler.render.TextCoordinates
import io.spine.tools.compiler.render.TextFactory.text
import io.spine.tools.psi.java.lineNumber

/**
 * An insertion point before a nested type declaration.
 *
 * @see BeforePrimaryDeclaration
 */
public class BeforeNestedTypeDeclaration(
    private val name: ClassName
) : NonRepeatingInsertionPoint {

    init {
        require(name.isNested) {
            "The type `${name.canonical}` is not nested."
        }
    }

    override val label: String = ""

    override fun locateOccurrence(text: String): TextCoordinates {
        val txt = text(text)
        val psiClass = txt.locate(name)
        psiClass?.let {
            val lineNumber = it.lineNumber
            return atLine(lineNumber)
        }
        logger.atWarning().log { """
            Cannot find a declaration of the nested type `$name` in the code:
            ```java
            $text            
            ```
            """.ti()
        }
        return nowhere
    }
}
