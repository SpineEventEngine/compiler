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

@file:JvmName("PrimitiveTypes")

package io.spine.tools.compiler.ast

import io.spine.tools.compiler.ast.PrimitiveType.TYPE_BOOL

/**
 * Obtains a [Type] wrapping this `PrimitiveType`.
 */
public fun PrimitiveType.toType(): Type = type {
    primitive = this@toType
}

/**
 * Obtains a [Type] wrapping this `PrimitiveType`.
 */
@Deprecated(message = "Please use `toType()` instead.", replaceWith = ReplaceWith("toType()"))
public fun PrimitiveType.asType(): Type = toType()

/**
 * Obtains a name of a field type declared in a message.
 */
public val PrimitiveType.protoName: String
    get() {
        if (this == TYPE_BOOL) {
            return "bool"
        }
        val knownPrefix = "TYPE_"
        return if (name.startsWith(knownPrefix)) {
            name.removePrefix(knownPrefix).lowercase()
        } else {
            name
        }
    }
