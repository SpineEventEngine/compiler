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

import io.spine.dependency.local.ToolBase

plugins {
    module
}

dependencies {
    compileOnly(gradleApi())

    implementation(ToolBase.jvmTools)
    implementation(ToolBase.pluginBase)
    implementation(ToolBase.gradlePluginApi)
    implementation(project(":api"))
    implementation(project(":params"))

    testImplementation(gradleApi())
    testImplementation(ToolBase.pluginTestlib)
}

tasks.test {
    // Lets `ProjectBuilder` define its synthetic classes in the tests.
    // Modules applying `java-gradle-plugin` get this flag from that plugin.
    jvmArgs("--add-opens=java.base/java.lang=ALL-UNNAMED")
}
