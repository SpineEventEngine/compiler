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

package io.spine.tools.compiler.settings.given

import com.google.protobuf.Empty
import com.google.protobuf.Message
import com.google.protobuf.StringValue
import io.spine.base.EntityState
import io.spine.tools.compiler.ast.MessageType
import io.spine.tools.compiler.context.CodegenContext
import io.spine.tools.compiler.render.ActionFactory
import io.spine.tools.compiler.render.RenderAction
import io.spine.tools.compiler.render.SourceFile
import io.spine.tools.compiler.type.TypeSystem
import io.spine.server.entity.Entity
import io.spine.server.integration.ThirdPartyContext
import io.spine.server.query.QueryingClient
import io.spine.tools.code.Java
import io.spine.tools.code.Kotlin

/**
 * The class constructor of which matches the expectation of [RenderAction].
 */
@Suppress("unused") // To be called reflectively.
class JustMatchingConstructor(
    private val subject: MessageType,
    private val file: SourceFile<Java>,
    private val context: CodegenContext
)

/**
 * A stub render action implemented for Kotlin.
 */
class RenderInKotlin(
    type: MessageType,
    file: SourceFile<Kotlin>,
    context: CodegenContext
) : RenderAction<Kotlin, MessageType, Empty>(
    Kotlin,
    type,
    file,
    Empty.getDefaultInstance(),
    context
) {
    override fun render() {
        // Do nothing
    }
}

/**
 * Abstract base for render actions that exposes the [parameter] property for tests.
 *
 * It also implements the [render] method doing nothing for the brevity of descendants.
 */
abstract class ExposeParam<P: Message>(
    type: MessageType,
    file: SourceFile<Java>,
    param: P,
    context: CodegenContext
) : RenderAction<Java, MessageType, P>(Java, type, file, param, context) {

    /** Exposes the `parameter` property for tests. */
    fun param(): P {
        return parameter
    }

    override fun render() {
        // Do nothing
    }
}

/**
 * A stub render action implemented for Java that has no parameter.
 */
class ActionNoParam(
    type: MessageType,
    file: SourceFile<Java>,
    context: CodegenContext
) : ExposeParam<Empty>(type, file, Empty.getDefaultInstance(), context)

/**
 * A stub render action implemented for Java that has a [StringValue] parameter.
 */
class ActionStringParams(
    type: MessageType,
    file: SourceFile<Java>,
    param: StringValue,
    context: CodegenContext
) : ExposeParam<StringValue>(type, file, param, context)

/**
 * A stub implementation of [CodegenContext] to be passed to [ActionFactory.create].
 */
class StubContext : CodegenContext {

    override val typeSystem: TypeSystem
        get() = TODO("Not yet implemented")

    override val insertionPointsContext: ThirdPartyContext
        get() = TODO("Not yet implemented")

    override fun <E : Entity<*, *>> hasEntitiesOfType(cls: Class<E>): Boolean {
        TODO("Not yet implemented")
    }

    override fun <P : EntityState<*>> select(type: Class<P>): QueryingClient<P> {
        TODO("Not yet implemented")
    }

    override fun close() = Unit

    override fun isOpen(): Boolean = false
}
