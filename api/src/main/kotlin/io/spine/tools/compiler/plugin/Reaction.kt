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

package io.spine.tools.compiler.plugin

import io.spine.base.EntityState
import io.spine.base.EventMessage
import io.spine.server.event.NoReaction
import io.spine.server.event.Reaction
import io.spine.server.event.asB
import io.spine.server.query.QueryingClient
import io.spine.server.tuple.EitherOf2
import io.spine.tools.compiler.settings.LoadsSettings
import io.spine.tools.compiler.type.TypeSystem

/**
 * A reaction converts one event into zero to many other events.
 *
 * As a rule of thumb, a reaction should read:
 * ```markdown
 * Whenever <something happens>, then <something else must happen>.
 * ```
 * For example:
 * ```markdown
 * Whenever a field option is discovered, a validation rule must be added.
 * ```
 * To implement the reaction, declare a method that reacts to an event with an event:
 * ```kotlin
 * class MyReaction : Reaction<FieldOptionDiscovered>() {
 *
 *     @React
 *     override fun whenever(event: FieldOptionDiscovered): Just<ValidationRuleAdded> {
 *         // Produce the event.
 *     }
 * }
 * ```
 *
 * A reaction takes the events of the Protobuf Compiler and those of other reactions alike,
 * with no annotation on the event parameter. See the whole list of the Protobuf Compiler
 * events in `spine/compiler/events.proto`.
 *
 * One reaction only accepts one kind of events. Declaring multiple methods with
 * the [@React][io.spine.server.event.React] annotation causes a runtime error.
 *
 * The `whenever` method accepts a single event and produces an `Iterable` of events.
 * If you need to return a single event, use [Just][io.spine.server.event.Just].
 *
 * To return a few events, see the descendants of [Tuple][io.spine.server.tuple.Tuple].
 *
 * If there can be a few alternative events, see the descendants of
 * [Either][io.spine.server.tuple.Either].
 *
 * If one of the options does nothing at all, use [io.spine.server.event.NoReaction]
 * as the event type.
 *
 * Finally, if there are multiple events of the same type, use a typed list,
 * e.g. `List<SomethingHappened>`.
 */
public abstract class Reaction<E : EventMessage> : Reaction<E>(), LoadsSettings {

    /**
     * The backing field for the [typeSystem] property.
     */
    private lateinit var _typeSystem: TypeSystem

    /**
     * The type system for resolving type information for generating events.
     *
     * A non-null value is available in a rendering pipeline.
     */
    protected open val typeSystem: TypeSystem by lazy {
        check(::_typeSystem.isInitialized) {
            "Access to `Reaction.typeSystem` property is not allowed until" +
                    " the `Code Generation` context has been injected and" +
                    " `Reaction.use(typeSystem: TypeSystem)` invoked."
        }
        _typeSystem
    }

    /**
     * Assigns the type system to this reaction.
     */
    internal fun use(typeSystem: TypeSystem) {
        _typeSystem = typeSystem
    }

    final override fun <P : EntityState<*>> select(type: Class<P>): QueryingClient<P> {
        return QueryingClient(context, type, javaClass.name)
    }

    final override fun <T: Any> loadSettings(cls: Class<T>): T = super.loadSettings(cls)

    final override fun settingsAvailable(): Boolean = super.settingsAvailable()

    protected companion object {

        /**
         * Creates an instance of [EitherOf2] with [NoReaction] in the `B` slot.
         */
        @JvmStatic
        public fun <E : EventMessage> ignore(): EitherOf2<E, NoReaction> {
            return NoReaction.getDefaultInstance().asB()
        }
    }
}
