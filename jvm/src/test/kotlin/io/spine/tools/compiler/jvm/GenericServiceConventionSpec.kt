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

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.string.shouldContain
import io.spine.tools.compiler.ast.copy
import io.spine.tools.compiler.test.TypesTestEnv.serviceNameMultiple
import io.spine.tools.compiler.test.TypesTestEnv.typeSystem
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import toSourcePath

@DisplayName("`GenericServiceConvention` should")
internal class GenericServiceConventionSpec {

    @Test
    fun `convert a service name into a Java class name`() {
        val convention = GenericServiceConvention(typeSystem)
        val declaration = convention.declarationFor(serviceNameMultiple)
        declaration shouldNotBe null
        val (cls, path) = declaration
        val expectedClassName = "dev.acme.example.${serviceNameMultiple.simpleName}"
        cls.binary shouldBe expectedClassName
        path shouldBe expectedClassName.toSourcePath()
    }

    @Test
    fun `report the qualified name of an unknown service`() {
        val convention = GenericServiceConvention(typeSystem)
        val unknown = serviceNameMultiple.copy { simpleName = "Unknown" }
        val exception = shouldThrow<IllegalStateException> {
            convention.declarationFor(unknown)
        }
        exception.message shouldContain "`${unknown.qualifiedName}`"
    }
}
