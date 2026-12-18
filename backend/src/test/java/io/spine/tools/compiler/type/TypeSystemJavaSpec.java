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

package io.spine.compiler.type;

import io.spine.tools.compiler.backend.CodeGenerationContext;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static com.google.common.truth.Truth.assertThat;

@DisplayName("`TypeSystem` Java API should")
class TypeSystemJavaSpec {

    @Test
    @DisplayName("create an instance with a static method")
    void createStatic() {
        try (var context = CodeGenerationContext.newInstance()) {
            var ts = context.getTypeSystem();
            assertThat(ts).isNotNull();
        }
    }
}
