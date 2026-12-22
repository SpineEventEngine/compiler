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

import io.spine.tools.compiler.type.TypeSystem

/**
 * Contains information about [MessageType]s on which the given [MessageType] depends either
 * directly through its immediate fields, or through the fields of its immediate dependencies.
 *
 * The given [messageType] is not considered as a dependency (for itself), unless it is used
 * recursively in one of the immediate or nested fields.
 *
 * @param messageType The type for which we collect dependencies.
 * @param cardinalities The cardinalities of fields taken into account when traversing the types.
 *    An empty set means that all fields, including `repeated` and `map` ones will be
 *    taken into account when collecting types.
 * @param typeSystem The type system to obtain a `MessageType` by its name.
 */
public class MessageTypeDependencies(
    private val messageType: MessageType,
    private val cardinalities: Set<Cardinality>,
    private val typeSystem: TypeSystem
) {

    /**
     * Creates an instance for collecting all the dependencies of the given
     * [messageType] using the given [typeSystem].
     */
    public constructor(messageType: MessageType, typeSystem: TypeSystem) :
            this(messageType, emptySet(), typeSystem)

    /**
     * Creates an instance for collecting the dependencies of the given
     * [messageType] for fields with the specified [cardinality] using
     * the given [typeSystem].
     */
    public constructor(
        messageType: MessageType,
        cardinality: Cardinality,
        typeSystem: TypeSystem
    ) : this(messageType, setOf(cardinality), typeSystem)

    /**
     * The guard set against recursive type definitions.
     */
    private val encountered = mutableSetOf<MessageType>()

    /**
     * Obtains the dependencies found in the [messageType].
     */
    public fun asSet(): Set<MessageType> {
        val seq = walkMessage(messageType) {
            it.matchingFieldTypes()
        }
        return seq.toSet()
    }

    private fun MessageType.matchingFieldTypes(): Iterable<MessageType> =
        fieldList.asSequence()
            .filter { it.matchesCardinality() }
            .map { it.type }
            .mapNotNull { it.extractMessageType(typeSystem) }
            .toSet()

    private fun Field.matchesCardinality(): Boolean =
        if (cardinalities.isNotEmpty()) {
            cardinalities.contains(type.cardinality)
        } else {
            true
        }

    private fun <T> walkMessage(
        type: MessageType,
        extractorFun: (MessageType) -> Iterable<T>
    ): Sequence<T> {
        val queue = ArrayDeque<MessageType>()
        queue.add(type)
        return sequence {
            while (queue.isNotEmpty()) {
                val current = queue.removeFirst()
                encountered.add(current)
                yieldAll(extractorFun(current))
                current.matchingFieldTypes()
                    .filter { !encountered.contains(it) }
                    .forEach(queue::add)
            }
        }
    }
}
