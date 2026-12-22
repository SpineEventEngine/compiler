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

import com.google.protobuf.AnyProto
import com.google.protobuf.ApiProto
import com.google.protobuf.DescriptorProtos
import com.google.protobuf.DescriptorProtos.FileDescriptorProto
import com.google.protobuf.DurationProto
import com.google.protobuf.EmptyProto
import com.google.protobuf.FieldMaskProto
import com.google.protobuf.SourceContextProto
import com.google.protobuf.StructProto
import com.google.protobuf.TimestampProto
import com.google.protobuf.TypeProto
import com.google.protobuf.WrappersProto
import io.spine.option.OptionsProto
import io.spine.time.validation.TimeOptionsProto

/**
 * Obtains the list of file descriptors for the Google Protobuf library.
 *
 * The function is meant to be used for building
 * [CodeGeneratorRequest][com.google.protobuf.compiler.PluginProtos.CodeGeneratorRequest]
 * messages for tests:
 * ```kotlin
 * val request = codeGeneratorRequest {
 *   protoFile.addAll(
 *      myCustomProtos
 *      spineOptionProtos() +
 *      googleProtobufProtos() +
 *   )
 * }
 * ```
 * @see spineOptionProtos
 */
public fun googleProtobufProtos(): List<FileDescriptorProto> = listOf(
    AnyProto.getDescriptor(),
    ApiProto.getDescriptor(),
    DescriptorProtos.getDescriptor(),
    DurationProto.getDescriptor(),
    EmptyProto.getDescriptor(),
    FieldMaskProto.getDescriptor(),
    SourceContextProto.getDescriptor(),
    StructProto.getDescriptor(),
    TimestampProto.getDescriptor(),
    TypeProto.getDescriptor(),
    WrappersProto.getDescriptor(),
).map { it.toProto() }

/**
 * Obtains the list of file descriptors for files declaring custom options
 * introduced by Spine SDK.
 *
 * The function is meant to be used for building
 * [CodeGeneratorRequest][com.google.protobuf.compiler.PluginProtos.CodeGeneratorRequest]
 * messages for tests:
 * ```kotlin
 * val request = codeGeneratorRequest {
 *   protoFile.addAll(
 *      myCustomProtos +
 *      spineOptionProtos() +
 *      googleProtobufProtos()
 *   )
 * }
 * ```
 * @see googleProtobufProtos
 */
public fun spineOptionProtos(): List<FileDescriptorProto> = listOf(
    OptionsProto.getDescriptor(),
    TimeOptionsProto.getDescriptor()
).map { it.toProto() }
