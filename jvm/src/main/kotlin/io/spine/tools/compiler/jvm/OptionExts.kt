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

import io.spine.option.EveryIsOption
import io.spine.option.IsOption
import io.spine.tools.compiler.ast.ProtoFileHeader
import io.spine.tools.compiler.jvm.ClassName.Companion.PACKAGE_SEPARATOR
import org.checkerframework.checker.signature.qual.FullyQualifiedName

/**
 * Obtains a fully qualified name of a Java type corresponding the value
 * of the `java_type` property of the `is` option.
 *
 * @param header The header of the proto file to resolve the Java package if
 *   a simple type name is specified.
 * @throws IllegalStateException If the `java_type` property is empty or blank.
 * @see IsOption
 */
public fun IsOption.qualifiedJavaType(header: ProtoFileHeader): @FullyQualifiedName String =
    header.toQualified(javaType)

/**
 * Obtains a fully qualified name of a Java type corresponding the value
 * of the `java_type` property of the `every_is` option.
 *
 * @param header The header of the proto file to resolve the Java package if
 *   a simple type name is specified.
 * @throws IllegalStateException If the `java_type` property is empty or blank.
 * @see EveryIsOption
 */
public fun EveryIsOption.qualifiedJavaType(header: ProtoFileHeader): @FullyQualifiedName String =
    header.toQualified(javaType)

private fun ProtoFileHeader.toQualified(javaType: String): @FullyQualifiedName String {
    check(javaType.isNotEmpty() && javaType.isNotBlank()) {
        "The value of `java_type` must not be empty or blank. Got: `\"$javaType\"`."
    }
    val isQualified = javaType.contains(PACKAGE_SEPARATOR)
    return if (isQualified) {
        javaType
    } else {
        "${javaPackage()}.$javaType"
    }
}
