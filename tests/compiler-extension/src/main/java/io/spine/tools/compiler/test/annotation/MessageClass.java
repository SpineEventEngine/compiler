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

import com.google.common.collect.ImmutableSet;
import io.spine.tools.compiler.render.Text;
import io.spine.tools.compiler.render.TextCoordinates;
import io.spine.tools.compiler.render.InsertionPoint;
import org.jspecify.annotations.NonNull;

import java.util.Set;

import static kotlin.text.StringsKt.lines;

/**
 * An insertion point at the line before a class declaration.
 */
final class MessageClass implements InsertionPoint {

    @Override
    public String getLabel() {
        return "MessageClass";
    }

    @Override
    public Set<TextCoordinates> locate(String text) {
        var lines = lines(text);
        var coords = ImmutableSet.<TextCoordinates>builder();
        for (int i = 0; i < lines.size(); i++) {
            if (lines.get(i).contains("final class ")) {
                coords.add(atLine(i));
            }
        }
        return coords.build();
    }
}
