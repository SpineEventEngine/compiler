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

import io.spine.tools.compiler.type.TypeSystem
import io.spine.string.shortly

/**
 * Obtains a simple name of the type if it represents a message or an enum.
 *
 * @throws IllegalStateException If this is a primitive type.
 */
public val TypeBase.simpleName: String
    get() = typeName.simpleName

/**
 * Converts a message or an enum type to its [TypeName].
 *
 * @throws IllegalStateException if this type is not a message or an enum type.
 */
public val TypeBase.typeName: TypeName
    get() {
        messageOrEnumName?.let {
            return it
        }
        val unable = "Unable to obtain `${TypeName::class.simpleName}`"
        if (isPrimitive) {
            error("$unable for the primitive type `${primitive.name}`.")
        } else {
            // This is a safety net in case `Type` is extended with more `oneof` cases.
            error("$unable for the type `${shortly()}`.")
        }
    }

/**
 * The type name of this type, given that the type is a complex type and
 * not a Protobuf primitive type.
 *
 * If the type is primitive, this value is `null`.
 */
public val TypeBase.messageOrEnumName: TypeName?
    get() = when {
        isMessage -> message
        isEnum -> enumeration
        else -> null
    }

/**
 * Converts this type to an instance of [MessageType] finding it using the given [typeSystem].
 *
 * @throws IllegalStateException if this type is not a message type, or
 *   if the type system does not have a corresponding `MessageType`.
 */
public fun TypeBase.toMessageType(typeSystem: TypeSystem): MessageType {
    check(isMessage)
    return message.toMessageType(typeSystem)
}
