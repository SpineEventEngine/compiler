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

package io.spine.tools.compiler.gradle.plugin

import java.io.File
import java.nio.file.Path
import org.gradle.api.Project

/**
 * Obtains the root directory into which Protobuf Gradle Plugin assigns the `protoc` output.
 */
internal val Project.protocOutputDir: File
    get() {
        val path = protobufExtensionOrFail().generatedFilesBaseDir
        return File(path)
    }

/**
 * Obtains a list of directories resolved as nested into this one.
 */
internal fun Path.resolve(subdirs: Iterable<Path>): List<Path> =
    subdirs.map {
        resolve(it)
    }

/**
 * Obtains a set of files or directories that are not nested under [excludeDir].
 */
internal fun Iterable<File>.excluding(excludeDir: File): Set<File> =
    filter { !it.residesIn(excludeDir) }.toSet()

/**
 * Tells if this file resides in the given [directory].
 *
 * Both paths are resolved to their canonical form before the comparison, so the
 * check is not defeated by symbolic links. Comparing a canonical path against
 * a merely absolute one (which keeps symlinks unresolved) could otherwise yield
 * a false negative when the project resides under a symlinked path — leaving the
 * `protoc` output directory unfiltered and the generated classes duplicated.
 *
 * The comparison is performed on [Path] name components, so a sibling directory
 * such as `…/test2` is not mistaken for residing in `…/test`.
 */
internal fun File.residesIn(directory: File): Boolean =
    residesIn(directory.canonicalFile.toPath())

/**
 * Tells if this file resides under [canonicalDir] — a path that is *already* in
 * canonical form.
 *
 * Resolving a path to its canonical form is a filesystem operation. This overload
 * lets a caller canonicalize the directory once and reuse the result across many
 * files — for example, while filtering a large source set — instead of
 * re-canonicalizing the directory on every call, as the `File`-typed overload does.
 */
internal fun File.residesIn(canonicalDir: Path): Boolean =
    canonicalFile.toPath().startsWith(canonicalDir)
