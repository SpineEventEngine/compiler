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

import io.spine.tools.code.Java
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

@DisplayName("`InsertionPointPrinter` should")
class InsertionPointPrinterSpec {

    /**
     * Tests that the printer does not accept points without labels passed to the constructor.
     *
     * It is still possible to pass such points when overriding the deprecated method
     * [InsertionPointPrinter.supportedInsertionPoints].
     *
     * Currently, the implementation of [InsertionPointPrinter.render] filters out such points.
     * We aim to remove the printing of insertion points as PSI-based code parsing
     * gets more ground.
     */
    @Test
    fun `not accept points without labels`() {
        assertThrows<IllegalArgumentException> {
            object : InsertionPointPrinter<Java>(Java, listOf(StubPoint())) {
                // No-op.
            }
        }
    }
}

private class StubPoint: InsertionPoint {
    override val label: String = ""
    override fun locate(text: String): Set<TextCoordinates> = emptySet()
}
