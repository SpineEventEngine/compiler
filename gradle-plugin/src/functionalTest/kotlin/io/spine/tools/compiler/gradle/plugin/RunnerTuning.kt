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

import io.spine.tools.gradle.testing.GradleProject
import org.gradle.testkit.runner.internal.DefaultGradleRunner

/**
 * Tunes the TestKit runner of this project for the functional tests of
 * the Compiler Gradle plugin.
 *
 * Grants the build JVM generous memory limits — a fixture build compiles
 * Kotlin, runs `protoc`, and launches the Compiler — and disables
 * the Protobuf version check, which is not relevant to the fixture projects.
 */
internal fun GradleProject.tuneRunner() {
    // `withJvmArguments` is not exposed on the public `GradleRunner` API.
    val gradleRunner = runner as? DefaultGradleRunner
        ?: error(
            "Expected the TestKit runner to be" +
                    " `${DefaultGradleRunner::class.qualifiedName}`," +
                    " got `${runner::class.qualifiedName}`."
        )
    gradleRunner.withJvmArguments(
        "-Xmx8g",
        "-XX:MaxMetaspaceSize=1512m",
        "-XX:+UseParallelGC",
        "-XX:+HeapDumpOnOutOfMemoryError"
    ).withEnvironment(
        mapOf("TEMPORARILY_DISABLE_PROTOBUF_VERSION_CHECK" to "true")
    )
}
