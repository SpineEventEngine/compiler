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

import com.google.protobuf.StringValue;
import io.spine.core.Subscribe;
import io.spine.core.Where;
import io.spine.tools.compiler.ast.event.FieldOptionDiscovered;
import io.spine.tools.compiler.plugin.View;
import io.spine.tools.compiler.plugin.ViewRepository;
import io.spine.tools.compiler.test.Annotated;
import io.spine.tools.compiler.test.FieldId;
import io.spine.server.route.EventRouting;
import org.jspecify.annotations.NonNull;

import static io.spine.protobuf.AnyPacker.unpack;
import static io.spine.server.route.EventRoute.withId;

/**
 * A view on a field that is marked with the {@code (java_annotation)} option.
 */
final class AnnotatedView extends View<FieldId, Annotated, Annotated.Builder> {

    private static final String OPTION_NAME = "java_annotation";

    @Subscribe
    void on(@Where(field = "option.name", equals = OPTION_NAME)
                    FieldOptionDiscovered event) {
        var value = unpack(event.getOption().getValue(), StringValue.class);
        builder().setJavaAnnotation(value.getValue());
    }

    static final class Repo extends ViewRepository<FieldId, AnnotatedView, Annotated> {

        @Override
        protected void setupEventRouting(@NonNull EventRouting<FieldId> routing) {
            super.setupEventRouting(routing);
            routing.route(FieldOptionDiscovered.class, (message, context) ->
                    withId(FieldId.newBuilder()
                                  .setFile(message.getFile())
                                  .setType(message.getType())
                                  .setField(message.getField())
                                  .build())
            );
        }
    }
}
