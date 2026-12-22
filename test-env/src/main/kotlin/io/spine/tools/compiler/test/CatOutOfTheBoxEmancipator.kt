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

package io.spine.tools.compiler.test

import io.spine.tools.compiler.render.Renderer
import io.spine.tools.compiler.render.SourceFileSet
import io.spine.tools.code.AnyLanguage

/**
 * Reads every file in the source set and obtains its code, invoking the insertion point rendering,
 * which is a lazy process and would not happen unless someone requested the source code.
 *
 * Releases the proverbial Schrödinger's cat (insertion points) out of the box by observing
 * the code.
 */
public class CatOutOfTheBoxEmancipator : Renderer<AnyLanguage>(AnyLanguage) {

    override fun render(sources: SourceFileSet) {
        sources.forEach {
            it.code()
        }
    }
}
