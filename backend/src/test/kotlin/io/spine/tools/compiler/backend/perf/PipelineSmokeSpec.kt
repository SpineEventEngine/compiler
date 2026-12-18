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

package io.spine.tools.compiler.backend.perf

import com.google.protobuf.compiler.codeGeneratorRequest
import io.spine.string.simply
import io.spine.testing.compiler.RenderingTestbed
import io.spine.testing.compiler.pipelineParams
import io.spine.testing.compiler.withRequestFile
import io.spine.testing.compiler.withRoots
import io.spine.tools.compiler.ast.toAbsoluteFile
import io.spine.tools.compiler.backend.Pipeline
import io.spine.tools.compiler.backend.createTypeSystem
import io.spine.tools.compiler.test.DoctorProto
import io.spine.tools.compiler.test.Journey
import io.spine.tools.compiler.test.TestPlugin
import io.spine.tools.compiler.test.UnderscorePrefixRenderer
import java.nio.file.Path
import java.util.concurrent.TimeUnit.SECONDS
import kotlin.io.path.createDirectories
import kotlin.io.path.writeBytes
import kotlin.io.path.writeText
import kotlin.time.measureTime
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Timeout
import org.junit.jupiter.api.Timeout.ThreadMode.SEPARATE_THREAD
import org.junit.jupiter.api.io.TempDir

/**
 * A performance smoke signal for the compiler engine.
 *
 * The engine builds a full event-sourced `Code Generation` context
 * ([CodegenContext][io.spine.tools.compiler.context.CodegenContext]) on every
 * [Pipeline] run, so a regression in that bootstrap or in the rendering path
 * inflates the compilation time of every downstream build. This test times a
 * single cold pipeline run over the `test-env` fixtures and logs the elapsed time
 * as a signal.
 *
 * This is **not** a performance gate or budget. The run is bounded by a preemptive
 * [Timeout] on a separate thread: a deadlock or pathological slowdown aborts the
 * test at the ceiling instead of hanging until the CI job times out. The ceiling is
 * deliberately generous — a single small pipeline run takes a few seconds at most on
 * a CI runner — so it never trips on normal performance variance.
 *
 * The test is tagged [`performance`][Tag] so it is excluded from the regular `test`
 * task and runs only via the `:backend:performanceTest` task wired into the
 * `Engine performance smoke test` workflow.
 */
@Tag("performance")
@DisplayName("`Pipeline` performance smoke test should")
internal class PipelineSmokeSpec {

    @Test
    @Timeout(value = 60, unit = SECONDS, threadMode = SEPARATE_THREAD)
    fun `finish a pipeline run within the hang ceiling`(@TempDir sandbox: Path) {
        val srcRoot = sandbox.resolve("src").createDirectories()
        val targetRoot = sandbox.resolve("target").createDirectories()
        val codegenRequestFile = sandbox.resolve("code-gen-request.bin")

        // The correctness of the rendered code is irrelevant here; we only need the
        // render path to execute over a real source file.
        srcRoot.resolve("SourceCode.java").writeText("${simply<Journey>()} worth taking")

        val descriptor = DoctorProto.getDescriptor()
        val request = codeGeneratorRequest {
            protoFile += descriptor.toProto()
            fileToGenerate += descriptor.name
        }
        codegenRequestFile.writeBytes(request.toByteArray())

        val typeSystem = createTypeSystem(request)
        val params = pipelineParams {
            addAllCompiledProto(typeSystem.compiledProtoFiles.files.map { it.toAbsoluteFile() })
            withRequestFile(codegenRequestFile)
            withRoots(srcRoot, targetRoot)
        }
        val renderer = UnderscorePrefixRenderer()

        val elapsed = measureTime {
            Pipeline(
                params = params,
                additionalPlugins = listOf(TestPlugin(), RenderingTestbed(renderer)),
            )()
        }

        // The signal: surfaced in the build log via `testLogging.showStandardStreams`.
        // A deadlock or hang is caught preemptively by `@Timeout` (which abandons the
        // run on a separate thread), not by a post-hoc assertion that a hung run would
        // never reach.
        println("[perf] engine pipeline run over `doctor.proto`: $elapsed")
    }
}
