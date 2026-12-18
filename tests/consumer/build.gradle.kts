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

@file:Suppress("RemoveRedundantQualifierName")

import io.spine.dependency.lib.JavaX
import io.spine.dependency.local.Base
import io.spine.dependency.local.Spine
import io.spine.tools.compiler.gradle.api.CompilerSettings
import io.spine.tools.gradle.root.rootExtension

buildscript {
    standardSpineSdkRepositories()
    apply(from = "$rootDir/../version.gradle.kts")
    val compilerVersion = extra["compilerVersion"] as String
    dependencies {
        classpath(spineCompiler.pluginLib(compilerVersion))
    }
}

apply(plugin = "io.spine.compiler")

dependencies {
    val extensionSubproject = project(":compiler-extension")
    "spineCompiler"(extensionSubproject)
    implementation(extensionSubproject)
    implementation(Base.lib)?.because("`io.spine.annotation.Generated` is used.")
    implementation(JavaX.annotations)?.because("`@javax.annotation.Generated` is used too.")
    testImplementation(Base.lib)?.because("tests use packing and unpacking extension functions.")
}

rootExtension.extensions.getByType<CompilerSettings>().apply {
    plugins(
        "io.spine.tools.compiler.test.uuid.UuidPlugin",
        "io.spine.tools.compiler.test.annotation.AnnotationPlugin"
    )
}

spineCompilerRemoteDebug(enabled = false)
