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

package io.spine.tools.compiler.ast

/**
 * Obtains a collection of message types from this source file paired with the file header.
 */
public fun ProtobufSourceFile.messages(): Collection<MessageInFile> =
    typeMap.values.map {
        messageInFile {
            message = it
            fileHeader = header
        }
    }

/**
 * Finds a message type declared in this Protobuf file.
 *
 * @param simpleName The simple name of the type.
 * @param nestedNames If the type with [simpleName] is nested, the list types enclosing it,
 *  starting from the outermost.
 * @return The message type or `null`, if there is no such declaration.
 * @see TypeName.getNestingTypeNameList
 */
public fun ProtobufSourceFile.findMessage(
    simpleName: String,
    vararg nestedNames: String
): MessageType? =
    typeMap.values.find {
        val simpleNamesMatch = (it.name.simpleName == simpleName)
        if (nestedNames.isEmpty()) {
            it.isTopLevel && simpleNamesMatch
        } else {
            simpleNamesMatch && it.name.nestingTypeNameList.toList() == nestedNames.toList()
        }
    }

/**
 * Obtains a collection of enum types from this source file paired with the file header.
 */
public fun ProtobufSourceFile.enums(): Collection<EnumInFile> =
    enumTypeMap.values.map {
        enumInFile {
            enum = it
            fileHeader = header
        }
    }

/**
 * Obtains a collection of service declarations from this source file paired with the file header.
 */
public fun ProtobufSourceFile.services(): Collection<ServiceInFile> =
    serviceMap.values.map {
        serviceInFile {
            service = it
            fileHeader = header
        }
    }
