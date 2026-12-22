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

import io.kotest.matchers.types.shouldBeSameInstanceAs
import io.spine.tools.compiler.render.CoordinatesFactory.Companion.endOfFile
import io.spine.tools.compiler.render.CoordinatesFactory.Companion.nowhere
import io.spine.tools.compiler.render.CoordinatesFactory.Companion.startOfFile
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

@DisplayName("`CoordinatesFactory` should")
internal class CoordinatesFactorySpec {

    @Test
    fun `provide same instances for constant coordinates`() {
        startOfFile shouldBeSameInstanceAs startOfFile
        endOfFile shouldBeSameInstanceAs endOfFile
        nowhere shouldBeSameInstanceAs nowhere
    }
}
