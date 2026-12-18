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

package io.spine.tools.compiler.context

import io.spine.annotation.VisibleForTesting
import io.spine.server.Closeable
import io.spine.server.entity.Entity
import io.spine.server.integration.ThirdPartyContext
import io.spine.server.query.Querying
import io.spine.tools.compiler.type.TypeSystem

/**
 * A context of code generation.
 */
public interface CodegenContext : Querying, Closeable {

    /**
     * The type system containing all the types available for code generation.
     */
    public val typeSystem: TypeSystem

    /**
     * The `Insertion Points` context that generates events when
     * [InsertionPoint][io.spine.tools.compiler.render.InsertionPoint]s are added to the code.
     */
    public val insertionPointsContext: ThirdPartyContext

    /**
     * A test-only method that checks if the context has entities of the given type.
     */
    @VisibleForTesting
    public fun <E : Entity<*, *>> hasEntitiesOfType(cls: Class<E>): Boolean
}
