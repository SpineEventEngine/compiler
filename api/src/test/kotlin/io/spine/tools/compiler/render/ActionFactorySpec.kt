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
import com.google.protobuf.stringValue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.types.shouldBeInstanceOf
import io.spine.tools.compiler.ast.MessageType
import io.spine.tools.compiler.protobuf.toMessageType
import io.spine.tools.compiler.settings.given.ActionNoParam
import io.spine.tools.compiler.settings.given.ActionStringParams
import io.spine.tools.compiler.settings.given.JavaActionNoParam
import io.spine.tools.compiler.settings.given.JavaActionWithParam
import io.spine.tools.compiler.settings.given.JustMatchingConstructor
import io.spine.tools.compiler.settings.given.RenderInKotlin
import io.spine.tools.compiler.settings.given.StubContext
import io.spine.tools.code.Java
import io.spine.tools.code.Kotlin
import io.spine.tools.kotlin.reference
import kotlin.io.path.Path
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import com.google.protobuf.Any as ProtoAny

@DisplayName("`ActionFactory` should")
internal class ActionFactorySpec {

    private val classLoader = javaClass.classLoader

    /**
     * A stub instance of [MessageType] for passing to [ActionFactory.create].
     */
    private val messageType = ProtoAny.getDescriptor().toMessageType()

    /**
     * A stub instance of [SourceFile] to be passed to [ActionFactory.create].
     */
    private val sourceFile = SourceFile.byCode<Java>(
        Path("MyClass.java"),
        """
        public class MyClass {
        }
        """.trimIndent()
    )

    /**
     * A stub instance of [io.spine.tools.compiler.context.CodegenContext]
     * to be passed to [ActionFactory.create].
     */
    private val stubContext = StubContext()

    @Test
    fun `prohibit empty 'Actions' instance`() {
        assertThrows<IllegalArgumentException> {
            ActionFactory<Java, MessageType>(Java, Actions.getDefaultInstance(), classLoader)
        }
    }

    @Test
    fun `render actions with and without parameters`() {
        val expectedParam = "FooBar"
        val actions = actions {
            add(ActionNoParam::class)
            add(ActionStringParams::class, expectedParam)
            add(JavaActionNoParam::class.java)
            add(JavaActionWithParam::class.java, expectedParam)
        }

        val createdActions = createActions(actions)
        createdActions.size shouldBe 4

        createdActions[0].shouldBeInstanceOf<ActionNoParam>().let {
            it.param() shouldBe Empty.getDefaultInstance()
        }

        createdActions[1].shouldBeInstanceOf<ActionStringParams>().let {
            it.param() shouldBe stringValue { value = expectedParam }
        }

        createdActions[2].shouldBeInstanceOf<JavaActionNoParam>().let {
            it.param() shouldBe Empty.getDefaultInstance()
        }

        createdActions[3].shouldBeInstanceOf<JavaActionWithParam>().let {
            it.param() shouldBe stringValue { value = expectedParam }
        }
    }

    @Nested inner class
    `Provide diagnostics for` {

        @Test
        fun `not found class`() {
            val missingClass = "absent.Class"
            val actions = actions {
                action.put(missingClass, ProtoAny.getDefaultInstance())
            }

            val e = assertThrows<ActionFactoryException> {
                createActions(actions)
            }

            e.message.let {
                it shouldContain missingClass
                it shouldContain "available in the classpath"
            }
        }

        @Test
        fun `not a 'RenderAction' class given`() {
            val notRenderingAction = JustMatchingConstructor::class.reference
            val actions = actions {
                action.put(notRenderingAction, ProtoAny.getDefaultInstance())
            }

            val e = assertThrows<ActionFactoryException> {
                createActions(actions)
            }

            e.message.let {
                it shouldContain notRenderingAction
                it shouldContain "cannot be cast to"
                it shouldContain RenderAction::class.java.canonicalName
            }
        }

        @Test
        fun `an action serving incompatible language`() {
            val actions = actions {
                add(RenderInKotlin::class)
            }

            val e = assertThrows<ActionFactoryException> {
                createActions(actions)
            }

            e.message.let {
                it shouldContain RenderInKotlin::class.reference
                it shouldContain "is not compatible with the language for which the factory"
                it shouldContain Kotlin.toString()
            }
        }
    }

    /**
     * Creates an instance of [ActionFactory] and attempts to create actions
     * for the given settings using stubs defined above.
     */
    private fun createActions(actions: Actions): List<RenderAction<Java, MessageType, *>> {
        val factory = ActionFactory<Java, MessageType>(Java, actions, classLoader)
        return factory.create(messageType, sourceFile, stubContext)
    }
}
