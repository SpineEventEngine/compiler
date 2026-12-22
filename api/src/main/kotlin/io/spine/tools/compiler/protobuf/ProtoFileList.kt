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

package io.spine.tools.compiler.protobuf

import java.io.File

/**
 * The list of Protobuf files compiled by `protoc` denoted by their absolute paths.
 *
 * @property files The references to Protobuf files compiled by `protoc`.
 */
public class ProtoFileList(public val files: List<File>) {

    /**
     * Finds the full pathname for the given file.
     */
    public fun find(file: File): File? = files.find { it.path.endsWith(file.path) }
}
