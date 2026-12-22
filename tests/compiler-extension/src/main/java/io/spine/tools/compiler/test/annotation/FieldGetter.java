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

import io.spine.tools.compiler.render.Text;
import io.spine.tools.compiler.render.TextCoordinates;
import io.spine.tools.compiler.render.NonRepeatingInsertionPoint;
import io.spine.tools.compiler.test.FieldId;
import org.jspecify.annotations.NonNull;

import java.util.List;
import java.util.regex.Pattern;

import static com.google.common.base.Preconditions.checkNotNull;
import static io.spine.string.Strings.camelCase;
import static java.lang.String.format;
import static io.spine.tools.compiler.render.CoordinatesFactory.nowhere;
import static kotlin.text.StringsKt.lines;

/**
 * An insertion point at the line right before a getter method of the given field.
 *
 * <p>This implementation should only be used for test purposes. It might not cover all the possible
 * edge cases when finding the line where the getter is.
 */
final class FieldGetter implements NonRepeatingInsertionPoint {

    private final FieldId field;

    FieldGetter(FieldId field) {
        this.field = checkNotNull(field);
    }

    @NonNull
    @Override
    public String getLabel() {
        return format("getter-for:%s.%s", field.getType().getQualifiedName(), field.getField().getValue());
    }

    @NonNull
    @Override
    public TextCoordinates locateOccurrence(String text) {
        var fieldName = camelCase(field.getField().getValue());
        var getterName = "get" + fieldName;
        var pattern = Pattern.compile("public .+ " + getterName);
        var lines = lines(text);
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            if (pattern.matcher(line).find()) {
                return atLine(i);
            }
        }
        return nowhere();
    }
}
