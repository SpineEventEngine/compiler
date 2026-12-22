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

/**
 * The common interface for [Type] and [FieldType].
 */
@GeneratedMixin
public interface TypeBase: Message {

    /**
     * A mix-in method for being implemented by the generated class, indicating whether
     * this type is a message.
     *
     * @see isMessage
     */
    public fun hasMessage(): Boolean

    /**
     * A mix-in method for being implemented by the generated class, indicating whether
     * this type is an enum.
     *
     * @see isEnum
     */
    public fun hasEnumeration(): Boolean

    /**
     * A mix-in method for being implemented by the generated class, indicating whether
     * this is a primitive type.
     *
     * @see isPrimitive
     */
    public fun hasPrimitive(): Boolean

    /**
     * Tells if this type represents a message.
     */
    public val isMessage: Boolean
        get() = hasMessage()

    /**
     * Tells if this type represents an enum.
     */
    public val isEnum: Boolean
        get() = hasEnumeration()

    /**
     * Tells if this type represents a primitive value.
     */
    public val isPrimitive: Boolean
        get() = hasPrimitive()

    /**
     * Tells if this type is `google.protobuf.Any`.
     */
    public val isAny: Boolean
        get() = isMessage && message.isAny

    /**
     * Obtains the message type name if this type is a message, or
     * [default instance][TypeName.getDefaultInstance] otherwise.
     */
    public val message: TypeName

    /**
     * Obtains the enum type name if this type is a message, or
     * [default instance][TypeName.getDefaultInstance] otherwise.
     */
    public val enumeration: TypeName

    /**
     * Obtains this type as a [PrimitiveType] enum item if this type is primitive,
     * returning [PrimitiveType.PT_UNKNOWN] otherwise.
     */
    public val primitive: PrimitiveType
}
