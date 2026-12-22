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

import com.google.common.truth.Truth.assertThat
import io.kotest.matchers.shouldBe
import io.spine.tools.compiler.ast.TypeName
import io.spine.tools.compiler.jvm.TypedInsertionPoint.BUILDER_IMPLEMENTS
import io.spine.tools.compiler.jvm.TypedInsertionPoint.BUILDER_SCOPE
import io.spine.tools.compiler.jvm.TypedInsertionPoint.CLASS_SCOPE
import io.spine.tools.compiler.jvm.TypedInsertionPoint.ENUM_SCOPE
import io.spine.tools.compiler.jvm.TypedInsertionPoint.MESSAGE_IMPLEMENTS
import io.spine.tools.compiler.render.InsertionPoint
import io.spine.tools.compiler.render.SourceFile
import io.spine.tools.compiler.render.codeLine
import io.spine.tools.code.Java
import kotlin.io.path.Path
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

private const val PACKAGE = "example"
private val PERSON_NAME = typeName(PACKAGE, "PersonName")
private val ACCOUNT_TYPE = typeName(PACKAGE, "AccountType")

@DisplayName("`SourceFile` with Java should")
internal class SourceFileJavaSpec : WithSourceFileSet() {

    private lateinit var file: SourceFile<Java>

    @BeforeEach
    fun createFile() {
        @Suppress("UNCHECKED_CAST") // Ensured by the file extension.
        file = sources.first().file(Path(JAVA_FILE)) as SourceFile<Java>
    }

    @Nested
    inner class `find Protoc insertion point` {

        @Test
        fun outer_class_scope() {
            checkPoint(OUTER_CLASS_SCOPE)
        }

        @Test
        fun class_scope() {
            checkPoint(CLASS_SCOPE.forType(PERSON_NAME))
        }

        @Test
        fun builder_scope() {
            checkPoint(BUILDER_SCOPE.forType(PERSON_NAME))
        }

        @Test
        fun enum_scope() {
            checkPoint(ENUM_SCOPE.forType(ACCOUNT_TYPE))
        }

        @Test
        fun message_implements() {
            checkPoint(MESSAGE_IMPLEMENTS.forType(PERSON_NAME))
        }

        @Test
        fun builder_implements() {
            checkPoint(BUILDER_IMPLEMENTS.forType(PERSON_NAME))
        }

        private fun checkPoint(point: InsertionPoint) {
            val comment = "// This is Protoc standard insertion point."
            file.at(point)
                .add(comment)
            val code = file.code()
            assertThat(code)
                .contains(comment)

            val lineIndex = file.lineNumberBy(suffix = comment)
            val insertionPointIndex = file.lineNumberBy(suffix = point.codeLine)
            lineIndex shouldBe insertionPointIndex + 1
        }
    }
}

private fun SourceFile<*>.lineNumberBy(suffix: String): Int =
    lines()
        .mapIndexed { i, line -> i to line.trim() }
        .first { it.second.endsWith(suffix) }
        .first

private fun typeName(packageName: String, simple: String): TypeName =
    TypeName.newBuilder()
        .setPackageName(packageName)
        .setSimpleName(simple)
        .build()
