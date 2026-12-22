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

import io.spine.tools.compiler.render.InsertionPoint;
import io.spine.tools.compiler.render.InsertionPointPrinter;
import io.spine.tools.compiler.test.Annotated;
import io.spine.tools.code.Java;
import org.jspecify.annotations.NonNull;

import java.util.Set;

import static java.util.stream.Collectors.toSet;

/**
 * An {@link InsertionPointPrinter} for the {@link FieldGetter} insertion points.
 */
@SuppressWarnings("unused") // Accessed reflectively by the Compiler.
public final class PrintFieldGetter extends InsertionPointPrinter {

    public PrintFieldGetter() {
        super(Java.lang());
    }

    @NonNull
    @Override
    protected Set<InsertionPoint> supportedInsertionPoints() {
        Set<Annotated> fields = select(Annotated.class).all();
        return fields.stream()
                     .map(field -> new FieldGetter(field.getId()))
                     .collect(toSet());
    }
}
