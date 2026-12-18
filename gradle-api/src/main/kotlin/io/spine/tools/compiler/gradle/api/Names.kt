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

package io.spine.tools.compiler.gradle.api

/**
 * The name of various objects in Spine Compiler Gradle API.
 */
public object Names {

    /**
     * The ID of the Protobuf Gradle Plugin.
     */
    public const val PROTOBUF_GRADLE_PLUGIN_ID: String = "com.google.protobuf"

    /**
     * The name of the `protoc` plugin exposed by the Compiler.
     */
    public const val SPINE_COMPILER_PROTOC_PLUGIN: String = "spine"

    /**
     * The ID of the Compiler Gradle plugin.
     */
    public const val GRADLE_PLUGIN_ID: String = "io.spine.compiler"

    /**
     * The name of the Gradle extension added by the Compiler Gradle plugin.
     */
    public const val EXTENSION_NAME: String = "compiler"

    /**
     * The name of the Gradle Configuration created by the Compiler Gradle plugin
     * for holding user-defined classpath.
     */
    public const val USER_CLASSPATH_CONFIGURATION: String = "spineCompiler"

    /**
     * The name of the configuration containing the Compiler `fat-cli` artifact.
     */
    public const val COMPILER_RAW_ARTIFACT: String = "spineCompilerRawArtifact"

    /**
     * Gradle task prefix.
     */
    public const val TASK_PREFIX: String = "launch"

    /**
     * Gradle task suffix.
     */
    public const val TASK_SUFFIX: String = "SpineCompiler"
}
