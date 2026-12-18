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

package io.spine.tools.compiler.params

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.shouldBe
import java.nio.file.Path
import kotlin.io.path.exists
import kotlin.io.path.isDirectory
import kotlin.io.path.writeText
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

@DisplayName("`WorkingDirectory` should")
internal class WorkingDirectorySpec {

    @Test
    fun `create the directory if it does not exist`(@TempDir parent: Path) {
        val path = parent.resolve("working")
        path.exists() shouldBe false

        WorkingDirectory(path)

        path.isDirectory() shouldBe true
    }

    @Test
    fun `reject a path which is an existing file`(@TempDir parent: Path) {
        val file = parent.resolve("not-a-directory")
        file.writeText("I am a file, not a directory.")

        shouldThrow<IllegalArgumentException> {
            WorkingDirectory(file)
        }
    }

    @Test
    fun `provide the directory for parameter files`(@TempDir dir: Path) {
        WorkingDirectory(dir).parametersDirectory.path shouldBe dir.resolve("parameters")
    }

    @Test
    fun `provide the directory for settings files`(@TempDir dir: Path) {
        WorkingDirectory(dir).settingsDirectory.path shouldBe dir.resolve("settings")
    }

    @Test
    fun `provide the directory for request files`(@TempDir dir: Path) {
        WorkingDirectory(dir).requestDirectory.path shouldBe dir.resolve("requests")
    }

    @Test
    fun `expose its path`(@TempDir dir: Path) {
        WorkingDirectory(dir).path shouldBe dir
    }
}
