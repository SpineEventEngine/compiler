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

package io.spine.tools.compiler.gradle.api

import io.spine.tools.gradle.task.findKotlinDirectorySet
import org.gradle.api.file.SourceDirectorySet
import org.gradle.api.tasks.SourceSet

/**
 * Obtains a source directory set with the Kotlin source code, if it exists in this source set.
 */
@Deprecated(
    message = "Please use `findKotlinDirectorySet()` instead.",
    replaceWith = ReplaceWith(
        "this.findKotlinDirectorySet()",
        imports = arrayOf("io.spine.tools.gradle.task.findKotlinDirectorySet")
    )
)
public fun SourceSet.kotlinDirectorySet(): SourceDirectorySet? = findKotlinDirectorySet()
