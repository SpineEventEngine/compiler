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

package io.spine.tools.compiler.jvm.render

import io.spine.tools.compiler.ast.MessageType
import io.spine.tools.compiler.context.CodegenContext
import io.spine.tools.compiler.render.ActionFactory
import io.spine.tools.compiler.render.Actions
import io.spine.tools.compiler.render.SourceFile
import io.spine.tools.code.Java

/**
 * Runs code generation actions for the given [type].
 *
 * @property type The message type for which code generation is performed.
 * @property file The file with the Java class with the message type.
 * @property actions Rendering actions to be applied to the [type].
 * @property context The code generation context of the operation.
 *
 * @see TypeRenderer
 * @see TypeListRenderer
 */
public class RenderActions(
    private val type: MessageType,
    private val file: SourceFile<Java>,
    private val actions: Actions,
    private val context: CodegenContext
) {
    private val classloader = Thread.currentThread().contextClassLoader
    private val factory = ActionFactory<Java, MessageType>(Java, actions, classloader)

    /**
     * Applies code generation to the [file].
     */
    public fun apply() {
        val acs = factory.create(type, file, context)
        acs.forEach {
            it.render()
        }
    }
}
