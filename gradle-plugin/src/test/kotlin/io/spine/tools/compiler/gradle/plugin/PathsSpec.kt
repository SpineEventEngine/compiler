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

package io.spine.tools.compiler.gradle.plugin

import io.kotest.matchers.shouldBe
import java.io.File
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

@DisplayName("`File.residesIn` should")
internal class PathsSpec {

    @Test
    fun `treat a nested file as residing in the directory`(@TempDir dir: File) {
        val root = dir.resolve("test").apply { mkdirs() }
        val nested = root.resolve("java/Stub.java")

        nested.residesIn(root) shouldBe true
    }

    @Test
    fun `treat the directory itself as residing in it`(@TempDir dir: File) {
        val root = dir.resolve("test").apply { mkdirs() }

        root.residesIn(root) shouldBe true
    }

    @Test
    fun `not treat a sibling directory as residing in it`(@TempDir dir: File) {
        val test = dir.resolve("test").apply { mkdirs() }
        val sibling = dir.resolve("test2").apply { mkdirs() }

        sibling.residesIn(test) shouldBe false
    }

    @Test
    fun `accept a directory that is already canonical`(@TempDir dir: File) {
        val root = dir.resolve("test").apply { mkdirs() }
        val nested = root.resolve("Stub.java")

        nested.residesIn(root.canonicalFile.toPath()) shouldBe true
    }
}
