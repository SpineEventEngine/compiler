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

package io.spine.tools.compiler.plugin;

import io.spine.tools.compiler.ast.event.TypeEntered;
import io.spine.server.event.NoReaction;
import io.spine.server.event.React;
import io.spine.server.tuple.EitherOf2;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static com.google.common.truth.Truth.assertThat;

@DisplayName("`Reaction` Java API should")
class ReactionJavaApiSpec {

    /**
     * This test merely makes the {@link Reaction#ignore} method used without making any
     * meaningful assertions.
     *
     * <p>It creates a {@link Reaction} that calls the `protected` method of the companion object
     * showing the usage scenario.
     *
     * @see ReactionSpec#allowIgnoring() the test for Kotlin API
     */
    @Test
    @DisplayName("have static factory method for ignoring incoming events")
    void allowIgnoring() {
        var reaction = new Reaction<TypeEntered>() {
            @React
            @Override
            protected EitherOf2<TypeEntered, NoReaction> whenever(TypeEntered entered) {
                return ignore();
            }
        };
        assertThat(reaction).isNotNull();
    }
}
