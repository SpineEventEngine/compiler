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

package io.spine.tools.compiler.jvm.annotation

import io.spine.tools.compiler.render.SourceFile
import io.spine.tools.compiler.settings.loadSettings
import io.spine.tools.code.Java

/**
 * Suppresses warnings in the generated code.
 *
 * If no configuration is provided to the Compiler, suppresses deprecation warnings
 * (see [DEFAULT_WARNINGS]). Otherwise, parses the config as a [SuppressionSettings]
 * and suppresses only the specified warnings.
 *
 * Warnings in the generated code do no good for the user, as they cannot be
 * fixed without changing the code generation logic.
 * That's why we recommend suppressing them.
 *
 * @see io.spine.tools.compiler.jvm.annotation.TypeAnnotation
 */
public class SuppressWarningsAnnotation :
    TypeAnnotation<SuppressWarnings>(SuppressWarnings::class.java) {

    public companion object {

        /**
         * The warnings suppressed when no specific warnings are configured.
         *
         * Generated code may refer to deprecated types declared in other top-level classes.
         * For example, with `java_multiple_files`, each message of a proto file becomes
         * a separate top-level class, and the outer class of that file may refer to
         * the deprecated messages. Users cannot fix such warnings.
         *
         * The value is `"deprecation"` rather than a catch-all like `"all"`:
         * `javac` has no catch-all key and ignores any `@SuppressWarnings` value
         * that is not one of its lint categories.
         */
        public val DEFAULT_WARNINGS: List<String> = listOf("deprecation")
    }

    override fun renderAnnotationArguments(file: SourceFile<Java>): String = "{${warningList()}}"

    /**
     * Obtains the code for suppressing warnings.
     *
     * If [SuppressionSettings] are not available, or the list of warnings is empty,
     * the method assumes [DEFAULT_WARNINGS] are to be suppressed.
     *
     * If settings are given, the method takes the list of warnings from the instance,
     * removing single- or double quotes that could be in the values
     *
     * **NOTE**: [DEFAULT_WARNINGS] are assumed to avoid the case of working with
     * a default instance of [SuppressionSettings] (e.g., when it was loaded from a file).
     * We assume that the user did not intend to suppress an empty list of warnings,
     * if [SuppressionSettings] instance was added to the Compiler settings
     * but no specific warnings were specified.
     */
    private fun warningList(): String {
        val warnings = if (!settingsAvailable()) {
            DEFAULT_WARNINGS
        } else {
            val configured = loadSettings<SuppressionSettings>().warnings.valueList
            if (configured.isEmpty()) {
                DEFAULT_WARNINGS
            } else {
                val withQuotesStripped = configured.map {
                    it.replace("\"", "").replace("\'", "")
                }
                withQuotesStripped
            }
        }
        val warningList = warnings.joinToString { '"' + it + '"' }
        return warningList
    }

    /**
     * Overrides the check method and removes all the checks.
     *
     * `SuppressWarnings` is a valid type annotation, so we don't have to check it.
     * However, in JDK 19, this annotation type does not have a `@Target`.
     * Because of this, the check in the parent class fails.
     * We override the method with no-op to avoid the problem when running under JDK 19.
     *
     * See the [JDK bug](https://bugs.openjdk.org/browse/JDK-8280745) for more info.
     */
    override fun checkAnnotationClass() {
        // Do nothing.
    }

    /**
     * A plugin for suppressing warnings in the generated code.
     */
    public class Plugin: TypeAnnotationPlugin(listOf(SuppressWarningsAnnotation()))
}
