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

package io.spine.tools.compiler.render

import io.spine.tools.code.Language
import org.checkerframework.checker.signature.qual.FqBinaryName

/**
 * Thrown when [ActionFactory] cannot instantiate
 * a [RenderAction][io.spine.tools.compiler.render.RenderAction].
 */
public class ActionFactoryException private constructor(message: String, cause: Throwable?)
    : ReflectiveOperationException(message, cause) {

    private constructor(message: String) : this(message, null)

    internal companion object {

        private const val serialVersionUID: Long = -3922823622064715639L

        /**
         * Analyzes the type of the given [Throwable] and rethrows it wrapped into
         * [ActionFactoryException] with the supplied diagnostic message.
         *
         * @throws ActionFactoryException always.
         */
        internal fun propagate(actionClassName: @FqBinaryName String, e: Throwable): Nothing {
            val msg = when (e) {
                is ClassNotFoundException -> {
                    "Unable to create an instance of the class: `$actionClassName`. " +
                            "Please make sure that the class is available in the classpath."
                }
                is ClassCastException -> {
                    val actionClass = RenderAction::class.java.canonicalName
                    "The class `$actionClassName` cannot be cast to `$actionClass`."
                }
                else -> {
                    "Unable to create an instance of the class: `$actionClassName`."
                }
            }
            throw ActionFactoryException(msg, e)
        }

        internal fun incompatibleLanguage(
            actionClassName: @FqBinaryName String,
            factoryLanguage: Language,
            actionLanguage: Language
        ): Nothing {
            throw ActionFactoryException(
                "The action class `$actionClassName` serves the language `$actionLanguage`" +
                        " is not compatible with the language for which the factory was created " +
                        "(`$factoryLanguage`)."
            )
        }
    }
}
