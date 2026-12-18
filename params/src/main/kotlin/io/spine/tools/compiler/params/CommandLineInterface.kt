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

@file:Suppress("MaxLineLength")

package io.spine.tools.compiler.params

/**
 * The command-line parameter for specifying the name of the file that stores an instance of
 * [PipelineParameters] in [ProtoJson][io.spine.format.Format.ProtoJson] format.
 */
public object ParametersFileParam : Parameter(
    name = "--params",
    shortName = "-P",
    help = """
        The path to the file with the serialized instance of `PipelineParameters` to
        be passed to the pipeline. The file must be in `pb.json` format.
    """.trimIndent()
)

/**
 * The command-line parameter that turns the `INFO` logging level on.
 */
public object InfoLoggingParam : Parameter(
    name = "--info",
    shortName = "-I",
    help = """
        Set log level to `INFO`.
    """
)

/**
 * The command-line parameter that turns the `DEBUG` logging level on.
 */
public object DebugLoggingParam : Parameter(
    name = "--debug",
    shortName = "-D",
    help = """
        Set log level to `DEBUG`.
    """
)
