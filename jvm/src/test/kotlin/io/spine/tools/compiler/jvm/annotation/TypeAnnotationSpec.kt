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

package io.spine.tools.compiler.jvm.annotation

import com.google.errorprone.annotations.CanIgnoreReturnValue
import given.annotation.NoTypeTargetAnnotation
import given.annotation.Schedule
import io.kotest.matchers.shouldBe
import io.spine.annotation.VisibleForTesting
import io.spine.logging.testing.tapConsole
import io.spine.tools.code.Java
import io.spine.tools.compiler.jvm.ClassName
import io.spine.tools.compiler.render.SourceFile
import io.spine.tools.java.reference
import java.nio.file.Paths
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertDoesNotThrow
import org.junit.jupiter.api.assertThrows

@DisplayName("`TypeAnnotation` should")
internal class TypeAnnotationSpec {

    @Test
    fun `reject annotation class without 'TYPE' target`() {
        assertThrows<IllegalArgumentException> {
            StubAnnotation(NoTypeTargetAnnotation::class.java)
        }
    }

    @Test
    fun `reject simultaneously 'subject' and 'file' arguments`() {
        assertThrows<IllegalArgumentException> {
            @Suppress("UNCHECKED_CAST") // Ensured by the file extension.
            StubAnnotation(CanIgnoreReturnValue::class.java,
                ClassName("foo", "bar"),
                SourceFile.fromCode(Paths.get("stub", "Source.java"), """
                    class Source { }    
                    """.trimIndent()
                ) as SourceFile<Java>
            )
        }
    }

    @Test
    fun `accept annotation class with 'TYPE' target`() {
        assertDoesNotThrow {
            StubAnnotation(CanIgnoreReturnValue::class.java)
        }
    }

    @Nested inner class
    `for non-repeatable annotation class` {

        private val annotation = StubAnnotation(annotationClass)

        @Test
        fun `do not annotate if it already present`() {
            val file = fileWithAnnotation
            annotation.shouldAnnotate(file) shouldBe false

            annotation.annotate(file)
            file.countAnnotations(annotationClass.reference) shouldBe 1
        }

        @Test
        fun `annotate if is not present`() {
            val file = fileWithoutAnnotation

            annotation.shouldAnnotate(file) shouldBe true

            annotation.annotate(file)
            file.countAnnotations(annotationClass.reference) shouldBe 1
        }
    }

    @Nested inner class
    `for repeatable annotation class, annotate if the annotation` {

        private val annotation = StubAnnotation(repeatableAnnotationClass)

        @Test
        fun `is already present`() {
            annotation.shouldAnnotate(fileWithRepeatableAnnotation) shouldBe true
        }

        @Test
        fun `is absent`() {
            annotation.shouldAnnotate(fileWithoutAnnotation) shouldBe true
        }
    }

    @Test
    fun `reject files without 'BeforePrimaryDeclaration' insertion point`() {
        tapConsole {
            val annotation = StubAnnotation(repeatableAnnotationClass)
            annotation.shouldAnnotate(fileWithoutInsertionPoint) shouldBe false
        }
    }

    @Test
    fun `tell it should annotate a nested type`() {
        val className = ClassName(PACKAGE_NAME, "TheOuterClass", "NestedClassToAnnotate")
        val annotation = StubAnnotation(annotationClass, className)
        annotation.shouldAnnotate(fileWithNestedType) shouldBe true
    }
}

private class StubAnnotation<T : Annotation>(
    annotationClass: Class<T>,
    subject: ClassName? = null,
    file: SourceFile<Java>? = null
) :
    TypeAnnotation<T>(annotationClass, subject, file) {

    override fun renderAnnotationArguments(file: SourceFile<Java>): String = ""

    /**
     * Opens access for tests.
     */
    @VisibleForTesting
    @Suppress("RedundantVisibilityModifier")
    public override fun shouldAnnotate(file: SourceFile<Java>): Boolean = super.shouldAnnotate(file)
}

private fun SourceFile<Java>.countAnnotations(clsName: String): Int =
    lines().count { it.contains(clsName) }

/**
 * A stable path to the Java source code file.
 */
private val path = Paths.get("given", "java", "code", "TheClassToAnnotate.java")

private const val PACKAGE_NAME = "given.java.code"

private val annotationClass = CanIgnoreReturnValue::class.java

private val repeatableAnnotationClass = Schedule::class.java

/**
 * A source file with a non-repeatable annotation.
 */
@Suppress("UNCHECKED_CAST") // Ensured by the file extension.
private val fileWithAnnotation: SourceFile<Java>
    get() = SourceFile.fromCode(
    code = """
        package $PACKAGE_NAME;
        
        /* INSERT:'BeforePrimaryDeclaration' */

        @${annotationClass.reference}("SomeWarning")
        public class TheClassToAnnotate {
          // Empty by design. 
        }
    """.trimIndent(),
    relativePath = path
) as SourceFile<Java>

@Suppress("UNCHECKED_CAST") // Ensured by the file extension.
private val fileWithoutAnnotation: SourceFile<Java>
    get() = SourceFile.fromCode(
    code = """
        package $PACKAGE_NAME;
        
        /* INSERT:'BeforePrimaryDeclaration' */

        public class TheClassToAnnotate {
          // Empty by design. 
        }
    """.trimIndent(),
    relativePath = path
) as SourceFile<Java>

@Suppress("UNCHECKED_CAST") // Ensured by the file extension.
private val fileWithRepeatableAnnotation: SourceFile<Java>
    get() = SourceFile.fromCode(
    code = """
        package $PACKAGE_NAME;
        
        /* INSERT:'BeforePrimaryDeclaration' */

        @given.annotation.Schedule
        public class TheClassToAnnotate {
          // Empty by design. 
        }
    """.trimIndent(),
    relativePath = path
) as SourceFile<Java>

@Suppress("UNCHECKED_CAST") // Ensured by the file extension.
private val fileWithoutInsertionPoint: SourceFile<Java>
    get() = SourceFile.fromCode(
    code = """
        /**
         * A Java file without {@code BeforePrimaryDeclaration} insertion point.
         */
        package $PACKAGE_NAME;
    """.trimIndent(),
    relativePath = Paths.get("given", "java", "code", "package-info.java")
) as SourceFile<Java>

@Suppress("UNCHECKED_CAST") // Ensured by the file extension.
private val fileWithNestedType: SourceFile<Java>
    get() = SourceFile.fromCode(
    code = """
        package $PACKAGE_NAME;
        
        /* INSERT:'BeforePrimaryDeclaration' */

        public class TheOuterClass {
        
          /** Stub Javadoc text. */
          public class NestedClassToAnnotate {
            // Empty by design. 
          }
        }
    """.trimIndent(),
    relativePath = path
) as SourceFile<Java>
