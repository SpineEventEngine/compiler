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

import com.google.protobuf.gradle.protobuf

buildscript {
    standardSpineSdkRepositories()
    apply(from = "$rootDir/../version.gradle.kts")
    val compilerVersion = extra["compilerVersion"] as String
    dependencies {
        classpath(spineCompiler.pluginLib(compilerVersion))
    }
}

plugins {
    id("io.spine.compiler")
}

dependencies {
    val compilerExtensionProject = project(":compiler-extension")
    spineCompiler(compilerExtensionProject)
    implementation(compilerExtensionProject)
}

val protobufDir = "$projectDir/proto-gen/"

spine {
    compiler {
        plugins(
            "io.spine.tools.compiler.test.uuid.UuidPlugin"
        )
        outputBaseDir.set(project.layout.projectDirectory.dir(protobufDir))
    }
}
