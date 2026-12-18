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

package io.spine.tools.compiler.context

import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.string.shouldEndWith
import io.spine.format.Format
import io.spine.testing.compiler.PipelineSetup
import io.spine.testing.compiler.RenderingTestbed
import io.spine.testing.compiler.pipelineParams
import io.spine.testing.compiler.withRequestFile
import io.spine.tools.code.Java
import io.spine.tools.code.SourceSetName
import io.spine.tools.compiler.ast.EnumInFile
import io.spine.tools.compiler.ast.MessageInFile
import io.spine.tools.compiler.ast.ProtoFileHeader
import io.spine.tools.compiler.ast.ServiceInFile
import io.spine.tools.compiler.given.members.Person
import io.spine.tools.compiler.params.WorkingDirectory
import io.spine.tools.compiler.protobuf.toMessageType
import io.spine.tools.compiler.render.Renderer
import io.spine.tools.compiler.render.SourceFileSet
import java.nio.file.Path
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

@DisplayName("`Member` should")
internal class MemberSpec {

    companion object {

        /**
         * This is the subject of testing.
         *
         * This renderer invokes the extension functions under the test in
         * its [ProbeRenderer.render] method.
         */
        val probe = ProbeRenderer()

        /**
         * Creates and runs a pipeline with [ProbeRenderer].
         *
         * The Java language is used in the pipeline for simplicity of the setup
         * assisted by the ProtoTap Gradle plugin.
         *
         * No Java codegen features are checked by this test suite.
         */
        @BeforeAll
        @JvmStatic
        fun setup(@TempDir workingDir: Path) {
            val requestFile = WorkingDirectory(workingDir).parametersDirectory
                .file(SourceSetName("testFixtures"), Format.ProtoBinary)
            val params = pipelineParams { withRequestFile(requestFile) }
            val outputDir = workingDir.resolve("output")
            val setup = PipelineSetup.byResources(
                language = Java,
                params = params,
                plugins = listOf(RenderingTestbed(probe)),
                outputRoot = outputDir
            ) {}

            val pipeline = setup.createPipeline()
            pipeline()
        }
    }

    /**
     * Tests under this class inspect sets collected by [ProbeRenderer]
     * when its [ProbeRenderer.render] function is called.
     */
    @Nested inner class
    `provide extensions for` {

        @Test
        fun `obtaining message types`() {
            val messageTypes = probe.messageTypes

            messageTypes.find("Person").let {
                it shouldNotBe null
                it!!.filePath shouldEndWith "common.proto"
            }

            messageTypes.find("Vote").let {
                it shouldNotBe null
                it!!.filePath shouldEndWith "election.proto"
            }
        }

        @Test
        fun `obtaining enum types`() {
            val enumTypes = probe.enumTypes

            enumTypes.find("Status").let {
                it shouldNotBe null
                it!!.filePath shouldEndWith "common.proto"
            }

            enumTypes.find("Choice").let {
                it shouldNotBe null
                it!!.filePath shouldEndWith "election.proto"
            }
        }

        @Test
        fun `obtaining services`() {
            val services = probe.services

            services.find("Moderation").let {
                it shouldNotBe null
                it!!.filePath shouldEndWith "common.proto"
            }

            services.find("Voting").let {
                it shouldNotBe null
                it!!.filePath shouldEndWith "election.proto"
            }
        }
    }

    @Nested inner class
    `find a header via` {

        @Test
        fun `relative path`() {
            probe.headerViaRelativePath shouldNotBe null
        }

        @Test
        fun `absolute path`() {
            probe.headerViaAbsolutePath shouldNotBe null
        }
    }
}

/**
 * A diagnostic probe that performs queries as a [Member] of the code generation process,
 * but does not render anything.
 */
class ProbeRenderer : Renderer<Java>(Java) {

    lateinit var messageTypes: Set<MessageInFile>
    lateinit var enumTypes: Set<EnumInFile>
    lateinit var services: Set<ServiceInFile>

    var headerViaRelativePath: ProtoFileHeader? = null
    var headerViaAbsolutePath: ProtoFileHeader? = null

    override fun render(sources: SourceFileSet) {
        messageTypes = findMessageTypes()
        enumTypes = findEnumTypes()
        services = findServices()

        val relativeFile = Person.getDescriptor().toMessageType().file
        headerViaRelativePath = findHeader(relativeFile)

        val personMessage = messageTypes.find("Person")!!.message
        val absoluteFile = personMessage.file
        headerViaAbsolutePath = findHeader(absoluteFile)
    }
}

private fun Iterable<MessageInFile>.find(simpleName: String): MessageInFile? =
    firstOrNull { it.message.name.simpleName == simpleName }

private val MessageInFile.filePath: String
    get() = fileHeader.file.path

private fun Iterable<EnumInFile>.find(simpleName: String): EnumInFile? =
    firstOrNull { it.enum.name.simpleName == simpleName }

private val EnumInFile.filePath: String
    get() = fileHeader.file.path

private fun Iterable<ServiceInFile>.find(simpleName: String): ServiceInFile? =
    firstOrNull { it.service.name.simpleName == simpleName }

private val ServiceInFile.filePath: String
    get() = fileHeader.file.path
