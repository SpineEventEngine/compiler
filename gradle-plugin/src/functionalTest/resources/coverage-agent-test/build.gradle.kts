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

import io.spine.dependency.test.Jacoco
import io.spine.gradle.repo.standardToSpineSdk
import io.spine.tools.compiler.gradle.plugin.LaunchSpineCompiler
import org.gradle.process.CommandLineArgumentProvider

buildscript {
    standardSpineSdkRepositories()
}

group = "io.spine.tools.test"
version = "1.0.0-SNAPSHOT"

plugins {
    java
    kotlin("jvm")
    id("com.google.protobuf")
    id("@COMPILER_PLUGIN_ID@") version "@COMPILER_VERSION@"
}

repositories {
    mavenLocal() // Must come first for `compiler-test-env`.
    standardToSpineSdk()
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
}

spine {
    compiler {
        plugins(
            "io.spine.tools.compiler.test.UnderscorePrefixRendererPlugin",
            "io.spine.tools.compiler.test.TestPlugin"
        )
    }
}

/**
 * The wiring below is the reference for a consumer build capturing the coverage
 * of the code executed inside the forked Compiler JVM.
 *
 * It resolves the standalone JaCoCo agent and attaches it to each
 * [LaunchSpineCompiler] task via the standard `JavaExec` fork options.
 * The agent writes a per-task `.exec` file under `build/jacoco-compiler/`.
 */
val jacocoAgent: Configuration = configurations.create("jacocoAgent")

dependencies {
    jacocoAgent("org.jacoco:org.jacoco.agent:${Jacoco.version}:runtime")
}

tasks.withType<LaunchSpineCompiler>().configureEach {
    val execFile = layout.buildDirectory.file("jacoco-compiler/$name.exec")
    jvmArgumentProviders.add(CommandLineArgumentProvider {
        val agentJar = jacocoAgent.singleFile.absolutePath
        val destFile = execFile.get().asFile.absolutePath
        listOf("-javaagent:$agentJar=destfile=$destFile,append=true")
    })
    // Record the user classpath, letting the functional test analyze
    // the very jars the forked JVM loaded the Compiler plugins from.
    doLast {
        file("user-classpath.txt").writeText(
            configurations["spineCompiler"].asPath
        )
    }
}
