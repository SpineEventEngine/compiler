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
import io.spine.tools.code.Java;
import org.jspecify.annotations.NonNull;

import java.util.Set;

import static java.util.stream.Collectors.toSet;

/**
 * An {@code InsertionPointPrinter} for the {@link MessageClass} insertion point.
 */
@SuppressWarnings("unused") // Accessed reflectively by the Compiler.
public final class PrintMessageClass extends InsertionPointPrinter {

    public PrintMessageClass() {
        super(Java.lang());
    }

    @NonNull
    @Override
    protected Set<InsertionPoint> supportedInsertionPoints() {
        return Set.of(new MessageClass());
    }
}
