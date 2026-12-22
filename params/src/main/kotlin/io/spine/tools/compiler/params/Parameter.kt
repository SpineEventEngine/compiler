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

package io.spine.tools.compiler.params

import java.io.File.pathSeparator

/**
 * A parameter passed to the Compiler command-line application.
 *
 * ## Equality
 *
 * This class intentionally does not override `equals()` or `hashCode()`,
 * relying on the identity-based semantics inherited from [Any].
 *
 * Every subtype is a Kotlin `object` — a singleton — so each parameter has
 * exactly one instance (see [ParametersFileParam], [InfoLoggingParam], and
 * [DebugLoggingParam]). Two distinct instances of the same parameter cannot
 * exist; identity equality is therefore both correct and the only achievable
 * behavior. A value-based `equals()` would add no distinguishing power, so it
 * is deliberately omitted rather than maintained as effectively dead code.
 */
public sealed class Parameter(

    /**
     * A long name of the parameter, which usually comes with the `--` prefix.
     */
    public val name: String,

    /**
     * A short name of the parameter, which conventionally comes with the `-` prefix
     * if the short name is one letter, and with the `--` prefix for two or more letters.
     */
    public val shortName: String,

    /**
     * Description of the parameter with the usage instructions that
     * could be passed as a raw string.
     */
    help: String
) {

    /**
     * Description of the parameter with the usage instructions.
     */
    public val help: String = help.trimIndent()

    final override fun toString(): String = name

    internal companion object {

        /**
         * The abbreviation for [pathSeparator] for using inside help texts.
         */
        val ps: String = pathSeparator
    }
}
