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

import io.kotest.matchers.shouldBe
import io.spine.string.Indent
import io.spine.string.Separator
import io.spine.string.ti
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

@DisplayName("`SourceAtLine` should")
internal class SourceAtLineSpec {

    @Test
    fun `indent lines`() {
        val source = """
            line 1
            line 2
            line 3
        """.ti().lines()

        source.indent(Indent(size = 2), level = 2) shouldBe """
            |    line 1
            |    line 2
            |    line 3
        """.tm()

        source.indent(Indent(size = 3), level = 0) shouldBe """
            |line 1
            |line 2
            |line 3
        """.tm()
    }
}

/**
 * The same as [trimMargin] but with system-dependent line separator, for
 * compatibility with Windows.
 *
 * This should be migrated to `io.spine.string` package, once it is
 * [available](https://github.com/SpineEventEngine/base/issues/808).
 */
private fun String.tm() = trimMargin().replace(Separator.LF.value, Separator.nl())
