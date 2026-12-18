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
import io.spine.protobuf.defaultInstance
import io.spine.string.simply

/**
 * A high-level Protobuf declaration, such as a message, an enum, or a service.
 */
@Internal
@GeneratedMixin
public interface ProtoDeclaration : Message {

    /**
     * Obtains the name of this Protobuf declaration.
     */
    public val name: ProtoDeclarationName

    /**
     * Obtains the fully qualified name of this declaration.
     */
    public val qualifiedName: String
        get() = name.qualifiedName

    /**
     * Obtains a file in which the declaration is made.
     */
    public val file: File

    /**
     * The list of options of this declaration.
     */
    public val optionList: List<Option>
}

/**
 * A Protobuf declaration of a data type, such as a message or an enum.
 */
@Internal
@GeneratedMixin
public interface TypeDeclaration : ProtoDeclaration

/**
 * Finds the option with the given type [T] applied to this Protobuf declaration.
 *
 * @param T The type of the option.
 * @return the option or `null` if there is no option with such a type applied to this declaration.
 * @see ProtoDeclaration.option
 */
public inline fun <reified T : Message> ProtoDeclaration.findOption(): Option? {
    val prototype = T::class.java.defaultInstance
    return optionList.find { it.value.isSameTypeAs(prototype) }
}

/**
 * Obtains the option with the given type [T] applied to this Protobuf declaration.
 *
 * Invoke this function if you are sure the option with the type [T] is applied
 * to the receiver declaration. Otherwise, please use [findOption].
 *
 * @param T The type of the option.
 * @return the option.
 * @throws IllegalStateException if the option is not found.
 * @see ProtoDeclaration.findOption
 */
public inline fun <reified T : Message> ProtoDeclaration.option(): Option = findOption<T>()
    ?: error("The declaration `${qualifiedName}` must have the `${simply<T>()}` option.")

/**
 * Checks that the given path is absolute and is the absolute version of
 * the relative file currently set in this declaration.
 *
 * @throws IllegalArgumentException if the above conditions are not met.
 */
private fun ProtoDeclaration.checkReplacingAbsoluteFile(path: File) {
    require(path.toJava().isAbsolute) {
        "The path `${path.path} must be absolute."
    }
    require(path.path.endsWith(file.path)) {
        "The path `${path.path}` is not the absolute version of `${file.path}`."
    }
}

/**
 * Replaces the [ProtoDeclaration.file] property with the given absolute path.
 *
 * @param T The type implementing [ProtoDeclaration].
 * @param file The absolute path to be used instead of the relative one.
 * @param block The function creating a new instance with the full path.
 * @return a new instance with the full path or `this` if the file was already absolute.
 * @throws IllegalArgumentException if the given path is not absolute, or
 *  if the given path is not an absolute version of the relative file set in
 *  this declaration before the call of this function.
 */
internal fun <T : ProtoDeclaration> T.replaceIfNotAbsoluteAlready(
    file: File,
    block: (File) -> T
): T {
    checkReplacingAbsoluteFile(file)
    return if (this.file.toJava().isAbsolute) {
        this
    } else {
        block(file)
    }
}
