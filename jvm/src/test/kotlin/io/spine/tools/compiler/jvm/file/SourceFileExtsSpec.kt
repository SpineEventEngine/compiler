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

package io.spine.tools.compiler.jvm.file

import io.kotest.matchers.shouldBe
import io.spine.tools.compiler.render.SourceFileSet
import java.nio.file.Path
import kotlin.io.path.createFile
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

@DisplayName("`SourceFile` extensions should")
internal class SourceFileExtsSpec {

    @Test
    fun `tell if the set contains Java files`(
        @TempDir withFiles: Path,
        @TempDir withoutFiles: Path,
        @TempDir outputDir: Path
    ) {
        withFiles.resolve("Hello.java").createFile()
        val withFilesSet = SourceFileSet.create(withFiles, outputDir)
        withFilesSet.hasJavaFiles shouldBe true

        val withoutFilesSet = SourceFileSet.create(withoutFiles, outputDir)
        withoutFilesSet.hasJavaFiles shouldBe false
    }
}
