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
import io.spine.dependency.lib.Grpc
import io.spine.dependency.local.Time

plugins {
    module
    prototap
    `build-proto-model`
}

dependencies {
    annotationProcessor(AutoService.processor)
    compileOnly(AutoService.annotations)

    implementation(Time.javaExtensions)
    implementation(project(":backend"))
    implementation(platform(Grpc.bom))
    implementation(Grpc.stub)
    implementation(Grpc.protobuf)
}

val grpcPluginName = "grpc"

protobuf {
    generateProtoTasks {
        all().whenTaskAdded {
            plugins {
                maybeCreate(grpcPluginName)
            }
        }
    }
}

prototap {
    sourceSet.set(sourceSets.main.get())
}

// Add resources placed by ProtoTap so that we can use them from tests in other modules.
tasks.jar {
    from(tasks.processTestResources)
}

/**
 * We only need to publish `test-env` locally for integration tests.
 * Do not publish to public Maven repositories.
 * 
 * See https://bit.ly/gradle-cond-pub for details.
 */
tasks.withType<PublishToMavenRepository>().configureEach {
    onlyIf { false }
}

/**
 * No need to generate the documentation for test environment code.
 */
disableDocumentationTasks()
