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

import io.spine.dependency.local.CoreJvm
import io.spine.dependency.local.Logging
import io.spine.dependency.local.ProtoTap
import io.spine.dependency.local.Reflect
import io.spine.dependency.local.TestLib

plugins {
    module
    `java-test-fixtures`
    `build-proto-model`
    prototap
}

dependencies {
    api(gradleTestKit())
    api(TestLib.lib)
    api(CoreJvm.serverTestLib)
    api(ProtoTap.api)
    api(project(":api"))
    api(project(":params"))
    api(project(":backend"))

    implementation(Reflect.lib)
    implementation(Logging.testLib)?.because("We need `tapConsole`.")
}
