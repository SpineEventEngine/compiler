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

package io.spine.tools.compiler.backend

import com.google.protobuf.Descriptors.Descriptor
import com.google.protobuf.Descriptors.EnumDescriptor
import com.google.protobuf.Descriptors.ServiceDescriptor
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.spine.tools.compiler.params.RequestDirectory
import io.spine.testing.compiler.PipelineSetup
import io.spine.testing.compiler.pipelineParams
import io.spine.testing.compiler.recorder.RecordingPlugin
import io.spine.testing.compiler.recorder.enumTypeNames
import io.spine.testing.compiler.recorder.messageTypeNames
import io.spine.testing.compiler.recorder.serviceNames
import io.spine.testing.compiler.withRequestFile
import io.spine.tools.code.SourceSetName
import java.nio.file.Path
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

@DisplayName("Filtering of a `Pipeline` should filter")
internal class PipelineFilteringSpec {

    private lateinit var recorder: RecordingPlugin

    @BeforeEach
    fun createRecorder() {
        recorder = RecordingPlugin()
    }

    /**
     * Creates a pipeline with the [recorder] plugin and the given [filter].
     */
    private fun createPipeline(
        requestsDir: Path,
        output: Path,
        filter: DescriptorFilter
    ): Pipeline {
        val requestFile = RequestDirectory(requestsDir).file(SourceSetName("testFixtures"))
        val params = pipelineParams { withRequestFile(requestFile) }
        val setup = PipelineSetup.byResources(
            params = params,
            plugins = listOf(recorder),
            outputRoot = output,
            descriptorFilter = filter
        ) { _ -> }
        val pipeline = setup.createPipeline()
        return pipeline
    }

    /**
     * Obtains a fully qualified name of a Protobuf declaration in `pipeline_filtering_spec.proto`.
     */
    private fun qualifiedNameOf(simpleName: String): String =
        "spine.compiler.backend.given.$simpleName"

    @Test
    fun `message types`(@TempDir requestsDir: Path, @TempDir output: Path) {
        val acceptedTypeName = "Message2"

        val filter: DescriptorFilter = {
            if (it is Descriptor) {
                it.name == acceptedTypeName
            } else {
                true
            }
        }

        val pipeline = createPipeline(requestsDir, output, filter)
        pipeline {
            it.messageTypeNames().let { list ->
                list shouldContain qualifiedNameOf(acceptedTypeName)
                list shouldNotContain qualifiedNameOf("Message1")
                list shouldNotContain qualifiedNameOf("Message3")
            }
        }
    }

    @Test
    fun `enum types`(@TempDir output: Path, @TempDir settings: Path) {
        val acceptedTypeName = "EnumType2"

        val filter: DescriptorFilter = {
            if (it is EnumDescriptor) {
                it.name == acceptedTypeName
            } else {
                true
            }
        }

        val pipeline = createPipeline(settings, output, filter)
        pipeline {
            it.enumTypeNames().let { list ->
                list shouldContain qualifiedNameOf(acceptedTypeName)
                list shouldNotContain qualifiedNameOf("EnumType1")
                list shouldNotContain qualifiedNameOf("EnumType3")
            }
        }
    }

    @Test
    fun services(@TempDir output: Path, @TempDir settings: Path) {
        val acceptedServiceName = "Service2"

        val filter: DescriptorFilter = {
            if (it is ServiceDescriptor) {
                it.name == acceptedServiceName
            } else {
                true
            }
        }

        val pipeline = createPipeline(settings, output, filter)
        pipeline {
            it.serviceNames().let { list ->
                list shouldContain qualifiedNameOf(acceptedServiceName)
                list shouldNotContain qualifiedNameOf("Service1")
                list shouldNotContain qualifiedNameOf("Service3")
            }
        }
    }
}
