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
import io.spine.base.EntityState

/**
 * An abstract base for renderers that do not have settings.
 *
 * @param V the type of the view state that the renderer uses for code generation.
 *
 * @see AbstractRenderer
 */
public abstract class BaseRenderer<V : EntityState<*>> : AbstractRenderer<V, Empty>() {

    /**
     * Always returns `true`.
     */
    final override fun isEnabled(settings: Empty): Boolean = true
}
