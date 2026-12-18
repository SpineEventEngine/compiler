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
import com.intellij.psi.PsiAnnotation
import com.intellij.psi.PsiClass
import com.intellij.psi.PsiMethod
import io.spine.tools.compiler.ast.MessageType
import io.spine.tools.compiler.context.CodegenContext
import io.spine.tools.compiler.render.SourceFile
import io.spine.tools.code.Java
import io.spine.tools.psi.java.Environment.elementFactory
import io.spine.tools.psi.java.addFirst
import io.spine.tools.psi.java.addLast
import io.spine.tools.psi.java.createPrivateConstructor
import io.spine.tools.psi.java.makeFinal
import io.spine.tools.psi.java.makePublic
import io.spine.tools.psi.java.makeStatic

/**
 * Abstract base for code generators creating classes nested into Java code of message types.
 *
 * @param type the type of the message.
 * @param file the source code to which the action is applied.
 * @property simpleName a simple name of the nested class to be generated.
 * @param context the code generation context in which this action runs.
 */
public abstract class CreateNestedClass(
    type: MessageType,
    file: SourceFile<Java>,
    protected val simpleName: String,
    context: CodegenContext
) : MessageAction<StringValue>(type, file, stringValue { value = simpleName }, context) {

    /**
     * The target of the code generation action.
     */
    protected override val cls: PsiClass by lazy {
        createClass()
    }

    private fun createClass(): PsiClass {
        val c = elementFactory.createClass(simpleName)
        c.commonSetup()
        return c
    }

    /**
     * A callback to tune the [cls] in addition to the actions performed during
     * the lazy initialization of the property.
     */
    protected abstract fun tuneClass()

    /**
     * A callback for creating a Javadoc comment of the class produced by this factory.
     *
     * Implementing methods may use [messageJavadocRef] to reference the class for which
     * this factory produces a nested class [cls].
     *
     * @return full text of the Javadoc comment to be created for the class, or
     *         an empty string if the comment is unnecessary.
     */
    protected abstract fun classJavadoc(): String

    /**
     * Creates the constructor for the class.
     *
     * The default implementation creates a parameterless private constructor.
     */
    protected open fun createConstructor(cls: PsiClass): PsiMethod {
        val ctor = elementFactory.createPrivateConstructor(
            cls,
            javadocLine = "Prevents instantiation of this class."
        )
        return ctor
    }

    /**
     * Calls [tuneClass] and inserts the tuned class into the message class.
     */
    protected override fun doRender() {
        tuneClass()
        val targetClass = psiFile.findClass(messageClass)
        targetClass.addLast(cls)
    }

    private fun PsiClass.commonSetup() {
        makePublic().makeStatic().makeFinal()
        val ctor = createConstructor(this)
        addLast(ctor)
        addAnnotation()
        addClassJavadoc()
    }

    /**
     * Generates an annotation to be added for the created class.
     *
     * Overriding methods may return a custom annotation or `null`, if no annotation is necessary.
     */
    protected abstract fun createAnnotation(): PsiAnnotation?

    private fun PsiClass.addAnnotation() {
        val annotation = createAnnotation()
        annotation?.let {
            addFirst(it)
        }
    }

    private fun PsiClass.addClassJavadoc() {
        val text = classJavadoc()
        if (text.isNotEmpty()) {
            val classJavadoc = elementFactory.createDocCommentFromText(text, null)
            addFirst(classJavadoc)
        }
    }

    override fun toString(): String {
        return "CreateNestedClass(type=$type, file=$file, simpleName=\"$simpleName\")"
    }
}
