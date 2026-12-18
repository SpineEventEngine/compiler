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

@file:JvmName("TypeNames")

package io.spine.tools.compiler.jvm

import io.spine.tools.compiler.ast.ProtoFileHeader
import io.spine.tools.compiler.ast.TypeName
import io.spine.tools.compiler.type.TypeSystem
import io.spine.string.simply
import java.nio.file.Path
import kotlin.io.path.Path

/**
 * Obtains the path to the `.java` file, generated for the type with this name.
 *
 * The class that represents this message might not be the top-level class of the Java file,
 * which is determined by the options in the given Protobuf file header.
 */
public fun TypeName.javaFile(accordingTo: ProtoFileHeader): Path {
    val packageName = accordingTo.javaPackage()
    val javaMultipleFiles = accordingTo.javaMultipleFiles()
    val topLevelClassName = when {
        !javaMultipleFiles -> accordingTo.javaOuterClassName()
        nestingTypeNameList.isNotEmpty() -> nestingTypeNameList.first()
        else -> simpleName
    }
    val packageAsPath = packageName.replace('.', java.io.File.separatorChar)
    return Path(packageAsPath, "$topLevelClassName.java")
}

/**
 * Obtains a fully qualified Java class name, generated for the Protobuf type with this name.
 *
 * @param accordingTo The header of the proto file in which the type is declared.
 */
public fun TypeName.javaClassName(accordingTo: ProtoFileHeader): ClassName =
    composeJavaTypeName(accordingTo, {
        addAll(nestingTypeNameList)
        add(simpleName)
    }, { packageName, list ->
        ClassName(packageName, list)
    })

/**
 * Obtains a fully qualified Java class name, generated for the Protobuf type with this name.
 *
 * @param typeSystem The type system to be used for obtaining the header for the proto
 *   file in which this message type is declared.
 */
public fun TypeName.javaClassName(typeSystem: TypeSystem): ClassName =
    findJavaClassName(typeSystem)
        ?: error("Cannot find Java `${simply<ClassName>()}` for the Protobuf `${qualifiedName}`.")

/**
 * Finds a fully qualified Java class name, generated for the Protobuf type with this name.
 *
 * @param typeSystem The type system to be used for obtaining the header for the proto
 *   file in which this message type is declared.
 */
public fun TypeName.findJavaClassName(typeSystem: TypeSystem): ClassName? {
    val header = typeSystem.findMessageOrEnum(this)?.second
    val className = header?.let { javaClassName(it) }
    return className
}

/**
 * Obtains a fully qualified Java enum type name, generated for the Protobuf enum with this name.
 */
public fun TypeName.javaEnumName(accordingTo: ProtoFileHeader): EnumName =
    composeJavaTypeName(accordingTo, {
        addAll(nestingTypeNameList)
        add(simpleName)
    }, { packageName, list ->
        EnumName(packageName, list)
    }) as EnumName

/**
 * Obtains a Java type name for a Protobuf declaration.
 *
 * The function calculates the package name taking into account values of
 * `java_package_name` and `java_multiple_files` options that may present in the file.
 *
 * @param accordingTo
 *        the header of the Protobuf file where the declaration resides in.
 * @param setup
 *        the block of code that adds the name elements to the target name.
 * @param create
 *        the block of code that produces the name from the target Java type.
 * @see ProtoFileHeader.javaPackage
 * @see ProtoFileHeader.javaMultipleFiles
 */
internal fun composeJavaTypeName(
    accordingTo: ProtoFileHeader,
    setup: MutableList<String>.() -> Unit,
    create: (String, List<String>) -> ClassName
): ClassName {
    val packageName = accordingTo.javaPackage()
    val javaMultipleFiles = accordingTo.javaMultipleFiles()
    val nameElements = mutableListOf<String>()
    if (!javaMultipleFiles) {
        nameElements.add(accordingTo.javaOuterClassName())
    }
    setup(nameElements)
    return create(packageName, nameElements)
}
