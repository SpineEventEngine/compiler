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
import io.spine.base.ProjectionState
import io.spine.server.BoundedContextBuilder
import io.spine.server.DefaultRepository
import io.spine.server.projection.Projection
import io.spine.server.projection.ProjectionRepository
import io.spine.server.projection.model.ProjectionClass
import io.spine.server.route.EventRoute
import io.spine.server.route.EventRouting
import io.spine.validation.ValidatingBuilder
import kotlin.reflect.KClass

/**
 * A view on the Protobuf sources.
 *
 * A view helps prepare and re-organize data so that code generation may easily access it.
 *
 * A state of a view is defined via Protobuf. The first field of the state must be the ID of
 * the view. Example:
 * ```protobuf
 * import "spine/options.proto";
 * import "spine/compiler/ast.proto";
 *
 * // ...
 *
 * message ShortFieldName {
 *     option (entity).kind = PROJECTION; // Shows that this is a view state.
 *
 *     spine.compiler.FieldName name = 1; // Also, the ID of the view.
 *
 *     spine.compiler.TypeName where_declared = 2;
 * }
 * ```
 *
 * The Java class representing the `ShortFieldName` message must implement [EntityState].
 * The `(entity)` option ensures that is the case.
 *
 * The state of a view is constructed based on events, which are produced either by
 * the Protobuf Compiler or by a [Reaction]. A view subscribes to the events of both
 * in the same way. See the whole list of the Protobuf Compiler events
 * in `spine/compiler/events.proto`.
 *
 * To listen to the events, define single parameter methods annotated with
 * [@Subscribe][io.spine.core.Subscribe]. In these methods, change the state of the view via
 * the `builder()`, `update { }`, or `alter { }` methods.
 *
 * We recommend using `internal` access for the subscriber methods in Kotlin and package-private —
 * in Java. The methods are not `private`, as they are invoked by the framework, and not `public`,
 * as they must not be called directly.
 *
 * Example:
 * ```
 * class MyView : View<FieldName, ShortFieldName, ShortFieldName.Builder> {
 *
 *     @Subscribe
 *     internal fun on(event: SomethingHappened) {
 *         // Change the view via `builder()`.
 *     }
 *
 *     @Subscribe
 *     internal fun on(event: FieldOptionDiscovered) {
 *         // Change the view via `builder()`.
 *     }
 * }
 * ```
 *
 * Views have repositories that are responsible for storing states and for delivering correct
 * events to the correct views. See [ViewRepository] for more.
 *
 * @param I The type of the view ID; can be a Protobuf message, a `String`, an `int`, or a `long`.
 * @param M The type of the view's state; must be a Protobuf message implementing [EntityState].
 * @param B The type of the view's state builder; must match `<M>`.
 */
public open class View<I : Any, M : ProjectionState<I>, B : ValidatingBuilder<M>> :
    Projection<I, M, B>()

/**
 * A repository responsible for a certain type of [View]s.
 *
 * By default, when an event is headed towards a [View], we try to match the first field of
 * the event with the ID of the view. This is called routing. If the types match, the event is
 * routed to the view with the matching ID. Otherwise, an error occurs.
 *
 * To change the rules of event routing, do one of the following:
 *  * Add static methods annotated with [@Route][io.spine.server.route.Route] in the view class.
 *  * Override the [ViewRepository.setupEventRouting] method.
 *
 * If no customization is required from a `ViewRepository`, users should prefer
 * [ViewRepository.default] to creating custom repository types.
 */
public open class ViewRepository<I : Any, V : View<I, S, *>, S : ProjectionState<I>>
    : ProjectionRepository<I, V, S>() {

    public companion object {

        @Suppress("UNCHECKED_CAST")
        public fun default(cls: Class<out View<*, *, *>>): ViewRepository<*, *, *> {
            val cast = cls as Class<View<Any, ProjectionState<Any>, *>>
            return DefaultViewRepository(cast)
        }
    }

    override fun setupEventRouting(routing: EventRouting<I>) {
        super.setupEventRouting(routing)
        routing.replaceDefault(EventRoute.byFirstMessageField(idClass()))
    }
}

/**
 * Adds a [View] by its class to the bounded context with the default
 * instance of [ViewRepository].
 *
 * Do not use `BoundedContextBuilder.add()` for views. It registers a view with a default
 * repository, which routes events by their producer ID and falls back to the first field.
 * [ViewRepository] routes them by the first field only.
 *
 * The function is not named `add` because Kotlin prefers a member function to an extension:
 * a member `add()` accepting a `KClass` of an entity would silently bypass a view extension
 * of the same name.
 */
public fun BoundedContextBuilder.addView(view: KClass<out View<*, *, *>>): BoundedContextBuilder =
    add(ViewRepository.default(view.java))

/**
 * Adds a [View] of type [V] to the bounded context with the default
 * instance of [ViewRepository].
 *
 * The function is named `addView` to match the overload accepting a `KClass`.
 */
public inline fun <reified V: View<*, *, *>> BoundedContextBuilder.addView() {
    addView(V::class)
}

/**
 * Adds the default [ViewRepository] instance for the specified [View] class to this `MutableSet`.
 *
 * Use this function when you need to [add][Plugin.views] a view to a [Plugin].
 */
public fun MutableSet<ViewRepository<*, *, *>>.addDefault(view: KClass<out View<*, *, *>>) {
    add(ViewRepository.default(view.java))
}

/**
 * A default [ViewRepository].
 *
 * A [ViewRepository] can be customized in case event routing must be adjusted.
 * Otherwise, users should use `DefaultViewRepository` by calling [ViewRepository.default].
 */
internal class DefaultViewRepository(
    private val cls: Class<View<Any, ProjectionState<Any>, *>>
) : ViewRepository<Any, View<Any, ProjectionState<Any>, *>, ProjectionState<Any>>(),
    DefaultRepository {

    override fun entityModelClass(): ProjectionClass<View<Any, ProjectionState<Any>, *>> =
        ProjectionClass.asProjectionClass(cls)
}
