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

import com.google.protobuf.Descriptors.EnumDescriptor
import com.google.protobuf.Descriptors.EnumValueDescriptor
import io.spine.base.EventMessage
import io.spine.tools.compiler.ast.ProtoFileHeader
import io.spine.tools.compiler.ast.constantName
import io.spine.tools.compiler.ast.event.enumConstantEntered
import io.spine.tools.compiler.ast.event.enumConstantExited
import io.spine.tools.compiler.ast.event.enumConstantOptionDiscovered
import io.spine.tools.compiler.ast.event.enumDiscovered
import io.spine.tools.compiler.ast.event.enumEntered
import io.spine.tools.compiler.ast.event.enumExited
import io.spine.tools.compiler.ast.event.enumOptionDiscovered
import io.spine.tools.compiler.ast.produceOptionEvents
import io.spine.tools.compiler.ast.withAbsoluteFile
import io.spine.tools.compiler.protobuf.buildConstant
import io.spine.tools.compiler.protobuf.name
import io.spine.tools.compiler.protobuf.toEnumType

/**
 * Produces events for an enum.
 */
internal class EnumEvents(header: ProtoFileHeader) : DeclarationEvents<EnumDescriptor>(header) {

    /**
     * Yields events for the given enum type.
     *
     * Opens with an [EnumEntered][io.spine.tools.compiler.ast.event.EnumEntered] event.
     * Then the events regarding the type metadata go.
     * Then go the events regarding the enum constants.
     * At last, closes with an [EnumExited][io.spine.tools.compiler.ast.event.EnumExited] event.
     */
    override suspend fun SequenceScope<EventMessage>.produceEvents(desc: EnumDescriptor) {
        val path = header.file
        val enumType = desc.toEnumType().withAbsoluteFile(path)
        val typeName = desc.name()
        yield(
            enumDiscovered {
                file = path
                type = enumType
            }
        )
        yield(
            enumEntered {
                file = path
                type = typeName
            }
        )
        produceOptionEvents(desc.options, desc) {
            enumOptionDiscovered {
                file = path
                subject = enumType
                option = it
            }
        }
        desc.values.forEach {
            produceConstantEvents(it)
        }
        yield(
            enumExited {
                file = path
                this.type = typeName
            }
        )
    }

    /**
     * Yields compiler events for the given enum constant.
     *
     * Opens with an [EnumConstantEntered][io.spine.tools.compiler.ast.event.EnumConstantEntered] event.
     * Then go the events regarding the constant options.
     * At last, closes with an
     * [EnumConstantExited][io.spine.tools.compiler.ast.event.EnumConstantExited] event.
     */
    private suspend fun SequenceScope<EventMessage>.produceConstantEvents(
        desc: EnumValueDescriptor
    ) {
        val typeName = desc.type.name()
        val name = constantName {
            value = desc.name
        }
        val theConstant = buildConstant(desc, typeName)
        val path = header.file
        yield(
            enumConstantEntered {
                file = path
                type = typeName
                constant = theConstant
            }
        )
        produceOptionEvents(desc.options, desc) {
            enumConstantOptionDiscovered {
                file = path
                subject = theConstant
                option = it
            }
        }
        yield(
            enumConstantExited {
                file = path
                type = typeName
                constant = name
            }
        )
    }
}
