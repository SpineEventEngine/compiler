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
import com.google.protobuf.Timestamp
import io.spine.tools.compiler.jvm.JavaTypeName.BOOLEAN
import io.spine.tools.compiler.jvm.JavaTypeName.BYTE
import io.spine.tools.compiler.jvm.JavaTypeName.CHAR
import io.spine.tools.compiler.jvm.JavaTypeName.DOUBLE
import io.spine.tools.compiler.jvm.JavaTypeName.FLOAT
import io.spine.tools.compiler.jvm.JavaTypeName.INT
import io.spine.tools.compiler.jvm.JavaTypeName.LONG
import io.spine.tools.compiler.jvm.JavaTypeName.SHORT
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

@DisplayName("`ArrayTypeName` should print array")
internal class ArrayTypeNameSpec {

    @Test
    fun `of primitive types`() {
        assertArrayName(BYTE, "byte[]")
        assertArrayName(SHORT, "short[]")
        assertArrayName(INT, "int[]")
        assertArrayName(LONG, "long[]")
        assertArrayName(FLOAT, "float[]")
        assertArrayName(DOUBLE, "double[]")
        assertArrayName(BOOLEAN, "boolean[]")
        assertArrayName(CHAR, "char[]")
    }

    @Test
    fun `of classes`() {
        val string = ClassName(String::class)
        assertArrayName(string, "java.lang.String[]")
    }

    @Test
    fun `of generic variables`() {
        assertArrayName(TypeVariableName.T, "T[]")
        assertArrayName(TypeVariableName.E, "E[]")
    }

    @Test
    fun `of parameterized types`() {
        val timestamp = ClassName(Timestamp::class)
        val comparator = ClassName(Comparator::class)
        val timestampComparator = ParameterizedTypeName(comparator, timestamp)
        assertArrayName(
            timestampComparator,
            "java.util.Comparator<com.google.protobuf.Timestamp>[]"
        )
    }

    @Test
    fun `of other arrays`() {
        val ints = ArrayTypeName(INT)
        assertArrayName(ints, "int[][]")
    }
}

private fun assertArrayName(type: JavaTypeName, expected: String) =
    assertCode(ArrayTypeName(type), expected)
