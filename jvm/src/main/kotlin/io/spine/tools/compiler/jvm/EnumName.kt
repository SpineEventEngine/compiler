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

import kotlin.reflect.KClass

/**
 * A fully qualified name of a Java enum type.
 */
public class EnumName internal constructor(
    packageName: String,
    simpleNames: List<String>
) : ClassName(packageName, simpleNames) {

    /**
     * Creates a new enum name from the given package name and a simple name.
     *
     * If an enum is nested inside another class, the [simpleName] parameter must
     * contain all the names from the outermost class to the innermost one, and
     * finished with the enum type name.
     */
    public constructor(packageName: String, vararg simpleName: String) :
            this(packageName, simpleName.toList())

    /**
     * Obtains the name of the given Java enum via its class.
     */
    public constructor(enum: Class<out Enum<*>>) :
            this(enum.`package`?.name ?: "", enum.nestedNames())

    /**
     * Obtains the name of the given Kotlin enum via its class.
     */
    public constructor(enum: KClass<out Enum<*>>) : this(enum.java)
}
