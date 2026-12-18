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

import com.google.common.collect.ImmutableSet;
import com.google.common.collect.ImmutableList;
import io.spine.tools.compiler.plugin.Plugin;
import io.spine.tools.compiler.plugin.ViewRepository;
import io.spine.tools.compiler.render.Renderer;
import io.spine.tools.compiler.jvm.annotation.ModifiedTypeAnnotation;

import java.util.Set;
import java.util.List;

/**
 * A plugin that exposes the {@code Annotated} view.
 */
@SuppressWarnings("unused") // Accessed reflectively by the Compiler.
public final class AnnotationPlugin extends Plugin {

    public AnnotationPlugin() {
        super(ImmutableList.<Renderer<?>>of(
                      new PrintFieldGetter(),
                      new PrintMessageClass(),
                      new AnnotationRenderer(),
                      new ModifiedTypeAnnotation()),
              ImmutableSet.of() /* views */,
              ImmutableSet.of(new AnnotatedView.Repo()),
              ImmutableSet.of() /* policies */
        );
    }
}
