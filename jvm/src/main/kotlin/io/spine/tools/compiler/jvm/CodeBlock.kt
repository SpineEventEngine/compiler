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

package io.spine.tools.compiler.jvm

import io.spine.string.joinByLines

/**
 * Represents a block of Java code.
 *
 * An example usage:
 *
 * ```
 * CodeBlock(
 *     """
 *     // Create a violation if the field value equals to "hello".
 *     if (fieldValue.equals("hello")) {
 *         var fieldPath = getFieldPath();
 *         var violation = createViolation(fieldPath);
 *         violations.add(violation);
 *     }
 *     return violations;
 *     """
 * )
 * ```
 *
 * @param code An arbitrary block of Java code.
 */
public class CodeBlock(code: String) : AnElement(code) {

    /**
     * Creates a [CodeBlock] from the provided list of [Statement].
     */
    public constructor(statements: List<Statement>) : this(statements.joinByLines())
}
