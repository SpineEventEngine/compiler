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

package io.spine.tools.compiler.params

import io.spine.tools.code.SourceSetName
import java.io.File
import java.nio.file.Path

/**
 * The directory for `CodeGeneratorRequest` files.
 */
public class RequestDirectory(
    public val path: Path
) {

    /**
     * Obtains the file with the code generation request for the given source set.
     */
    public fun file(sourceSet: SourceSetName): File =
        path.resolve(CodeGeneratorRequestFile.name(sourceSet)).toFile()
}
