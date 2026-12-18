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

import io.spine.tools.compiler.context.Member
import io.spine.tools.code.Language

/**
 * A `Renderer` takes an existing [SourceFileSet] and modifies it,
 * changing the contents of existing source files, creating new ones, or
 * deleting unwanted files.
 *
 * Instances of `Renderer`s are usually created by
 * the [Plugin.renderers][io.spine.tools.compiler.plugin.Plugin.renderers] method.
 *
 * @see RenderAction
 */
public abstract class Renderer<L : Language>
protected constructor(language: L) : Member<L>(language) {

    /**
     * Performs required changes to the given source set.
     *
     * The renderer processes only the files written in its [language].
     * If [sources] contains files but none of them are in this language,
     * the set is assumed to belong to another language and is left untouched.
     *
     * An empty source set is still passed to [render] because a renderer may
     * create new files from scratch rather than modify the existing ones.
     */
    public fun renderSources(sources: SourceFileSet) {
        val relevantFiles = sources.subsetWhere { language.matches(it.relativePath) }

        // A non-empty source set with no files in this renderer's `language`
        // belongs to another language. Skip it so that, for example, a Java
        // renderer does not attempt to create or locate `.java` files under
        // a directory that holds generated Kotlin code.
        val belongsToAnotherLanguage = relevantFiles.isEmpty && !sources.isEmpty
        if (belongsToAnotherLanguage) {
            return
        }

        relevantFiles.prepareForQueries(this)
        render(relevantFiles)
        sources.mergeBack(relevantFiles)
    }

    /**
     * Makes changes to the given source set.
     *
     * The source set is guaranteed to consist only of the files, containing the code in
     * the supported programming [language].
     *
     * This method may be called several times if the Compiler is called with multiple
     * source and target directories.
     */
    protected abstract fun render(sources: SourceFileSet)
}
