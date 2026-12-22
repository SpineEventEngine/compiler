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

@file:JvmName("Types")

package io.spine.tools.compiler.ast

import io.spine.tools.compiler.ast.Type.KindCase.ENUMERATION
import io.spine.tools.compiler.ast.Type.KindCase.MESSAGE
import io.spine.tools.compiler.ast.Type.KindCase.PRIMITIVE

/**
 * Obtains a human-readable name of this type.
 *
 * For message and enum types it would be a qualified name of the type.
 * For primitive types it would be a name of the type as used when declaring fields.
 */
public val Type.name: String
    get() = when (kindCase) {
        MESSAGE -> message.qualifiedName
        ENUMERATION -> enumeration.qualifiedName
        PRIMITIVE -> primitive.protoName
        else -> kindCase.name
    }

/**
 * Converts this type into [FieldType] instance.
 */
public fun Type.toFieldType(): FieldType = fieldType {
    val self = this@toFieldType
    val dsl = this@fieldType
    when {
        isMessage -> dsl.message = self.message
        isEnum -> dsl.enumeration = self.enumeration
        isPrimitive -> dsl.primitive = self.primitive
        // This is a safety net for the unlikely extension of `Type`
        // becoming wider than `FieldType`.
        else -> error("Cannot convert `$self` to `${FieldType::class.simpleName}`.")
    }
}

/**
 * A collection of types used by the Compiler.
 */
public object TypeInstances {

    /**
     * The boolean value type.
     */
    public val boolean: Type by lazy {
        type { primitive = PrimitiveType.TYPE_BOOL }
    }

    /**
     * The string value type.
     */
    public val string: Type by lazy {
        type { primitive = PrimitiveType.TYPE_STRING }
    }
}
