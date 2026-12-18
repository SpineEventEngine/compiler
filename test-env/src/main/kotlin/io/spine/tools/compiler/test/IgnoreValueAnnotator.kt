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
import io.spine.tools.code.Java

/**
 * A renderer that adds the `com.acme.ItsOkToIgnoreReturnValue` annotation to all public non-void
 * instance methods in the file.
 */
public class IgnoreValueAnnotator : Renderer<Java>(Java) {

    public companion object {
        public const val ANNOTATION_TYPE: String = "com.acme.ItsOkToIgnoreReturnValue"
    }

    override fun render(sources: SourceFileSet) {
        val point = NonVoidMethod()
        sources.forEach {
            it.at(point)
                .withExtraIndentation(1)
                .add("@$ANNOTATION_TYPE")
        }
    }
}
