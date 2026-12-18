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

/**
 * Yields a new string [Expression] by concatenating this [Expression]
 * with another [Expression].
 */
public operator fun Expression<String>.plus(value: Expression<String>): Expression<String> =
    Expression("$this + $value")

/**
 * Yields a new string [Expression] by appending the given [String]
 * literal to this string [Expression].
 */
public operator fun Expression<String>.plus(value: String): Expression<String> =
    plus(StringLiteral(value))
