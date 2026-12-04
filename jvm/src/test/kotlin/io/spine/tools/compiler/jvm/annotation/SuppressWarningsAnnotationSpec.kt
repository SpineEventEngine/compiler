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

import io.kotest.matchers.string.shouldContain
import io.spine.format.Format
import io.spine.tools.compiler.backend.Pipeline
import io.spine.tools.compiler.jvm.JAVA_FILE
import io.spine.tools.compiler.jvm.WithSourceFileSet
import io.spine.tools.compiler.params.WorkingDirectory
import io.spine.tools.compiler.settings.defaultConsumerId
import io.spine.testing.compiler.pipelineParams
import io.spine.testing.compiler.withRoots
import io.spine.testing.compiler.withSettingsDir
import io.spine.string.ti
import java.nio.file.Path
import kotlin.io.path.Path
import kotlin.io.path.readText
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

@DisplayName("`SuppressRenderer` should")
internal class SuppressWarningsAnnotationSpec : WithSourceFileSet() {

    private fun loadCode() = sources.first()
        .file(Path(JAVA_FILE))
        .outputPath.readText()

    @Nested
    inner class `suppress deprecation warnings` {

        @Test
        fun `if no settings are passed`() {
            val sourceSet = sources.first()
            val params = pipelineParams {
                withRoots(sourceSet.inputRoot, sourceSet.outputRoot)
            }
            Pipeline(
                params = params,
                additionalPlugins = listOf(SuppressWarningsAnnotation.Plugin()),
            )()
            val code = loadCode()
            assertContainsDefaultSuppression(code)
        }

        @Test
        fun `if settings contain an empty list of suppressions`(@TempDir dir: Path) {
            val settings = WorkingDirectory(dir).settingsDirectory
            settings.write(SuppressWarningsAnnotation::class.java.defaultConsumerId,
                Format.ProtoJson, """
                    {"warnings": {"value": []}}
                """.ti()
            )
            val sourceSet = sources.first()
            val params = pipelineParams {
                withRoots(sourceSet.inputRoot, sourceSet.outputRoot)
                withSettingsDir(settings.path)
            }

            Pipeline(
                params = params,
                additionalPlugins = listOf(SuppressWarningsAnnotation.Plugin()),
            )()
            val code = loadCode()
            assertContainsDefaultSuppression(code)
        }

        /**
         * Asserts the literal default rather than [SuppressWarningsAnnotation.DEFAULT_WARNINGS],
         * so that a change of the rendered value fails this test.
         */
        private fun assertContainsDefaultSuppression(code: String) {
            code shouldContain """@SuppressWarnings({"deprecation"})"""
        }
    }

    @Test
    fun `suppress only selected warnings`(@TempDir dir: Path) {
        val settings = WorkingDirectory(dir).settingsDirectory
        val deprecation = "deprecation"
        val stringEqualsEmptyString = "StringEqualsEmptyString"
        settings.write(SuppressWarningsAnnotation::class.java.defaultConsumerId,
            Format.ProtoJson, """
                {"warnings": {"value": ["$deprecation", "$stringEqualsEmptyString"]}}
            """.ti()
        )
        val sourceSet = sources.first()
        val params = pipelineParams {
            withRoots(sourceSet.inputRoot, sourceSet.outputRoot)
            withSettingsDir(settings.path)
        }

        Pipeline(
            params = params,
            additionalPlugins = listOf(SuppressWarningsAnnotation.Plugin()),
        )()
        val code = loadCode()

        code shouldContain """@SuppressWarnings({"deprecation", "StringEqualsEmptyString"})"""
    }
}
