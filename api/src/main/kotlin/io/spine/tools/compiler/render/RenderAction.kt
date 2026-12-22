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

import com.google.protobuf.Message
import io.spine.tools.compiler.ast.EnumType
import io.spine.tools.compiler.ast.MessageType
import io.spine.tools.compiler.ast.ProtoDeclaration
import io.spine.tools.compiler.ast.Service
import io.spine.tools.compiler.ast.TypeDeclaration
import io.spine.tools.compiler.context.CodegenContext
import io.spine.tools.compiler.context.Member
import io.spine.tools.compiler.type.TypeSystem
import io.spine.tools.code.Language

/**
 * A base class for classes that modify the code of a single source file.
 *
 * Render actions participate in the source code rendering process and
 * are called by [Renderer]s either directly or indirectly.
 *
 * @param L The type of the programming language served by this action.
 * @param D The type of the Protobuf declaration, such as
 *   [MessageType][io.spine.tools.compiler.ast.MessageType],
 *   [EnumType][io.spine.tools.compiler.ast.EnumType] or
 *   [Service][io.spine.tools.compiler.ast.Service], for which this action generates the code.
 * @param P The type of the parameter passed to the action.
 *   If the action does not have a parameter, please use [com.google.protobuf.Empty].
 *
 * @param language The language served by this action.
 * @property subject The Protobuf declaration served by this action.
 * @property file The source code file to be modified by this action.
 * @property parameter The parameter passed to the action.
 * @property context The code generation context in which this action operates.
 *
 * @see Renderer
 */
public abstract class RenderAction<L : Language, D : ProtoDeclaration, P : Message>(
    language: L,
    protected val subject: D,
    protected val file: SourceFile<L>,
    protected val parameter: P,
    protected final override val context: CodegenContext
) : Member<L>(language) {

    init {
        registerWith(context)
    }

    /**
     * A type system with the Protobuf types defined in the current code generation pipeline.
     */
    protected final override val typeSystem: TypeSystem by lazy { context.typeSystem }

    /**
     * Renders the code in the given source file.
     */
    public abstract fun render()
}

/**
 * A render action performed for a Protobuf type,
 * such as [MessageType][io.spine.tools.compiler.ast.MessageType] or
 * [EnumType][io.spine.tools.compiler.ast.EnumType].
 *
 * @param L The type of the programming language served by this action.
 * @param T The type of the Protobuf type declaration, such as
 *   [MessageType][io.spine.tools.compiler.ast.MessageType] or
 *   [EnumType][io.spine.tools.compiler.ast.EnumType],
 *   for which this action generates the code.
 * @param P The type of the parameter passed to the action.
 *   If the action does not have a parameter, please use [com.google.protobuf.Empty].
 *
 * @param language The language served by this action.
 * @property type The message or enum type for which this action works.
 *  This property would have the same value as [subject], and is added for readability in
 *  templates for the generated code.
 * @param file The source code file to be modified by this action.
 * @param parameter The parameter passed to the action.
 * @param context The code generation context in which this action operates.
 *
 * @see MessageAction
 * @see EnumAction
 */
public abstract class TypeAction<L : Language, T : TypeDeclaration, P : Message>
protected constructor(
    language: L,
    protected val type: T,
    file: SourceFile<L>,
    parameter: P,
    context: CodegenContext
) : RenderAction<L, T, P>(language, type, file, parameter, context)

/**
 * A render action performed for a [MessageType][io.spine.tools.compiler.ast.MessageType].
 *
 * @param L The type of the programming language served by this action.
 * @param P The type of the parameter passed to the action.
 *   If the action does not have a parameter, please use [com.google.protobuf.Empty].
 *
 * @param language The language served by this action.
 * @param type The message type for which this action works.
 * @param file The source code file to be modified by this action.
 * @param parameter The parameter passed to the action.
 * @param context The code generation context in which this action operates.
 *
 * @see EnumAction
 * @see ServiceAction
 */
public abstract class MessageAction<L : Language, P : Message>(
    language: L,
    type: MessageType,
    file: SourceFile<L>,
    parameter: P,
    context: CodegenContext
) : TypeAction<L, MessageType, P>(language, type, file, parameter, context)

/**
 * A render action performed for an [EnumType][io.spine.tools.compiler.ast.EnumType].
 *
 * @param L the programming language supported by this action.
 * @param P the type of the parameter passed to the action.
 *   If the action does not have a parameter, please use [com.google.protobuf.Empty].
 *
 * @param language The programming language served by this action.
 * @param type The enum type served by this action.
 * @param file The source code file to be modified by this action.
 * @param parameter The parameter passed to the action.
 * @param context The code generation context in which this action runs.
 *
 * @see MessageAction
 * @see ServiceAction
 */
public abstract class EnumAction<L : Language, P : Message>(
    language: L,
    type: EnumType,
    file: SourceFile<L>,
    parameter: P,
    context: CodegenContext
) : TypeAction<L, EnumType, P>(language, type, file, parameter, context)

/**
 * A render action performed for a [Service][io.spine.tools.compiler.ast.Service].
 *
 * @param L the programming language supported by this action.
 *
 * @param language The programming language served by this action.
 * @property service The service declaration handled by this action.
 *   This property would have the same value as [subject], and is added for readability in
 *   templates for the generated code.
 * @param file The source code file to be modified by this action.
 * @param parameter The parameter passed to the action.
 * @param context The code generation context in which this action runs.
 *
 * @see MessageAction
 * @see EnumAction
 */
public abstract class ServiceAction<L : Language, P : Message>(
    language: L,
    /**
     * The same as `subject`, added for readability in generated code templates.
     */
    protected val service: Service,
    file: SourceFile<L>,
    parameter: P,
    context: CodegenContext
) : RenderAction<L, Service, P>(language, service, file, parameter, context)
