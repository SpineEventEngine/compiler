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

package io.spine.tools.compiler.jvm.render

import com.google.protobuf.Message
import com.intellij.psi.PsiClass
import com.intellij.psi.PsiJavaFile
import io.spine.tools.compiler.ast.MessageType
import io.spine.tools.compiler.context.CodegenContext
import io.spine.tools.compiler.render.SourceFile
import io.spine.tools.code.Java

/**
 * A code generation action on the message class itself.
 *
 * @param P The type of the parameter passed to the action.
 *
 * @param type The type of the message.
 * @param file The source code to which the action is applied.
 * @param parameter The parameter passed to the action.
 * @param context The code generation context in which this action runs.
 */
public abstract class DirectMessageAction<P : Message>(
    type: MessageType,
    file: SourceFile<Java>,
    parameter: P,
    context: CodegenContext
) : MessageAction<P>(type, file, parameter, context) {

    /**
     * The message class located in the [file].
     */
    final override val cls: PsiClass by lazy {
        val f = file.psi() as PsiJavaFile
        f.findClass(messageClass)
    }
}
