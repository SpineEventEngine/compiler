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

import io.spine.dependency.lib.Aedile
import io.spine.dependency.lib.Jackson
import io.spine.dependency.lib.JetBrainsAnnotations
import io.spine.dependency.local.Base
import io.spine.dependency.local.CoreJvm
import io.spine.dependency.local.Logging
import io.spine.dependency.local.Reflect
import io.spine.dependency.local.ToolBase
import io.spine.dependency.local.Validation

plugins {
    module
    `java-test-fixtures`
    `build-proto-model`
}

dependencies {
    listOf(
        Base.lib,
        Base.format,
        CoreJvm.server,
        ToolBase.code,
        ToolBase.kotlinCode,
        ToolBase.psiJava
    ).forEach {
        api(it)
    }

    api(Logging.lib)

    implementation(Reflect.lib)
    implementation(Aedile.lib) {
        // Aedile brings `kotlinx-coroutines`, which requires
        // `org.jetbrains:annotations:23.0.0`. Build script classpaths pin
        // the module to the version used by the Kotlin runtime embedded
        // into Gradle (`strictly 13.0`), and Gradle 9.6 may fail to
        // reconcile the two declarations, making any artifact that
        // transitively carries this requirement unresolvable as
        // a build-time dependency.
        // The annotations are compile-time metadata, not needed at runtime.
        exclude(group = JetBrainsAnnotations.groupId, module = JetBrainsAnnotations.artifactId)
    }

    implementation(platform(Jackson.bom))
    with(Jackson) {
        implementation(databind)
        implementation(Jackson.DataFormat.yaml)
        runtimeOnly(moduleKotlin)
    }
    implementation(Base.environment)

    arrayOf(Base.lib, Validation.runtime)
        .forEach {
            testFixturesImplementation(it)
        }

    testImplementation(Logging.testLib)
    testImplementation(project(":test-env"))
    testImplementation(project(":testlib"))
}

forceSpineBase()

afterEvaluate {
    spineCompilerRemoteDebug(enabled = false)
}
