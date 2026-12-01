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

import io.spine.core.Subscribe
import io.spine.tools.compiler.ast.TypeName
import io.spine.tools.compiler.ast.event.TypeDiscovered
import io.spine.tools.compiler.plugin.View
import io.spine.tools.compiler.plugin.ViewRepository
import io.spine.server.route.Route

/**
 * A view of a message type that should not be represented by a Java class.
 */
public class DeletedTypeView : View<TypeName, DeletedType, DeletedType.Builder>() {

    @Subscribe
    internal fun to(event: TypeDiscovered) {
        update {
            name = event.type.name
            type = event.type
        }
    }

    internal companion object {

        @Route
        @JvmStatic
        fun route(e: TypeDiscovered): Set<TypeName> {
            val name = e.type.name
            return if (name.simpleName.endsWith("_")) {
                setOf(name)
            } else {
                setOf()
            }
        }
    }
}

/**
 * This class of the repository is used for tests checking the case when both
 * a view class and a repository class are passed to the plugin constructor.
 */
public class DeletedTypeRepository
    : ViewRepository<TypeName, DeletedTypeView, DeletedType>()
