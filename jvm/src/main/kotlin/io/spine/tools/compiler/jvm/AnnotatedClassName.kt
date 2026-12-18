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

package io.spine.tools.compiler.jvm

/**
 * An annotated [ClassName].
 *
 * For simple names, this class places the annotation before the simple name:
 *
 * ```
 * val string = ClassName(packageName = "", "String")
 * val nullable = ClassName(Nullable::class)
 * val annotatedString = AnnotatedClassName(string, nullable)
 * println(annotatedString) // @org.checkerframework.checker.nullness.qual.Nullable String
 * ```
 *
 * For fully qualified class names and classes with multiple simple names, the annotation
 * is placed before the last simple name:
 *
 * ```
 * val entry = ClassName(Map.Entry::class)
 * val nullable = ClassName(Nullable::class)
 * val annotatedEntry = AnnotatedClassName(entry, nullable)
 * println(annotatedString) // java.util.Map.@org.checkerframework.checker.nullness.qual.Nullable Entry
 * ```
 *
 * @param [className] The class name to annotate.
 * @param [annotation] The class name of the annotation to apply.
 */
public class AnnotatedClassName(
    className: ClassName,
    annotation: ClassName
) : JavaTypeName() {

    override val canonical: String = className.canonical.replaceAfterLast(
        delimiter = ".",
        replacement = "@${annotation.canonical} ${className.simpleName}",
        missingDelimiterValue = "@${annotation.canonical} ${className.canonical}"
    )
}
