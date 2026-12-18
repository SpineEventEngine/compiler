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

import io.spine.tools.compiler.render.CoordinatesFactory.Companion.nowhere
import io.spine.tools.compiler.render.NonRepeatingInsertionPoint
import io.spine.string.ti
import io.spine.tools.compiler.render.TextCoordinates
import io.spine.tools.compiler.render.TextFactory.text
import io.spine.tools.psi.java.lineNumber

/**
 * An insertion point located just before the primary declaration of a Java file.
 *
 * The primary declaration is the top-level class, interface, annotation, or an enum type,
 * which matches by name with the class.
 *
 * While technically Java allows other top-level declarations in the same file, those are rarely
 * used. `BeforePrimaryDeclaration` does not account for such declarations when searching for
 * a line number.
 *
 * This insertion point is not bound to the contents of the file in `label`,
 * thus allowing this type to be an object.
 *
 * @see BeforeNestedTypeDeclaration
 */
internal object BeforePrimaryDeclaration : NonRepeatingInsertionPoint {

    override val label: String
        get() = this.javaClass.simpleName

    override fun locateOccurrence(text: String): TextCoordinates {
        val txt = text(text)
        val file = txt.psiFile()
        if (file.classes.isNotEmpty()) {
            val psiClass = file.classes.first()
            val lineNumber = psiClass.lineNumber
            return atLine(lineNumber)
        }
        // The formatting of the logging output below is a bit "cryptic"
        // because we want to align the quoted code after the warning message.
        logger.atWarning().log {
            """
            Could not find a primary declaration in the code:
            ```java

            """.ti() +
            text.trimIndent() +
            """

            ```
            """.ti()
        }
        return nowhere
    }
}
