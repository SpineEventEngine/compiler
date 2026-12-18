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

package io.spine.tools.compiler.backend.event

import com.google.protobuf.Descriptors.GenericDescriptor
import io.spine.base.EventMessage
import io.spine.tools.compiler.ast.ProtoFileHeader

/**
 * An abstract base for classes that produce events for a Protobuf declaration such as
 * a message, an enum, or a service.
 *
 * This class and its descendants implement
 * [two contexts receivers](https://github.com/Kotlin/KEEP/blob/master/proposals/context-receivers.md)
 * when producing events for a Protobuf declaration.
 * The first context is the instance of a class derived from [DeclarationEvents].
 * The second context is an instance of `SequenceScope<EventMessage>` that produces the events.
 *
 * This arrangement is needed to be able to reference the [header] of the declaring file.
 *
 * The abstract [produceEvents] function must be implemented by the descending classes
 * producing the events for the given descriptor.
 *
 * @param T The type of the Protobuf declaration.
 * @param header The header of the declaring proto file.
 */
internal abstract class DeclarationEvents<T : GenericDescriptor>(
    protected val header: ProtoFileHeader,
) {

    /**
     * Produces events for the given descriptor.
     */
    abstract suspend fun SequenceScope<EventMessage>.produceEvents(desc: T)
}
