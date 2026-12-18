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

package io.spine.tools.compiler.render

import io.spine.tools.compiler.ast.ProtoDeclarationName
import io.spine.tools.compiler.type.Convention
import io.spine.tools.compiler.type.NameElement
import io.spine.tools.code.Language
import java.nio.file.Path

/**
 * A marker interface for fluent API operation classes for creating or searching for a file.
 */
public sealed interface FileOperation

/**
 * Part of the fluent API for finding source files.
 *
 * @param N the type of the Protobuf declaration name such as message, enum, or a service.
 */
public class FileLookup<N: ProtoDeclarationName>(
    private val sources: SourceFileSet,
    private val name: N
) : FileOperation {

    /**
     * Searches for a source file with for the given Proto type generated according to
     * the given [convention].
     */
    public fun <L : Language, T : NameElement<L>> namedUsing(
        convention: Convention<L, N, T>
    ): SourceFile<*>? {
        val declaration = convention.declarationFor(name)
        val path = declaration?.path
        return path?.let { sources.find(it) }
    }
}

/**
 * Part of the fluent API for creating new source files.
 */
public class FileCreation<N: ProtoDeclarationName>(
    private val sources: SourceFileSet,
    private val name: N
) : FileOperation {

    /**
     * Attempts to create a file path for the given type name using the given [convention].
     *
     * If the convention does not define a declaration for the given type, returns `null`.
     *
     * @param T the type of the Protobuf declaration name such as message, enum, or a service.
     */
    public fun <L : Language, T : NameElement<L>> namedUsing(
        convention: Convention<L, N, T>
    ): FileCreationWithPath? {
        val declaration = convention.declarationFor(name)
        val path = declaration?.path
        return path?.let { FileCreationWithPath(sources, path) }
    }
}

/**
 * Part of the fluent API for creating new source files.
 */
public class FileCreationWithPath(
    private val sources: SourceFileSet,
    private val file: Path
) : FileOperation {

    /**
     * Writes the given [code] into the provided file.
     *
     * @return the new source file
     */
    public fun withCode(code: String): SourceFile<*> = sources.createFile(file, code)
}
