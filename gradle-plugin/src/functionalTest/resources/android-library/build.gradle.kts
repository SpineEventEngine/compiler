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

import io.spine.dependency.local.Base
import io.spine.gradle.repo.standardToSpineSdk

buildscript {
    standardSpineSdkRepositories()
}

group = "io.spine.tools.test"
version = "1.0.0-SNAPSHOT"

plugins {
    id("com.android.library") version "7.3.0" // Protobuf needs it to run.
    id("com.google.protobuf")
    id("@COMPILER_PLUGIN_ID@") version "@COMPILER_VERSION@"
}

repositories {
    mavenLocal()
    standardToSpineSdk()
}

spine {
    compiler {
        plugins(
            "io.spine.tools.compiler.test.UnderscorePrefixRendererPlugin",
            "io.spine.tools.compiler.test.TestPlugin"
        )
    }
}

dependencies {
    spineCompiler("io.spine.tools:compiler-test-env:+")
}

android {
    compileSdkVersion = "android-31"
}

configurations.all {
    resolutionStrategy {
        force(
            io.spine.dependency.local.Base.lib,
        )
    }
}
