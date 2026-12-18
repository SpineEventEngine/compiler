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

import io.spine.tools.compiler.ast.FieldType
import io.spine.tools.compiler.ast.isList
import io.spine.tools.compiler.ast.isMap
import io.spine.tools.compiler.ast.toEnumType
import io.spine.tools.compiler.ast.toMessageType
import io.spine.tools.compiler.type.TypeSystem
import io.spine.string.shortly
import io.spine.string.simply

/**
 * Obtains a Java class name for this field type.
 *
 * If this type is primitive, the result would be the corresponding boxed
 * [Java type][io.spine.tools.compiler.ast.PrimitiveType.toJavaClass].
 *
 * For message or enum types, the name of the corresponding generated class will be returned.
 *
 * If this field is `repeated`, the method returns the class name of [java.util.List].
 * If this field type is a map, the method returns the class name of [java.util.Map].
 */
public fun FieldType.javaClassName(typeSystem: TypeSystem): ClassName = when {
    isMessage -> message.toMessageType(typeSystem).javaClassName(typeSystem)
    isEnum -> enumeration.toEnumType(typeSystem).javaClassName(typeSystem)
    isPrimitive -> primitive.toJavaClass()
    isList -> ClassName(List::class.java)
    isMap -> ClassName(Map::class.java)
    else -> error("Cannot determine class for `${simply<FieldType>()}`: `${shortly()}`.")
}
