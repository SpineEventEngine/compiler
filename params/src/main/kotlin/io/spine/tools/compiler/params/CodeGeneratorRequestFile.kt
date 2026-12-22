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

import io.spine.tools.compiler.params.Directories.COMPILER_WORKING_DIR
import io.spine.tools.compiler.params.Directories.REQUESTS_SUBDIR
import io.spine.tools.code.SourceSetName

/**
 * Utilities for working with `CodeGeneratorRequest` files.
 */
public object CodeGeneratorRequestFile {

    /**
     * The default name of the subdirectory of the `build` directory where code generation
     * request files are placed.
     */
    @Suppress("ConstPropertyName") // https://bit.ly/kotlin-prop-names
    public const val defaultDirectory: String = "$COMPILER_WORKING_DIR/$REQUESTS_SUBDIR"

    /**
     * Obtains the name of the file with the code generation request for the given source set.
     */
    public fun name(sourceSet: SourceSetName): String = "${sourceSet.value}.bin"
}
