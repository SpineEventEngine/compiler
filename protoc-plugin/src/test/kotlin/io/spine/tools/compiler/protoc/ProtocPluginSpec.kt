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

package io.spine.tools.compiler.protoc

import com.google.protobuf.TimestampProto
import com.google.protobuf.compiler.PluginProtos.CodeGeneratorRequest
import com.google.protobuf.compiler.codeGeneratorRequest
import com.google.protobuf.compiler.version
import io.kotest.matchers.shouldBe
import io.spine.io.replaceExtension
import io.spine.type.fromJson
import java.io.ByteArrayInputStream
import java.io.File
import java.util.*
import kotlin.io.path.exists
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

@DisplayName("Protobuf compiler plugin should")
class ProtocPluginSpec {

    private lateinit var requestFile: File

    private val requestFileEncoded: String
        get() {
            val path = requestFile.absolutePath
            val pathBytes = path.encodeToByteArray()
            return Base64.getEncoder().encodeToString(pathBytes)
        }

    @BeforeEach
    fun prepareFile(@TempDir dir: File) {
        requestFile = dir.resolve("request.bin")
    }

    @Test
    fun `write code generation request into the given file`() {
        checkWritesRequestToFile()
    }

    @Test
    fun `overwrite existing file`() {
        requestFile.writeText("""
               This is a placeholder designed to be longer than
               the code generation request.
        """.trimIndent().repeat(100))

        checkWritesRequestToFile()
    }

    @Test
    fun `write request in JSON format`() {
        createRequestAndLaunchMain()
        val requestInJson = requestFile.toPath().replaceExtension("pb.json")

        requestInJson.exists() shouldBe true

        val json = requestInJson.toFile().readText()
        val requestFromJson = CodeGeneratorRequest::class.java.fromJson(json)
        val requestFromBinary = CodeGeneratorRequest.parseFrom(requestFile.readBytes())

        requestFromJson shouldBe requestFromBinary
    }

    private fun checkWritesRequestToFile() {
        val request = createRequestAndLaunchMain()
        val read = requestFile.readBytes()
        val restoredRequest = CodeGeneratorRequest.parseFrom(read)
        restoredRequest shouldBe request
    }

    private fun createRequestAndLaunchMain(): CodeGeneratorRequest {
        val request = constructRequest()
        launchMain(request)
        return request
    }

    private fun constructRequest(): CodeGeneratorRequest = codeGeneratorRequest {
        protoFile += TimestampProto.getDescriptor().toProto()
        fileToGenerate += "google/protobuf/timestamp.proto"
        compilerVersion = version {
            major = 42
            minor = 314
            patch = 271
        }
        parameter = requestFileEncoded
    }

    private fun launchMain(request: CodeGeneratorRequest) {
        val requestStream = ByteArrayInputStream(request.toByteArray())
        val saveStdIn = System.`in`
        try {
            System.setIn(requestStream)
            main()
        } finally {
            System.setIn(saveStdIn)
        }
    }
}
