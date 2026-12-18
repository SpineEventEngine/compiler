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

package io.spine.tools.compiler.test;

import io.spine.tools.compiler.test.annotation.GeneratedBySpineCompiler;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;

import static com.google.common.truth.Truth.assertThat;

@DisplayName("Generated code should")
final class CodeGenerationTest {

    @Test
    @DisplayName("include factory methods for UUID wrapper types for production scope")
    void mainScope() {
        var id = ProjectId.randomId();
        assertThat(id.getUuid())
                .isNotEmpty();
    }

    @Test
    @DisplayName("include factory methods for UUID wrapper types for test scope")
    void testScope() {
        var id = TaskId.randomId();
        assertThat(id.getUuid())
                .isNotEmpty();
    }

    @Test
    @DisplayName("include changes caused by options declared via file name")
    void fromOptions() throws NoSuchMethodException {
        var idClass = ProjectId.class;
        var getter = idClass.getDeclaredMethod("getUuid");
        var annotation = getter.getAnnotation(GeneratedBySpineCompiler.class);
        assertThat(annotation)
                .isNotNull();
    }
}
