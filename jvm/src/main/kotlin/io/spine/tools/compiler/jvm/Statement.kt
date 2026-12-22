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

import com.intellij.psi.PsiElement
import com.intellij.psi.PsiStatement
import io.spine.tools.psi.java.Environment

/**
 * An executable Java instruction.
 *
 * An example of creating an arbitrary Java statement:
 *
 * ```
 * val return = Statement("return;")
 * ```
 */
public open class Statement(code: String) : AnElement(code)

/**
 * Creates a new [PsiStatement] from this Java [Statement].
 */
public fun Statement.toPsi(context: PsiElement? = null): PsiStatement =
    Environment.elementFactory.createStatementFromText(toCode(), context)
