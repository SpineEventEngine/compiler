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

import com.google.protobuf.Empty
import com.google.protobuf.Message
import io.spine.base.EntityState
import io.spine.tools.compiler.jvm.file.hasJavaRoot
import io.spine.tools.compiler.render.SourceFileSet
import io.spine.reflect.argumentIn

/**
 * An abstract base for Java renderers that takes previously accumulated views as the input.
 *
 * The renderer generates the code by traversing all the view states specified by the generic
 * parameter [V].
 *
 * The code generation process may be tuned by the settings that should be stored
 * before the rendering process starts.
 *
 * @param V The type of the view state that the renderer uses for code generation.
 * @param S The type of the settings used by the renderer. Use [Empty] if settings are not used.
 *
 * @see io.spine.tools.compiler.settings.LoadsSettings
 */
public abstract class AbstractRenderer<V : EntityState<*>, S : Message> : JavaRenderer() {

    /**
     * The source file set with Java files processed by the renderer.
     *
     * This property is not available before the [render] method is called.
     * It is available in the [doRender] method.
     */
    protected lateinit var sources: SourceFileSet

    /**
     * The class matching by the generic parameter [V].
     */
    private val viewClass: Class<V> by lazy {
        genericArgument(0)
    }

    /**
     * The class matching the generic parameter [S].
     */
    private val settingsClass: Class<S> by lazy {
        genericArgument(1)
    }

    /**
     * The [lazily loaded][loadSettings] settings of the plugin.
     *
     * The settings are loaded unless the generic parameter [S] is not [Empty].
     * In such a case, [Empty.getDefaultInstance] is used.
     */
    protected val settings: S by lazy {
        if (settingsClass != Empty::class.java) {
            loadSettings(settingsClass)
        } else {
            @Suppress("UNCHECKED_CAST") // Ensured by `if` above.
            Empty.getDefaultInstance() as S
        }
    }

    /**
     * Tells if the [settings] allow this renderer to work.
     *
     * If this method returns `false`, the method [doRender] is never called.
     */
    protected abstract fun isEnabled(settings: S): Boolean

    private fun isRelevant(): Boolean {
        val relevant = sources.hasJavaRoot && isEnabled(settings)
        return relevant
    }

    /**
     * Renders the code traversing all the views calling [doRender], if
     * the rendering is [enabled][isEnabled] by [settings].
     *
     * If the method [isEnabled] returns `false`, does nothing.
     */
    override fun render(sources: SourceFileSet) {
        this.sources = sources
        if (!isRelevant()) {
            return
        }
        val views = findViews()
        views.forEach {
            doRender(it)
        }
    }

    private fun findViews(): Set<V> {
        val found = select(viewClass).all()
        return found
    }

    /**
     * Performs code generation in response to the given [view].
     */
    protected abstract fun doRender(view: V)

    /**
     * Obtains a generic argument of a leaf class extending [AbstractRenderer].
     *
     * This way we do not have to pass information about the classes twice: as
     * generic type arguments and as classes passed to constructors.
     */
    private fun <T : Any> genericArgument(index: Int): Class<T> {
        @Suppress("UNCHECKED_CAST")
        return this::class.java.argumentIn<AbstractRenderer<V, S>>(index) as Class<T>
    }
}
