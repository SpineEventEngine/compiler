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

package io.spine.tools.compiler.render

import com.google.protobuf.Any
import com.google.protobuf.Empty
import com.google.protobuf.Message
import com.google.protobuf.StringValue
import com.google.protobuf.stringValue
import io.spine.protobuf.pack
import io.spine.tools.compiler.ast.ProtoDeclaration
import io.spine.tools.code.Language
import io.spine.tools.kotlin.reference
import kotlin.reflect.KClass

/**
 * Adds an action that accepts the given [parameter].
 *
 * @param L The language served by the action.
 * @param D The Protobuf declaration handled by the action.
 * @param P The type of the parameters passed to the action.
 *
 * @param cls The class of the render action.
 * @param parameter The parameter passed to the action.
 */
public fun <A : RenderAction<L, D, P>, L : Language, D : ProtoDeclaration, P : Message>
        ActionsKt.Dsl.add(cls: KClass<out A>, parameter: P) {
    action.put(cls.reference, parameter.pack())
}

/**
 * Adds an action that accepts a [StringValue] parameter.
 *
 * @param L The language served by the action.
 * @param D The Protobuf declaration handled by the action.
 *
 * @param cls The class of the render action.
 * @param parameter The [value][StringValue.getValue] of the parameter to be passed to the action.
 */
public fun <A : RenderAction<L, D, StringValue>, L : Language, D : ProtoDeclaration>
        ActionsKt.Dsl.add(cls: KClass<out A>, parameter: String) {
    val value = stringValue { value = parameter }
    add(cls, value)
}

/**
 * Adds an action that has no parameter.
 *
 * @param L The language served by the action.
 * @param D The Protobuf declaration handled by the action.
 *
 * @param cls The class of the render action.
 */
public fun <A : RenderAction<L, D, Empty>, L : Language, D : ProtoDeclaration>
        ActionsKt.Dsl.add(cls: KClass<out A>) {
    action.put(cls.reference, Any.getDefaultInstance())
}

/**
 * Adds an action that accepts the given [parameter].
 *
 * @param L The language served by the action.
 * @param D The Protobuf declaration handled by the action.
 * @param P The type of the parameters passed to the action.
 *
 * @param cls The class of the render action.
 * @param parameter The parameter passed to the action.
 */
public fun <A : RenderAction<L, D, P>, L : Language, D : ProtoDeclaration, P : Message>
        ActionsKt.Dsl.add(cls: Class<out A>, parameter: P) {
    add(cls.kotlin, parameter)
}

/**
 * Adds an action that accepts a [StringValue] parameter.
 *
 * @param L The language served by the action.
 * @param D The Protobuf declaration handled by the action.
 *
 * @param cls The class of the render action.
 * @param parameter The [value][StringValue.getValue] of the parameter to be passed to the action.
 */
public fun <A : RenderAction<L, D, StringValue>, L : Language, D : ProtoDeclaration>
        ActionsKt.Dsl.add(cls: Class<out A>, parameter: String) {
    add(cls.kotlin, parameter)
}

/**
 * Adds an action that has no parameter.
 *
 * @param L The language served by the action.
 * @param D The Protobuf declaration handled by the action.
 *
 * @param cls The class of the render action.
 */
public fun <A : RenderAction<L, D, Empty>, L : Language, D : ProtoDeclaration>
        ActionsKt.Dsl.add(cls: Class<out A>) {
    add(cls.kotlin)
}
