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

import com.google.protobuf.Message
import io.spine.base.EntityState
import io.spine.tools.compiler.ast.File
import io.spine.tools.compiler.ast.MessageType
import io.spine.tools.compiler.render.SourceFile
import io.spine.tools.compiler.render.TypeListActions
import io.spine.tools.code.Java

/**
 * An abstract base for Java renderers handling message types.
 *
 * This class applies multiple render actions to multiple types.
 * For applying rendering actions to one type, please see [TypeRenderer].
 *
 * @param V The type of the view state that gathers message types served by this renderer.
 *  The type is an [EntityState] that has [File] as its identifier and
 *  implements the [TypeListActions] interface.
 * @param S The type of the settings used by the renderer.
 *
 * @see TypeRenderer
 */
public abstract class TypeListRenderer<V, S : Message> : AbstractRenderer<V, S>()
        where V : EntityState<File>, V : TypeListActions {

    /**
     * Implement this method to render the code for the given entity state [type]
     * the source code of which is present in the given [file].
     */
    protected abstract fun doRender(type: MessageType, file: SourceFile<Java>)

    final override fun doRender(view: V) {
        val types = view.getTypeList()
        types.forEach {
            val sourceFile = sources.javaFileOf(it)
            doRender(it, sourceFile)
        }
    }
}
