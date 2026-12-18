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

@file:JvmName("EnumTypes")

package io.spine.tools.compiler.jvm

import io.spine.tools.compiler.ast.EnumType
import io.spine.tools.compiler.ast.ProtoFileHeader
import io.spine.tools.compiler.type.TypeSystem
import io.spine.string.simply

/**
 * Obtains the full name of the Java enum, generated from this Protobuf enum.
 *
 * @return name of the enum class generated from this enum.
 */
public fun EnumType.javaClassName(accordingTo: ProtoFileHeader): ClassName =
    name.javaClassName(accordingTo)

/**
 * Obtains a class name for the Java code generated for this enum type.
 *
 * @param typeSystem The type system to be used for obtaining the header for the proto
 *   file in which this enum type is declared.
 */
public fun EnumType.javaClassName(typeSystem: TypeSystem): ClassName {
    val header = typeSystem.findEnum(name)?.second
        ?: error("Cannot find `${simply<EnumType>()}` for the name `${name.qualifiedName}`.")
    val className = javaClassName(header)
    return className
}
