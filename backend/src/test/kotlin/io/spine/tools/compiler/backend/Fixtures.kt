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

import com.google.protobuf.compiler.PluginProtos.CodeGeneratorRequest
import io.spine.tools.compiler.protobuf.ProtoFileList
import io.spine.tools.compiler.test.DoctorProto
import io.spine.tools.compiler.type.TypeSystem
import io.spine.tools.prototap.CompiledProtosFile
import java.io.File
import java.net.URLClassLoader

/**
 * Creates a type system using the list of compiled proto files from the `test-env` module.
 */
internal fun createTypeSystem(request: CodeGeneratorRequest): TypeSystem {
    val testEnvJar = DoctorProto::class.java.protectionDomain.codeSource.location
    // Create the class loader without the parent because the parent is checked first.
    // We only interested in that particular JAR.
    val urlClassLoader = URLClassLoader(arrayOf(testEnvJar), null)
    val protoFiles = CompiledProtosFile(urlClassLoader)
        .listFiles { File(it) }
    val typeSystem = request.toTypeSystem(
        ProtoFileList(protoFiles)
    )
    return typeSystem
}
