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

import io.spine.tools.compiler.params.Directories.COMPILER_WORKING_DIR
import io.spine.tools.gradle.lib.spineExtension
import io.spine.tools.gradle.root.rootWorkingDir
import io.spine.tools.meta.MavenArtifact
import java.io.File
import java.nio.file.Path
import org.gradle.api.Project
import org.gradle.api.artifacts.Dependency
import org.gradle.api.file.Directory
import org.gradle.api.tasks.SourceSet

/**
 * Obtains the directory where the Compiler stores its temporary files.
 */
public val Project.compilerWorkingDir: Directory
    get() = rootWorkingDir.dir(COMPILER_WORKING_DIR)

/**
 * Obtains the instance of [CompilerSettings] extension of this project.
 */
public val Project.compilerSettings: CompilerSettings
    get() = spineExtension<CompilerSettings>()

/**
 * Obtains the path of the directory with the generated code as configured by
 * the [CompilerSettings.outputBaseDir] property of the Compiler extension
 * of this Gradle project.
 */
public val Project.generatedDir: Path
    get() = compilerSettings.outputBaseDir.get().asFile.toPath()

/**
 * Obtains the `generated` directory for the given [sourceSet] and a language.
 *
 * If the language is not given, the returned directory is the root directory for the source set.
 */
public fun Project.generatedDir(sourceSet: SourceSet, language: String = ""): File {
    val path = generatedDir.resolve("${sourceSet.name}/$language")
    return path.toFile()
}

/**
 * Adds the given artifacts to the [spineCompiler][Names.USER_CLASSPATH_CONFIGURATION]
 * configuration of this project.
 */
public fun Project.addUserClasspathDependency(vararg artifacts: MavenArtifact): Unit =
    artifacts.forEach {
        addDependency(Names.USER_CLASSPATH_CONFIGURATION, it)
    }

private fun Project.addDependency(configuration: String, artifact: MavenArtifact) {
    val dependency = findDependency(artifact) ?: artifact.coordinates
    dependencies.add(configuration, dependency)
}

private fun Project.findDependency(artifact: MavenArtifact): Dependency? {
    val dependencies = configurations.flatMap { c -> c.dependencies }
    val found = dependencies.firstOrNull { d ->
        artifact.group == d.group // `d.group` could be `null`.
                && artifact.name == d.name
    }
    return found
}
