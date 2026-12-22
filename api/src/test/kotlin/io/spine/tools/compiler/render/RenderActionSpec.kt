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

import com.google.protobuf.Empty
import io.kotest.matchers.shouldBe
import io.spine.tools.compiler.ast.MessageType
import io.spine.tools.compiler.ast.file
import io.spine.tools.compiler.ast.messageType
import io.spine.tools.compiler.ast.typeName
import io.spine.tools.compiler.backend.CodeGenerationContext
import io.spine.tools.code.Java
import kotlin.io.path.Path
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertDoesNotThrow

/**
 * The purpose of this test suite is to document the signature of the [RenderAction] class and
 * prevent accidental removal of this abstract class that is not (yet) otherwise used in the code.
 */
@DisplayName("`MessageAction` should")
internal class RenderActionSpec {

    private val typeName = "MyType"

    private val subject = messageType {
        name = typeName { simpleName = typeName }
        file = file { path = "acme/example/my_type.proto" }
    }

    private val sourceFile = SourceFile.byCode<Java>(Path("$typeName.java"), """
            public class $typeName {}
            """.trimIndent()
    )

    private val action: MessageAction<Java, Empty> = StubAction(subject, sourceFile)

    @Test
    fun `be language-specific`() {
        action.language shouldBe Java
    }

    @Test
    fun `accept 'ProtoDeclaration' and 'SourceFile' as parameters for rendering`() {
        assertDoesNotThrow {
            action.render()
        }
    }
}

private val context = CodeGenerationContext("fiz-buz")

private class StubAction(type: MessageType, file: SourceFile<Java>) :
    MessageAction<Java, Empty>(Java, type, file, Empty.getDefaultInstance(), context) {

    override fun render() {
        // Do nothing.
    }
}
