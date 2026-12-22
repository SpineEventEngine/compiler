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

@file:Suppress("ConstPropertyName")

package io.spine.tools.compiler.jvm.style

import copyResource
import io.kotest.matchers.string.shouldContain
import io.spine.format.Format
import io.spine.testing.compiler.RenderingTestbed
import io.spine.testing.compiler.pipelineParams
import io.spine.testing.compiler.withRoots
import io.spine.testing.compiler.withSettingsDir
import io.spine.tools.compiler.backend.Pipeline
import io.spine.tools.compiler.params.WorkingDirectory
import io.spine.tools.compiler.settings.SettingsDirectory
import io.spine.tools.compiler.style.indentOptions
import io.spine.type.toJson
import java.nio.file.Files.readString
import java.nio.file.Path
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

@DisplayName("`PsiJavaCodeStyleFormatter` should")
internal class PsiJavaCodeStyleFormatterSpec {

    @Test
    fun `use custom indentation settings`() {
        formattedCode shouldContain INDENT + "public static void main"
        formattedCode shouldContain INDENT + "private String firstName;"
    }

    companion object {

        /**
         * Set the indentation size other than used in IntelliJ Platform
         * settings for Java by default, so that we see that a custom value works.
         */
        private const val INDENT_SIZE = 5
        val INDENT = " ".repeat(INDENT_SIZE)

        /**
         * The name of the resource file with the source code for testing the formatting.
         */
        private const val fileName = "Client.java"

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
            writeSettings(settingsDir)
            val params = pipelineParams {
                withRoots(inputDir, outputDir)
                withSettingsDir(settingsDir.path)
            }
            copyResource(fileName, inputDir)

            Pipeline(
                params = params,
                plugin = RenderingTestbed(
                    PsiJavaCodeStyleFormatter()
                )
            )()

            formattedCode = readString(outputDir.resolve(fileName))
        }

        private fun writeSettings(settings: SettingsDirectory) {
            val javaStyle = javaCodeStyleDefaults().toBuilder().apply {
                indentOptions = indentOptions {
                    indentSize = INDENT_SIZE
                }
            }

            settings.write(
                PsiJavaCodeStyleFormatter.settingsId,
                Format.ProtoJson,
                javaStyle.toJson()
            )
        }
    }
}
