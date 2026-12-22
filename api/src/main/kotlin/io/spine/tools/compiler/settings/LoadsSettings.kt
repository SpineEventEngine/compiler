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

package io.spine.tools.compiler.settings

import io.spine.tools.compiler.ast.toPath
import io.spine.tools.compiler.settings.Settings.KindCase.EMPTY
import io.spine.tools.compiler.settings.Settings.KindCase.FILE
import io.spine.tools.compiler.settings.Settings.KindCase.KIND_NOT_SET
import io.spine.format.parse
import io.spine.server.query.Querying
import io.spine.server.query.select

/**
 * A Compiler plugin component that accesses its settings via the [Settings] view.
 */
public interface LoadsSettings : Querying, WithSettings {

    /**
     * The ID of the settings consumer that is used for [loading settings][loadSettings].
     *
     * The default value is a canonical name of the Java class implementing this interface.
     */
    public val consumerId: String
        get() = this::class.java.defaultConsumerId

    override fun <T: Any> loadSettings(cls: Class<T>): T {
        val settings = findSettings() ?: missingSettings()
        return settings.parse(cls)
    }

    override fun settingsAvailable(): Boolean {
        val settings = findSettings()
        return settings != null
    }

    private fun findSettings(): Settings? {
        val settings = select<Settings>().findById(consumerId)
        return settings
    }
}

private fun LoadsSettings.missingSettings(): Nothing {
    error("Could not find settings for `$consumerId`.")
}

/**
 * Loads settings with the type specified by the generic parameter [T].
 */
public inline fun <reified T: Any> LoadsSettings.loadSettings(): T =
    loadSettings(T::class.java)

/**
 * Obtains the default ID of the settings consumer that is used
 * for [loading settings][LoadsSettings.loadSettings].
 *
 * @receiver the class that implements [LoadsSettings].
 *           The class is not bound to avoid casting at the usage sites.
 * @return the canonical name of the given class.
 */
public val Class<*>.defaultConsumerId: String
    get() = canonicalName

/**
 * Parses this instance of [Settings] into the given class.
 */
private fun <T : Any> Settings.parse(cls: Class<T>): T =
    when (kindCase!!) {
        FILE -> parse(file.toPath().toFile(), cls)
        EMPTY, KIND_NOT_SET -> unknownCase(cls)
    }

private fun Settings.unknownCase(cls: Class<*>): Nothing =
    error("Unable to parse settings as `${cls.canonicalName}`. `kindCase` is `$kindCase`.")
