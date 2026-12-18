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

package io.spine.tools.compiler.jvm.style

import copyResource
import io.kotest.matchers.string.shouldContain
import io.spine.testing.compiler.parametersWithSettingsDir
import io.spine.testing.compiler.pipelineParams
import io.spine.testing.compiler.withRoots
import io.spine.tools.compiler.backend.Pipeline
import io.spine.tools.compiler.params.WorkingDirectory
import java.nio.file.Files.readString
import java.nio.file.Path
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

/**
 * This test ensures that bigger Java files are handled by [JavaCodeStyleFormatterPlugin].
 */
internal class JavaCodeStyleFormatterMemoryTest {

    @Test
    fun `use custom indentation settings`() {
        formattedCode shouldContain INDENT + "public static void registerAllExtensions("
    }

    companion object {

        private const val INDENT_SIZE = 4
        val INDENT = " ".repeat(INDENT_SIZE)

        /**
         * The name of the resource file with the source code for testing the formatting.
         */
        private const val fileName = "java/memory/MainRejections.java"

        private lateinit var outputDir: Path
        private lateinit var formattedCode: String

        @BeforeAll
        @JvmStatic
        fun runPipeline(
            @TempDir sandbox: Path,
            @TempDir inputDir: Path,
            @TempDir outputDir: Path
        ) {
            this.outputDir = outputDir
            val settingsDir = WorkingDirectory(sandbox).settingsDirectory
            val params = pipelineParams {
                withRoots(inputDir, outputDir)
            }
                parametersWithSettingsDir(settingsDir.path)
            copyResource(fileName, inputDir)

            Pipeline(
                params = params,
                plugin =  JavaCodeStyleFormatterPlugin(),
            )()

            formattedCode = readString(outputDir.resolve(fileName))
        }
    }
}
