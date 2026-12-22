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

import com.google.protobuf.StringValue
import com.google.protobuf.stringValue
import com.intellij.psi.PsiClass
import io.spine.tools.compiler.ast.MessageType
import io.spine.tools.compiler.context.CodegenContext
import io.spine.tools.compiler.render.SourceFile
import io.spine.tools.code.Java

/**
 * Abstract base for code generators modifying classes nested under Java classes of message types.
 *
 * @param type The type of the message.
 * @param file The source code to which the action is applied.
 * @property simpleName The simple name of the nested class to be modified.
 * @param context The code generation context in which this action runs.
 */
public abstract class TuneNestedClass(
    type: MessageType,
    file: SourceFile<Java>,
    protected val simpleName: String,
    context: CodegenContext
) : MessageAction<StringValue>(type, file, stringValue { value = simpleName},  context) {

    override val cls: PsiClass by lazy {
        val nestedClass = messageClass.nested(simpleName)
        psiFile.findClass(nestedClass)
    }
}
