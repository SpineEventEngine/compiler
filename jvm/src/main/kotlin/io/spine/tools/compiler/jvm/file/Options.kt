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

@file:JvmName("Options")

package io.spine.tools.compiler.jvm.file

import io.spine.tools.compiler.ast.Option
import io.spine.tools.compiler.ast.TypeInstances.boolean
import io.spine.tools.compiler.ast.TypeInstances.string
import io.spine.tools.compiler.ast.option
import io.spine.tools.compiler.jvm.JavaFileOptionNames.JAVA_MULTIPLE_FILES
import io.spine.tools.compiler.jvm.JavaFileOptionNames.JAVA_OUTER_CLASSNAME
import io.spine.tools.compiler.jvm.JavaFileOptionNames.JAVA_PACKAGE
import io.spine.tools.compiler.value.pack
import io.spine.tools.compiler.value.packedTrue

/**
 * The option to instruct `protoc` to generate multiple Java files.
 */
public val javaMultipleFiles: Option = option {
    name = JAVA_MULTIPLE_FILES
    type = boolean
    value = packedTrue
}

/**
 * Obtains an option to set the Java package with the given [name]
 * for the generated code.
 */
public fun javaPackage(name: String): Option = option {
    this.name = JAVA_PACKAGE
    type = string
    value = name.pack()
}

/**
 * Obtains the option to set the [name] of the outer Java class.
 */
public fun javaOuterClassName(name: String): Option = option {
    this.name = JAVA_OUTER_CLASSNAME
    type = string
    value = name.pack()
}
