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

import assertCode
import com.google.protobuf.Message
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

@DisplayName("`KeywordExpressions` should provide an expression")
internal class KeywordExpressionsSpec {

    @Test
    fun `for 'null' keyword`() = assertCode(Null, "null")

    @Test
    fun `for explicit 'this' keyword`() = assertCode(This<Message>(), "this")

    @Test
    fun `for implicit 'this' keyword`() = assertCode(This<Message>(explicit = false), "")
}
