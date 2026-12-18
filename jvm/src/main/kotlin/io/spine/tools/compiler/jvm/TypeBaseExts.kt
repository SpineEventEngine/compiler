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

package io.spine.tools.compiler.jvm

import io.spine.tools.compiler.ast.ProtoFileHeader
import io.spine.tools.compiler.ast.TypeBase
import io.spine.tools.compiler.type.TypeSystem
import io.spine.tools.compiler.type.findHeader
import io.spine.type.shortDebugString

/**
 * Obtains a fully qualified name of this type in the context of the given [TypeSystem].
 *
 * If this type [isPrimitive][TypeBase.isPrimitive], its name does not depend on [TypeSystem] and
 * the result of [toPrimitiveName][io.spine.tools.compiler.ast.PrimitiveType.toPrimitiveName]
 * is returned.
 *
 * @param typeSystem The type system to use for resolving the Java type.
 * @throws IllegalStateException If the field type cannot be converted to a Java counterpart.
 */
public fun TypeBase.javaType(typeSystem: TypeSystem): String {
    if (isPrimitive) {
        return primitiveClassName()
    }
    val declaredIn = typeSystem.findHeader(this)
    check(declaredIn != null) {
        "Unable to locate a header of the file declaring the type `${shortDebugString()}`."
    }
    return javaClassName(declaredIn)
}

private fun TypeBase.primitiveClassName(): String {
    check(isPrimitive) {
        error("The type is not primitive: `${shortDebugString()}`.")
    }
    return primitive.primitiveClass().javaObjectType.simpleName
}

/**
 * Obtains a name of a Java class that corresponds to values with this type.
 */
public fun TypeBase.javaClassName(accordingTo: ProtoFileHeader): String = when {
    isPrimitive -> primitiveClassName()
    isMessage -> message.javaClassName(accordingTo).canonical
    isEnum -> enumeration.javaClassName(accordingTo).canonical
    else -> error("Unable to convert the type `$this` to Java counterpart.")
}

