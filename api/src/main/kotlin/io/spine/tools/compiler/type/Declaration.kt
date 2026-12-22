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

package io.spine.tools.compiler.type

import io.spine.tools.code.Language
import java.nio.file.Path

/**
 * A type declaration that can be generated from a Protobuf type.
 *
 * @property name the name of the generated type.
 * @property path the path to the file where the declaration is placed.
 *
 * @param L the type of the target language.
 * @param T the language-specific type of the type name element.
 */
public data class Declaration<L: Language, T : NameElement<L>>(
    public val name: T,
    public val path: Path
)
