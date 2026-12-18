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

package io.spine.testing.compiler

import io.spine.tools.compiler.plugin.Plugin
import io.spine.tools.compiler.render.Renderer

/**
 * An adapter plugin for gathering renderers that do not belong to a semantically defined plugin.
 *
 * This plugin is useful for testing the Compiler and renderers in particular.
 * It is not meant to be used for production.
 */
public class RenderingTestbed(renderers: List<Renderer<*>>) : Plugin(renderers) {
    public constructor(renderer: Renderer<*>) : this(listOf(renderer))
    public constructor(vararg renderer: Renderer<*>) : this(renderer.toList())
}
