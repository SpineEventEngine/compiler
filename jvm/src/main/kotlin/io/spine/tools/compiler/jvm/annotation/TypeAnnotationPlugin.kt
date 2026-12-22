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

package io.spine.tools.compiler.jvm.annotation

import io.spine.tools.compiler.jvm.file.PrintBeforePrimaryDeclaration
import io.spine.tools.compiler.plugin.Plugin
import io.spine.tools.compiler.plugin.Reaction
import io.spine.tools.compiler.plugin.View
import io.spine.tools.compiler.plugin.ViewRepository

/**
 * An abstract base for plugins that generate code for type annotations.
 *
 * Extending classes must provide a list of renderers for the supported annotations, and
 * a parameterless constructor to satisfy the [Plugin] instantiation mechanism.
 */
public abstract class TypeAnnotationPlugin(
    renderers: Iterable<TypeAnnotation<*>>,
    views: Set<Class<out View<*, *, *>>> = setOf(),
    viewRepositories: Set<ViewRepository<*, *, *>> = setOf(),
    policies: Set<Reaction<*>> = setOf(),
) : Plugin(
    listOf(PrintBeforePrimaryDeclaration()) + renderers,
    views, viewRepositories, policies
)
