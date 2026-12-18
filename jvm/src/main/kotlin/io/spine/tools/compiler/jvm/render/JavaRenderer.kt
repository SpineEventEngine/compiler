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

package io.spine.tools.compiler.jvm.render

import io.spine.tools.compiler.ast.File
import io.spine.tools.compiler.ast.MessageType
import io.spine.tools.compiler.ast.ProtobufSourceFile
import io.spine.tools.compiler.ast.TypeName
import io.spine.tools.compiler.context.findHeader
import io.spine.tools.compiler.jvm.ClassName
import io.spine.tools.compiler.jvm.javaClassName
import io.spine.tools.compiler.jvm.javaFile
import io.spine.tools.compiler.render.Renderer
import io.spine.tools.compiler.render.SourceFile
import io.spine.tools.compiler.render.SourceFileSet
import io.spine.server.query.Querying
import io.spine.server.query.select
import io.spine.tools.code.Java
import java.nio.file.Path

/**
 * A [Renderer] that generates Java code.
 */
public abstract class JavaRenderer : Renderer<Java>(Java) {

    /**
     * Obtains the [ClassName] of the given Protobuf type.
     */
    protected fun classNameOf(type: TypeName, declaredIn: File): ClassName {
        val header = findHeader(declaredIn)
        return type.javaClassName(header!!)
    }

    /**
     * Obtains the path the `.java` file generated from the given type.
     *
     * The path is relative to the generated source root. This path is useful for finding
     * source files in a [SourceSet][io.spine.tools.compiler.render.SourceFileSet].
     */
    protected fun javaFileOf(type: TypeName, declaredIn: File): Path {
        val header = findHeader(declaredIn)!!
        return type.javaFile(header)
    }

    /**
     * Locates a Java source file for the given message in this [SourceFileSet].
     *
     * @throws IllegalStateException
     *          if there is no Java file for the given message type in this source file set.
     */
    protected fun SourceFileSet.javaFileOf(msg: MessageType): SourceFile<Java> {
        val javaFile = javaFileOf(type = msg.name, declaredIn = msg.file)
        val sourceFile = find(javaFile)
        check(sourceFile != null) {
            "Unable to locate the file for the message type `${msg.name.qualifiedName}`" +
                    " in the source set `$this`."
        }
        @Suppress("UNCHECKED_CAST") // Safe because we look for a Java file.
        return sourceFile as SourceFile<Java>
    }
}

/**
 * Retrieves all message types known to the current compilation process.
 */
public fun JavaRenderer.findMessageTypes(): Set<MessageType> =
    (this as Querying).select<ProtobufSourceFile>().all()
        .flatMap { it.typeMap.values }
        .toSet()
