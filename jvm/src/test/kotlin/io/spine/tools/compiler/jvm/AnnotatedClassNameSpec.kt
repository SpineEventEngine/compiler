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

import io.kotest.matchers.shouldBe
import org.checkerframework.checker.nullness.qual.Nullable
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

@DisplayName("`AnnotatedClassName` should annotate")
internal class AnnotatedClassNameSpec {

    private val annotationClass = ClassName(Nullable::class)
    private val annotation = "@org.checkerframework.checker.nullness.qual.Nullable"

    @Test
    fun `simple class name`() {
        val simpleName = "String"
        val string = ClassName(packageName = "", simpleName)
        val nullableString =  AnnotatedClassName(string, annotationClass)
        nullableString.canonical shouldBe "$annotation $simpleName"
    }

    @Test
    fun `fully-qualified class name`() {
        val string = ClassName(String::class)
        val nullableString =  AnnotatedClassName(string, annotationClass)
        nullableString.canonical shouldBe "java.lang.$annotation String"
    }

    @Test
    fun `class name with multiple simple names`() {
        val entry = ClassName(Map.Entry::class)
        val nullableEntry =  AnnotatedClassName(entry, annotationClass)
        nullableEntry.canonical shouldBe "java.util.Map.$annotation Entry"
    }
}
