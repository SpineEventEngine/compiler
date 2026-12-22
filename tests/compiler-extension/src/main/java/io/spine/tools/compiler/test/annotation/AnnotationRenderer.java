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

package io.spine.tools.compiler.test.annotation;

import io.spine.tools.compiler.jvm.render.JavaRenderer;
import io.spine.tools.compiler.render.SourceFileSet;
import io.spine.tools.compiler.test.Annotated;
import io.spine.tools.compiler.test.FieldId;

import java.nio.file.Path;
import java.util.Set;

import static io.spine.tools.compiler.jvm.file.SourceFileSets.hasJavaRoot;

/**
 * Renders Java annotations on field getters for fields marked with
 * the {@code (java_annotation)} option.
 */
@SuppressWarnings("unused") // Accessed reflectively by the Compiler.
public final class AnnotationRenderer extends JavaRenderer {

    private static final int INDENT_LEVEL = 1;

    @Override
    protected void render(SourceFileSet sources) {
        // Don't do anything if this source file set is for a language other than Java.
        if (!hasJavaRoot(sources)) {
            return;
        }
        var annotatedFields = select(Annotated.class).all();
        annotatedFields.forEach(field -> renderFor(field, sources));

        var nl = System.lineSeparator();
        sources.forEach(file -> {
           file.at(new MessageClass())
               .withExtraIndentation(2)
               // Use the deprecated annotation because `io.spine.annotation.Generated`
               // is used by default, and it is not repeated.
               .add("@javax.annotation.Generated(" + nl +
                    "    \"by Spine Compiler tests\"" + nl +
                    ")"
               );
        });
    }

    private void renderFor(Annotated field, SourceFileSet sourceSet) {
        var id = field.getId();
        var getter = new FieldGetter(id);
        var path = javaFileOf(id.getType(), id.getFile());
        sourceSet.file(path)
                 .at(getter)
                 .withExtraIndentation(INDENT_LEVEL)
                 .add('@' + field.getJavaAnnotation());
    }
}
