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

import assertCode
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

@DisplayName("`FieldDeclaration` should")
internal class FieldDeclarationSpec {

    @Test
    fun `declare an arbitrary Java field`() {
        val code = "private static String surname = \"\";"
        val field = FieldDeclaration<String>("surname", code)
        assertCode(field, code)
    }

    @Test
    fun `declare a non-initialized Java field`() {
        val field = FieldDeclaration<String>(
            modifiers = "private final",
            type = ClassName(String::class),
            name = "surname"
        )
        assertCode(field, "private final java.lang.String surname;")
    }

    @Test
    fun `declare an initialized Java field`() {
        val field = FieldDeclaration(
            modifiers = "private final",
            type = ClassName(String::class),
            name = "surname",
            value = StringLiteral("Anderson")
        )
        assertCode(field, "private final java.lang.String surname = \"Anderson\";")
    }

    @Test
    fun `provide a read access to the field`() {
        val field = FieldDeclaration<String>("surname", "private static String surname = \"\";")
        assertCode(field.read(), "surname")
        assertCode(field.read(useThis = true), "this.surname")
    }
}
