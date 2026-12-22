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

package io.spine.tools.compiler.backend

import io.spine.tools.compiler.plugin.Plugin
import io.spine.reflect.Factory
import io.spine.string.Separator.Companion.nl
import io.spine.string.pi
import java.nio.file.Path
import kotlin.system.exitProcess

/**
 * The factory for creating [Plugin]s by the names of their classes.
 *
 * If a class could not be found, the factory reports the error using the [callback][printError]
 * passed to the constructor, and then terminates the process with exit code [1][EXIT_CODE].
 *
 * @param classLoader The loader for the classes of the plugins.
 * @param classpath The user classpath used for finding plugin classes.
 * @param printError The function given to the factory for reporting errors.
 */
internal class PluginFactory(
    classLoader: ClassLoader,
    private val classpath: List<Path>?,
    private val printError: (String?) -> Unit
): Factory<Plugin>(classLoader) {

    /**
     * Creates plugins by their class names.
     */
    fun load(classNames: List<String>): List<Plugin> {
        return classNames.map { tryCreate(it) }
    }

    private fun tryCreate(className: String): Plugin {
        try {
            return create(className)
        } catch (e: ClassNotFoundException) {
            printError(e.stackTraceToString())
            printAddingToClasspath(className)
            exitProcess(EXIT_CODE)
        }
    }

    private fun printAddingToClasspath(className: String) {
        printError("Please add the required class `$className` to the user classpath.")
        if (classpath == null) {
            printError("No user classpath was provided.")
            return
        }

        printError("Provided user classpath:")
        val cp = classpath
        val cpStr = cp.joinToString(separator = nl()).pi(indent = " ".repeat(2))
        printError(cpStr)
    }

    private companion object {
        /**
         * The value for the exit code of the process in case of an error during plugin creation.
         */
        const val EXIT_CODE = 1
    }
}
