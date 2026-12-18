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

package io.spine.tools.compiler.jvm.file

import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.spine.string.ti
import io.spine.tools.compiler.jvm.ClassName
import io.spine.tools.compiler.render.text
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

@DisplayName("`TextExts` should")
internal class TextExtsSpec {

    @Nested inner class
    `locate in 'Text'` {

        @Test
        fun `a class`() {
            val className = ClassName(PACKAGE_NAME, TOP_CLASS)
            val psiClass = sourceCode.locate(className)
            psiClass shouldNotBe null
            psiClass!!.name shouldBe className.simpleName
        }

        @Test
        fun `a nested enum`() {
            val className = ClassName(PACKAGE_NAME,
                TOP_CLASS, "NestedEnum")
            val psiClass = sourceCode.locate(className)
            psiClass shouldNotBe null
            psiClass!!.name shouldBe className.simpleName
        }

        @Test
        fun `returning 'null' if class or enum is not found`() {
            val className = ClassName(PACKAGE_NAME, "NonExistent")
            sourceCode.locate(className) shouldBe null
        }
    }
}

private const val PACKAGE_NAME = "given.source.code"
private const val TOP_CLASS = "TopLevelClass"

private val sourceCode = text {
    value = """
    package $PACKAGE_NAME;
    
    import io.spine.tools.compiler.java.ClassOrEnumName;

    /**
     * A top-level class Javadoc.
     */
    public class $TOP_CLASS {
        
        private enum NestedEnum {
            VALUE_1,
            VALUE_2
        }
    }
    """.ti()
}
