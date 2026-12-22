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

import io.spine.tools.compiler.ast.ProtoDeclarationName
import io.spine.tools.code.Language

/**
 * The scheme by which the Protobuf type names are converted into language-specific type names.
 *
 * @param L The type of the target programming language.
 * @param N The type of the Protobuf declaration, such as message, enum, or service.
 * @param T The type of the programming language element in the target language.
 *
 * @property language a programming language for which the convention is defined.
 */
public interface Convention<L : Language, N: ProtoDeclarationName, T: NameElement<L>> {

    /**
     * Given a Protobuf type name, obtains the primary declaration generated from this Proto type.
     *
     * Not all Protobuf types are necessarily converted into declarations. Some conventions may
     * define generated declarations for only a portion of the Protobuf types. For others, this
     * method will return `null`.
     *
     * @param name The name of the type to define the declaration for.
     * @return the declaration generated for the given type or `null` if the declaration
     *   is not defined for the given type.
     */
    public fun declarationFor(name: N): Declaration<L, T>?

    /**
     * The target programming language.
     */
    public val language: L
}
