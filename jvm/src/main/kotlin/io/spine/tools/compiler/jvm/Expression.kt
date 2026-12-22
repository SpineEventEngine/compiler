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

@file:JvmName("Expressions")

package io.spine.tools.compiler.jvm

/**
 * A piece of Java code that yields a value.
 *
 * An example usage:
 *
 * ```
 * val eightInt = Expression<Int>("4 + 4")
 * val eightDouble = Expression<Double>("4 + 4")
 * ```
 *
 * Please, pay attention that the expressions with the same [code]
 * are not differentiated at runtime. The declared generic parameter
 * is not preserved; it serves only for compile-time type safety.
 *
 * If we compare the variables declared in the example above,
 * we will get `true`:
 *
 * ```
 * println(eightInt == eightDouble) // `true`.
 * ```
 *
 * @param T The type of the returned value.
 * @param code The Java code denoting the expression.
 */
public open class Expression<out T>(code: String) : AnElement(code)
