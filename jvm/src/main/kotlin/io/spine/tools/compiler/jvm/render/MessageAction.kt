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
import io.spine.logging.WithLogging
import io.spine.tools.compiler.ast.MessageType
import io.spine.tools.compiler.context.CodegenContext
import io.spine.tools.compiler.jvm.ClassName
import io.spine.tools.compiler.jvm.javaClassName
import io.spine.tools.compiler.render.MessageAction
import io.spine.tools.compiler.render.SourceFile
import io.spine.tools.code.Java
import io.spine.tools.psi.java.locate

/**
 * Abstract base for code generation actions for message types in Java code.
 *
 * @param P The type of the parameter passed to the action.
 *
 * @param type The type of the message.
 * @param file The source code to which the action is applied.
 * @param parameter The parameter passed to the action.
 * @param context The code generation context in which this action runs.
 */
public abstract class MessageAction<P : Message>(
    type: MessageType,
    file: SourceFile<Java>,
    parameter: P,
    context: CodegenContext
) : MessageAction<Java, P>(Java, type, file, parameter, context), WithLogging {

    /**
     * The [file] parsed into instance of [PsiJavaFile].
     */
    protected val psiFile: PsiJavaFile by lazy {
        file.psi() as PsiJavaFile
    }

    /**
     * The name of the message class for which this action runs.
     */
    protected val messageClass: ClassName by lazy {
        type.javaClassName(typeSystem)
    }

    /**
     * The target class of the code generation action.
     */
    protected abstract val cls: PsiClass

    /**
     * Modifies the class referenced by the [cls] property.
     *
     * The update of the source code is performed by the [render] method that calls
     * [doRender] for doing the job of the action.
     */
    protected abstract fun doRender()

    /**
     * Reference to [messageClass] that can be made in Javadoc.
     *
     * The reference is a link to the simple class name of the enclosing class.
     */
    protected val messageJavadocRef: String = "{@link ${messageClass.simpleName}}"

    /**
     * Adds a nested class to the top class of the given [file].
     */
    @Suppress("TooGenericExceptionCaught") // ... to log diagnostic.
    override fun render() {
        try {
            doRender()
            val updatedText = psiFile.text
            file.overwrite(updatedText)
        } catch (e: Throwable) {
            logger.atError().withCause(e).log { """
                Caught exception while applying `$this`.
                Message: ${e.message}.
                """.trimIndent()
            }
            throw e
        }
    }

    override fun toString(): String {
        return "MessageAction(type=$type, file=$file)"
    }
}

/**
 * Locates the class with the given name in this [PsiJavaFile].
 *
 * @throws IllegalStateException if the class could not be found.
 * @see locate
 */
public fun PsiJavaFile.findClass(cls: ClassName): PsiClass {
    val targetClass = locate(cls.simpleNames)
    check(targetClass != null) {
        "Unable to locate the `${cls.canonical}` class in the file `$name`."
    }
    return targetClass
}
