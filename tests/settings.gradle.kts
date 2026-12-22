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

/*
 * This build tests the Compiler artifacts that the root build publishes to Maven Local
 * (see `localPublish` in `../build.gradle.kts`) before it runs this build as its
 * `integrationTest` task.
 *
 * Do not turn this build back into a composite of the root one (`includeBuild("..")`).
 * Gradle would then substitute the `compiler-*` artifacts with the root projects and run
 * their code generation, compilation, and packaging tasks from here, overwriting the
 * outputs in the root project directories. As `integrationTest` runs after the tests of
 * the root build and, usually, before its coverage report, the report would analyze class
 * files that differ from those the tests ran against, and drop the coverage of the
 * mismatched classes.
 *
 * The Compiler artifacts of the version under development come from Maven Local only.
 * So a remote repository that already has this version never serves it instead,
 * and the build fails if the artifacts were not published.
 */
pluginManagement {
    // The dependencies of the plugin resolve via the repositories of the applying build script.
    repositories {
        mavenLocal {
            content {
                includeGroup("io.spine.compiler")
                includeModuleByRegex("io\\.spine\\.tools", "compiler-.*")
            }
        }
        gradlePluginPortal()
    }
    resolutionStrategy.eachPlugin {
        if (requested.id.id == "io.spine.compiler") {
            useVersion(settings.extra["compilerVersion"] as String)
        }
    }
}

apply(from = "$rootDir/../version.gradle.kts")
val compilerVersion = extra["compilerVersion"] as String

include(":consumer")
include(":in-place-consumer")
include(":compiler-extension")

// The projects declare their repositories in their own scripts, via `standardToSpineSdk()`.
// Exclusive content takes precedence over all of them, whatever their order.
gradle.beforeProject {
    listOf(buildscript.repositories, repositories).forEach { repos ->
        repos.exclusiveContent {
            forRepository { repos.mavenLocal() }
            filter {
                includeVersionByRegex("io\\.spine\\.tools", "compiler-.*", Regex.escape(compilerVersion))
            }
        }
    }
}
