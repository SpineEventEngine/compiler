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

import io.spine.dependency.build.CheckerFramework
import io.spine.dependency.lib.PalantirJavaFormat
import io.spine.dependency.local.Logging
import io.spine.dependency.local.Time
import io.spine.dependency.local.ToolBase
import org.gradle.api.file.DuplicatesStrategy.INCLUDE

plugins {
    module
    `build-proto-model`
}

dependencies {
    api(project(":backend"))?.because(
        "We use the `api` dependency here to allow users to access `Pipeline` and" +
                " `CodeGenerationContext` APIs."
    )
    api(ToolBase.psiJava)
    api(ToolBase.javaCode)?.because(
        "`Class.reference`, `isJavaLang`, and `isRepeatable` are needed." +
                " The `ReplaceWith` clauses in `JavaLangExts` point consumers at" +
                " these declarations, so they must stay on the compile classpath."
    )
    implementation(PalantirJavaFormat.lib)
    implementation(Time.javaExtensions)

    testImplementation(CheckerFramework.annotations)

    testImplementation(Time.testLib)
    testImplementation(Logging.testLib)
    testImplementation(project(":testlib"))
    testImplementation(project(":test-env"))
}

// Allows test suites to fetch generated Java files as resources.
protobuf {
    generateProtoTasks {
        ofSourceSet("test").forEach { task ->
            tasks.processTestResources {
                from(task.outputs)
                duplicatesStrategy = INCLUDE
            }
        }
    }
}

if (JavaVersion.current() >= JavaVersion.VERSION_16) {
    tasks.withType<Test>().configureEach {
        jvmArgs(
            // Open access for Palantir Java Formatter.
            "--add-opens=jdk.compiler/com.sun.tools.javac.util=ALL-UNNAMED",
            "--add-opens=jdk.compiler/com.sun.tools.javac.parser=ALL-UNNAMED",
            "--add-opens=jdk.compiler/com.sun.tools.javac.file=ALL-UNNAMED",
            "--add-opens=jdk.compiler/com.sun.tools.javac.tree=ALL-UNNAMED",
        )
    }
}
