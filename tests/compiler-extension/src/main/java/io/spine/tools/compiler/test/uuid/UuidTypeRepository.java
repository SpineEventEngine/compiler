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

package io.spine.tools.compiler.test.uuid;

import io.spine.tools.compiler.ast.event.FieldEntered;
import io.spine.tools.compiler.ast.TypeName;
import io.spine.tools.compiler.plugin.ViewRepository;
import io.spine.tools.compiler.test.UuidType;
import io.spine.server.route.EventRouting;
import org.jspecify.annotations.NonNull;

import static io.spine.server.route.EventRoute.withId;

/**
 * The repository for the {@link UuidType} views.
 *
 * <p>Configures routing for {@code FieldEntered} events.
 */
final class UuidTypeRepository extends ViewRepository<TypeName, UuidTypeView, UuidType> {

    @Override
    protected void setupEventRouting(@NonNull EventRouting<TypeName> routing) {
        super.setupEventRouting(routing);
        routing.route(FieldEntered.class,
                      (message, context) -> withId(message.getType()));
    }
}
