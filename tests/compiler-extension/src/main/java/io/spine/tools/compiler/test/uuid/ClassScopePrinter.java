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

import io.spine.tools.code.Java;
import io.spine.tools.code.Language;
import io.spine.tools.compiler.render.InsertionPoint;
import io.spine.tools.compiler.render.InsertionPointPrinter;
import io.spine.tools.compiler.test.UuidType;

import java.util.Set;

import static java.util.stream.Collectors.toSet;

/**
 * Prints the {@link ClassScope} insertion point.
 */
@SuppressWarnings("unused") // Accessed reflectively.
public final class ClassScopePrinter extends InsertionPointPrinter<Java> {

    public ClassScopePrinter() {
        super(Java.lang());
    }

    @Override
    protected Set<InsertionPoint> supportedInsertionPoints() {
        return select(UuidType.class).all()
                .stream()
                .map(type -> new ClassScope(type.getName()))
                .collect(toSet());
    }
}
