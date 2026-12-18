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
 * Creates a local Java variable with the given [name] and [value].
 *
 * The variable is created in Java 10 style, without an explicit
 * variable type being specified.
 *
 * An example usage:
 *
 * ```
 * val ten = InitVar<Int>("ten", "5 + 5")
 * println(ten) // `var ten = 5 + 5;`
 * ```
 *
 * @param T The type of the variable.
 * @param name The variable name.
 * @param value The variable initializer.
 */
public class InitVar<T>(
    public val name: String,
    public val value: Expression<T>
) : Statement("var $name = $value;") {

    /**
     * Returns an expression that reads the variable value.
     */
    public fun read(): ReadVar<T> = ReadVar(name)
}

/**
 * Creates a local Java variable with explicitly specified [type].
 *
 * An example usage:
 *
 * ```
 * val ten = InitTypedVar<Int>(PrimitiveName.Int, "ten", "5 + 5")
 * println(ten) // `int ten = 5 + 5;`
 * ```
 *
 * @param T The type of the variable.
 * @param type The variable type name.
 * @param name The variable name.
 * @param value The variable initializer.
 */
public class InitTypedVar<T>(
    public val type: JavaTypeName,
    public val name: String,
    public val value: Expression<T>
) : Statement("$type $name = $value;") {

    /**
     * Returns an expression that reads the variable value.
     */
    public fun read(): ReadVar<T> = ReadVar(name)
}

/**
 * Declares a local Java variable with the given [name] and [type].
 *
 * An example usage:
 *
 * ```
 * val ten = DeclVar<Int>(PrimitiveName.Int, "ten")
 * println(ten) // `int ten;`
 * ```
 *
 * @param T The type of the variable.
 * @param type The variable type name.
 * @param name The variable name.
 */
public class DeclVar<T>(
    public val type: JavaTypeName,
    public val name: String
) : Statement("$type $name;") {

    /**
     * Returns an expression that reads the variable value.
     */
    public fun read(): ReadVar<T> = ReadVar(name)

    /**
     * Returns an expression that sets the value for this variable.
     */
    public fun set(value: Expression<T>): SetVar<T> = SetVar(name, value)
}

/**
 * Assigns a [value] to a variable with the given [name].
 *
 * An example usage:
 *
 * ```
 * val setTen = SetVar<Int>("ten", "5")
 * println(ten) // `ten = 5;`
 * ```
 *
 * @param T The type of the variable.
 * @param name The variable name.
 * @param value The value to assign.
 */
public class SetVar<T>(
    public val name: String,
    public val value: Expression<T>
) : Statement("$name = $value;")  {

    /**
     * Returns an expression that reads the variable value.
     */
    public fun read(): ReadVar<T> = ReadVar(name)
}

/**
 * Provides a read access to the variable with the given name.
 *
 * An example usage:
 *
 * ```
 * val user = ReadVar<User>("user")
 * println(user) // `user`.
 * ```
 *
 * @param T The type of the variable.
 * @param name The name of the variable.
 */
public class ReadVar<T>(name: String) : Expression<T>(name)
