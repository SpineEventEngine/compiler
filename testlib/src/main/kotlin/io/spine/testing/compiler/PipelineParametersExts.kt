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

package io.spine.testing.compiler

import io.spine.tools.compiler.ast.toDirectory
import io.spine.tools.compiler.ast.toAbsoluteFile
import io.spine.tools.compiler.params.PipelineParameters
import io.spine.tools.compiler.params.WorkingDirectory
import io.spine.tools.code.SourceSetName
import io.spine.validation.NonValidated
import java.io.File
import java.nio.file.Path

/**
 * Creates a partial instance of [PipelineParameters] by applying the [block] to the builder.
 */
public fun pipelineParams(
    block: (PipelineParameters.Builder.() -> Unit)
): @NonValidated PipelineParameters {
    val builder = PipelineParameters.newBuilder()
    block(builder)
    return builder.buildPartial()
}

/**
 * Assigns the given [file] as the reference to the request parameters file.
 */
public fun PipelineParameters.Builder.withRequestFile(file: File): PipelineParameters.Builder  {
    request = file.toAbsoluteFile()
    return this
}

/**
 * Assigns the given [file] as the reference to the request parameters file.
 */
public fun PipelineParameters.Builder.withRequestFile(file: Path): PipelineParameters.Builder {
    withRequestFile(file.toFile())
    return this
}

/**
 * Assigns the given [dir] as the reference to the settings directory.
 */
public fun PipelineParameters.Builder.withSettingsDir(dir: Path): PipelineParameters.Builder {
    settings = dir.toDirectory()
    return this
}

/**
 * Adds [sourceRoot] and [targetRoot] directories to this builder of parameters.
 */
public fun PipelineParameters.Builder.withRoots(
    sourceRoot: Path,
    targetRoot: Path
): PipelineParameters.Builder {
    val builder = this@withRoots
    builder.addSourceRoot(sourceRoot.toDirectory())
    builder.addTargetRoot(targetRoot.toDirectory())
    return this
}

/**
 * Creates a partial instance of [PipelineParameters] that refers to the given settings directory.
 */
public fun parametersWithSettingsDir(dir: Path): @NonValidated PipelineParameters =
    PipelineParameters.newBuilder()
        .setSettings(dir.toDirectory())
        .buildPartial()

/**
 * Creates a partial instance of [PipelineParameters] populating it according to
 * the given Compiler working directory.
 *
 * Populated properties are:
 *  * The [request file][PipelineParameters.getRequest] name is given for
 *  the `testFixtures` source set.
 *  * The [settings directory][PipelineParameters.getSettings] is named
 *  after the [convention][WorkingDirectory.settingsDirectory].
 */
public fun parametersForWorkingDir(
    workingDir: Path
): @NonValidated PipelineParameters {
    val wd = WorkingDirectory(workingDir)
    val requestFile = wd.requestDirectory.file(SourceSetName("testFixtures"))
    val params = PipelineParameters.newBuilder()
        .setSettings(wd.settingsDirectory.path.toDirectory())
        .setRequest(requestFile.toAbsoluteFile())
        .buildPartial()
    return params
}
