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

@file:JvmName("Plugin")

package io.spine.tools.compiler.protoc

import com.google.protobuf.compiler.PluginProtos.CodeGeneratorRequest
import com.google.protobuf.compiler.PluginProtos.CodeGeneratorResponse
import io.spine.tools.proto.code.CodeGeneratorRequestWriter

/**
 * Stores the received `CodeGeneratorRequest` message to the file the name of which is passed as
 * the value of the [parameter][CodeGeneratorRequest.getParameter] property of the request.
 *
 * The name of the file is [Base64][java.util.Base64] encoded.
 *
 * The function returns an empty [CodeGeneratorRequest] written to [System.out]
 * according to the `protoc` plugin
 * [protocol](https://protobuf.dev/reference/cpp/api-docs/google.protobuf.compiler.plugin.pb/).
 *
 * @see CodeGeneratorRequestWriter
 */
public fun main() {
    val writer = CodeGeneratorRequestWriter(System.`in`)
    writer.writeBinary()
    writer.writeJson()
    val emptyResponse = CodeGeneratorResponse.getDefaultInstance()
    emptyResponse.writeTo(System.out)
}
