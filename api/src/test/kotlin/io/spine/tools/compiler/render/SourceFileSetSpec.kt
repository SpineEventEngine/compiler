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

import io.kotest.matchers.optional.shouldBePresent
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.spine.tools.compiler.ast.typeName
import io.spine.tools.compiler.render.given.PlainTextConvention
import java.nio.file.Path
import kotlin.io.path.Path
import kotlin.io.path.div
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

@DisplayName("`SourceFileSet` should")
class SourceFileSetSpec {

    private lateinit var set: SourceFileSet
    private lateinit var existingSourceFiles: List<Path>
    private lateinit var existingSourceFilesAbsolute: List<Path>

    @BeforeEach
    fun createSet(@TempDir input: Path, @TempDir output: Path) {
        existingSourceFiles = listOf(
            Path("pkg/example/foo.txt"),
            Path("another/sample/bar.txt"),
            Path("src/main/app.kt")
        )
        existingSourceFilesAbsolute = existingSourceFiles.map { input / it }
        existingSourceFilesAbsolute.forEach {
            it.parent.toFile().mkdirs()
            it.toFile().let { textFile ->
                textFile.createNewFile()
                textFile.writeText("this is a non-empty file")
            }
        }
        set = SourceFileSet.create(input, output)
    }

    @Test
    fun `find existing file by relative path`() {
        val found = set.findFile(existingSourceFiles[0])
        found shouldBePresent {
            it.relativePath shouldBe existingSourceFiles[0]
        }
    }

    @Test
    fun `find existing file by absolute path`() {
        val found = set.findFile(existingSourceFilesAbsolute[0])
        found shouldBePresent {
            it.relativePath shouldBe existingSourceFiles[0]
        }
    }

    @Test
    fun `find existing file by naming convention`() {
        val found = set.fileFor(typeName {
            packageName = "pkg.example"
            simpleName = "Foo"
        }).namedUsing(PlainTextConvention)
        found shouldNotBe null
        found!!.relativePath shouldBe existingSourceFiles[0]
    }

    @Test
    fun `not find a non-existing file`() {
        val found = set.find(Path("non/existing/file.txt"))
        found shouldBe null
    }

    @Test
    fun `not find a non-existing by naming convention`() {
        val found = set.fileFor(typeName {
            packageName = "pkg.example.foobar"
            simpleName = "IamNot"
        }).namedUsing(PlainTextConvention)
        found shouldBe null
    }

    @Test
    fun `fail when a non-existing file is referenced`() {
        assertThrows(IllegalArgumentException::class.java) {
            set.file(Path("i/don/t/exis.txt"))
        }
    }

    @Test
    fun `iterate over actual files`() {
        set.size shouldBe 3

        // This should delete the second file from the set.
        set.file(existingSourceFiles[1]).delete()

        set.size shouldBe 2
        set.find(existingSourceFiles[1]) shouldBe null
    }
}
