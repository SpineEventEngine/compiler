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
import io.spine.tools.compiler.test.AnnotationInsertionPoint.BEFORE_RETURN_TYPE_METHOD_FOO
import io.spine.tools.compiler.test.AnnotationInsertionPoint.IMPORT
import io.spine.tools.code.Java
import kotlin.io.path.Path

/**
 * A renderer that adds the `@Nullable` annotation to the return type of a method called `foo()`.
 */
public class NullableAnnotationRenderer : Renderer<Java>(Java) {

    override fun render(sources: SourceFileSet) {
        val file = sources.file(Path("ClassWithMethod.java"))
        file.at(IMPORT)
            .add("import javax.annotation.Nullable;")
        file.atInline(BEFORE_RETURN_TYPE_METHOD_FOO)
            .add("@Nullable")
    }
}
