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

package io.spine.tools.compiler.params

import com.google.common.testing.EqualsTester
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldStartWith
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

@DisplayName("`Parameter` should")
internal class ParameterSpec {

    @Test
    fun `expose the long and short names of the parameters`() {
        ParametersFileParam.name shouldBe "--params"
        ParametersFileParam.shortName shouldBe "-P"

        InfoLoggingParam.name shouldBe "--info"
        InfoLoggingParam.shortName shouldBe "-I"

        DebugLoggingParam.name shouldBe "--debug"
        DebugLoggingParam.shortName shouldBe "-D"
    }

    @Test
    fun `trim the indentation of the help text`() {
        // The `help` property must not retain the indentation of the source code.
        ParametersFileParam.help shouldStartWith "The path to the file"
        ParametersFileParam.help shouldContain "pb.json"
        InfoLoggingParam.help shouldStartWith "Set log level to `INFO`."
        DebugLoggingParam.help shouldStartWith "Set log level to `DEBUG`."
    }

    @Test
    fun `provide 'toString' returning the long name`() {
        ParametersFileParam.toString() shouldBe "--params"
        InfoLoggingParam.toString() shouldBe "--info"
        DebugLoggingParam.toString() shouldBe "--debug"
    }

    @Test
    fun `compare parameters by instance identity`() {
        EqualsTester()
            .addEqualityGroup(ParametersFileParam)
            .addEqualityGroup(InfoLoggingParam)
            .addEqualityGroup(DebugLoggingParam)
            .testEquals()
    }
}
