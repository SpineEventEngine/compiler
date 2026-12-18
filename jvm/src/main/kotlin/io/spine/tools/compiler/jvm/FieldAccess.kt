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

package io.spine.tools.compiler.jvm

import com.google.protobuf.Message
import io.spine.tools.compiler.ast.Cardinality
import io.spine.tools.compiler.ast.Cardinality.CARDINALITY_SINGLE
import io.spine.tools.compiler.ast.FieldName
import io.spine.tools.compiler.ast.fieldName

/**
 * A selector to access methods for a Protobuf message field.
 *
 * Depending on the field type, it may allow generating getters and setters for the field.
 */
public class FieldAccess
internal constructor(
    public val message: Expression<Message>,
    name: FieldName,
    kind: Cardinality,
) : FieldConventions(name, kind) {

    /**
     * Constructs field access for the given [message] and [name].
     */
    internal constructor(
        message: Expression<Message>,
        name: String,
        kind: Cardinality = CARDINALITY_SINGLE
    ) : this(message, fieldName { value = name }, kind)

    /**
     * A getter expression for the associated field.
     */
    public fun <T> getter(): MethodCall<T> = MethodCall(message, getterName)

    /**
     * Constructs a setter expression for the associated field.
     */
    public fun setter(value: Expression<*>): MethodCall<Message.Builder> =
        MethodCall(message, setterName, value)

    /**
     * Constructs an `addField(..)` expression for the associated field.
     */
    public fun add(value: Expression<*>): MethodCall<Message.Builder> =
        MethodCall(message, addName, value)

    /**
     * Constructs an `addAllField(..)` expression for the associated field.
     */
    public fun addAll(value: Expression<*>): MethodCall<Message.Builder> =
        MethodCall(message, addAllName, value)

    /**
     * Constructs a `putField(..)` expression for the associated field.
     */
    public fun put(key: Expression<*>, value: Expression<*>): MethodCall<Message.Builder> =
        MethodCall(message, putName, listOf(key, value))

    /**
     * Constructs a `putAllField(..)` expression for the associated field.
     */
    public fun putAll(value: Expression<*>): MethodCall<Message.Builder> =
        MethodCall(message, putAllName, value)

    override fun toString(): String {
        return "FieldAccess[$message#${name.value}]"
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is FieldAccess) return false
        if (!super.equals(other)) return false

        if (message != other.message) return false

        return true
    }

    override fun hashCode(): Int {
        var result = super.hashCode()
        result = 31 * result + message.hashCode()
        return result
    }
}
