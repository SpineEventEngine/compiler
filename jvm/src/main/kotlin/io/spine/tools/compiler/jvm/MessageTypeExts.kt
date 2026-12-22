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

package io.spine.tools.compiler.jvm

import io.spine.tools.compiler.ast.Field
import io.spine.tools.compiler.ast.MessageType
import io.spine.tools.compiler.ast.ProtoFileHeader
import io.spine.tools.compiler.type.TypeSystem
import io.spine.string.simply
import java.nio.file.Path

/**
 * Obtains the path to the `.java` file, generated from this message.
 *
 * The class that represents this message might not be the top-level class of the Java file,
 * which is determined by the options in the given Protobuf file header.
 */
public fun MessageType.javaFile(accordingTo: ProtoFileHeader): Path =
    name.javaFile(accordingTo)

/**
 * Obtains the full name of the Java class, generated from this message.
 *
 * @return the name of the class generated from this message.
 */
public fun MessageType.javaClassName(accordingTo: ProtoFileHeader): ClassName =
    name.javaClassName(accordingTo)

/**
 * Obtains a class name for the Java code generated for this message type.
 *
 * @param typeSystem The type system to be used for obtaining the header for the proto
 *   file in which this message type is declared.
 */
public fun MessageType.javaClassName(typeSystem: TypeSystem): ClassName {
    val header = typeSystem.findMessage(name)?.second
        ?: error("Cannot find `${simply<MessageType>()}` for the name `${name.qualifiedName}`.")
    val className = javaClassName(header)
    return className
}

/**
 * Obtains the [Class] instance for this [MessageType], if any.
 *
 * The function returns a non-`null` result if a Java class denoted by this
 * [MessageType] is present on the classpath.
 *
 * @param accordingTo The proto file header, according to which the Java class
 *  name is determined.
 */
public fun MessageType.javaClass(accordingTo: ProtoFileHeader): Class<*>? {
    val name = javaClassName(accordingTo)
    return name.javaClass()
}

/**
 * Obtains the [Class] instance for this [MessageType], if any.
 *
 * The function returns a non-`null` result if a class denoted by this
 * [MessageType] is present on the classpath.
 *
 * @param typeSystem The type system to be used for obtaining the header for the proto
 *  file in which this message type is declared.
 */
public fun MessageType.javaClass(typeSystem: TypeSystem): Class<*>? {
    val name = javaClassName(typeSystem)
    return name.javaClass()
}

/**
 * Looks for the field with the given [name] in this [MessageType].
 *
 * @return the found [Field], or `null` if this [MessageType] does not have such a field.
 */
public fun MessageType.findField(name: String): Field? =
    fieldList.find { it.name.value == name }
