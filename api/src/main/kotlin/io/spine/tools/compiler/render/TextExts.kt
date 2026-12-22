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

@file:JvmName("Texts")

package io.spine.tools.compiler.render

import io.spine.string.Indent
import io.spine.string.Indent.Companion.DEFAULT_JAVA_INDENT_SIZE
import io.spine.string.Separator
import io.spine.string.containsNonSystemLineSeparator
import io.spine.string.pi
import io.spine.string.ti
import io.spine.tools.compiler.render.Text

/**
 * Trims indentation in this text, preserving system line separators.
 */
public fun Text.trimIndent(): Text = text {
    value = this@trimIndent.value.ti()
}

private val DEFAULT_INDENT = Indent(DEFAULT_JAVA_INDENT_SIZE).value

/**
 * Prepends indentation of this text, preserving system line separators.
 */
public fun Text.prependIndent(indent: String = DEFAULT_INDENT): Text = text {
    value = this@prependIndent.value.pi(indent)
}

/**
 * Ensures that the text does not contain non-system line separators.
 *
 * If this text does not contain such separators, the same instance is returned.
 * Otherwise, new instance is created with the required line separators.
 */
public fun Text.ensureSystemLineSeparators(): Text {
    if (!value.containsNonSystemLineSeparator()) {
        return this
    }
    val rejoined = value.lines().joinToString(separator = Separator.nl())
    return text { value = rejoined }
}

