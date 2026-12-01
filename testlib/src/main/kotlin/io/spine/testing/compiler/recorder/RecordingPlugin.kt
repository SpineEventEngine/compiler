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

package io.spine.testing.compiler.recorder

import io.spine.base.EventMessage
import io.spine.core.Subscribe
import io.spine.server.query.Querying
import io.spine.server.query.select
import io.spine.server.route.Route
import io.spine.testing.compiler.recorder.RecordingPlugin.Companion.singletonId
import io.spine.tools.code.Java
import io.spine.tools.compiler.ast.event.EnumEntered
import io.spine.tools.compiler.ast.event.ServiceEntered
import io.spine.tools.compiler.ast.event.TypeEntered
import io.spine.tools.compiler.ast.qualifiedName
import io.spine.tools.compiler.context.CodegenContext
import io.spine.tools.compiler.plugin.Plugin
import io.spine.tools.compiler.plugin.View
import io.spine.tools.compiler.render.Renderer
import io.spine.tools.compiler.render.SourceFileSet
import io.spine.validation.ValidatingBuilder

/**
 * The diagnostics plugin that gathers names of message types, enum types, or services
 * processed by a pipeline.
 */
public class RecordingPlugin : Plugin(
    views = setOf(
        MessageView::class.java,
        EnumView::class.java,
        ServicesView::class.java
    ),
    renderers = listOf(ContextAccess())
) {

    /**
     * Obtains [CodegenContext] in which this plugin acts.
     */
    public val context: CodegenContext
        get() = (renderers.first() as ContextAccess).context()

    public companion object {

        /**
         * The ID used by the views of this plugin.
         */
        @Suppress("ConstPropertyName") // for readability.
        public const val singletonId: String = "SINGLETON"
    }
}

/**
 * A no-op renderer that serves purely for accessing [CodegenContext] in
 * which [RecordingPlugin] acts.
 */
private class ContextAccess: Renderer<Java>(Java) {

    fun context(): CodegenContext = context

    override fun render(sources: SourceFileSet) {
        // Do nothing.
    }
}

/**
 * Abstract base for recording views.
 */
internal abstract class RecordingView<S : DeclarationViewState, B: ValidatingBuilder<S>> :
    View<String, S, B>() {

        protected companion object {
            fun defaultRoute(@Suppress("UNUSED_PARAMETER") e: EventMessage): String = singletonId
        }
    }

/**
 * The view that records message type names.
 */
internal class MessageView : RecordingView<MessageTypes, MessageTypes.Builder>() {

    @Subscribe
    fun on(e: TypeEntered) = alter {
        id = singletonId
        addName(e.type.qualifiedName)
    }

    companion object {
        @Route @JvmStatic fun route(e: EventMessage): String = defaultRoute(e)
    }
}

/**
 * The view that records enum type names.
 */
internal class EnumView : RecordingView<EnumTypes, EnumTypes.Builder>() {

    @Subscribe
    fun on(e: EnumEntered) = alter {
        id = singletonId
        addName(e.type.qualifiedName)
    }

    companion object {
        @Route @JvmStatic fun route(e: EventMessage): String = defaultRoute(e)
    }
}

/**
 * The view that records service names.
 */
internal class ServicesView : RecordingView<Services, Services.Builder>() {

    @Subscribe
    fun on(e: ServiceEntered) = alter {
        id = singletonId
        addName(e.service.qualifiedName)
    }

    companion object {
        @Route @JvmStatic fun route(e: EventMessage): String = defaultRoute(e)
    }
}

/**
 * Obtains the names of message types processed in this [CodegenContext].
 */
public fun CodegenContext.messageTypeNames(): List<String> = findNames<MessageTypes>()

/**
 * Obtains the names of enum types processed in this [CodegenContext].
 */
public fun CodegenContext.enumTypeNames(): List<String> = findNames<EnumTypes>()

/**
 * Obtains the names of services processed in this [CodegenContext].
 */
public fun CodegenContext.serviceNames(): List<String> = findNames<Services>()

private inline fun <reified S : DeclarationViewState> CodegenContext.findNames(): List<String> {
    val v = (this as Querying).select<S>().findById(singletonId)
    return v?.getNameList() ?: emptyList()
}
