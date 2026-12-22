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

package io.spine.testing.compiler

import com.google.protobuf.Descriptors.Descriptor
import io.spine.tools.compiler.Compilation
import io.spine.tools.compiler.params.WorkingDirectory
import io.spine.tools.compiler.plugin.Plugin
import io.spine.tools.compiler.settings.SettingsDirectory
import io.spine.tools.code.SourceSetName
import java.nio.file.Path
import org.junit.jupiter.api.io.TempDir

/**
 * An abstract base for classes that test compilation errors.
 *
 * Note that there is no `assertCompilationPasses()` counterpart in this class
 * because we avoid creation of [PipelineSetup] for positive assertions.
 * Initialization and running of a pipeline is time-consuming. We do it here
 * for each assertion just because the Compiler is expected to fail anyway.
 *
 * For tests, where compilation is expected to pass, a single run of a pipeline
 * should be used for all sources. Positive tests usually have way more assertions.
 *
 * Another alternative is to create a standalone module just for tests, where all
 * messages-under-test are compiled at once by `launchTestSpineCompiler` task without
 * a pipeline at all. Though, assertion of the generated source code is impossible
 * with this approach.
 */
public abstract class AbstractCompilationErrorTest {

    /**
     * A directory to be used by the compilation process.
     */
    @TempDir
    protected lateinit var workingDir: Path

    /**
     * The name of a source set under which the tested Proto declarations reside.
     *
     * By default, it is `testFixtures`.
     */
    protected open val protoSources: SourceSetName = SourceSetName("testFixtures")

    /**
     * List of Compiler plugins to use in the compilation.
     */
    protected abstract fun plugins(): List<Plugin>

    /**
     * Writes plugin settings before the pipeline is created.
     *
     * The default implementation of this method does nothing.
     */
    protected open fun writeSettings(settings: SettingsDirectory) {
        // No settings by default.
    }

    /**
     * Asserts that the messages represented by the given [descriptor]
     * fail the compilation process.
     */
    public fun assertCompilationFails(descriptor: Descriptor): Compilation.Error {
        val setup = createSetup(descriptor)
        val pipeline = setup.createPipeline()
        // `assertCompilationError` redirects console output so that we don't
        // print errors during the build. Here we only need the thrown error.
        val (error, _) = assertCompilationError {
            pipeline()
        }
        return error
    }

    private fun createSetup(descriptor: Descriptor): PipelineSetup {
        val wd = WorkingDirectory(workingDir)
        val outputDir = workingDir.resolve("output")
            .also { it.toFile().mkdirs() }
        val params = pipelineParams {
            withRequestFile(wd.requestDirectory.file(protoSources))
            withSettingsDir(wd.settingsDirectory.path)
        }
        return PipelineSetup.Companion.byResources(
            params,
            plugins(),
            outputDir,
            acceptingOnly(descriptor),
            ::writeSettings
        )
    }
}
