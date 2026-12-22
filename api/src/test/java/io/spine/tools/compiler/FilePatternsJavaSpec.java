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

package io.spine.tools.compiler;

import io.spine.tools.compiler.ast.FilePatternFactory;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static com.google.common.truth.Truth.assertThat;

@DisplayName("`FilePatterns` Java API should")
class FilePatternsJavaSpec {

    /**
     * This is how McJava Gradle API is going to use it.
     */
    private static FilePatternFactory by() {
        return FilePatternFactory.INSTANCE;
    }

    @Test
    @DisplayName("support calls via factory object")
    void factoryCalls() {
        var expected = "foo.proto";
        var pattern = by().suffix(expected);
        assertThat(pattern.getSuffix())
                .isEqualTo(expected);
    }
}
