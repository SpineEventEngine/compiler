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

import io.spine.dependency.lib.Protobuf
import io.spine.gradle.repo.standardToSpineSdk

buildscript {
    standardSpineSdkRepositories()
}

group = "io.spine.tools.test"
version = "1.0.0-SNAPSHOT"

plugins {
    kotlin("jvm")
    id("com.google.protobuf")
    id("@COMPILER_PLUGIN_ID@") version "@COMPILER_VERSION@"
    // Apply KSP after the Compiler plugin so that the KSP tasks are registered later than
    // the `LaunchSpineCompiler` tasks. This reproduces the task-registration order under which
    // the Compiler plugin must still arrange the dependency of the KSP task on the launch task.
    // The version must match `io.spine.dependency.build.Ksp.version`.
    id("com.google.devtools.ksp") version "2.3.6"
}

repositories {
    mavenLocal() // Must come first for `compiler-test-env`.
    standardToSpineSdk()
}

spine {
    compiler {
        plugins(
            "io.spine.tools.compiler.test.NoOpRendererPlugin",
            "io.spine.tools.compiler.test.TestPlugin"
        )
    }
}

configurations.all {
    resolutionStrategy {
        force(
            io.spine.dependency.local.Base.lib,
        )
    }
}

dependencies {
    spineCompiler("io.spine.tools:compiler-test-env:+")
    Protobuf.libs.forEach { implementation(it) }
}

/**
 * Prints the names of the tasks on which the `kspKotlin` task depends.
 *
 * Used by the functional test to verify that the Compiler plugin arranged
 * the dependency of the KSP task on the `launchSpineCompiler` task.
 */
tasks.register("printKspDependencies") {
    doLast {
        val kspTask = tasks.getByName("kspKotlin")
        val dependencies = kspTask.taskDependencies.getDependencies(kspTask)
            .joinToString(separator = ",") { it.name }
        println("KSP_DEPENDENCIES=[$dependencies]")
    }
}
