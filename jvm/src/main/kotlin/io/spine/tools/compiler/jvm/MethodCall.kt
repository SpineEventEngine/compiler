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

import com.google.protobuf.Message

/**
 * An expression of a Java method call.
 *
 * Can be a static or an instance method. In the case of the former, the scope is a class name.
 * In the case of the latter — an object reference. If the scope is empty, the method call is
 * considered as the one using an implicit receiver.
 *
 * @param T The method returned type.
 *
 * @param scope The receiver of the method call. Can be a class name or an object reference.
 *   It can be empty. In this case, the method call is done with an implicit receiver.
 * @param name The name of the method.
 * @param arguments The list of the arguments passed to the method.
 * @param generics The list of the type arguments passed to the method.
 */
public open class MethodCall<T> @JvmOverloads constructor(
    private val scope: JavaElement,
    name: String,
    arguments: List<Expression<*>> = listOf(),
    generics: List<JavaTypeName> = listOf()
) : Expression<T>(
    buildString {
        if (scope.toCode().isNotBlank()) {
            append("${scope.toCode()}.")
        }
        append(generics.genericTypes())
        append(name)
        append("(${arguments.formatParams()})")
    }
) {

    /**
     * An expression of a Java method call.
     *
     * Can be a static or an instance method. In the case of the former, the scope is a class name.
     * In the case of the latter — an object reference.
     *
     * @param T The method returned type.
     *
     * @param scope The scope of the method invocation: an instance receiving the method call, or
     *   the name of the class declaring a static method.
     * @param name The name of the method.
     * @param argument The argument passed to the method.
     * @param generics The list of the type arguments passed to the method.
     */
    public constructor(
        scope: JavaElement,
        name: String,
        argument: Expression<*>,
        generics: List<JavaTypeName> = listOf()
    ) : this(scope, name, listOf(argument), generics)

    /**
     * Constructs an expression of calling another method on the result of this method call.
     */
    @JvmOverloads
    public fun <R> chain(method: String, arguments: List<Expression<*>> = listOf()): MethodCall<R> =
        MethodCall(this, method, arguments)

    /**
     * Constructs an expression of calling another method on the result of this method call.
     */
    public fun <R> chain(method: String, vararg argument: Expression<*>): MethodCall<R> =
        MethodCall(this, method, argument.toList())

    /**
     * Constructs an expression chaining a call of the `build()` method.
     */
    public fun <R> chainBuild(): MethodCall<R> = chain("build")

    /**
     * Constructs an expression chaining a setter call.
     */
    public fun chainSet(field: String, value: Expression<*>): MethodCall<Message.Builder> =
        fieldAccess(field).setter(value)

    /**
     * Constructs an expression chaining a call of an `addField(...)` method.
     */
    public fun chainAdd(field: String, value: Expression<*>): MethodCall<Message.Builder> =
        fieldAccess(field).add(value)

    /**
     * Constructs an expression chaining a call of an `addAllField(...)` method.
     *
     * @see listExpression
     */
    public fun chainAddAll(field: String, value: Expression<*>): MethodCall<Message.Builder> =
        fieldAccess(field).addAll(value)

    /**
     * Constructs an expression chaining a call of a `putField(...)` method.
     */
    public fun chainPut(
        field: String,
        key: Expression<*>,
        value: Expression<*>
    ): MethodCall<Message.Builder> =
        fieldAccess(field).put(key, value)

    /**
     * Constructs an expression chaining a call of a `putAllField(...)` method.
     *
     * @see mapExpression
     */
    public fun chainPutAll(field: String, value: Expression<*>): MethodCall<Message.Builder> =
        fieldAccess(field).putAll(value)

    private fun fieldAccess(fieldName: String) = FieldAccess(Expression(toCode()), fieldName)
}

/**
 * Formats these class names as type arguments, including the angle brackets.
 */
private fun List<JavaTypeName>.genericTypes() =
    if (isEmpty()) "" else "<${joinToString()}>"

/**
 * Formats these expressions as method parameters, not including the brackets.
 */
private fun List<Expression<*>>.formatParams() =
    joinToString { it.toCode() }
