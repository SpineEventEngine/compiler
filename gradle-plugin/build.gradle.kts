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

import io.spine.dependency.lib.Kotlin
import io.spine.dependency.lib.Protobuf
import io.spine.dependency.local.CoreJvm
import io.spine.dependency.local.Spine
import io.spine.dependency.local.TestLib
import io.spine.dependency.local.ToolBase
import io.spine.dependency.test.JUnit
import io.spine.dependency.test.Jacoco
import io.spine.gradle.isSnapshot
import io.spine.gradle.publish.PublishingRepos.cloudArtifactRegistry
import io.spine.gradle.publish.PublishingRepos.gitHub

plugins {
    module
    id("io.spine.artifact-meta")
    `java-gradle-plugin`
    `maven-publish`
    id("com.gradle.plugin-publish").version("1.3.1")
    `write-manifest`
}

/**
 * The ID used for publishing this module.
 */
val moduleArtifactId = "compiler-gradle-plugin"

artifactMeta {
    artifactId.set(moduleArtifactId)
    // Add `protoc` as an explicit dependency as we pass it on to
    // `protobuf/protoc/artifact` when configuring a project.
    addDependencies(Protobuf.compiler)
    excludeConfigurations {
        containing(
            "errorprone",
            "detekt",
            "jacoco",
            "pmd",
            "checkstyle",
            "ksp",
            "dokka",
            "jvm-tools",
        )
    }
}

@Suppress("UnstableApiUsage") /* testing suites feature */
testing {
    suites {
        getByName<JvmTestSuite>("test") {
            useJUnitJupiter(JUnit.version)
            dependencies {
                implementation(Kotlin.GradlePlugin.lib)
                implementation(gradleKotlinDsl())
                implementation(Protobuf.GradlePlugin.lib)
                implementation(ToolBase.pluginBase)
                implementation(ToolBase.pluginTestlib)
            }
        }

        register<JvmTestSuite>("functionalTest") {
            useJUnitJupiter(JUnit.version)
            dependencies {
                implementation(Kotlin.GradlePlugin.lib)
                implementation(Kotlin.testJUnit5)
                implementation(ToolBase.pluginBase)
                implementation(TestLib.lib)
                implementation(ToolBase.pluginTestlib)
                implementation(project(":gradle-plugin"))
                // Reads and analyzes the JaCoCo execution data produced by
                // the agent attached to the forked Compiler JVM.
                // See `LaunchTaskCoverageSpec`.
                implementation("org.jacoco:org.jacoco.core:${Jacoco.version}")
            }
        }
    }
}

dependencies {
    compileOnly(gradleApi())
    compileOnly(gradleKotlinDsl())
    compileOnly(Protobuf.GradlePlugin.lib)
    compileOnly(Kotlin.GradlePlugin.api)

    api(project(":gradle-api")) {
        excludeJetBrainsAnnotations()
    }
    api(ToolBase.gradlePluginApi) {
        excludeJetBrainsAnnotations()
    }

    implementation(project(":api")) {
        exclude(group = Spine.toolsGroup, module = ToolBase.psiJavaArtifactName)
        exclude(group = Spine.group, module = CoreJvm.serverArtifact)
        excludeJetBrainsAnnotations()
    }
    implementation(project(":params")) {
        excludeJetBrainsAnnotations()
    }
    implementation(ToolBase.code) {
        excludeJetBrainsAnnotations()
    }
    implementation(ToolBase.fs) {
        excludeJetBrainsAnnotations()
    }
    implementation(ToolBase.jvmTools) {
        excludeJetBrainsAnnotations()
    }
    implementation(ToolBase.protobufSetupPlugins) {
        excludeJetBrainsAnnotations()
    }
    implementation(ToolBase.pluginBase) {
        excludeJetBrainsAnnotations()
    }
}

/**
 * Make functional tests depend on publishing all the submodules to Maven Local so that
 * the Gradle plugin can get all the dependencies when it's applied to the test projects.
 */
tasks.getByName("functionalTest") {
    val task = this
    productionModules.forEach { subproject ->
        task.dependsOn(":${subproject.name}:publishToMavenLocal")
    }
}

java {
    withSourcesJar()
    withJavadocJar()
}

val compilerVersion = extra["compilerVersion"] as String
val isSnapshot = compilerVersion.isSnapshot()

val publishPlugins: Task = tasks.getByName("publishPlugins") {
    enabled = !isSnapshot
}

tasks.getByName("publish") {
    if (!isSnapshot) {
        dependsOn(publishPlugins)
    }
}

publishing {
    repositories {
        mavenLocal()
        gitHub("compiler")
        cloudArtifactRegistry
        if (isSnapshot) {
            remove(gradlePluginPortal())
        }
    }
    publications.withType<MavenPublication>().all {
        groupId = Spine.toolsGroup
        artifactId = moduleArtifactId
        version = compilerVersion
    }
}

gradlePlugin {
    website.set("https://spine.io/")
    vcsUrl.set("https://github.com/SpineEventEngine/compiler.git")
    plugins {
        create("spineCompilerGradlePlugin") {
            id = "io.spine.compiler"
            implementationClass = "io.spine.tools.compiler.gradle.plugin.Plugin"
            displayName = "Spine Compiler Gradle Plugin"
            description = "Sets up the Spine Compiler to be used in your project."
            tags.set(listOf("spine", "ddd", "protobuf", "compiler", "code-generation", "codegen"))
        }
    }
    val functionalTest = sourceSets.getByName("functionalTest")
    testSourceSets(
        functionalTest
    )
}

tasks {
    check {
        dependsOn(testing.suites.named("functionalTest"))
    }
}

/**
 * Configure task dependencies here because the call in `subprojects` does not
 * have the effect on the dependency of the `publishPluginJar` on `createVersionFile`.
 *
 * We do we on `afterEvaluate` to avoid earlier than needed task creation
 * when `findByName()` is called.
 */
afterEvaluate {
    configureTaskDependencies()
}
