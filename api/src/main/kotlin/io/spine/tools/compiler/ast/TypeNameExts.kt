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

@file:JvmName("TypeNames")

package io.spine.tools.compiler.ast

import com.google.protobuf.Message
import io.spine.protobuf.defaultInstance
import io.spine.tools.compiler.protobuf.toMessageType
import io.spine.tools.compiler.type.TypeSystem
import io.spine.string.shortly
import io.spine.string.simply

/**
 * Tells if this type is `google.protobuf.Any`.
 */
public val TypeNameOrBuilder.isAny: Boolean
    get() = packageName == "google.protobuf" && simpleName == "Any"

/**
 * Obtains a fully qualified name of a `TypeName` or its builder.
 *
 * A built `TypeName` has its own property with this name, so this extension serves the builders.
 * It is also called by the plugins compiled before that property was introduced.
 */
public val TypeNameOrBuilder.qualifiedName: String
    get() = joinQualifiedName(packageName, nestingTypeNameList, simpleName)

/**
 * Obtains a [MessageType] that corresponds to the message class
 * specified in the generic parameter [T].
 */
public inline fun <reified T: Message> messageTypeOf(): MessageType {
    return T::class.java.defaultInstance.descriptorForType.toMessageType()
}

/**
 * Converts this type name to an instance of [MessageType] finding it using the given [typeSystem].
 *
 * @throws IllegalStateException If the type system does not have a corresponding `MessageType`.
 */
public fun TypeName.toMessageType(typeSystem: TypeSystem): MessageType {
    val found = typeSystem.findMessage(this)?.first
    checkFound<MessageType>(found)
    return found!!
}

/**
 * Converts this type name to an instance of [EnumType] finding it using the given [typeSystem].
 *
 * @throws IllegalStateException If the type system does not have a corresponding `EnumType`.
 */
public fun TypeName.toEnumType(typeSystem: TypeSystem): EnumType {
    val found = typeSystem.findEnum(this)?.first
    checkFound<EnumType>(found)
    return found!!
}

private inline fun <reified T: Message> TypeName.checkFound(found: Message?) =
    check(found != null) {
        "Unable to find `${simply<T>()}` for the type name `${shortly()}`."
    }
