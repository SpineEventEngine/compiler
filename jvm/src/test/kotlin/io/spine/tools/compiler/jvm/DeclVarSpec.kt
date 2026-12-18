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

@DisplayName("`DeclVar` should")
internal class DeclVarSpec {

    private val surname = DeclVar<String>(
        type = ClassName(String::class),
        name = "surname"
    )

    @Test
    fun `declare a Java variable`() {
        assertCode(surname, "java.lang.String surname;")
    }

    @Test
    fun `provide a read access to the created variable`() {
        assertCode(surname.read(), "surname")
    }

    @Test
    fun `set a value to the declared variable`() {
        val anderson = "Anderson"
        val expression = StringLiteral(anderson)
        assertCode(surname.set(expression), "surname = \"$anderson\";")
    }
}
