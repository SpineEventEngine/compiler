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

import com.google.protobuf.Descriptors.GenericDescriptor

/**
 * The predicate to accept the descriptors of interest.
 *
 * Filtering descriptors is a test feature that allows accepting only a portion of
 * stub types when running code generation tests.
 *
 * The filtering is applied only to top-level declarations.
 * The filtering is not applied to nested message or enum types to preserve the integrity.
 *
 * ## API note
 *
 * Even though the input type of the predicate is [GenericDescriptor], which is a supertype of
 * all the descriptor classes in Protobuf, filtering is supported only for the following types:
 *  * [FileDescriptor][com.google.protobuf.Descriptors.FileDescriptor]
 *  * [Descriptor][com.google.protobuf.Descriptors.Descriptor]
 *  * [EnumDescriptor][com.google.protobuf.Descriptors.EnumDescriptor]
 *  * [ServiceDescriptor][com.google.protobuf.Descriptors.ServiceDescriptor]
 *
 * Since it is not possible to group the above classes in a type-safe manner, we have to
 * use the common supertype.
 */
public typealias DescriptorFilter = (GenericDescriptor) -> Boolean
