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

package io.spine.tools.compiler.ast

import com.google.protobuf.Message
import io.spine.annotation.GeneratedMixin
import io.spine.annotation.Internal

/**
 * Name of a high-level Protobuf declaration.
 */
@Internal
@GeneratedMixin
public interface ProtoDeclarationName : Message {

    /**
     * The fully qualified name, which identifies the declaration.
     */
    public val qualifiedName: String
}

/**
 * Joins the given parts of the name of a Protobuf declaration, skipping the empty ones.
 *
 * @param packageName The name of the package, or an empty string if there is no package.
 * @param nestingNames The names of the types nesting the declaration, the outermost first.
 * @param simpleName The short name of the declaration.
 */
internal fun joinQualifiedName(
    packageName: String,
    nestingNames: List<String>,
    simpleName: String
): String = buildList {
    add(packageName)
    addAll(nestingNames)
    add(simpleName)
}.filter { it.isNotEmpty() }.joinToString(separator = ".")
