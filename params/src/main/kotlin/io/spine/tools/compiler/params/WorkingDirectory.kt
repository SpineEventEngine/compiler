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

import io.spine.tools.compiler.params.Directories.PARAMETERS_SUBDIR
import io.spine.tools.compiler.params.Directories.REQUESTS_SUBDIR
import io.spine.tools.compiler.params.Directories.SETTINGS_SUBDIR
import io.spine.tools.compiler.settings.SettingsDirectory
import io.spine.tools.compiler.util.ensureExistingDirectory
import java.nio.file.Path

/**
 * A directory that stores files passed to the Compiler command-line application.
 *
 * @param path The path to the existing directory.
 */
public class WorkingDirectory(
    public val path: Path
) {
    init {
        ensureExistingDirectory(path)
    }

    /**
     * The directory managing files with [PipelineParameters].
     */
    public val parametersDirectory: ParametersDirectory by lazy {
        val dir = path.resolve(PARAMETERS_SUBDIR)
        ParametersDirectory(dir)
    }

    /**
     * The directory managing files with plugin settings.
     */
    public val settingsDirectory: SettingsDirectory by lazy {
        val dir = path.resolve(SETTINGS_SUBDIR)
        SettingsDirectory(dir)
    }

    /**
     * The directory managing `CodeGeneratorRequest` files.
     */
    public val requestDirectory: RequestDirectory by lazy {
        val dir = path.resolve(REQUESTS_SUBDIR)
        RequestDirectory(dir)
    }
}
