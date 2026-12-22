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

package io.spine.tools.compiler.gradle.api

import org.gradle.api.logging.Logger
import org.gradle.api.tasks.SourceSet

import io.spine.tools.compiler.Constants.LOGGING_PREFIX

/**
 * Obtains the name of this source set with the first letter capitalized.
 */
internal val SourceSet.capitalizedName: String
    get() = name.replaceFirstChar { it.uppercase() }

/**
 * Logs the given message if the `DEBUG` level is enabled.
 *
 * The message will get the [LOGGING_PREFIX].
 */
public fun Logger.debug(message: () -> String) {
    if (isDebugEnabled) {
        debug(message().withPrefix())
    }
}

/**
 * Logs the given message if the `ERROR` level is enabled.
 *
 * The message will get the [LOGGING_PREFIX].
 */
public fun Logger.error(message: () -> String) {
    if (isErrorEnabled) {
        error(message().withPrefix())
    }
}

/**
 * Logs the given message if the `INFO` level is enabled.
 *
 * The message will get the [LOGGING_PREFIX].
 */
public fun Logger.info(message: () -> String) {
    if (isInfoEnabled) {
        info(message().withPrefix())
    }
}

private fun String.withPrefix(): String = "$LOGGING_PREFIX$this"

