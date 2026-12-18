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

import io.spine.tools.compiler.jvm.ClassName
import io.spine.tools.compiler.render.SourceFile
import io.spine.tools.compiler.render.SourceFileSet
import io.spine.tools.code.Java
import kotlin.io.path.exists

/**
 * Creates a new Java file with the interface with the given [name].
 *
 * The created interface will extend the [superInterface] if it is passed to the constructor.
 *
 * @param name The name of the interface to be created.
 * @param superInterface Optional base type for the new interface to extend.
 * @throws IllegalArgumentException If the given interface name is nested.
 */
public class CreateInterface(
    private val name: ClassName,
    private val superInterface: SuperInterface? = null
) {
    init {
        require(name.isNested.not()) {
            "The interface `$name` must not be nested."
        }
    }

    /**
     * Creates a new Java file for the interface using its qualified [name] for calculating
     * the path in the given [source file set][sources].
     *
     * @param sources The source file set in which to add the new file.
     * @throws IllegalStateException If the file already exists.
     */
    public fun render(sources: SourceFileSet): SourceFile<Java> {
        val targetFile = sources.outputRoot.resolve(name.javaFile)
        check(targetFile.exists().not()) {
            "The source file `$targetFile` already exists."
        }
        val code = compose()
        @Suppress("UNCHECKED_CAST") /* The type is ensured by the file extension. */
        val file = sources.createFile(name.javaFile, code) as SourceFile<Java>
        return file
    }

    private fun compose(): String {
        val packageBlock =
            if (name.packageName.isEmpty()) ""
            else "package ${name.packageName};\n\n"

        val extendsBlock =
            if (superInterface == null) ""
            else "extends ${superInterface.reference} "

        val fullCode =
            packageBlock +
            """
            public interface ${name.simpleName} $extendsBlock{
            }
            """.trimIndent()
        return fullCode
    }
}

private val SuperInterface.reference: String
    get() {
        val genericArgs = genericArgumentList.run {
            if (isEmpty()) ""
            else "<${joinToString(", ")}>"
        }
        return "${name}$genericArgs"
    }
