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

@file:JvmName("SourceFileSets")

package io.spine.tools.compiler.jvm.file

import io.spine.tools.compiler.render.SourceFileSet

/**
 * Tells if this source file set produces files that reside under the `java` directory.
 *
 * @see hasGrpcRoot
 */
@get:JvmName("hasJavaRoot")
public val SourceFileSet.hasJavaRoot: Boolean
    get() = outputRoot.endsWith("java")

/**
 * Tells if this source file set produces files that reside under the `grpc` directory.
 *
 * @see hasJavaRoot
 */
@get:JvmName("hasGrpcRoot")
public val SourceFileSet.hasGrpcRoot: Boolean
    get() = outputRoot.endsWith("grpc")

/**
 * Tells if this source file set has at least one Java file.
 */
@get:JvmName("hasJavaFiles")
public val SourceFileSet.hasJavaFiles: Boolean
    get() = any { it.isJava }
