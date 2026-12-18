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

package io.spine.tools.compiler.cli.app

import com.github.ajalt.clikt.completion.CompletionCandidates
import com.github.ajalt.clikt.core.CliktCommand
import com.github.ajalt.clikt.core.Context
import com.github.ajalt.clikt.core.UsageError
import com.github.ajalt.clikt.core.main
import com.github.ajalt.clikt.parameters.options.flag
import com.github.ajalt.clikt.parameters.options.option
import com.github.ajalt.clikt.parameters.options.required
import com.github.ajalt.clikt.parameters.types.file
import io.spine.tools.compiler.backend.Pipeline
import io.spine.tools.compiler.params.DebugLoggingParam
import io.spine.tools.compiler.params.InfoLoggingParam
import io.spine.tools.compiler.params.Parameter
import io.spine.tools.compiler.params.ParametersFileParam
import io.spine.format.parse
import io.spine.logging.Level
import io.spine.logging.WithLogging
import io.spine.logging.context.LogLevelMap
import io.spine.logging.context.ScopedLoggingContext
import io.spine.string.Separator
import io.spine.string.qualifiedClassName
import io.spine.tools.version.Version
import io.spine.tools.compiler.params.PipelineParameters
import java.io.File
import kotlin.system.exitProcess

/**
 * Launches the CLI application.
 *
 * When the application is done, exits the process with the code `0`.
 * If an unhandled error occurs, exits the process with the code `-1`.
 */
@Suppress(
    "TooGenericExceptionCaught", // We do want the most generic type thrown.
    "PrintStackTrace"
)
public fun main(args: Array<String>) {
    try {
        val version = readVersion()
        val run = Run(version)
        run.main(args)
        exitProcess(0)
    } catch (e: Throwable) {
        System.err.run {
            println("`${e.qualifiedClassName}` caught in Spine Compiler `main()`:")
            println("Message: ${e.message}")
            println("Stacktrace:")
            println("```")
            e.printStackTrace(this)
            println("```")
        }
        exitProcess(-1)
    }
}

private fun readVersion(): String = Version.fromManifestOf(Run::class.java).value

/**
 * The main CLI command that performs the Compiler code generation tasks.
 */
@Suppress("TooManyFunctions") // It is OK for the `main` entry point.
internal class Run(private val version: String) : CliktCommand(name = "spine"), WithLogging {

    override fun help(context: Context): String =
        "The Spine Compiler helps build better multi-platform code generation." +
            Separator.nl() +
            "Version $version."

    override fun helpEpilog(context: Context): String =
        "https://github.com/SpineEventEngine/compiler/"

    override val printHelpOnEmptyArgs: Boolean = true

    private fun Parameter.toOption(cc: CompletionCandidates? = null) = option(
        name, shortName,
        help = help,
        completionCandidates = cc
    )

    private val paramsFile: File by ParametersFileParam.toOption().file(
        mustExist = true,
        canBeDir = false,
        canBeSymlink = false,
        mustBeReadable = true
    ).required()

    private val debug: Boolean by DebugLoggingParam.toOption().flag(default = false)

    private val info: Boolean by InfoLoggingParam.toOption().flag(default = false)

    private val loggingLevel: Level by lazy {
        checkUsage(!(debug && info)) {
            "Debug and info logging levels cannot be enabled at the same time."
        }
        when {
            debug -> Level.DEBUG
            info -> Level.INFO
            else -> Level.WARNING
        }
    }

    override fun run() {
        if (loggingLevel == Level.WARNING) {
            doRun()
        } else {
            val logLevelMap = LogLevelMap.create(mapOf(), loggingLevel)
            val context = ScopedLoggingContext.getInstance()
                .newContext()
                .withLogLevelMap(logLevelMap)
            context.call {
                doRun()
            }
        }
    }

    private fun doRun() {
        val params = parse<PipelineParameters>(paramsFile)
        val pipeline = Pipeline(params = params)
        pipeline()
    }
}

/**
 * Throws an [UsageError] with the result of calling [lazyMessage] if the [condition] isn't met.
 */
private inline fun checkUsage(condition: Boolean, lazyMessage: () -> Any) {
    if (condition.not()) {
        val message = lazyMessage()
        throw UsageError(message.toString())
    }
}
