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

package io.spine.tools.compiler.render

import com.google.common.base.Splitter
import io.spine.annotation.VisibleForTesting
import io.spine.string.Separator
import io.spine.string.containsLineSeparators
import io.spine.string.escapeLineSeparators
import java.util.regex.Pattern

/**
 * Static factories and precondition checks for creating instances of [Text].
 *
 * A recommended way for using this class is using its methods statically
 * imported, so that the creation of [Text] objects looks compact:
 *
 * ```kotlin
 * import io.spine.tools.compiler.render.TextFactory.text
 * ...
 * var twoLines = text("one", "two");
 * ```
 */
public object TextFactory {

    private val NL: String = Separator.nl()

    private val newLinePattern by lazy {
        Pattern.compile("\n|(\r\n)|\r")
    }

    internal val splitter by lazy {
        Splitter.on(newLinePattern)
    }

    /**
     * Creates a new instance with the given value.
     */
    @JvmStatic
    public fun text(value: String): Text = text {
        this.value = value
    }

    /**
     * Creates a new instance of text with lines separated by [line separator][newLine].
     *
     * @throws IllegalArgumentException if any of the lines contains a line separator.
     */
    @JvmStatic
    public fun text(lines: Iterable<String>): Text {
        checkNoSeparators(lines)
        val joined = lines.joinToString(separator = NL)
        return text(joined)
    }

    /**
     * Creates a new multi-line text with the given lines.
     *
     * @throws IllegalArgumentException if any of the lines contains
     *   a [line separator][containsLineSeparators].
     */
    @JvmStatic
    @VisibleForTesting
    public fun createText(vararg lines: String): Text =
        text(lines.asList())

    /**
     * Ensures that lines do not contain
     * [line separators][containsLineSeparators].
     *
     * @throws IllegalArgumentException if at least one line contains
     *   a [line separator][containsLineSeparators].
     */
    public fun checkNoSeparators(lines: Iterable<String>) {
        lines.forEach(::checkNoSeparator)
    }

    /**
     * Ensures that the character sequence does not contain a
     * [line separator][containsLineSeparators].
     *
     * @throws IllegalArgumentException if the sequence contains a
     *   [line separator][containsLineSeparators]
     */
    @JvmStatic
    public fun checkNoSeparator(line: CharSequence) {
        require(!line.containsLineSeparators()) {
            "Unexpected line separators found in the string: `${line.escapeLineSeparators()}`."
        }
    }

    /**
     * Obtains line separator used in the operating system.
     *
     * Use this method for brevity of code related to working with lines.
     */
    @JvmStatic
    public fun newLine(): String = NL
}
