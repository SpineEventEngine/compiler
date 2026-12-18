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

import com.google.protobuf.Descriptors.FileDescriptor
import com.google.protobuf.Descriptors.GenericDescriptor
import io.spine.tools.compiler.backend.DescriptorFilter

/**
 * Creates a predicate accepting only the given [descriptor] of
 * a Protobuf declaration and the descriptor of the file in
 * which the declaration was made, so that a [Pipeline][io.spine.tools.compiler.backend.Pipeline]
 * can get down to the [descriptor] of interest.
 *
 * If the given [descriptor] is [FileDescriptor], the predicate accepts
 * the file itself, all the declarations made in this file.
 */
public fun acceptingOnly(descriptor: GenericDescriptor): DescriptorFilter =
    if (descriptor is FileDescriptor) {
        /* The descriptor tested by the predicate */ d ->
        if (d is FileDescriptor) {
            descriptor.fullName == d.fullName
        } else {
            descriptor.fullName == d.file.fullName
        }
    } else { /* `descriptor` of interest is a message, an enum, or a service. */
        /* The descriptor tested by the predicate */ d ->
        if (d is FileDescriptor) {
            descriptor.file.fullName == d.fullName
        } else {
            descriptor.fullName == d.fullName
        }
    }

/**
 * Creates a predicate that accepts descriptors that are not present in the given list.
 */
public fun excluding(excludedDescriptors: List<GenericDescriptor>): DescriptorFilter = {
    excludedDescriptors.find { d -> d.fullName == it.fullName } == null
}
