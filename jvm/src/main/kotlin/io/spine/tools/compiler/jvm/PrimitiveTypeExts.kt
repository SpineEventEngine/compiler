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

package io.spine.tools.compiler.jvm

import com.google.protobuf.ByteString
import io.spine.tools.compiler.ast.PrimitiveType
import io.spine.tools.compiler.ast.PrimitiveType.PT_UNKNOWN
import io.spine.tools.compiler.ast.PrimitiveType.TYPE_BOOL
import io.spine.tools.compiler.ast.PrimitiveType.TYPE_BYTES
import io.spine.tools.compiler.ast.PrimitiveType.TYPE_DOUBLE
import io.spine.tools.compiler.ast.PrimitiveType.TYPE_FIXED32
import io.spine.tools.compiler.ast.PrimitiveType.TYPE_FIXED64
import io.spine.tools.compiler.ast.PrimitiveType.TYPE_FLOAT
import io.spine.tools.compiler.ast.PrimitiveType.TYPE_INT32
import io.spine.tools.compiler.ast.PrimitiveType.TYPE_INT64
import io.spine.tools.compiler.ast.PrimitiveType.TYPE_SFIXED32
import io.spine.tools.compiler.ast.PrimitiveType.TYPE_SFIXED64
import io.spine.tools.compiler.ast.PrimitiveType.TYPE_SINT32
import io.spine.tools.compiler.ast.PrimitiveType.TYPE_SINT64
import io.spine.tools.compiler.ast.PrimitiveType.TYPE_STRING
import io.spine.tools.compiler.ast.PrimitiveType.TYPE_UINT32
import io.spine.tools.compiler.ast.PrimitiveType.TYPE_UINT64
import io.spine.tools.compiler.ast.PrimitiveType.UNRECOGNIZED
import kotlin.reflect.KClass

/**
 * Obtains the name of the Java class corresponding to this primitive type.
 */
public fun PrimitiveType.toJavaClass(): ClassName {
    val klass = primitiveClass()
    return ClassName(klass.javaObjectType)
}

/**
 * Obtains a Kotlin class that corresponds to this primitive type.
 */
public fun PrimitiveType.primitiveClass(): KClass<*> =
    when (this) {
        TYPE_DOUBLE -> Double::class
        TYPE_FLOAT -> Float::class
        TYPE_INT64, TYPE_UINT64, TYPE_SINT64, TYPE_FIXED64, TYPE_SFIXED64 -> Long::class
        TYPE_INT32, TYPE_UINT32, TYPE_SINT32, TYPE_FIXED32, TYPE_SFIXED32 -> Int::class
        TYPE_BOOL -> Boolean::class
        TYPE_STRING -> String::class
        TYPE_BYTES -> ByteString::class
        UNRECOGNIZED, PT_UNKNOWN -> unknownType(this)
    }

/**
 * Obtains a name of the class that corresponds to this primitive type.
 */
public fun PrimitiveType.toPrimitiveName(): String {
    val klass = primitiveClass()
    val primitiveClass = klass.javaPrimitiveType ?: klass.java
    return primitiveClass.name
}

private fun unknownType(type: PrimitiveType): Nothing {
    error("Unknown primitive type: `$type`.")
}
