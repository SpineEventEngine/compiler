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

import io.spine.dependency.local.ToolBase
import io.spine.dependency.local.Validation

buildscript {
    standardSpineSdkRepositories()
    configurations.all {
        resolutionStrategy {
            // The CoreJvm Compiler plugin on the classpath below still carries
            // the `org.jetbrains:annotations:23.0.0` requirement, which clashes
            // with the `strictly 13.0` pin Gradle puts on build script
            // classpaths ("Pinned to the embedded Kotlin").
            // TODO:2026-07-24:alexander.yevsyukov: Remove this force once the
            //  CoreJvm Compiler excludes the module from its published
            //  dependencies the way the Spine Compiler Gradle plugin does.
            //
            // The `Logging.grpcContext` force formerly kept here became
            // unnecessary with the CoreJvm `.521` bump: the integration tests
            // pass without it.
            force(
                io.spine.dependency.lib.JetBrainsAnnotations.lib,
                // The refresh-era plugin jars carry Protobuf 4.36 gencode; the
                // runtime must not be older, so pin it to the baseline.
                io.spine.dependency.lib.Protobuf.javaLib,
            )
        }
    }
    apply(from = "$rootDir/../version.gradle.kts")

    val compilerVersion = extra["compilerVersion"] as String
    dependencies {
        classpath(spineCompiler.pluginLib(compilerVersion))
        classpath(coreJvmCompiler.gradlePlugin)
    }
}

apply {
    plugin("io.spine.core-jvm")
}

configurations.all {
    resolutionStrategy {
        // The legacy `spine-tool-base` coordinates used to be substituted with the
        // monolithic `tool-base` module. That target is no longer published, so the
        // rule cannot be kept, and nothing on the classpath requests the legacy
        // coordinates any more.
        force(
            ToolBase.code,
            ToolBase.fs,
            ToolBase.javaCode,
            ToolBase.kotlinCode,
            ToolBase.protoCode,
            ToolBase.intellijPlatform,
            ToolBase.intellijPlatformJava,
            Validation.runtime,
            Validation.javaBundle
        )
    }
}

val compilerVersion = extra["compilerVersion"] as String

dependencies {
    compileOnly("io.spine.tools:compiler-backend:$compilerVersion")
    compileOnly("io.spine.tools:compiler-jvm:$compilerVersion")
}
