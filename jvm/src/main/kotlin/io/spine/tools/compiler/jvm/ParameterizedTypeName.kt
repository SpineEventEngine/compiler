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
 * A parameterized Java type name.
 *
 * The type name can be parameterized with any other [JavaTypeName].
 * Usually, it is a class or a generic type variable (like `T` or `E`).
 *
 * Example usages:
 *
 * ```
 * val list = ClassName(List::class)
 * val string = ClassName(String::class)
 * val listOfStrings = ParameterizedTypeName(list, string)
 * println(listOfStrings) // java.util.List<java.lang.String>
 *
 * val map = ClassName(Map::class)
 * val genericMap = ParameterizedTypeName(map, TypeVariableName.T, TypeVariableName.E)
 * println(genericMap) // java.util.Map<T, E>
 *
 * val comparator = ClassName(Comparator::class)
 * val comparatorOfLists = ParameterizedTypeName(comparator, listOfStrings)
 * println(comparatorOfLists) // java.util.Comparator<java.util.List<java.lang.String>>
 *
 * val comparatorOfGenericMaps = ParameterizedTypeName(comparator, genericMap)
 * println(comparatorOfGenericMaps) // java.util.Comparator<java.util.Map<T, E>>
 * ```
 *
 * @param base The type name to parametrize.
 * @param parameters The type parameters to use.
 */
public class ParameterizedTypeName(
    base: JavaTypeName,
    parameters: List<JavaTypeName>
) : JavaTypeName() {

    init {
        require(parameters.isNotEmpty()) {
            "`${this::class.simpleName}` requires at least one type parameter to be passed."
        }
        require(parameters.all { it !in KnownPrimitives }) {
            "`${this::class.simpleName}` can't accept a primitive type as a generic parameter."
        }
    }

    public constructor(base: JavaTypeName, vararg parameter: JavaTypeName) : this(
        base,
        parameter.toList()
    )

    override val canonical: String = "$base<${parameters.joinToString()}>"
}
