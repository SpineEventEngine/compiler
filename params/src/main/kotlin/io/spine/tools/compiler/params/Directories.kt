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

/**
 * Constants for directory names used by the Compiler.
 */
public object Directories {

    /**
     * The name of the Compiler working directory that is conventionally
     * placed under the `build/spine` directory.
     */
    public const val COMPILER_WORKING_DIR: String = "compiler"

    /**
     * The name of the subdirectory under [COMPILER_WORKING_DIR] for storing
     * files passed as parameters to pipelines.
     */
    public const val PARAMETERS_SUBDIR: String = "parameters"

    /**
     * The name of the subdirectory under [COMPILER_WORKING_DIR] where
     * the Compiler settings files are stored.
     */
    public const val SETTINGS_SUBDIR: String = "settings"

    /**
     * The name of the subdirectory under [COMPILER_WORKING_DIR] where
     * [code generation requests files][CodeGeneratorRequestFile] are stored.
     */
    public const val REQUESTS_SUBDIR: String = "requests"
}
