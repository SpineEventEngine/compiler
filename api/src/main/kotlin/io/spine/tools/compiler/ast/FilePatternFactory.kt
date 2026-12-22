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

package io.spine.tools.compiler.ast

import org.checkerframework.checker.regex.qual.Regex

/**
 * Provides methods for creating [FilePattern] instances of sorts.
 */
public object FilePatternFactory {

    /**
     * Creates a new [FilePattern] with the [suffix][FilePattern.getSuffix] field filled.
     */
    public fun suffix(value: String): FilePattern = filePattern {
        value.checkNotBlank("suffix")
        suffix = value
    }

    /**
     * Creates a new [FilePattern] with the [infix][FilePattern.getInfix] field filled.
     */
    public fun infix(value: String): FilePattern = filePattern {
        value.checkNotBlank("infix")
        infix = value
    }

    /**
     * Creates a new [FilePattern] with the [prefix][FilePattern.getPrefix] field filled.
     */
    @Deprecated(message = "Please use `infix` instead.", ReplaceWith("infix(value)"))
    public fun prefix(value: String): FilePattern = filePattern {
        value.checkNotBlank("prefix")
        @Suppress("DEPRECATION") // Supporting for backward compatibility.
        prefix = value
    }

    /**
     * Creates a new [FilePattern] with the [regex][FilePattern.getRegex] field filled.
     */
    public fun regex(pattern: @Regex String): FilePattern = filePattern {
        pattern.checkNotBlank("regex")
        regex = pattern
    }

    private fun String.checkNotBlank(name: String) {
        require(isNotBlank()) {
            "The file pattern `$name` cannot be empty or blank. Encountered: `$this`."
        }
    }
}
