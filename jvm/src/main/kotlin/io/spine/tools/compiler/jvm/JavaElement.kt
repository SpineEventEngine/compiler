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

import io.spine.tools.compiler.type.CodeElement
import io.spine.tools.code.Java

/**
 * A piece of Java code.
 */
public interface JavaElement : CodeElement<Java>

/**
 * An arbitrary piece of Java code.
 *
 * This class is the default implementation of [JavaElement].
 *
 * @param code Arbitrary Java code.
 */
public open class AnElement(public val code: String) : JavaElement  {

    override fun toCode(): String = code

    override fun equals(other: Any?): Boolean =
        other is AnElement && this.code == other.code

    override fun hashCode(): Int = code.hashCode()

    override fun toString(): String = code
}
