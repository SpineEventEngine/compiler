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

@file:Suppress("TooManyFunctions") // ... we need for relative and absolute paths.

package io.spine.tools.compiler.ast

import io.spine.format.Format
import java.nio.file.Path
import kotlin.io.path.Path
import kotlin.io.path.absolutePathString
import kotlin.io.path.name
import kotlin.io.path.nameWithoutExtension
import kotlin.io.path.pathString

/**
 * Converts the given path to a [File] message containing an absolute version of this path.
 */
public fun Path.toAbsoluteFile(): File = file {
    path = absolutePathString().toUnix()
}

/**
 * Converts this path to a [File] message with conversion to Unix path separators.
 */
public fun Path.toProto(): File = file { path = this@toProto.pathString.toUnix() }

private fun String.toUnix(): String = replace('\\', '/')

/**
 * Obtains the path to this file with Unix separators.
 */
public fun java.io.File.unixPath(): String = path.toUnix()

/**
 * Converts this path to a [Directory] message.
 */
public fun Path.toDirectory(): Directory = toFile().toDirectory()

/**
 * Converts this path to a [Directory] with the absolute path.
 */
public fun Path.toAbsoluteDirectory(): Directory = toAbsolutePath().toDirectory()

/**
 * Converts this instance of [java.io.File] to a [File] message with an absolute path.
 */
public fun java.io.File.toAbsoluteFile(): File = toPath().toAbsoluteFile()

/**
 * Converts this path to a [File] message with conversion to Unix path separators.
 */
public fun java.io.File.toProto(): File = toPath().toProto()

/**
 * Converts this instance of [java.io.File] to a [Directory] message.
 */
public fun java.io.File.toDirectory(): Directory =
    directory { this@directory.path = this@toDirectory.path.toUnix() }

/**
 * Converts this [File] message to a [Path].
 */
public fun File.toPath(): Path = Path(path)

/**
 * Converts this [File] into a [java.io] counterpart.
 */
public fun File.toJava(): java.io.File = java.io.File(path)

/**
 * Converts this [Directory] message to a [Path].
 */
public fun Directory.toPath(): Path = Path(path)

/**
 * The suffix of `pb.json` files including the leading dot.
 */
private val PB_JSON_SUFFIX: String by lazy {
    ".${Format.ProtoJson.extensions[0]}"
}

/**
 * Returns the name of this file without an extension.
 *
 * Takes care of the special case for the "pb.json" quasi-extension.
 *
 * @see File.name
 */
public val File.nameWithoutExtension: String
    get() = if (path.endsWith(PB_JSON_SUFFIX))
        Path(path.removeSuffix(PB_JSON_SUFFIX)).name
    else
        Path(path).nameWithoutExtension

/**
 * Obtains the last component of the file path, which includes
 * the name and extension of this file.
 *
 * @see File.nameWithoutExtension
 */
public val File.name: String
    get() = toPath().fileName.toString()
