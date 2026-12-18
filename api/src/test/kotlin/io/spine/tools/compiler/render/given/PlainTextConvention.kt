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

package io.spine.tools.compiler.render.given

import io.spine.tools.compiler.ast.TypeName
import io.spine.tools.compiler.type.Convention
import io.spine.tools.compiler.type.Declaration
import io.spine.tools.code.AnyLanguage
import io.spine.tools.code.Language
import kotlin.io.path.Path

object PlainTextConvention : Convention<Language, TypeName, PlainTextName> {

    override fun declarationFor(name: TypeName): Declaration<Language, PlainTextName> {
        val generatedName = PlainTextName(name.simpleName)
        val packageDir = name.packageName.replace('.', '/')
        return Declaration(
            generatedName,
            Path("$packageDir/${name.simpleName.lowercase()}.txt")
        )
    }

    override val language: Language = AnyLanguage
}
