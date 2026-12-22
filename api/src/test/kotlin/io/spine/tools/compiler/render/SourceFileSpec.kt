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

package io.spine.tools.compiler.render

import com.intellij.psi.PsiJavaFile
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.spine.string.ti
import java.nio.file.Path
import kotlin.io.path.writeText
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertDoesNotThrow
import org.junit.jupiter.api.io.TempDir

@DisplayName("`SourceFile` should")
internal class SourceFileSpec {

    private lateinit var sourceFile: SourceFile<*>

    @BeforeEach
    fun createSourceFile(@TempDir input: Path, @TempDir output: Path) {
        val className = "HelloWorld"
        val fileName = "$className.java"
        val file = input.resolve(fileName)
        file.writeText("""
            public class HelloWorld { }
            """.ti()
        )
        val set = SourceFileSet.create(input, output)
        sourceFile = set.file(file)
        sourceFile shouldNotBe null
    }

    @Test
    fun `provide 'PsiFile' instance`() {
        val firstPsi = assertDoesNotThrow {
            sourceFile.psi()
        }

        // The type of file was calculated by its name.
        (firstPsi is PsiJavaFile) shouldBe true

        // Repeated calls return the same instance.
        sourceFile.psi() shouldBe firstPsi
        sourceFile.psi() shouldBe firstPsi

        // Overwriting the code should result in getting a new instance of `PsiJavaFile`.
        sourceFile.overwrite("""
            public final class HelloWorld {
                System.out.println("Hello, World!");
            }
            """.ti()
        )
        val updatedPsi = assertDoesNotThrow {
            sourceFile.psi()
        }
        updatedPsi shouldNotBe firstPsi
        (updatedPsi is PsiJavaFile) shouldBe true
    }
}
