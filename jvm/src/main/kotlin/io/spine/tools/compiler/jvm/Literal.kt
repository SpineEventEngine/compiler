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
 * An arbitrary literal.
 *
 * Such an expression should denote a constant, compile-time known value.
 *
 * For example:
 *
 * ```
 * val yes = Literal<Boolean>("true")
 * val half = Literal<Double>("0.5")
 * val ten = Literal<Int>("10")
 * ```
 *
 * @param [value] A string representation of the literal. It will be used "as is"
 *  in the resulting Java code.
 *
 * @see StringLiteral
 */
public open class Literal<T>(value: T) : Expression<T>("$value")

/**
 * A string literal.
 *
 * Represents the same value as the given string, wrapped in quotation marks.
 * No extra character escaping is performed.
 */
public class StringLiteral(value: String) : Literal<String>("\"$value\"")

/**
 * A `long` literal.
 *
 * Represents the same value as the given long, followed by the `L` symbol.
 * For example, for "12" it will produce the following code: "12L".
 */
public class LongLiteral(value: Long) : Literal<String>("${value}L")
