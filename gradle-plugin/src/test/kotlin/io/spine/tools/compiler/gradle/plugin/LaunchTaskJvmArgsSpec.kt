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

import com.google.protobuf.gradle.ProtobufPlugin
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldExist
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.types.shouldBeInstanceOf
import io.spine.tools.code.SourceSetName
import io.spine.tools.compiler.gradle.api.CompilerTaskName
import java.io.File
import org.gradle.api.Task
import org.gradle.api.tasks.JavaExec
import org.gradle.kotlin.dsl.apply
import org.gradle.testfixtures.ProjectBuilder
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

/**
 * Verifies the contract of [LaunchSpineCompiler] fork options on which
 * consumer builds rely for attaching instrumentation, such as a coverage
 * agent, to the forked Compiler JVM.
 *
 * The task must remain a plain [JavaExec], and the JVM arguments set by
 * a consumer must survive next to the defaults added by the task itself.
 * The end-to-end counterpart of this contract — a real JaCoCo agent reaching
 * the forked JVM — is locked by `LaunchTaskCoverageSpec` in
 * the `functionalTest` suite.
 */
@DisplayName("`LaunchSpineCompiler` should")
internal class LaunchTaskJvmArgsSpec {

    companion object {

        private lateinit var task: Task

        @Suppress("unused") // False positive: JUnit calls this method.
        @BeforeAll
        @JvmStatic
        fun prepareProject(@TempDir projectDir: File) {
            val project = ProjectBuilder.builder()
                .withProjectDir(projectDir)
                .build()
            with(project) {
                apply(plugin = "java")
                apply<ProtobufPlugin>()
                apply<Plugin>()
                repositories.mavenLocal()
            }
            val taskName = CompilerTaskName(SourceSetName.main).value()
            task = project.tasks.getByName(taskName)
        }
    }

    @Test
    fun `be a standard 'JavaExec' task`() {
        task.shouldBeInstanceOf<JavaExec>()
    }

    @Test
    fun `preserve JVM arguments added by a consumer build`() {
        val launchTask = task.shouldBeInstanceOf<JavaExec>()
        val marker = "-Dconsumer.supplied.marker=on"
        launchTask.jvmArgs(marker)

        val args = launchTask.jvmArgs.shouldNotBeNull()
        args shouldContain marker
        // The defaults added by the task itself are still in place.
        args shouldExist { it.startsWith("--add-opens") }
    }
}
