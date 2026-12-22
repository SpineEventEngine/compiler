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

import io.spine.dependency.boms.BomsPlugin
import io.spine.dependency.isDokka
import io.spine.dependency.kotlinx.AtomicFu
import io.spine.dependency.kotlinx.Coroutines
import io.spine.dependency.lib.Caffeine
import io.spine.dependency.lib.Grpc
import io.spine.dependency.lib.Jackson
import io.spine.dependency.lib.JacksonV2
import io.spine.dependency.lib.Kotlin
import io.spine.dependency.lib.KotlinPoet
import io.spine.dependency.lib.Protobuf
import io.spine.dependency.local.Base
import io.spine.dependency.local.Compiler
import io.spine.dependency.local.CoreJvm
import io.spine.dependency.local.Logging
import io.spine.dependency.local.Reflect
import io.spine.dependency.local.Time
import io.spine.dependency.local.ToolBase
import io.spine.dependency.local.Validation
import io.spine.gradle.kotlin.setFreeCompilerArgs
import io.spine.gradle.repo.standardToSpineSdk
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

/*
 * The references below must stay fully qualified: Gradle compiles the extracted
 * `buildscript` block separately from the rest of the script, without the
 * file-level `import` statements. Short names fail here with
 * "Unresolved reference" at script compilation time.
 */
@Suppress("RemoveRedundantQualifierName")
buildscript {
    dependencies {
        classpath(io.spine.dependency.lib.Protobuf.GradlePlugin.lib)
        classpath(io.spine.dependency.lib.Kotlin.GradlePlugin.lib)
    }
    configurations.all {
        resolutionStrategy {
            force(
                // Subproject buildscripts inherit this classloader
                // (parent-first). The refresh-era Spine plugin jars they load
                // carry Protobuf 4.36 gencode, so the runtime is pinned here
                // for them to inherit rather than in each child.
                io.spine.dependency.lib.Protobuf.javaLib,
                // The Kotlin Gradle plugin above requires the refreshed Kotlin
                // runtime, while Gradle pins the version it embeds strictly.
                // The root buildscript forces these for the same reason; this
                // build does not inherit that.
                io.spine.dependency.lib.Kotlin.StdLib.run { artifact(itself) },
                io.spine.dependency.lib.Kotlin.run { artifact(reflect) },
            )
        }
    }
}

plugins {
    java
    `kotlin-dsl`
    kotlin("jvm") apply false
    id("com.google.protobuf")
    idea
}
apply<BomsPlugin>()

repositories.standardToSpineSdk()

subprojects {
    apply {
        plugin("java")
        plugin("kotlin")
        plugin("idea")
        plugin("com.google.protobuf")
        plugin("module-testing")
        from("$rootDir/../version.gradle.kts")
    }

    configurations.all {
        if (isDokka) {
            return@all
        }
        resolutionStrategy {
            // Floor artifacts request the pre-refresh versions of these,
            // tripping `failOnVersionConflict()`; the Protobuf runtime must
            // additionally never be older than the refreshed gencode.
            force(
                Protobuf.javaLib,
                Coroutines.bom,
                AtomicFu.lib,
            )
        }
    }
    apply<BomsPlugin>()

    val compilerVersion = extra["compilerVersion"] as String
    group = "io.spine.compiler.tests"
    version = compilerVersion

    java {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlin {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_17)
        }
    }

    repositories.standardToSpineSdk()

    configurations {
        forceVersions()
        all {
            exclude(group = "io.spine", module = "spine-flogger-api")
            exclude(group = "io.spine", module = "spine-logging-backend")

            resolutionStrategy {
                Grpc.forceArtifacts(project, this@all, this@resolutionStrategy)
                Jackson.forceArtifacts(project, this@all, this@resolutionStrategy)
                Jackson.DataType.forceArtifacts(project, this@all, this@resolutionStrategy)
                Jackson.DataFormat.forceArtifacts(project, this@all, this@resolutionStrategy)

                /*
                   Jackson 2.x reaches this build only transitively — Palantir Java
                   Format and the IntelliJ Platform both consume it — while `Jackson`
                   declares the 3.x line under the `tools.jackson` group and so no
                   longer aligns `com.fasterxml.jackson.*`. Whenever those consumers
                   disagree on a version, the `failOnVersionConflict()` set by
                   `forceVersions()` above turns the divergence into a build failure
                   instead of resolving it.

                   A BOM cannot do this job here: the Protobuf plugin configurations
                   such as `compileProtoPath` ignore `enforcedPlatform`. Matching the
                   whole group also covers the artifacts `JacksonV2` does not model,
                   e.g. `jackson-jr-objects` and `jackson-module-kotlin`.

                   `jackson-annotations` is excluded on purpose: Jackson 3.x keeps
                   consuming it at its own version, forced via `Jackson.annotations`.
                 */
                eachDependency {
                    val jackson2 = requested.group.startsWith(JacksonV2.group)
                    if (jackson2 && requested.name != "jackson-annotations") {
                        useVersion(JacksonV2.version)
                        because("Align the Jackson 2.x line pulled in transitively.")
                    }
                }

                @Suppress("DEPRECATION") // To force `Kotlin.stdLibJdk7`.
                force(
                    Grpc.bom,
                    Jackson.bom,
                    Jackson.annotations,
                    Kotlin.bom,
                    KotlinPoet.lib,
                    Caffeine.lib,
                    Base.annotations,
                    Base.lib,
                    Base.environment,
                    Base.format,
                    Time.lib,
                    Time.javaExtensions,
                    ToolBase.code,
                    ToolBase.fs,
                    ToolBase.javaCode,
                    ToolBase.kotlinCode,
                    ToolBase.protoCode,
                    ToolBase.psiJava,
                    ToolBase.jvmTools,
                    ToolBase.pluginBase,
                    ToolBase.gradlePluginApi,
                    ToolBase.protobufSetupPlugins,
                    Compiler.api(compilerVersion),
                    Validation.runtime,
                    Validation.javaBundle,
                    Logging.lib,
                    Logging.grpcContext,
                    Logging.libJvm,
                    Reflect.lib,
                    CoreJvm.server,
                )
            }
        }
    }

    disableDocumentationTasks()

    kotlin {
        compilerOptions {
            jvmTarget.set(BuildSettings.jvmTarget)
            setFreeCompilerArgs()
        }
    }

    val generatedFiles = "$projectDir/generated"
    tasks.getByName<Delete>("clean") {
        delete.add(generatedFiles)
    }

    tasks.withType<JavaExec>().configureEach {
        if (name.contains("SpineCompiler")) {
            systemProperty("jdk.attach.allowAttachSelf", "true")
        }
    }

    dependencies {
        Protobuf.libs.forEach { implementation(it) }
    }
}
