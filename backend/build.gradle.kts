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

import io.spine.dependency.lib.AutoService
import io.spine.dependency.lib.Jackson
import io.spine.dependency.lib.Jackson.DataFormat
import io.spine.dependency.local.Base
import io.spine.dependency.local.CoreJvm
import io.spine.dependency.local.ToolBase
import io.spine.dependency.test.JUnit
import io.spine.gradle.publish.CheckVersionIncrement
import io.spine.gradle.publish.IncrementGuard
import io.spine.gradle.publish.PublishingRepos

plugins {
    module
    `java-test-fixtures`
    `build-proto-model`
    prototap
}

dependencies {
    api(AutoService.annotations)
    api(CoreJvm.server)
    api(ToolBase.code)
    api(project(":api"))

    implementation(project(":params"))?.because("We need the `PipelineParameters` type.")
    implementation(Base.environment)

    api(platform(Jackson.bom))
    with(Jackson) {
        api(databind)
        implementation(DataFormat.yaml)
        runtimeOnly(moduleKotlin)
    }

    testImplementation(project(":testlib"))
    testImplementation(project(":test-env"))
    testImplementation(JUnit.Jupiter.params)
}

apply<IncrementGuard>()

tasks.withType<CheckVersionIncrement> {
    repository = PublishingRepos.cloudArtifactRegistry
}

// The performance smoke signal (`perf/PipelineSmokeSpec.kt`) is tagged
// `performance` so it stays out of the regular (fast) `test` gate and runs only
// via the dedicated `performanceTest` task below.
tasks.test {
    useJUnitPlatform {
        excludeTags("performance")
    }
}

// Times a single cold `Pipeline` run and fails only on a deadlock/pathology
// (a coarse hang ceiling, not a performance budget). Intentionally NOT wired
// into `check`/`build`; the `Engine performance smoke test` workflow runs it on
// pull requests.
tasks.register<Test>("performanceTest") {
    description = "Runs the engine performance smoke signal (timed `Pipeline` run, hang ceiling)."
    group = "verification"
    testClassesDirs = sourceSets.test.get().output.classesDirs
    classpath = sourceSets.test.get().runtimeClasspath
    useJUnitPlatform {
        includeTags("performance")
    }
    shouldRunAfter(tasks.test)
    testLogging {
        showStandardStreams = true
    }
}
