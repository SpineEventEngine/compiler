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

import io.spine.base.EntityState
import io.spine.tools.compiler.ast.MessageType
import io.spine.tools.compiler.render.SourceFile
import io.spine.tools.compiler.render.TypeActions
import io.spine.tools.code.Java
import io.spine.tools.psi.java.execute

/**
 * The abstract base for renderers running one or more render actions on a message type.
 *
 * The type and actions are obtained from a view implementing [TypeActions].
 * The renderer acts on all the views queried by their [viewClass].
 *
 * @param V The type of the view state that the renderer uses for code generation.
 *
 * @see TypeListRenderer
 */
public abstract class TypeRenderer<V>  : BaseRenderer<V>()
        where V : EntityState<*>, V : TypeActions {

    override fun doRender(view: V) {
        val type = view.getType()
        val sourceFile = sources.javaFileOf(type)
        execute {
            doRender(view, type, sourceFile)
        }
    }

    private fun doRender(view: V, type: MessageType, sourceFile: SourceFile<Java>) {
        val actions = RenderActions(type, sourceFile, view.getActions(), context)
        actions.apply()
    }
}
