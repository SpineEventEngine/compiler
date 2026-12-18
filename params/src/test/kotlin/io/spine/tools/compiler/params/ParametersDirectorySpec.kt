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

import io.kotest.matchers.shouldBe
import io.spine.format.Format
import io.spine.tools.code.SourceSetName
import io.spine.tools.compiler.ast.toAbsoluteDirectory
import io.spine.tools.compiler.ast.toAbsoluteFile
import io.spine.type.toJson
import java.nio.file.Path
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

@DisplayName("`ParametersDirectory` should")
internal class ParametersDirectorySpec {

    @Test
    fun `expose its path`(@TempDir dir: Path) {
        ParametersDirectory(dir).path shouldBe dir
    }

    @Test
    fun `compose the file name from the source set and default format`(@TempDir dir: Path) {
        val file = ParametersDirectory(dir).file(SourceSetName("main"))

        file.name shouldBe "main.pb.json"
        file.parentFile shouldBe dir.toFile()
    }

    @Test
    fun `use 'ProtoJson' as the default format`(@TempDir dir: Path) {
        val directory = ParametersDirectory(dir)
        val sourceSet = SourceSetName("main")

        directory.file(sourceSet) shouldBe directory.file(sourceSet, Format.ProtoJson)
    }

    @Test
    fun `compose the file name using the given format`(@TempDir dir: Path) {
        val file = ParametersDirectory(dir).file(SourceSetName("main"), Format.ProtoJson)

        file.name shouldBe "main.pb.json"
    }

    @Test
    fun `write the parameters to a file and return it`(@TempDir dir: Path) {
        val directory = ParametersDirectory(dir)
        val sourceSet = SourceSetName("main")
        val parameters = pipelineParameters {
            compiledProto.add(dir.resolve("compiled.proto").toAbsoluteFile())
            settings = dir.resolve("settings").toAbsoluteDirectory()
            request = dir.resolve("request.bin").toAbsoluteFile()
            targetRoot.add(dir.resolve("generated").toAbsoluteDirectory())
        }

        val written = directory.write(sourceSet, parameters)

        written shouldBe directory.file(sourceSet)
        written.exists() shouldBe true
        written.readText() shouldBe parameters.toJson()
    }
}
