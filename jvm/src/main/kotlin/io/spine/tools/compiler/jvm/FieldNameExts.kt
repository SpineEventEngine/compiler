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

@file:JvmName("FieldNames")

package io.spine.tools.compiler.jvm

import io.spine.tools.compiler.ast.FieldName
import io.spine.string.camelCase

/**
 * Obtains the name of the field in Java case, as if it were declared as a field
 * in a Java class.
 *
 * @return this field name in `lowerCamelCase` form.
 */
public fun FieldName.javaCase(): String {
    val camelCase = value.camelCase()
    return camelCase.replaceFirstChar { it.lowercaseChar() }
}
