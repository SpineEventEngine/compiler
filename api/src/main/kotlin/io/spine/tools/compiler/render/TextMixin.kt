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

import io.spine.annotation.GeneratedMixin

/**
 * Mixin interface for the `Text` data type.
 */
@GeneratedMixin
public interface TextMixin : TextOrBuilder {

    /**
     * Obtains a read-only list of lines of this text.
     */
    public fun lines(): List<String> {
        return TextFactory.splitter.splitToList(getValue())
    }

    /**
     * Tells if this text is empty.
     */
    public val isEmpty: Boolean
        get() = getValue().isEmpty()

    /**
     * Obtains the size of the text in characters, including line separators.
     */
    public val size: Int
        get() = size()

    /**
     * Obtains the size of the text in characters, including line separators.
     */
    public fun size(): Int {
        return getValue().length
    }

    /**
     * Tells if this text contains the given sequence.
     */
    public fun contains(sequence: CharSequence): Boolean {
        TextFactory.checkNoSeparator(sequence)
        return getValue().contains(sequence)
    }
}
