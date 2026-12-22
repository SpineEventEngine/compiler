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

import assertCode
import io.spine.tools.compiler.jvm.TypeVariableName.Companion.E
import io.spine.tools.compiler.jvm.TypeVariableName.Companion.T
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

@DisplayName("`ParameterizedTypeName` should")
internal class ParameterizedTypeNameSpec {

    private val list = ClassName(List::class)

    @Nested
    inner class Accept {

        private val string = ClassName(String::class)
        private val listOfStrings = ParameterizedTypeName(list, string)

        @Test
        fun `a class name as a parameter`() =
            assertCode(listOfStrings, "java.util.List<java.lang.String>")

        @Test
        fun `generic variables as parameters`() {
            val map = ClassName(Map::class)
            val genericMap = ParameterizedTypeName(map, T, E)
            assertCode(genericMap, "java.util.Map<T, E>")
        }

        @Test
        fun `other parameterized classes`() {
            val comparator = ClassName(Comparator::class)
            val comparatorOfLists = ParameterizedTypeName(comparator, listOfStrings)
            assertCode(comparatorOfLists, "java.util.Comparator<java.util.List<java.lang.String>>")
        }

        @Test
        fun `an arbitrary Java type name`() {
            val arbitraryType = "C super java.util.Collection"
            val typeName = object : JavaTypeName() {
                override val canonical: String = arbitraryType

            }
            val comparatorOfLists = ParameterizedTypeName(list, typeName)
            assertCode(comparatorOfLists, "java.util.List<C super java.util.Collection>")
        }
    }

    @Nested
    inner class Throw {

        @Test
        fun `throw if not given any parameters`() {
            assertThrows<IllegalArgumentException> {
                ParameterizedTypeName(list, emptyList())
            }
        }

        @Test
        fun `throw if given a primitive type as a parameter`() {
            JavaTypeName.KnownPrimitives.forEach { primitive ->
                assertThrows<IllegalArgumentException> {
                    ParameterizedTypeName(list, primitive)
                }
            }
        }
    }
}
