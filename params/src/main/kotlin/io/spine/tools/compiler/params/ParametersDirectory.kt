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

import io.spine.format.Format
import io.spine.tools.code.SourceSetName
import io.spine.tools.compiler.util.ensureExistingDirectory
import io.spine.type.toJson
import java.io.File
import java.nio.file.Path

/**
 * A directory under [WorkingDirectory] that manages files of [PipelineParameters].
 */
public class ParametersDirectory(
    public val path: Path
) {
    /**
     * Creates the file storing the parameters for the pipeline for the given source set.
     *
     * @return the path to the created file.
     */
    public fun write(sourceSet: SourceSetName, parameters: PipelineParameters): File {
        val content = parameters.toJson()
        val file = file(sourceSet)
        ensureExistingDirectory(path)
        file.writeText(content)
        return file
    }

    /**
     * Obtains the file for passing parameters for compilation of the specified source set.
     */
    public fun file(sourceSet: SourceSetName): File {
        val fileName = "${sourceSet.value}.${DEFAULT_FORMAT.extensions.first()}"
        return path.resolve(fileName).toFile()
    }

    /**
     * Obtains the file for passing parameters for compilation of
     * the specified source set in the given [format].
     */
    public fun file(sourceSet: SourceSetName, format: Format<*>): File {
        val fileName = "${sourceSet.value}.${format.extension}"
        return path.resolve(fileName).toFile()
    }

    private companion object {
        val DEFAULT_FORMAT = Format.ProtoJson
    }
}
