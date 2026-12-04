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

@file:JvmName("ProtoFileHeaders")

package io.spine.tools.compiler.jvm

import com.google.protobuf.BoolValue
import com.google.protobuf.StringValue
import io.spine.tools.compiler.ast.ProtoFileHeader
import io.spine.tools.compiler.ast.find
import io.spine.tools.compiler.ast.nameWithoutExtension
import io.spine.tools.compiler.jvm.JavaFileOptionNames.JAVA_MULTIPLE_FILES
import io.spine.tools.compiler.jvm.JavaFileOptionNames.JAVA_OUTER_CLASSNAME
import io.spine.tools.compiler.jvm.JavaFileOptionNames.JAVA_PACKAGE
import io.spine.string.camelCase

/**
 * Obtains a name of a Java package for the code generated from this Protobuf file.
 *
 * @return A value of the `java_package` option, if it is set.
 *         Otherwise, returns the package name of the file.
 */
public fun ProtoFileHeader.javaPackage(): String =
    optionList.find(JAVA_PACKAGE, StringValue::class.java)
        ?.value
        ?: packageName

/**
 * Obtains a value of the `java_multiple_files` option set for this file.
 */
public fun ProtoFileHeader.javaMultipleFiles(): Boolean =
    optionList.find(JAVA_MULTIPLE_FILES, BoolValue::class.java)
        ?.value
        ?: false

/**
 * Obtains a name of the Java outer class generated for this Protobuf file.
 *
 * @return A value of `java_outer_classname` option, if it is set for this file.
 *         If an option is not set, a `CamelCase` version of the proto file name is
 *         returned, according to Protobuf conventions for Java.
 */
public fun ProtoFileHeader.javaOuterClassName(): String =
    optionList.find(JAVA_OUTER_CLASSNAME, StringValue::class.java)
        ?.value
        ?: nameWithoutExtension().camelCase()
