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

import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldHaveAtLeastSize
import io.kotest.matchers.collections.shouldNotBeEmpty
import io.kotest.matchers.collections.shouldNotHaveSize
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.spine.tools.compiler.backend.Pipeline
import io.spine.tools.compiler.test.CatOutOfTheBoxEmancipator
import io.spine.tools.compiler.test.CompanionFramer
import io.spine.tools.compiler.test.CompanionLalalaRenderer
import io.spine.tools.compiler.test.CompanionLalalaRenderer.Companion.LALALA
import io.spine.tools.compiler.test.IgnoreValueAnnotator
import io.spine.tools.compiler.test.IgnoreValueAnnotator.Companion.ANNOTATION_TYPE
import io.spine.tools.compiler.test.KotlinInsertionPoint.FILE_END
import io.spine.tools.compiler.test.KotlinInsertionPoint.FILE_START
import io.spine.tools.compiler.test.KotlinInsertionPoint.LINE_FOUR_COL_THIRTY_THREE
import io.spine.tools.compiler.test.NonVoidMethodPrinter
import io.spine.tools.compiler.test.VariousKtInsertionPointsPrinter
import io.spine.testing.compiler.RenderingTestbed
import io.spine.testing.compiler.pipelineParams
import io.spine.testing.compiler.withRoots
import java.lang.System.lineSeparator
import java.nio.file.Path
import kotlin.io.path.createFile
import kotlin.io.path.div
import kotlin.io.path.name
import kotlin.io.path.readLines
import kotlin.io.path.readText
import kotlin.io.path.writeText
import kotlin.text.RegexOption.DOT_MATCHES_ALL
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

@DisplayName("Insertion points should appear at")
class InsertionPointsSpec {

    private lateinit var kotlinFile: Path
    private lateinit var javaFile: Path

    @BeforeEach
    fun preparePipeline(@TempDir input: Path, @TempDir output: Path) {
        val inputKtFile = input / "sources.kt"
        val inputJavaFile = input / "Source.java"

        inputKtFile.createFile()
        inputJavaFile.createFile()
        inputKtFile.writeText("""
            class LabMouse {
                companion object {
                    const val I_AM_CONSTANT: String = "!!"
                }
               
                fun letsHaveFun(): String {
                    return \"trololo\"
                }
            }
            """.trimIndent()
        )
        inputJavaFile.writeText("""
            package com.example;
            
            public class Source {
            
                public void foo() {}
                
                public int bar() {
                    return 42;
                }
                
                public final String baz() {
                    return "123";
                }
            }
            """.trimIndent()
        )
        Pipeline(
            params = pipelineParams {
                withRoots(input, output)
            },
            additionalPlugins = listOf(RenderingTestbed(
                renderers = listOf(
                    VariousKtInsertionPointsPrinter(),
                    CatOutOfTheBoxEmancipator(),
                    NonVoidMethodPrinter(),
                    IgnoreValueAnnotator(),
                    CompanionFramer(),
                    CompanionLalalaRenderer())
            )),
        )()
        kotlinFile = output / inputKtFile.name
        javaFile = output / inputJavaFile.name
    }

    @Test
    fun `the start of a file`() {
        val contents = kotlinFile.readLines()
        contents.shouldNotBeEmpty()
        contents[0] shouldContain FILE_START.label
    }

    @Test
    fun `the end of a file`() {
        val contents = kotlinFile.readLines()
        contents shouldNotHaveSize 0
        contents.last() shouldContain FILE_END.label
    }

    @Test
    fun `a specific line and column`() {
        val contents = kotlinFile.readLines()
        contents shouldHaveAtLeastSize 4
        withClue(contents.joinToString(lineSeparator())) {
            contents[3] shouldContain
                    "I_AM_CONSTANT:  /* ${LINE_FOUR_COL_THIRTY_THREE.codeLine} */ String"
        }
    }

    @Test
    fun `in multiple places in a file`() {
        val contents = javaFile.readText()
        contents shouldContain Regex("@$ANNOTATION_TYPE\\s+public int bar")
        contents shouldContain Regex("@$ANNOTATION_TYPE\\s+public final String baz")
    }

    @Test
    fun `in multiple places in one line`() {
        val lines = kotlinFile.readLines()
        lines[2] shouldContain Regex("$LALALA\\s+companion.+$LALALA\\s+object", DOT_MATCHES_ALL)
    }

    @Test
    fun `return empty 'codeLine' for empty 'label'`() {
        val insertionPoint = object: InsertionPoint {
            override val label: String = ""
            override fun locate(text: String): Set<TextCoordinates> = setOf()
        }
        insertionPoint.codeLine shouldBe ""
    }
}
