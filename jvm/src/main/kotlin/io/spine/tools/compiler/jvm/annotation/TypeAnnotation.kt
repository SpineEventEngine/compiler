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

package io.spine.tools.compiler.jvm.annotation

import io.spine.tools.compiler.jvm.ClassName
import io.spine.tools.compiler.jvm.render.JavaRenderer
import io.spine.tools.compiler.jvm.file.BeforeNestedTypeDeclaration
import io.spine.tools.compiler.jvm.file.BeforePrimaryDeclaration
import io.spine.tools.compiler.render.CoordinatesFactory.Companion.nowhere
import io.spine.tools.compiler.render.SourceFile
import io.spine.tools.compiler.render.SourceFileSet
import io.spine.tools.compiler.render.forEachOfLanguage
import io.spine.tools.code.Java
import io.spine.tools.java.isRepeatable
import io.spine.tools.java.reference
import java.lang.annotation.ElementType.TYPE
import java.lang.annotation.Target
import org.jetbrains.annotations.VisibleForTesting

/**
 * A [JavaRenderer] that annotates a Java type using the given [annotation][annotationClass].
 *
 * @param T the type of the annotation.
 *
 * @property annotationClass The class of the annotation to apply.
 * @property subject The class or enum class name to be annotated.
 *   Cannot be used together with [file].
 *   If both [subject] and [file] are specified, `IllegalArgumentException` will be thrown.
 *   If both [subject] and [file] are `null`, the annotation is applied to all the classes
 *   passed to this annotation.
 *   If not `null`, the annotation is applied only to the types specified by this field.
 * @property file The source file top class of that should be annotated.
 *   Cannot be used together with [subject].
 *   If both [file] and [subject] are specified, `IllegalArgumentException` will be thrown.
 *   If not `null`, the annotation is applied only to the top class of the specified file.
 */
public abstract class TypeAnnotation<T : Annotation>(
    protected val annotationClass: Class<T>,
    protected val subject: ClassName? = null,
    protected val file: SourceFile<Java>? = null
) : JavaRenderer() {

    private val specific: Boolean = subject != null || file != null

    init {
        @Suppress("LeakingThis")
        /* We call an overridable method from the constructor here.
           We need this method to be overridable because we're disabling this check
           for one child class (`SuppressWarningsAnnotation`).
           Please see the documentation of [SuppressWarningsAnnotation.checkAnnotationClass]
           for more details. Since the method is `internal`, and not `protected` or `public`,
           we should be fine.
        */
        checkAnnotationClass()

        require(!(subject != null && file != null)) {
            "Cannot specify both `subject` and `file`."
        }
    }

    final override fun render(sources: SourceFileSet) {
        if (!specific) {
            sources.forEachOfLanguage<Java> {
                annotate(it)
            }
        } else {
            val file = this.file ?: subjectFileIn(sources)
            annotate(file)
        }
    }

    private fun subjectFileIn(sources: SourceFileSet): SourceFile<Java> {
        val file = sources.find(subject!!.javaFile)
        check(file != null) {
            "Cannot find a file for the type `${subject.canonical}`."
        }
        @Suppress("UNCHECKED_CAST") // Safe as we look for a Java file.
        return file as SourceFile<Java>
    }

    @VisibleForTesting
    internal fun annotate(file: SourceFile<Java>) {
        if (shouldAnnotate(file)) {
            val line = file.at(insertionPoint())
            val annotationCode = annotationCode(file)
            line.add(annotationCode)
        }
    }

    private fun insertionPoint() =
        if (subject == null) {
            BeforePrimaryDeclaration
        } else {
            if (subject.isNested) {
                BeforeNestedTypeDeclaration(subject)
            } else {
                BeforePrimaryDeclaration
            }
        }

    private fun annotationCode(file: SourceFile<Java>): String =
        "@${annotationClass.reference}${annotationArguments(file)}"

    /**
     * Specifies whether to annotate a given file using the caller's implementation.
     *
     * By default, the method checks whether the target file already includes the annotation.
     *
     * If a [Repeatable] annotation is attached to the annotation class,
     * it always applies the annotation and returns `true`.
     *
     * If the file does not contain a [BeforePrimaryDeclaration] insertion point,
     * it returns `false`.
     *
     * If the insertion point exists, it checks the presence of the annotation.
     * If the annotation already exists, it returns `false`, `true` otherwise.
     */
    @Suppress("ReturnCount") // Cannot go lower here.
    protected open fun shouldAnnotate(file: SourceFile<Java>): Boolean {
        val coordinates = insertionPoint().locateOccurrence(file.code())
        if (coordinates == nowhere) {
            return false
        }
        if (annotationClass.isRepeatable) {
            return true
        }
        val lineNumber = coordinates.wholeLine
        val lines = file.lines()
        // Subtract 1 because the insertion point refers to the line of
        // a Java type declaration, starting with `class`, `interface`, or `enum`.
        val line = lines[lineNumber - 1]
        val annotationClass = annotationClass.reference
        return !line.contains(annotationClass)
    }

    private fun annotationArguments(file: SourceFile<Java>): String {
        val args = renderAnnotationArguments(file)
        return if (args.isEmpty()) {
            return ""
        } else {
            "($args)"
        }
    }

    /**
     * Renders the code for passing arguments for the [annotationClass].
     *
     * If there are no arguments to pass, the overriding method must return an empty string.
     */
    protected abstract fun renderAnnotationArguments(file: SourceFile<Java>): String

    /**
     * Ensures that the [annotationClass] passed to the constructor satisfies
     * the following criteria:
     *   1. The class is annotated with [@Target][Target].
     *   2. The annotation has [TYPE] as one of the targets.
     *
     * @throws IllegalArgumentException if the criteria are not met.
     */
    internal open fun checkAnnotationClass() {
        val targetClass = Target::class.java
        require(annotationClass.isAnnotationPresent(targetClass)) {
            "The annotation class `${annotationClass.name}`" +
                    " should have `${targetClass.name}`."
        }
        val targets = annotationClass.getAnnotation(targetClass)
        require(targets.value.contains(TYPE)) {
            "Targets of `${annotationClass.name}` do not include ${TYPE.name}."
        }
    }
}

