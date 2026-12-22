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

@file:JvmName("MessageTypes")

package io.spine.tools.compiler.ast

import io.spine.tools.compiler.type.TypeSystem

/**
 * Replaces the [file][MessageType.file] property of this message type with
 * the specified absolute path.
 *
 * @return a new instance with the absolute path, or `this` if the file was already absolute.
 * @throws IllegalArgumentException if the given path is not absolute, or
 *  if the given path is not an absolute version of the relative file set in
 *  this message type before the call of this function.
 */
public fun MessageType.withAbsoluteFile(path: File): MessageType =
    replaceIfNotAbsoluteAlready(path) { copy { file = path } }

/**
 * Obtains column fields of this message type.
 *
 * @return the list of the column fields, or
 *         an empty list if none of the fields has the `(column)` option.
 */
public val MessageType.columns: List<Field>
    get() = fieldList.filter { it.optionList.any { option -> option.isColumn } }

/**
 * Obtains message types nested into this one.
 *
 * @param typeSystem The type system used to resolve types by their names.
 */
public fun MessageType.nestedMessageTypes(typeSystem: TypeSystem): List<MessageType> =
    nestedMessagesList.map { typeName ->
        val type = typeSystem.findMessage(typeName)?.first
        check(type != null) {
            "Unable to obtain a message type named `${typeName.qualifiedName}`."
        }
        type
    }

/**
 * Obtains the first field declared in the type.
 *
 * The index of the field is not taken into account.
 *
 * @throws IllegalStateException if the type does not declare fields.
 */
public val MessageType.firstField: Field
    get() {
        check(fieldCount != 0) {
            "The type `${name.qualifiedName}` must have at least one field."
        }
        return getField(0)
    }

/**
 * Tells if this type is not nested inside another one.
 */
public val MessageType.isTopLevel: Boolean
    get() = !hasDeclaredIn()

/**
 * Returns a field declared in this [MessageType] with the given short [name].
 *
 * @throws IllegalStateException If the type does not have the field with the given name.
 */
public fun MessageType.field(name: String): Field =
    fieldList.find { it.name.value == name }
        ?: error("Cannot find the field `$name` in the message type `${this.qualifiedName}`.")
